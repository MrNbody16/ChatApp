package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.utils.Consts
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.UUID
import kotlin.random.Random

class ChatsViewModel(
    private val context: Context,
    private val chatId: String,
    private val chatsRepo: ChatsRepo
) : ViewModel() {

    private val TAG = Consts.TAG + "-ChatsVm"

    /* private val _messages = MutableStateFlow(emptyList<MessageEntity>())
     private val _files = MutableStateFlow<List<FileItemEntity>>(emptyList())
     private val _participants = MutableStateFlow(emptyList<UiUserModel>())
     private val _chat = MutableStateFlow(ProfiledChatModel())
     private val _participantsColorProfiles = MutableStateFlow<List<BitMapSpecsEntity>>(emptyList())


     val participans: StateFlow<List<UiUserModel>> get() = _participants.asStateFlow()
     val chat = combine(_chat, _participantsColorProfiles) { c, cpb ->
         c.bitMapSpecs = cpb.find { it.bitmapRelatedId == c.chat.chatId }
         c
     }
         .distinctUntilChanged()
         .stateIn(viewModelScope, SharingStarted.Lazily, ProfiledChatModel())

     val uiMessageItems: StateFlow<List<UiMessageModel>> = combine(
         _messages,
         _files,
         _participants,
         _participantsColorProfiles
     ) { messages, files, users, cpb ->
         val uiMessages = mutableListOf<UiMessageModel>()
         val userMap = users.associateBy { it.user.userUuid }
         val profileBitmaps = cpb.associateBy { it.bitmapRelatedId }
         var matchingMessageSender: UiUserModel? = null
         var matchingFile: List<FileItemEntity>? = null
         messages.map { messageModel ->
             // reset
             matchingFile = null
             matchingMessageSender = null
             //
             matchingMessageSender = userMap[messageModel.sender]
             if (matchingMessageSender == null) {
                 matchingMessageSender = chatsRepo.getUserInfo(messageModel.sender)
             }
             matchingFile = files.filter { it.misc == messageModel.messageId }
             if (matchingFile == null) {
                 matchingFile = chatsRepo.messageFiles(messageModel.messageId, chatId)
                 if (matchingFile.isEmpty())
                     matchingFile = null
             }

             if (matchingMessageSender != null) {
                 matchingMessageSender.also {
                     it.profileBitmapColor = profileBitmaps[it.user.userUuid]
                 }
             }

             uiMessages.add(
                 UiMessageModel(
                     message = messageModel,
                     file = matchingFile,
                     senderInfo = matchingMessageSender
                 )
             )
         }
         uiMessages
     }
         .distinctUntilChanged()
         .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())*/


    private val _chat = MutableStateFlow(ProfiledChat())
    val chat = _chat.asStateFlow()

    private val _messages = MutableStateFlow(emptyList<MessageModel>())
    private val _chatParticipants = MutableStateFlow(emptyList<ProfiledUser>())
    private val _uiMessages = MutableStateFlow(emptyList<UiMessageModel>())
    var counter = 0

    val uiMessageItems = combine(_messages, _chatParticipants) { m, cp ->
        counter++
        val gson = Gson()
        val cpMap = cp.associateBy { it.user.userUuid }
        var matchingCp: ProfiledUser? = null
        val finalList = mutableListOf<UiMessageModel>()
        var files: List<FileItemEntity>? = null
        val listType = object : TypeToken<List<FileItemEntity>>() {}.type
        m.forEach { message ->
            files = null
            matchingCp = null
            matchingCp = cpMap[message.message.sender]
            if (matchingCp == null) {
                Logger.w(
                    TAG,
                    "matchingCp is null fetching again ${message.message.messageId} : ${message.message.sender}"
                )
                matchingCp = chatsRepo.userInfo(message.message.sender)
                if (matchingCp == null)
                    Logger.w(
                        TAG,
                        "matchingCp is null second time ${message.message.messageId} : ${message.message.sender}"
                    )
            }
            /*files = try {
                files =  gson.fromJson<List<FileItemEntity>>(message.fileData, listType)
            } catch (e : Exception) {
                Logger.e(TAG , "converting file data into files " , e)
                null
            } as List<FileItemEntity>?*/
            Logger.i("ChatsViewModel", "fileData pure counter $counter: ${message.fileData}")
            /*files = message.fileData?.split("|")?.mapNotNull { fileString ->
                val fileParts = fileString.split(":")
                if (fileParts.size == 4) {
                    FileItemEntity(
                        fileId = fileParts[0].toIntOrNull() ?: return@mapNotNull null,
                        fileName = fileParts[1],
                        mimeType = fileParts[2],
                        fullPath = fileParts[3],
                        fRelatedId = message.mChatId,
                        fPurpose = FileItemEntity.Purpose.CHAT_MESSAGES,
                        fileHash = "",
                        originalFileName = "",
                        misc = null
                    )
                } else {
                    null
                }
            }*/
            files?.forEach {
                Logger.i("ChatsViewModel", "fileDataConverted counter $counter: $it")
            }
            finalList.add(
                UiMessageModel(
                    messageModel = message,
                    senderInfo = matchingCp ?: ProfiledUser(data.nullUserFiller),
                    file = files
                )
            )
        }
        finalList
    }.distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList<UiMessageModel>())


    init {
        viewModelScope.launch(Dispatchers.IO) {
            launch {
                chatsRepo.chatInfo(chatId).collect {
                    _chat.value = it ?: ProfiledChat()
                    if (it != null)
                        chatsRepo.chatParticipants(
                            it.chat.participantUUIDs.toMutableList()
                                .also { it.add(data.mainUser.userUuid) }
                        ).collect {
                            it.forEach {
                                Logger.i("ChatsViewModel", "$it")
                            }
                            _chatParticipants.value = it
                        }
                }
            }
            launch {
                chatsRepo.messages(chatId = chatId).collect {
                    _messages.value = it
                }
            }
        }


        /*viewModelScope.launch(Dispatchers.IO) {
            launch {
                chatsRepo.chatInfo(chatId).collect {
                    Logger.i("ChatsVm" , "profiledChat : ${it}")
                    _chat.value = it
                    chatsRepo.chatParticipants(it.chat.participantUUIDs).collect {
                        it.forEach {
                            Logger.i("ChatsVm" , "chatParticipants : ${it}")
                        }
                        _participants.value = it
                    }
                    chatsRepo.chatProfileBitmapSpecs(
                        it.chat.participantUUIDs.toMutableList()
                            .also { it.add(chatId) }).collect {
                                it.forEach {
                                    Logger.i("ChatsVm" , "participantUUIDs : ${it}")
                                }
                        _participantsColorProfiles.value = it
                    }
                }
            }
            launch {
                chatsRepo.chatMessages(chatId).collect {
                    _messages.value = it
                }
            }
            launch {
                chatsRepo.chatFiles(chatId).collect {
                    _files.value = it
                }
            }
        }*/
        /*viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(5000)
                val sendingItems =
                    uiMessageItems.value.filter { it.message.state == MessageEntity.State.SENDING && it.message.sender == data.mainUser.userUuid }
                sendingItems.forEach {
                    chatsRepo.updateMessage(it.message.copy(state = MessageEntity.State.SENT))
                }
                delay(5000)
                val sentItems =
                    uiMessageItems.value.filter { it.message.state == MessageEntity.State.SENT }
                sentItems.forEach {
                    chatsRepo.updateMessage(it.message.copy(state = MessageEntity.State.SEEN))
                }
            }
        }*/

        /*viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(3000)
                if (participans.value.isNullOrEmpty()) {
                    val time = Calendar.getInstance().time
                    val messages = MessageEntity(
                        messageId = UUID.randomUUID().toString(),
                        messageType = MessageEntity.Type.TEXT,
                        content = generateRandomString(Random.nextInt(40)),
                        fileId = emptyArray(),
                        state = MessageEntity.State.RECEIVE,
                        sender = participans.value.random().user.uuid,
                        chatId = chatId,
                        sendTime = time,
                        sendTimeInMillis = time.time
                    )
                    chatsRepo.sendNewMessage(messages)
                }
            }
        }*/

    }

    fun updateMessage(message: MessageEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            chatsRepo.updateMessage(message)
        }
    }

    fun sendNewMessages(content: String) {
        val sendTime = Calendar.getInstance().time
        val newMessage = MessageEntity(
            messageId = UUID.randomUUID().toString(),
            messageType = MessageEntity.Type.TEXT,
            content = content,
            state = MessageEntity.State.SENDING,
            mode = Random.nextInt(0, 2),
            sendTime = sendTime,
            sendTimeInMillis = sendTime.time,
            chatId = chatId,
            sender = data.mainUser.userUuid
        )
        viewModelScope.launch(Dispatchers.IO) {
            chatsRepo.sendNewMessage(newMessage)
        }
    }

}
