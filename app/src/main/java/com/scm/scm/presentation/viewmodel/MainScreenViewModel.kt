package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageCountModel
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiChatModel
import com.scm.scm.network.ApiService
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.ActivateRequest
import com.scm.scm.network.model.ExceptionResponse
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.network.model.MeModel
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainScreenViewModel(
    private val context: Context,
    private val dbRepo: MainVmRepo,
    private val remoteRepo: ScmRepository
) : ViewModel() {


    private val _chats = MutableStateFlow(emptyList<ChatEntity>())
    private val _chatProfiles = MutableStateFlow(emptyList<FileItemEntity>())
    private val _lastMessages = MutableStateFlow(emptyList<LastMessageEntity>())
    private val _chatsNewMessagesCounter = MutableStateFlow(emptyList<MessageCountModel>())
    private val _profileBitmapColors = MutableStateFlow(emptyList<BitMapSpecsEntity>())

    val me = combine(
        listOf(
            DataStoreActions.name(context),
            DataStoreActions.scmNumber(context),
            DataStoreActions.userId(context),
            DataStoreActions.userPrivate(context),
            DataStoreActions.userPublic(context),
            DataStoreActions.username(context),
        )
    ) { flows ->
        MeModel(
            name = flows[0] ?: "",
            number = flows[1] ?: "",
            uuid = flows[2] ?: "",
            private = flows[3] ?: "",
            public = flows[4] ?: "",
            username = flows[5] ?: ""
        )
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList<UiChatModel>())

    //    private val _uiState = MutableStateFlow(emptyList<UiChatModel>())
    val uiState =
        combine(
            _chats,
            _chatProfiles,
            _profileBitmapColors,
            _lastMessages,
            _chatsNewMessagesCounter
        ) { pc, p, bc, lm, cn ->
            val newMessages = cn.associateBy { it.chatId }
            val lastMessages = lm.associateBy { it.chatId }
            val profiles = p.associateBy { it.fRelatedId }
            val bitColors = bc.associateBy { it.bitmapRelatedId }
            val finalList = mutableListOf<UiChatModel>()
            var matchingLm: LastMessageEntity? = null
            var matchingNm: MessageCountModel? = null
            var matchingP: FileItemEntity? = null
            var matchingBc: BitMapSpecsEntity? = null
            pc.forEach { chat ->
                matchingNm = null
                matchingLm = null
                matchingP = null
                matchingBc = null
                matchingNm = newMessages[chat.chatId]
                matchingLm = lastMessages[chat.chatId]
                matchingP = profiles[chat.chatId]
                matchingBc = bitColors[chat.chatId]
                finalList.add(
                    UiChatModel(
                        chat = chat,
                        lastMessage = matchingLm ?: LastMessageEntity(),
                        chatProfile = matchingP,
                        newMessageCount = if (matchingNm == null) 0 else matchingNm.messageCount,
                        profileBitmapColor = matchingBc
                    )
                )
            }
            finalList.sortedByDescending { it.lastMessage.sendTimeMillis }
        }
            .distinctUntilChanged()
            .stateIn(viewModelScope, SharingStarted.Lazily, emptyList<UiChatModel>())


    val mainUser = data.mainUser
    val _mainUserProfile = MutableStateFlow<FileItemEntity?>(null)
    val mainUserProfile = combine(_mainUserProfile, _profileBitmapColors) { mup, pbc ->
        ProfileModel(file = mup, bitSpecs = pbc.find { it.bitmapRelatedId == mainUser.userUuid })
    }.distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            ProfileModel(
                bitSpecs = BitMapSpecsEntity.extractBitmapSpecs(
                    relatedId = mainUser.userUuid,
                    purpose = BitMapSpecsEntity.Purpose.PROFILE
                )
            )
        )

    private var searchJob: Job? = null
    private val _searchUsersState = MutableStateFlow<List<ProfiledUser>?>(null)
    val searchUsersState = combine(_searchUsersState, _profileBitmapColors) { sr, bc ->
        val bitmapColors = bc.associateBy { it.bitmapRelatedId }
        var matchingBc: BitMapSpecsEntity? = null
        sr?.forEach { user ->
            matchingBc = null
            matchingBc = bitmapColors[user.user.userUuid]
            user.profileBitmapColor = matchingBc
            if (user.profileFile == null && user.profileBitmapColor == null) {
                user.profileBitmapColor = BitMapSpecsEntity.extractBitmapSpecs(
                    relatedId = user.user.userUuid,
                    purpose = BitMapSpecsEntity.Purpose.PROFILE
                )
                // don't know its good or not bu i would add the missing element into db
                dbRepo.addProfileBitmapColor(user.profileBitmapColor!!)
            }
        }
        if (sr != null)
            sr
        else
            emptyList()
    }
        .distinctUntilChanged()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())


    init {
        viewModelScope.launch(Dispatchers.IO) {
            launch {
                dbRepo.chats().collect {
                    _chats.value = it
                }
            }
            launch {
                dbRepo.getAllLastMessages().collect {
                    _lastMessages.value = it
                }
            }
            launch {
                dbRepo.profiles().collect {
                    _chatProfiles.value = it
                }
            }
            launch {
                dbRepo.getFileAsFlow(mainUser.userUuid, FileItemEntity.Purpose.PROFILE).collect {
                    _mainUserProfile.value = it
                }
            }
            launch {
                dbRepo.profileBitmapColors().collect {
                    _profileBitmapColors.value = it
                }
            }
            launch {
                dbRepo.newMessagesCountAsFlow().collect {
                    _chatsNewMessagesCounter.value = it
                }
            }
        }


        /*_chat.combine(_filesList) { chats, files ->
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
                        lastM[uiChatModel.chat.chatId] ?: LastMessageEntity("")
                }
                this
            }
        }.combine(messages) { uiChats, mList ->
            val grouptedList = mList
                .filter { it.state == MessageEntity.State.RECEIVE && it.sender != data.mainUser.userUuid }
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
            _uiState.value = uiStateList
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList<List<UiChatModel>>())*/
    }

    fun startUserSearchMode() {
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            dbRepo.getContacts().collect {
                _searchUsersState.value = it
            }
        }
    }

    fun closeSearchJob() {
        searchJob?.cancel()
        _searchUsersState.value = null
    }

    fun fetchMe() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val reqRes = remoteRepo.getMe()
                if (reqRes == null) {
                    // maybe the response is null
                    return@launch
                }
                DataStoreActions.saveMe(context, reqRes)
            } catch (e: ExceptionResponse) {
                Logger.e("MainScreen", "While fetching /me", e)
            }
        }
    }

}