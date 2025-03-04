package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.ProfileModel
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
    profileChat : ProfiledChat,
    private val statusStr : String ,
    private val chatsRepo: ChatsRepo ,
    private val context : Context
) : ViewModel() {

    private val TAG = Consts.TAG + "-ProfileVm"

    private val _chat = MutableStateFlow(profileChat)
    val chat = _chat.asStateFlow()

    private val _status = MutableStateFlow(statusStr)
    val status = _status.asStateFlow()

    private val _messages  =MutableStateFlow(emptyList<MessageModel>())
    val messages = _messages.asStateFlow()

    private val _chatParticipants = MutableStateFlow(emptyList<ProfiledUser>())


    private val _profile = MutableStateFlow(ProfileModel(profileChat.chatProfileImage , profileChat.bitMapSpecs))
    val profile = _profile.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            launch{
                chatsRepo.chatInfo(profileChat.chat.chatId).collect {
                    if(it != null) {
                        _chat.value  = it
                        _profile.value = ProfileModel(it.chatProfileImage , it.bitMapSpecs)
                    }
                }
            }

            launch {
                _chat.collect{ chat ->
                    chatsRepo.chatParticipants(
                        chat.chat.participantUUIDs.toMutableList()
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
                chatsRepo.messages(chatId = profileChat.chat.chatId).collect {
                    _messages.value =
                        3
                }
            }

        }



    }



}