package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.utils.Consts
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class ChatProfileViewModel(
    chatId: String,
    private val chatsRepo: ChatsRepo,
    private val context: Context
) : ViewModel() {

    private val TAG = Consts.TAG + "-ProfileVm"

    private val _chat = MutableStateFlow(ProfiledChat())
    val chat = _chat.asStateFlow()

    private val _status = MutableStateFlow("N/A")
    val status = _status.asStateFlow()

    private val _messages = MutableStateFlow(emptyList<MessageModel>())
    val messages = _messages.asStateFlow()

    private val _chatParticipants = MutableStateFlow(emptyList<ProfiledUser>())
    val participants = _chatParticipants.asStateFlow()

    private val _profile =
        MutableStateFlow(ProfileModel())
    val profile = _profile.asStateFlow()



    init {

        viewModelScope.launch(Dispatchers.IO) {

            launch {
                chatsRepo.chatInfo(chatId).collect {
                    if (it != null) {
                        _chat.value = it
                        _status.value = when (it.chat.type) {
                            ChatEntity.Type.BOT -> "Bot"
                            ChatEntity.Type.GP, ChatEntity.Type.CHAN -> "${it.chat.participantUUIDs.size + 1}"
                            else -> {
                                ""
                            }
                        }
                        _profile.value = ProfileModel(it.chatProfileImage, it.bitMapSpecs)
                    }
                }
            }

            launch {
                _chat.collect { chat ->
                    chatsRepo.chatParticipants(
                        chat.chat.participantUUIDs.toMutableList()
                            .also { it.add(data.mainUser.userUuid) }
                    ).collect {
                        chat.chat.participantUUIDs.forEach {
                            Logger.i("ChatsViewModel", "$it")
                        }
                        it.forEach {
                            Logger.i("ChatsViewModel", "$it")
                        }
                        _chatParticipants.value = it
                    }
                }
            }

            launch {
                _chatParticipants.collect {
                    if (_chat.value.chat.type == ChatEntity.Type.PEER) {
                        if (_chat.value.chat.participantUUIDs.size == 1)
                            chatsRepo.userInfoFlow(_chat.value.chat.participantUUIDs[0]).collect {
                                _status.value = it?.user?.status?:"Error"
                            }
                    }
                }
            }

            launch {
                chatsRepo.messages(chatId = chatId).collect {
                    _messages.value = it.filter { it.fileData != null }
                }
            }

        }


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


}