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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatsViewModel(
    private val context : Context ,
    private val chatId : String ,
    private val chatsRepo : ChatsRepo
) : ViewModel() {

    private val _messages = MutableStateFlow(emptyList<UiMessageModel>())
    val messages : StateFlow<List<UiMessageModel>>  get() = _messages

    private val _chat = MutableStateFlow(ProfiledChatModel())
    val chat : StateFlow<ProfiledChatModel> get() = _chat

    private val _participants = MutableStateFlow(emptyList<UiUserModel>())
    val participans : StateFlow<List<UiUserModel>> get() = _participants
    val uiMessageItems : StateFlow<List<UiMessageModel>> = combine(
        _messages ,
        _participants
    ) {messages , users ->
        val usersMap = users.associateBy { it.user.uuid }
        messages.sortedByDescending { it.message.sendTimeInMillis }.map { messageModel ->
            val matchingMessageSender = usersMap[messageModel.message.sender]
            messageModel.copy().apply { senderInfo = matchingMessageSender }
        }
    }.stateIn(viewModelScope , SharingStarted.Lazily , emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            launch {
                chatsRepo.getChat(chatId).collect{
//                    _chat.value = if (it.isNullOrEmpty()) ChatEntity() else it[0]
                    _chat.value = it
                    _chat.value?.let {
                        chatsRepo.getParticipantsInfo(_chat.value.chat.participantUUIDs).collect {
                            _participants.value = it
                        }
                    }
                }
            }
            launch {
                chatsRepo.getChatMessages(chatId).collect{
                    _messages.value = it
                }
            }
        }
    }
}
