package com.scm.scm.presentation.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.domain.model.UiState
import com.scm.scm.domain.model.media.MediaFile
import com.scm.scm.domain.model.media.MediaReader
import com.scm.scm.domain.model.media.MediaTypes
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDHUtils
import com.scm.scm.encryption.sha256
import com.scm.scm.network.model.MeModel
import com.scm.scm.network.model.MessageContent
import com.scm.scm.network.model.MessageType
import com.scm.scm.network.model.SendNewMessageRequest
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.utils.Consts
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import com.scm.scm.utils.extractFrameFromVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import java.util.UUID

class ChatsViewModel(
    private val context: Context,
    private val chatId: String,
    private val chatsRepo: ChatsRepo
) : ViewModel() {

    private val TAG = Consts.TAG + "-ChatsVm"
    private val mediaReader = MediaReader(context)

    val chat : StateFlow<ProfiledChat> = chatsRepo.chatInfo(chatId)
        .filterNotNull()
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Eagerly, ProfiledChat())

    private val _messages = MutableStateFlow(emptyList<MessageModel>())

    private val me: MeModel
        get() = (context as MainActivity).me.value

    // Participants
    @OptIn(ExperimentalCoroutinesApi::class)
    val chatParticipants: StateFlow<List<ProfiledUser>> = chat
        .map { it.chat.participants }
        .flatMapLatest { ids ->
            if (ids.isEmpty()) flowOf(emptyList())
            else {
                if(chat.value.chat.state == ChatEntity.State.PENDING) {
                    chatsRepo.getUserWithNumber(ids)
                } else
                    chatsRepo.chatParticipants(ids)
            }
        }.onEach {
            println("parti $it")
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    var counter = 0

    val uiMessageItems = combine(_messages, chatParticipants) { m, cp ->
        counter++
        val cpMap = cp.associateBy { it.user.scmNumber }
        val messagesMap = m.associateBy { it.message.messageId }

        var matchingCp: ProfiledUser? = null
        var matchingReplayCp: ProfiledUser? = null
        var matchingReplayMessage: MessageModel? = null
        val finalList = mutableListOf<UiMessageModel>()

        var files: MutableList<FileItemEntity> = mutableListOf()
        val filesDir = context.filesDir

        m.groupBy { it.message.messageId }
            .map { (messageId, groupedRows) ->
                files = mutableListOf()
                matchingCp = null
                matchingReplayCp = null
                matchingReplayMessage = null

                matchingCp = cpMap[groupedRows.first().message.sender]
                if (matchingCp == null) {
                    Logger.w(
                        TAG,
                        "matchingCp is null fetching again $messageId : ${groupedRows.first().message.sender}"
                    )
                    matchingCp = chatsRepo.userInfo(groupedRows.first().message.sender)
                    if (matchingCp == null)
                        Logger.w(
                            TAG,
                            "matchingCp is null second time $messageId : ${groupedRows.first().message.sender}"
                        )
                }

                if (groupedRows.first().message.repliedToMessageId != null) {
                    matchingReplayMessage =
                        groupedRows.first().message.repliedToMessageId?.let { replyId ->
                            messagesMap[replyId]
                        }
                    if (matchingReplayMessage != null) {
                        matchingReplayCp = cpMap[matchingReplayMessage.message.sender]
                        if (matchingReplayCp == null) {
                            matchingReplayCp =
                                chatsRepo.userInfo(matchingReplayMessage.message.sender)
                        }
                    }
                }

                groupedRows.forEach { gmFiles ->
                    gmFiles.fileData?.let {
                        it.fullPath = filesDir.path + it.fullPath
                        files.add(it)
                    }
                }

                finalList.add(
                    UiMessageModel(
                        messageModel = groupedRows.first(),
                        senderInfo = matchingCp ?: ProfiledUser(data.nullUserFiller),
                        file = files,
                        replayMessage = matchingReplayMessage,
                        replaySenderInfo = matchingReplayCp
                    )
                )
            }
        Logger.i("viewModel", "${finalList}")
        finalList
    }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList<UiMessageModel>())

    private val _mediaFiles = MutableStateFlow(emptyList<MediaFile>())
    val mediaFiles = _mediaFiles.asStateFlow()

    private val _uiEvents = Channel<UiState>()
    val uiEvents = _uiEvents.receiveAsFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            launch {
                chatsRepo.messages(chatId = chatId).collect {
                    _messages.value = it
                }
            }
        }
    }

    fun fetchMediaFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            _mediaFiles.value = mediaReader.getShareMediaFiles().also {
                it.forEach { file ->
                    if (file.type == MediaTypes.VIDEO) {
                        file.thumbNail = extractFrameFromVideo(context, file.uri, 1500)
                    }
                }
            }
        }
    }

    fun updateMessage(message: MessageEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            chatsRepo.updateMessage(message)
        }
    }

    fun sendNewMessages(
        content: String,
        files: List<FileItemEntity>? = null,
        replyTo: MessageEntity? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            var sendTime = Calendar.getInstance().time
            val newMessage = MessageEntity(
                // later on when we have files if (!files.isNullOrEmpty()) MessageEntity.Type.PHOTO else
                messageType = MessageEntity.Type.TEXT,
                content = content,
                state = MessageEntity.State.SENDING,
                mode = true, // for default we send encrypted messages
                sendTime = sendTime,
                sendTimeInMillis = sendTime.time,
                chatId = chatId,
                sender = (context as MainActivity).me.value.uuid,
                repliedToMessageId = replyTo?.messageId
            )
            // we have to create a send service that only it sends the data to server because we can eliminate the extra spamming
            val sendNewMessageRequest = SendNewMessageRequest(
                chatId = chatId,
                content = MessageContent.TextMessage(if(newMessage.mode) AES256CBC.encrypt( content, chat.value.chat.psk) else content),
                reply = replyTo?.messageId,
                encrypted = newMessage.mode,
                messageType = MessageType.TEXT.type
            )
            // in future
            /*
             if (!files.isNullOrEmpty()) {
                files.forEach {
                    it.fRelatedId = chatId
                    it.misc = newMessage.messageId
                    it.fPurpose = FileItemEntity.Purpose.CHAT_MESSAGES
                }
                Logger.i("Tag", "inserted $files")
            }
            */
            chatsRepo.sendNewMessage(newMessage)
            chatsRepo.insertLastMessage(LastMessageEntity.convert(newMessage))
            val sendResponse = chatsRepo.sendNewMessageToServer(sendNewMessageRequest)
            if (sendResponse == null){
                Logger.e(TAG , "send message" , Exception("response is null"))
                return@launch
            }
            sendTime = Calendar.getInstance().time
            chatsRepo.updateMessageWithLocalMessageId(newMessage.copy(state = MessageEntity.State.SENT , messageId = sendResponse.messageId , sendTime = sendTime , sendTimeInMillis = sendTime.time))
            chatsRepo.insertLastMessage(LastMessageEntity.convert(newMessage).also { it.state =
                MessageEntity.State.SENT;it.messageId = sendResponse.messageId;it.sendTime = sendTime;it.sendTimeMillis = sendTime.time})
        }
    }

    fun attachFiles(content: String? = null) {
        val filesDir = context.filesDir
        val images = File(filesDir, "files")
        val files = images.listFiles()
        if (!files.isNullOrEmpty()) {
            val file = files.random()
            val nameParts = file.name.split('.')
            val fileItem = FileItemEntity(
                fileUuid = UUID.randomUUID().toString(),
                fileName = nameParts[0],
                originalFileName = "something",
                mimeType = nameParts[1],
                fileHash = "something",
                fullPath = file.path,
                fRelatedId = "",
                fPurpose = FileItemEntity.Purpose.CHAT_MESSAGES,
                misc = "",
            )
            sendNewMessages(
                content = if (content == null) "" else content, listOf(
                    fileItem.copy(
                        fileUuid = UUID.randomUUID().toString(),
                    )
                )
            )
        }
    }

    fun sendCapturedImage(capturedImage: Bitmap, caption: String? = null) {
        // image take a process to be send because we need  to store it first then send

    }

    fun saveBitmapToFile(context: Context, bitmap: Bitmap, filename: String): File {
        val file = File(context.cacheDir, filename)
        file.outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
        }
        return file
    }

    fun clearChat(chatId: String) {
        viewModelScope.launch {
            println("Clearing chat for ID: $chatId")
            chatsRepo.clearChat(chatId)
        }
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            chatsRepo.deleteChat(chatId)
        }
    }

    fun updateLastMessageViewModel(message: LastMessageEntity) {
        viewModelScope.launch {
            chatsRepo.updateLastMessage(message)
        }
    }

    suspend fun getChatIdForUser(userUuid: String): String? {
        return chatsRepo.getChatIdByUser(userUuid)
    }

    suspend fun createNewChat(userUuid: String, nameOfUser: String): String {
        return chatsRepo.createNewChatWithUser(userUuid, nameOfUser)
    }

    fun updateChatApproveState(state: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (chat.value.chat.type == ChatEntity.Type.PEER) {
                try {
                    var psk = ""
                    var user = chatParticipants.first()

                    if (user.isEmpty()) {
                        _uiEvents.send(UiState.Error("Something went wrong"))
                        Logger.e(
                            TAG,
                            "updateChatApproveState",
                            Exception("Cannot find the user form participants")
                        )
                        return@launch
                    }
                    /*var userItem : ProfiledUser? = null
                    for(usrItem in user) {
                        if(usrItem.user.userUuid != me.uuid) {
                            userItem = usrItem
                            break
                        }
                    }*/
                    val userItem = user.firstOrNull { it.user.userUuid != me.uuid }
                    if(userItem == null) {
                        _uiEvents.send(UiState.Error("Something went wrong"))
                        Logger.e(
                            TAG,
                            "updateChatApproveState",
                            Exception("Cannot find the user form chat.participants")
                        )
                        return@launch
                    }
                    val enkPsk = if(!state)null else{
                        val peerPublic = ECDHUtils.decodePublicKeyFromBase64(userItem.user.publicKey)
                        val myPrivate = ECDHUtils.decodePrivateKeyFromBase64(me.private)
                        val pskSecret = ECDHUtils.generateSharedSecret(myPrivate , peerPublic)
                        psk = ECDHUtils.convertSharedSecretToBase64(pskSecret)
                        AES256CBC.encrypt(ECDHUtils.convertSharedSecretToBase64(pskSecret), sha256("${me.username}${me.password}"))
                    }
                    val response = chatsRepo.verifyChat(state, chat.value.chat.chatId, enkPsk)
                    if (response == null) {
                        _uiEvents.send(UiState.Error("Something went wrong"))
                        Logger.e(
                            TAG,
                            "updateChatApproveState",
                            Exception("Cannot find the user form participants")
                        )
                        return@launch
                    }
                    if (response.message.contains("successfully")) {
                        _uiEvents.send(UiState.Success("User verified successfully"))
                        chatsRepo.updateChat(chat.value.chat.copy(state = ChatEntity.State.APPROVED , psk = psk))
                        chatsRepo.updateUser(userItem.user.copy(isContacted = UserEntity.ContactStates.CONTACTED))
                    } else {
                        _uiEvents.send(UiState.Error("Could not verify this chat"))
                        Logger.e(
                            TAG,
                            "updateChatApproveState",
                            Exception("Could not verify this chat")
                        )
                        return@launch
                    }
                } catch (e: Exception) {
                    Logger.e(TAG, "updateChatApproveState", e)
                    _uiEvents.send(UiState.Error("Something went wrong"))
                }
            }
        }
    }

    fun sendMessage(){

    }

}
