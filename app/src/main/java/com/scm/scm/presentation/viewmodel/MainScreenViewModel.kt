package com.scm.scm.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.scm.scm.data.datasource.local.db.converters.Converters
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageCountModel
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiChatModel
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDHUtils
import com.scm.scm.encryption.sha256
import com.scm.scm.network.ApiService
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.MeModel

import com.scm.scm.network.model.MessageContent
import com.scm.scm.network.model.WsEventNewMessage
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import com.scm.scm.utils.generateColoredBitmap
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
import kotlinx.coroutines.withContext
import java.util.Date
import androidx.core.content.edit


object SyncState {
    var isFetching: Boolean = false
}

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
            bitSpecs = pbc.find { it.bitmapRelatedId == mainUser.value.uuid })
    }
        .distinctUntilChanged()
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
                dbRepo.getFileAsFlow(mainUser.value.uuid, FileItemEntity.Purpose.PROFILE)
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
                val meUserEntity = UserEntity(
                    userUuid = reqRes.uuid,
                    scmNumber = reqRes.number,
                    username = reqRes.username,
                    name = reqRes.name,
                    isContacted = UserEntity.ContactStates.SELF,
                    publicKey = reqRes.public,
                    status = ""
                )
                dbRepo.upsertMessageByMessageId(meUserEntity)
                if (dbRepo.getSingleSpecs(reqRes.uuid) == null) {
                    dbRepo.insertProfile(
                        BitMapSpecsEntity.extractBitmapSpecs(
                            bitmap = generateColoredBitmap(
                                width = 240,
                                height = 240
                            ),
                            relatedId = meUserEntity.userUuid,
                            purpose = BitMapSpecsEntity.Purpose.PROFILE
                        )
                    )
                }
                DataStoreActions.saveMe(
                    context,
                    reqRes.copy(public = reqRes.public, private = private)
                )
            } catch (e: Exception) {
                Logger.e("MainScreen", "While fetching /me", e)
            }
        }
    }

    /*fun fetchAllData() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                    .getBoolean("firstFetch", false)
            ) {
                val chats = remoteRepo.chats()
                if (chats == null) {
                    Logger.e(
                        "MainViewModel",
                        "Fetching chats ",
                        Exception("Chat response data is null")
                    )
                    return@launch
                }
                val lcChats = mutableListOf<ChatEntity>()
                val members = mutableListOf<UserEntity>()
                val profiles = mutableListOf<BitMapSpecsEntity>()
                val me = (context as MainActivity).me.value
                chats.chats?.forEach {
                    val me = (context as MainActivity).me.value
                    val chat = ChatEntity(
                        chatId = it.chatId,
                        type = Converters().toChatType(it.chatType),
                        chatName = it.chatName,
                        participants = it.members.let {
                            it.forEach {
                                if (it.userUuid != me.uuid) {
                                    members.add(
                                        UserEntity(
                                            userUuid = it.userUuid,
                                            scmNumber = it.number,
                                            username = it.name,
                                            name = it.name,
                                            publicKey = it.public,
                                            status = "",
                                            isContacted = UserEntity.ContactStates.CONTACTED
                                        )
                                    )
                                }
                            }
                            it.map {
                                it.userUuid
                            }
                        },
                        state = if (it.status == "pending") {
                            if (it.creator == me.uuid)
                                ChatEntity.State.PENDING
                            else ChatEntity.State.REQUESTED
                        } else ChatEntity.State.APPROVED, // "pending|rejected|ban|accepted", other states should be handled
                        creator = it.creator,
                        description = it.description,
                        psk = if (it.psk != null) AES256CBC.decrypt(
                            it.psk,
                            sha256("${me.username}${me.password}")
                        ) else "",
                    )
                    lcChats.add(
                        chat
                    )
                    profiles.add(
                        BitMapSpecsEntity.extractBitmapSpecs(
                            bitmap = generateColoredBitmap(
                                width = 240,
                                height = 240
                            ),
                            relatedId = chat.chatId,
                            purpose = BitMapSpecsEntity.Purpose.PROFILE
                        )
                    )
                }
                dbRepo.insertChats(*lcChats.toTypedArray())
                profiles.forEach {
                    if (dbRepo.getSingleSpecs(it.bitmapRelatedId) == null)
                        dbRepo.insertProfile(it)
                }
                members.forEach {
                    if (dbRepo.getUserByIdUiUser(it.userUuid) == null)
                        dbRepo.insertUser(it)
                }
                val messages = mutableListOf<MessageEntity>()
                lcChats.forEach { chat ->
                    val messagesResponse = remoteRepo.messages(chat.chatId)
                    if (messagesResponse == null) {
                        Logger.e(
                            "MainViewModel",
                            "Fetching messages for ${chat.chatId} ",
                            Exception("Messages response data is null")
                        )
                        return@launch
                    }
                    val gson = Gson()

                    messagesResponse.messages?.forEach {
                        val messageContent = gson.fromJson(
                            it.content,
                            when (it.messageType) {
                                0 -> {
                                    MessageContent.TextMessage::class.java
                                }

                                1 -> {
                                    MessageContent.Photo::class.java
                                }

                                2 -> {
                                    MessageContent.Voice::class.java
                                }

                                3 -> {
                                    MessageContent.Music::class.java
                                }

                                4 -> {
                                    MessageContent.Video::class.java
                                }

                                5 -> {
                                    MessageContent.File::class.java
                                }

                                6 -> {
                                    MessageContent.Call::class.java
                                }

                                else -> {
                                    Logger.e(
                                        "MainViewModel",
                                        it.content.toString(),
                                        Exception("unknown messageType ")
                                    )
                                    MessageContent.Error()::class.java
                                }
                            }
                        )
                        val message = when (messageContent) {
                            is MessageContent.TextMessage -> {
                                MessageEntity(
                                    messageId = it.messageId,
                                    messageType = MessageEntity.Type.TEXT,
                                    content = if (true) AES256CBC.decrypt(
                                        messageContent.text,
                                        chat.psk
                                    ) else messageContent.text,
                                    state = MessageEntity.State.RECEIVE,
                                    mode = true, //newMessageRequest.encrypted
                                    sendTime = Date(it.createdAt * 1000),
                                    sendTimeInMillis = it.createdAt.toLong(),
                                    chatId = it.chatId,
                                    sender = it.author,
                                    repliedToMessageId = it.reply,
                                    localMessageId = "",
                                )
                            }

                            is MessageContent.Photo -> {
                                Logger.i(
                                    "MainViewModel",
                                    " MessageType.Photo : $it"
                                )
                                MessageEntity(
                                    messageId = it.messageId,
                                    messageType = MessageEntity.Type.TEXT,
                                    content = if (it.encrypted) AES256CBC.decrypt(
                                        messageContent.text,
                                        chat.psk
                                    ) else messageContent.text,
                                    state = MessageEntity.State.RECEIVE,
                                    mode = true,
                                    sendTime = Date(it.createdAt * 1000),
                                    sendTimeInMillis = it.createdAt.toLong(),
                                    chatId = it.chatId,
                                    sender = it.author,
                                    repliedToMessageId = it.reply,
                                    localMessageId = "",
                                )
                            }

                            else -> {
                                MessageEntity(
                                    messageId = it.messageId,
                                    messageType = MessageEntity.Type.TEXT,
                                    content = "Unsupported message type",
                                    state = MessageEntity.State.RECEIVE,
                                    mode = true,
                                    sendTime = Date(it.createdAt * 1000),
                                    sendTimeInMillis = it.createdAt.toLong(),
                                    chatId = it.chatId,
                                    sender = it.author,
                                    repliedToMessageId = it.reply,
                                    localMessageId = "",
                                )
                            }
//                                                    is MessageContent.Call ->
//                                                    is MessageContent.Error ->
//                                                    is MessageContent.File ->
//                                                    is MessageContent.Music ->
//                                                    is MessageContent.Video ->
//                                                    is MessageContent.Voice ->
                        }
                        messages.add(message)
                    }
                    dbRepo.insertMessages(*messages.toTypedArray())
                    messages.clear()
                }
            }
        }
    }*/

    fun fetchAllData(onComplete : () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(context.packageName , Context.MODE_PRIVATE)
            if(!prefs.getBoolean("firstFetch" , false)) {
                SyncState.isFetching = true
                fetchChatsAndUsers()
                prefs.edit() { putBoolean("firstFetch", true) }
                SyncState.isFetching = false
            }
            withContext(Dispatchers.Main) { onComplete() }
        }
    }


    private suspend fun fetchChatsAndUsers() {
        val chats = remoteRepo.chats() ?: run {
            Logger.e("MainViewModel", "Fetching chats", Exception("Chat response data is null"))
            return
        }

        val lcChats = mutableListOf<ChatEntity>()
        val members = mutableSetOf<UserEntity>() // use a Set to avoid duplicates
        val profiles = mutableListOf<BitMapSpecsEntity>()
        val me = (context as MainActivity).me.first()

        for (remoteChat in chats.chats.orEmpty()) {
            val chat = remoteChat.toChatEntity(me)
            lcChats.add(chat)

            profiles += BitMapSpecsEntity.extractBitmapSpecs(
                bitmap = generateColoredBitmap(width = 240, height =  240),
                relatedId = chat.chatId,
                purpose = BitMapSpecsEntity.Purpose.PROFILE
            )

            members += remoteChat.members.filter { it.userUuid != me.uuid }.map {
                UserEntity(
                    userUuid = it.userUuid,
                    scmNumber = it.number,
                    username = it.name,
                    name = it.name,
                    publicKey = it.public,
                    status = "",
                    isContacted = UserEntity.ContactStates.CONTACTED
                )
            }
        }

        dbRepo.insertChats(*lcChats.toTypedArray())
        insertUniqueProfiles(profiles)
        insertUniqueUsers(members)
        lcChats.forEach { fetchAndInsertMessages(it, me) }
    }


    private suspend fun insertUniqueProfiles(profiles: List<BitMapSpecsEntity>) {
        for (profile in profiles) {
            if (dbRepo.getSingleSpecs(profile.bitmapRelatedId) == null) {
                dbRepo.insertProfile(profile)
            }
        }
    }

    private suspend fun insertUniqueUsers(users: Collection<UserEntity>) {
        for (user in users) {
            if (dbRepo.getUserByIdUiUser(user.userUuid) == null) {
                dbRepo.insertUser(user)
            }
        }
    }

   /* private suspend fun fetchAndInsertMessages(chat: ChatEntity, me: MeModel) {
        val messagesResponse = remoteRepo.messages(chat.chatId) ?: run {
            Logger.e("MainViewModel", "Fetching messages for ${chat.chatId}", Exception("Messages response data is null"))
            return
        }

        val gson = Gson()
        val (noReply, withReply) = messagesResponse.messages.orEmpty().mapNotNull { rawMessage ->
            val message = rawMessage.toMessageEntity(chat, gson) ?: return@mapNotNull null
            message
        }.partition { it.repliedToMessageId == null }
        val x = noReply.toTypedArray()
        val y =withReply.toTypedArray()
        dbRepo.insertMessages(*x)
        dbRepo.insertMessages(*y)
    }*/

    private suspend fun fetchAndInsertMessages(chat: ChatEntity, me: MeModel) {
        val messagesResponse = remoteRepo.messages(chat.chatId) ?: run {
            Logger.e("MainViewModel", "Fetching messages for ${chat.chatId}", Exception("Messages response data is null"))
            return
        }

        val gson = Gson()
        val rawMessages = messagesResponse.messages.orEmpty().mapNotNull { it.toMessageEntity(chat, gson) }

        val messageMap = rawMessages.associateBy { it.messageId }.toMutableMap()
        val inserted = mutableSetOf<String>()

        while (messageMap.isNotEmpty()) {
            val batch = messageMap.values.filter { msg ->
                msg.repliedToMessageId == null || inserted.contains(msg.repliedToMessageId)
            }

            if (batch.isEmpty()) {
                // There’s a cycle or unresolved FK reference
                Logger.e("MainViewModel", "fetchAndInsertMessages" ,Exception("Unresolvable FK dependency in messages: ${messageMap.keys}"))
                break
            }

            dbRepo.insertMessages(*batch.toTypedArray())
            batch.forEach { inserted.add(it.messageId) }
            batch.forEach { messageMap.remove(it.messageId) }
        }
    }


}

