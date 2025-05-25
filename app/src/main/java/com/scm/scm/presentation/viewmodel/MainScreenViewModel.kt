package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateOf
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
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDHUtils
import com.scm.scm.encryption.sha256
import com.scm.scm.network.ApiService
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.ActivateRequest
import com.scm.scm.network.model.ExceptionResponse
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.network.model.MeModel
import com.scm.scm.presentation.activities.MainActivity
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
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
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


    val mainUser = (context as MainActivity).me
    val _mainUserProfile = MutableStateFlow<FileItemEntity?>(null)
    val mainUserProfile = combine(_mainUserProfile, _profileBitmapColors) { mup, pbc ->
        ProfileModel(
            file = mup,
            bitSpecs = pbc.find { it.bitmapRelatedId == mainUser.value.number })
    }.distinctUntilChanged()
        .stateIn(
            viewModelScope,
            SharingStarted.Lazily,
            ProfileModel(
                bitSpecs = BitMapSpecsEntity.extractBitmapSpecs(
                    relatedId = mainUser.value.number,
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
            matchingBc = bitmapColors[user.user.scmNumber]
            user.profileBitmapColor = matchingBc
            if (user.profileFile == null && user.profileBitmapColor == null) {
                user.profileBitmapColor = BitMapSpecsEntity.extractBitmapSpecs(
                    relatedId = user.user.scmNumber,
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
                dbRepo.getFileAsFlow(mainUser.value.number, FileItemEntity.Purpose.PROFILE)
                    .collect {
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
                val meValue = (context as MainActivity).me
                    .filter { it.password.isNotBlank() }
                    .first()

                val reqRes = remoteRepo.getMe()
                if (reqRes == null) {
                    // maybe the response is null
                    return@launch
                }
                val private = AES256CBC.decrypt(
                    reqRes.private,
                    sha256("${meValue.username}${meValue.password}")
                )
                DataStoreActions.saveMe(
                    context,
                    reqRes.copy(public = reqRes.public, private = private)
                )
            } catch (e: Exception) {
                Logger.e("MainScreen", "While fetching /me", e)
            }
        }
    }

    fun fetchAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            if (context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                    .getBoolean("firstFetch", false)
            ) {

                val chats = remoteRepo.chats()

            }
        }
    }
}

