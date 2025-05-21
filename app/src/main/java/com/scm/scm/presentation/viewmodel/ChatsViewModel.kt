package com.scm.scm.presentation.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.annotations.SerializedName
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
import com.scm.scm.utils.generateRandomString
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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.Calendar
import java.util.UUID
import kotlin.random.Random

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
        .map { it.chat.participants + me.number }
        .flatMapLatest { ids ->
            if (ids.isEmpty()) flowOf(emptyList())
            else chatsRepo.chatParticipants(ids)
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
            /*launch {
                chatsRepo.chatInfo(chatId).collect {
                    _chat.value = it ?: ProfiledChat()
                }
            }*/
//            launch {
//                _chat.collect { chat ->
//                    chatsRepo.chatParticipants(
//                        chat.chat.participants.toMutableList()
//                            .also { it.add((context as MainActivity).me.value.number) }
//                    ).collect {
//                        // it has bug
//                        it.forEach {
//                            Logger.i("ChatsViewModel", "$it")
//                        }
//                        _chatParticipants.value = it
//                    }
//                }
//            }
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
        viewModelScope.launch() {
            val sendTime = Calendar.getInstance().time
            val newMessage = MessageEntity(
                messageId = UUID.randomUUID().toString(),
                messageType = if (!files.isNullOrEmpty()) MessageEntity.Type.PHOTO else MessageEntity.Type.TEXT,
                content = content,
                state = MessageEntity.State.SENDING,
                mode = Random.nextInt(0, 2),
                sendTime = sendTime,
                sendTimeInMillis = sendTime.time,
                chatId = chatId,
                sender = (context as MainActivity).me.value.number,
                repliedToMessageId = replyTo?.messageId
            )
            val sendNewMessageRequest = SendNewMessageRequest(
                chatId = chatId,
                conetnt = MessageContent.TextMessage(content),
                reply = replyTo?.messageId,
                encrypted =true,
                messageType = MessageType.TEXT.type
            )
            if (!files.isNullOrEmpty()) {
                files.forEach {
                    it.fRelatedId = chatId
                    it.misc = newMessage.messageId
                    it.fPurpose = FileItemEntity.Purpose.CHAT_MESSAGES
                }
                Logger.i("Tag", "inserted $files")
            }
            chatsRepo.sendNewMessage(newMessage)
            chatsRepo.updateLastMessage(LastMessageEntity.convert(newMessage))
            val sendResponse = chatsRepo.sendNewMessageToServer(sendNewMessageRequest)
            if (sendResponse == null){
                Logger.e(TAG , "send message" , Exception("response is null"))
                return@launch
            }
            chatsRepo.updateMessage(newMessage.copy(state = MessageEntity.State.SENT , messageId = sendResponse.messageId))
            println("the message is sending")
            if (!files.isNullOrEmpty())
                chatsRepo.sendMessageFiles(*files.toTypedArray())
        }

        /*viewModelScope.launch(Dispatchers.IO) {
            chatsRepo.sendNewMessage(newMessage)
//            if (chatsRepo.messages(chatId = chatId))
            chatsRepo.updateLastMessage(LastMessageEntity.convert(newMessage))
            println("the message is sending")
            if (!files.isNullOrEmpty())
                chatsRepo.sendMessageFiles(*files.toTypedArray())
        }*/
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
        Log.i("getChatForUser", "getChatIdForUser: " + chatsRepo.getChatIdByUser(userUuid))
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
                    val user = chatParticipants
                        .first()
                    if (user.isEmpty()) {
                        _uiEvents.send(UiState.Error("Something went wrong"))
                        Logger.e(
                            TAG,
                            "updateChatApproveState",
                            Exception("Cannot find the user form participants")
                        )
                        return@launch
                    }
                    val userItem = user.first()
                    val newRandom = if(!state)null else{
                        val exRandom = chat.value.chat.random
                        val randomSt = exRandom + generateRandomString(15)
                        psk = sha256(randomSt)

                        val peerPublic = ECDHUtils.decodePublicKeyFromBase64(userItem.user.publicKey)
                        val myPrivate = ECDHUtils.decodePrivateKeyFromBase64(me.private)
                        val sharedSecret = ECDHUtils.generateSharedSecret(myPrivate , peerPublic)
                        val aesKey = ECDHUtils.deriveAesKeyFromSecret(sharedSecret)
                        ECDHUtils.encryptWithAes(aesKey , psk)
                    }
                    val response = chatsRepo.verifyChat(state, chat.value.chat.chatId, newRandom)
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
                        chatsRepo.updateChat(chat.value.chat.copy(state = ChatEntity.State.APPROVED , random = psk))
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
