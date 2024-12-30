package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.ProfiledChatModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.domain.model.UiUserModel
import com.scm.scm.utils.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectIndexed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.forEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatsViewModel(
    private val context: Context,
    private val chatId: String,
    private val chatsRepo: ChatsRepo
) : ViewModel() {

    private val _messages = MutableStateFlow(emptyList<UiMessageModel>())
    val messages: StateFlow<List<UiMessageModel>> get() = _messages

    private val _chat = MutableStateFlow(ProfiledChatModel())
    val chat: StateFlow<ProfiledChatModel> get() = _chat

    private val _participants = MutableStateFlow(emptyList<UiUserModel>())
    val participans: StateFlow<List<UiUserModel>> get() = _participants
    val uiMessageItems: StateFlow<List<UiMessageModel>> = combine(
        _messages,
        _participants
    ) { messages, users ->
        val usersMap = users.associateBy { it.user.uuid }
        val temp = messages.sortedByDescending { it.message.sendTimeInMillis }.map { messageModel ->
            var matchingMessageSender = usersMap[messageModel.message.sender]
            if (matchingMessageSender == null) {
                val result = chatsRepo.getUserInfo(messageModel.message.sender)
                matchingMessageSender = result
            }
            Logger.i("uiMessageItems", "message.Sender ${messageModel.message.sender}")
            Logger.i("uiMessageItems", "matchingMessageSender ${matchingMessageSender}")
            if (matchingMessageSender == null) {
                Logger.i(
                    "uiMessageItems",
                    "matchingSender data is null still for user ${messageModel.message.sender}"
                )
            }
            // test - dev
            messageModel.copy().apply { senderInfo = matchingMessageSender }
        }.toMutableList()
        // experimental
        val nulls = mutableListOf<UiMessageModel>()
        temp.forEach {
            if(it.senderInfo == null)
                nulls.add(it)
        }
        temp.removeAll(nulls)
        temp
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        Logger.i("uiMessageItems - ChatId", chatId)
        viewModelScope.launch(Dispatchers.IO) {
            chatsRepo.getChat(chatId).collect {
                _chat.value = it
                _chat.value.let {
                    chatsRepo.getParticipantsInfo(_chat.value.chat.participantUUIDs).collect {
                        _participants.value = it
                        Logger.i("participants" , "${_participants.value}")
                        Logger.i("participants" , "${_participants.value.size}")
                    }
                }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            chatsRepo.getChatMessages(chatId).collect {
                _messages.value = it
            }
        }
    }



    fun updateMessage(message : MessageEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            chatsRepo.updateMessage(message)
            }
        }
}
