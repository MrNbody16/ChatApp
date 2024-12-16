package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.model.MessageCountModel
import com.scm.scm.data.repository.DatabaseRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.UiChatModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainScreenViewModel (
    private val context : Context ,
    private val dbRepo : DatabaseRepo ,
    private val remoteRepo : RemoteRepo
) : ViewModel() {

    private val _uiChatModel = MutableStateFlow(emptyList<UiChatModel>())
    val uiChatModel: StateFlow<List<UiChatModel>> get() = _uiChatModel

    private val _newMessagesCounter = MutableStateFlow(emptyList<MessageCountModel>())
    private val newMessagesCounter : StateFlow<List<MessageCountModel>> get() = _newMessagesCounter

    val uiChatList : StateFlow<List<UiChatModel>> = combine(
        _uiChatModel ,
        _newMessagesCounter) {uiChats , messageCounts ->
        val messageCountMap = messageCounts.associateBy { it.chatId }
        uiChats.sortedByDescending { it.lastMessage.sendTimeMillis }.map { uiChat ->
            val matchingMessageCount = messageCountMap[uiChat.chat.chatId]
            uiChat.copy().apply { newMessageCount = matchingMessageCount?: MessageCountModel(uiChat.chat.chatId , 0) }
        }
    }.stateIn(viewModelScope , SharingStarted.Lazily , emptyList())

    init {
        viewModelScope.launch(Dispatchers.IO){
            dbRepo.uiChatsAsFlow().collect {
                _uiChatModel.value = it
            }
        }
        viewModelScope.launch(Dispatchers.IO){
            dbRepo.newMessagesCountFlow().collect {
                _newMessagesCounter.value = it
            }
        }
    }






}