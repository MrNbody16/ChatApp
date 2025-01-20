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

    private val _chat = MutableStateFlow(ProfiledChat())
    val chat = _chat.asStateFlow()

    private val _messages = MutableStateFlow(emptyList<MessageModel>())
    private val _chatParticipants = MutableStateFlow(emptyList<ProfiledUser>())
    var counter = 0

    val uiMessageItems = combine(_messages, _chatParticipants) { m, cp ->
        counter++
        val gson = Gson()
        val cpMap = cp.associateBy { it.user.userUuid }
        var matchingCp: ProfiledUser? = null
        val finalList = mutableListOf<UiMessageModel>()
        var files: MutableList<FileItemEntity>? = mutableListOf()
        /*m.forEach { message ->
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
        finalList*/

        m.groupBy { it.message.messageId }
            .map { (messageId, groupedRows) ->
                files?.clear()
                matchingCp = null
                matchingCp = cpMap[messageId]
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
                groupedRows.forEach {gmFiles ->
                    gmFiles.fileData?.let { files?.add(it) }
                }
                finalList.add(
                    UiMessageModel(
                        messageModel = groupedRows.first() ,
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
