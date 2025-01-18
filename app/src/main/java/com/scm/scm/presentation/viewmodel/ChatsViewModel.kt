package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.ProfiledChatModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.domain.model.UiUserModel
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    private val _messages = MutableStateFlow(emptyList<MessageEntity>())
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
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    init {
        viewModelScope.launch(Dispatchers.IO) {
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

        }
        viewModelScope.launch(Dispatchers.IO) {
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
        }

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
