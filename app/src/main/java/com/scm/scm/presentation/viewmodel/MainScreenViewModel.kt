package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageCountModel
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.repository.DatabaseRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.UiChatModel
import com.scm.scm.utils.Logger
import com.scm.scm.utils.generateRandomString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.random.nextInt

class MainScreenViewModel(
    private val context: Context,
    private val dbRepo: DatabaseRepo,
    private val remoteRepo: RemoteRepo
) : ViewModel() {

    private val _chat = MutableStateFlow(emptyList<ChatEntity>())

    private val _filesList = MutableStateFlow(emptyList<FileItemEntity>())

    private val _lastMessages = MutableStateFlow(emptyList<LastMessageEntity>())

    private val _messageCount = MutableStateFlow(emptyList<MessageCountModel>())

    private val messages = MutableStateFlow(emptyList<MessageEntity>())

    private val db = AppDatabase.getInstance(context)

    private val _uiState = MutableStateFlow(emptyList<UiChatModel>())
    val uiState = _uiState.asStateFlow()


    init {
        viewModelScope.launch(Dispatchers.IO) {

            launch {
                db.messageDao().getNewMessagesCountAsFlow().collect {
                    Logger.i("flow", "getNewMessagesCountAsFlow ${it.size}")
                    _messageCount.value = it
                }
            }
            launch {
                db.chatDao().getAllChats().collect {
                    Logger.i("flow", "getAllChats ${it.size}")
                    _chat.value = it
                }
            }
            launch {
                db.lastMessageDao().getAllLastMessages().collect {
                    Logger.i("flow", "getAllLastMessages ${it.size}")
                    _lastMessages.value = it
                }
            }
            launch {
                db.fileListDao().getAllFiles().collect {
                    Logger.i("flow", "getAllFiles ${it.size}")
                    _filesList.value = it
                }
            }
            launch {
                db.messageDao().getAllMessages().collect {
                    messages.value = it
                }
            }
        }


        _chat.combine(_filesList) { chats, files ->
            val fileMap = files.associateBy { it.fileId }
            with(mutableListOf<UiChatModel>()) {
                chats.forEach { chatModel ->
                    add(UiChatModel(chat = chatModel, chatProfile = fileMap[chatModel.imageFileId]))
                }
                this
            }
        }.combine(_lastMessages) { uiChats, lastMessages ->
            with(uiChats) {
                val lastM = lastMessages.associateBy { it.chatId }
                forEach { uiChatModel ->
                    uiChatModel.lastMessage =
                        lastM[uiChatModel.chat.chatId] ?: LastMessageEntity("Helloo")
                }
                this
            }
        }.combine(messages) { uiChats, mList ->
            val grouptedList = mList
                .filter { it.state == MessageEntity.State.RECEIVE }
                .groupBy { it.chatId }
            val uiStateList = mutableListOf<UiChatModel>()
            uiChats.forEach {
                uiStateList.add(it.copy().also {
                    val value = grouptedList[it.chat.chatId]
                    if (value != null) {
                        it.newMessageCount = value.size
                    } else {
                        it.newMessageCount = 0
                    }
                })
            }
            Logger.i("combine - messages", "${grouptedList.size}")
            _uiState.value = uiStateList
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList<List<UiChatModel>>())


    }

    fun x(listener: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(2000)
                listener.invoke(Random.nextBoolean())
            }
        }
    }

}