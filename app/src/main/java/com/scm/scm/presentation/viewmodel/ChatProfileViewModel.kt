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
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.utils.Consts
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatProfileViewModel(
    chatId: String,
    private val chatsRepo: ChatsRepo,
    private val context: Context
) : ViewModel() {

    private val TAG = Consts.TAG + "-ProfileVm"


    // we may need to check the file fetching from db too .

    private val meNumber: String
        get() = (context as MainActivity).me.value.number

    // Chat info
    val chat: StateFlow<ProfiledChat> = chatsRepo.chatInfo(chatId)
        .filterNotNull()
        .stateIn(viewModelScope, SharingStarted.Eagerly, ProfiledChat())

    // Profile image + bitmap info
    val profile: StateFlow<ProfileModel> = chat
        .map { ProfileModel(it.chatProfileImage, it.bitMapSpecs) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ProfileModel())

    // Status (PEER only)
    val status: StateFlow<String> = chat
        .flatMapLatest { chat ->
            if (chat.chat.type == ChatEntity.Type.PEER && chat.chat.participants.isNotEmpty()) {
                val peerId = chat.chat.participants[0]
                chatsRepo.userInfoFlow(peerId).map { it?.user?.status ?: "Unknown" }
            } else {
                flowOf("") // For BOT, GP, CHAN, etc.
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, "N/A")

    // Participants
    val participants: StateFlow<List<ProfiledUser>> = chat
        .map { it.chat.participants + meNumber }
        .flatMapLatest { ids ->
            if (ids.isEmpty()) flowOf(emptyList())
            else chatsRepo.chatParticipants(ids)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Media messages (images/videos)
    val messages: StateFlow<List<MessageModel>> = chatsRepo.messages(chatId)
        .map { it.filter { msg -> msg.fileData != null } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // i wont delete these for now

   /* private val _chat = MutableStateFlow(ProfiledChat())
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
                            ChatEntity.Type.GP, ChatEntity.Type.CHAN -> "${it.chat.participants.size + 1}"
                            else -> {
                                ""
                            }
                        }
                        _profile.value = ProfileModel(it.chatProfileImage, it.bitMapSpecs)
                    }
                }
            }

            launch {

                _chat
                    .map { chat ->
                        chat.chat.participants.toMutableList()
                            .also { it.add((context as MainActivity).me.value.number) }
                    }
                    .flatMapLatest { participantIds ->
                        chatsRepo.chatParticipants(participantIds)
                    }
                    .collect { result ->
                        _chatParticipants.value = result
                    }

                *//*_chat.collect { chat ->
                    chatsRepo.chatParticipants(
                        chat.chat.participants.toMutableList()
                            .also { it.add((context as MainActivity).me.value.number) }
                    ).collect {
                        chat.chat.participants.forEach {
                            Logger.i("ChatsViewModel", "$it")
                        }
                        it.forEach {
                            Logger.i("ChatsViewModel", "$it")
                        }
                        _chatParticipants.value = it
                    }
                }*//*
            }

            launch {
                _chatParticipants.collect {
                    if (_chat.value.chat.type == ChatEntity.Type.PEER) {
                        if (_chat.value.chat.participants.size == 1)
                            chatsRepo.userInfoFlow(_chat.value.chat.participants[0]).collect {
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

*/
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