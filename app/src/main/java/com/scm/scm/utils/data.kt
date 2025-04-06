package com.scm.scm.utils

import android.content.Context
import android.util.Log
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.data.model.VLanEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.Date
import java.util.UUID
import kotlin.arrayOf
import kotlin.random.Random
import kotlin.random.nextInt

object data {

    val mainUser: UserEntity by lazy {
        UserEntity(
            userUuid = "dfeba835-8d62-40b3-b142-dedad5e3c925",
            name = "Ahmad",
            username = "SomeBody",
            publicKey = "",
            scmNumber = "11111111",
            isContacted = true
        )
    }

    val nullUserFiller: UserEntity by lazy {
        UserEntity(
            userUuid = "3cda0d06-c003-4f81-928a-1004de68c0f1",
            name = "nullUserFiller",
            username = "nullUserFiller",
            publicKey = "",
            scmNumber = "00000000",
            isContacted = true
        )
    }

    val mainUserProfile: FileItemEntity by lazy {
        fileItem.random().copy(
            fileUuid = UUID.randomUUID().toString(),
            fileName = generateRandomString(6) + System.currentTimeMillis(),
            fRelatedId = mainUser.userUuid,
            fPurpose = FileItemEntity.Purpose.PROFILE,
        )
    }

    val users: List<UserEntity> by lazy {
        val existingIds = mutableSetOf<Int>() // Set to store existing IDs
        List(30) { // Generate 30 users
            var uniqueId: Int
            do {
                uniqueId = Random.nextInt(300) // Random ID
            } while (existingIds.contains(uniqueId)) // Check if the ID already exists in the set
            // Add the unique ID to the set
            existingIds.add(uniqueId)
            // Create and return a UserEntity with the unique ID
            UserEntity(
//                id = uniqueId, // Unique ID
                userUuid = UUID.randomUUID().toString(), // Random UUID
                name = generateRandomString(10), // Random name
                username = generateRandomString(6), // Random username
                publicKey = generateRandomString(15), // Random publicKey
                scmNumber = generateRandomScm(8), // Random SCM number
//                profilePicFileId = when (Random.nextInt(1, 5)) {
//                    4, 5 -> null
//                    else -> Random.nextInt(1, 3)
//                }, // Random profilePicFileId ( 1, or 2)
                isContacted = Random.nextBoolean() // Randomize isContacted (true or false)
            )
        }
    }


    val userProfiles: List<FileItemEntity> by lazy {
        val limit = Random.nextInt(10, 20)
        val exitingIds = mutableSetOf<String>()
        val existingUsers = mutableListOf<FileItemEntity>()
        for (i in 0..limit) {
            var uniqueId: String
            var uniqueUser: UserEntity
            do {
                uniqueUser = users.random()
                uniqueId = uniqueUser.userUuid
            } while (exitingIds.contains(uniqueId))
            existingUsers.add(
                fileItem.random().copy(
                    fileUuid = UUID.randomUUID().toString(),
                    fileName = generateRandomString(5) + System.currentTimeMillis(),
                    fRelatedId = uniqueId,
                    fPurpose = FileItemEntity.Purpose.PROFILE,
                )
            )
        }
        existingUsers
    }

    val chatsProfiles: List<FileItemEntity> by lazy {
        val exitingChats = mutableListOf<FileItemEntity>()
        chats.forEach { chat ->
            if (chat.type == ChatEntity.Type.PEER) {
                val user = users.first { it.userUuid == chat.participantUUIDs.first() }
                val userProfile = userProfiles.find { it.fRelatedId == user.userUuid }
                if (userProfile != null) {
                    exitingChats.add(
                        userProfile.copy(
                            fileUuid = UUID.randomUUID().toString(),
                            fileName = generateRandomString(5) + System.currentTimeMillis(),
                            fRelatedId = chat.chatId,
                            fPurpose = FileItemEntity.Purpose.CHAT
                        )
                    )
                }
            } else {
                if (Random.nextBoolean()) {
                    exitingChats.add(
                        fileItem.random().copy(
                            fileUuid = UUID.randomUUID().toString(),
                            fileName = generateRandomString(5) + System.currentTimeMillis(),
                            fRelatedId = chat.chatId,
                            fPurpose = FileItemEntity.Purpose.CHAT
                        )
                    )
                }
            }
        }
        exitingChats
    }

    val messagesFiles: List<FileItemEntity> by lazy {
        val existingMessages = mutableListOf<FileItemEntity>()
        chats.forEach { chat ->
            val lclMessages =
                messages.filter { it.chatId == chat.chatId && it.messageType == MessageEntity.Type.PHOTO }
            lclMessages.forEach { message ->
                existingMessages.add(
                    fileItem.random().copy(
                        fileUuid = UUID.randomUUID().toString(),
                        fileName = generateRandomString(6) + System.currentTimeMillis(),
                        fRelatedId = chat.chatId,
                        fPurpose = FileItemEntity.Purpose.CHAT_MESSAGES,
                        misc = message.messageId
                    )
                )
            }
        }
        existingMessages
    }


    val fileItem: List<FileItemEntity> by lazy {
        listOf(
            FileItemEntity(

                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = "d803fd3781ea87d7553456e21947ba2c",
                fullPath = "",
                originalFileName = "image_1",
                fileUuid = UUID.randomUUID().toString(),
                fRelatedId = "",
                fPurpose = FileItemEntity.Purpose.OTHER,
            ),
            FileItemEntity(
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = "4270b6d0db6c6992883f595d8b748058",
                fullPath = "",
                originalFileName = "image_2",
                fileUuid = UUID.randomUUID().toString(),
                fRelatedId = "",
                fPurpose = FileItemEntity.Purpose.OTHER,
            ),
            FileItemEntity(
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = "f7da466e3161e506725f938a52e21667",
                fullPath = "",
                originalFileName = "image_3",
                fileUuid = UUID.randomUUID().toString(),
                fRelatedId = "",
                fPurpose = FileItemEntity.Purpose.OTHER,
            )
        )
    }

    val chats: List<ChatEntity> by lazy {
        List(10) { // Create 10 chats
            val chatType = if (Random.nextBoolean()) ChatEntity.Type.PEER else ChatEntity.Type.GP
            val participantUUIDs = when (chatType) {
                ChatEntity.Type.PEER -> {
                    // For PEER, select one user who has isContacted = true
                    val contactedUser = users.filter { it.isContacted }.random()
                    listOf(contactedUser.userUuid)
                }

                ChatEntity.Type.GP -> {
                    // For GP, participants can be multiple users
                    /*users.filter { it.isContacted }.take(Random.nextInt(2, 6)) // Random number of participants
                        .map { it.uuid }*/
                    users.shuffled().take(Random.nextInt(2, 6)).map { it.userUuid }
                }

                else -> emptyList()
            }
            val imageFileId = when (chatType) {
                ChatEntity.Type.PEER -> {
                    // For PEER, use the profilePicFileId of the participant user
                    val contactedUser = users.first { it.userUuid == participantUUIDs.first() }
//                    contactedUser.profilePicFileId
                }

                ChatEntity.Type.GP -> {
                    // For GP, randomly select an image from fileItem list
                    when (Random.nextInt(1, 5)) {
                        4, 5 -> null
                        else -> fileItem.random().fileId
                    }
                }

                else -> null
            }
            ChatEntity(
                id = Random.nextInt(300),
                chatId = UUID.randomUUID().toString(),
                type = chatType,
                chatName = if (chatType == ChatEntity.Type.PEER) {
                    users.find { it.userUuid == participantUUIDs[0] }?.name ?: generateRandomString(
                        10
                    )
                } else generateRandomString(10),
                participantUUIDs = participantUUIDs,
                participant = emptyList(), // We can later populate this if needed
//                imageFileId = imageFileId
            )
        }
    }

    val messages: List<MessageEntity> by lazy {
        chats.flatMap { chat ->
            val mainUserUuid = mainUser.userUuid // Replace this with your actual main user UUID.
            Logger.i("message", "$chat")
            List(20) { messageIndex ->
                val sender = if (chat.type == ChatEntity.Type.PEER) {
                    listOf(
                        mainUserUuid,
                        chat.participantUUIDs[0]
                    ).random() // Only main user and one other participant
                } else {
                    (chat.participantUUIDs + mainUserUuid).random() // GP chat can include any participant or the main user
                }
                val sendTime = Date(System.currentTimeMillis() - Random.nextLong(0, 1_000_000_000))
                MessageEntity(
                    messageId = UUID.randomUUID().toString(),
                    messageType = MessageEntity.Type.values().random(),
                    content = generateRandomString(Random.nextInt(10, 50)),
//                    fileId = if (Random.nextBoolean()) {
//                        val list = mutableListOf<Int>()
//                        for (i in 0..Random.nextInt(4)) {
//                            list.add(Random.nextInt(1, 3))
//                        }
//                        list.toTypedArray()
//                    } else arrayOf<Int>(),
                    state = MessageEntity.State.values().random(),
                    mode = Random.nextInt(0, 2),
                    sendTime = sendTime,
                    sendTimeInMillis = sendTime.time,
                    chatId = chat.chatId,
                    sender = sender
                )
            }
        }
    }

    val lastMessages: List<LastMessageEntity> by lazy {
        chats.map { chat ->
            // Filter messages belonging to the current chat
            val chatMessages = messages.filter { it.chatId == chat.chatId }
            // Find the latest message by sendTime
            val latestMessage = chatMessages.maxByOrNull { it.sendTime.time }
                ?: throw IllegalStateException("No messages found for chat ${chat.chatId}")
            // Convert to LastMessageEntity
            LastMessageEntity.convert(latestMessage)
        }
    }


    val vLands: List<VLanEntity> by lazy {
        val existingVlanIds = mutableSetOf<String>()
        val activeVLanIndex = Random.nextInt(10)
        List(10) { index ->
            var uniqueVlanId: String
            do {
                uniqueVlanId = (1..6).joinToString("") {
                    Random.nextInt(16).toString(16).uppercase()
                } // // Generate 6-digit hex
            } while (existingVlanIds.contains(uniqueVlanId))
            existingVlanIds.add(uniqueVlanId)
            val isActive = index == activeVLanIndex
            VLanEntity(
                vlanId = uniqueVlanId, // Unique vlanId
                name = generateRandomString(8), // Random name of 8 characters
                status = isActive,
                lastConnection = if (isActive) {
                    Date(System.currentTimeMillis() - 3_600_000) // 1 hour ago for the active VLAN
                } else {
                    Date(
                        System.currentTimeMillis() - Random.nextLong(
                            3_600_000,
                            1_000_000_000
                        )
                    ) // Random past date
                },
                ipAddress = generateRandomIp(),
                netmask = generateRandomIp(),
                gateway = generateRandomIp(),
                dns = generateRandomIp(),
                activePeers = if (isActive) Random.nextInt(5, 20) else Random.nextInt(
                    0,
                    5
                ) // More peers for active VLAN
            )
        }
    }


    val replayMessages : List<MessageEntity> by lazy {
        chats.flatMap { chat ->
            val chatMessages = messages.filter { it.chatId == chat.chatId }
            val repliesCount = Random.nextInt(2, 4) // 2 or 3 replies per chat
            List(repliesCount) {

                val repliedTo = chatMessages.random()
                val sender = if (Random.nextBoolean()) {
                    mainUser.userUuid
                } else {
                    chat.participantUUIDs.filterNot { it == mainUser.userUuid }.randomOrNull()
                        ?: mainUser.userUuid
                }

                val sendTime = Date(System.currentTimeMillis() - Random.nextLong(0, 1_000_000_000))

                MessageEntity(
                    messageId = UUID.randomUUID().toString(),
                    messageType = MessageEntity.Type.TEXT, // Let's keep replies text-based for simplicity
                    content = generateRandomString(Random.nextInt(10, 50)),
                    state = MessageEntity.State.SENT,
                    mode = 0,
                    sendTime = sendTime,
                    sendTimeInMillis = sendTime.time,
                    chatId = chat.chatId,
                    sender = sender,
                    repliedToMessageId = repliedTo.messageId
                )

            }

        }
    }


    fun addMockData(
        scope: CoroutineScope = CoroutineScope(Dispatchers.IO + Job()),
        context: Context
    ) {
        if (!context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                .getBoolean("oneTimeMock", false)
        ) {
            scope.launch(Dispatchers.IO) {

                val db = AppDatabase.getInstance(context.applicationContext)
                Log.i("Tag", "onCreate: Starting")
                val files = fileItem

                mainUserProfile.let {
                    val result = storeFilesFromRemote(
                        context,
                        it.originalFileName,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                        subDirs = "/files"
                    )
                    it.fullPath = "/files/${it.fileName}.${it.mimeType}"
                    db.fileListDao().insert(it)
                    Log.i("Tag", "onCreate: File ${it.toString()}")
                    if (it.fileHash == result)
                        Log.i("Tag", "onCreate: File good hash")
                }

                userProfiles.forEach {
                    val result = storeFilesFromRemote(
                        context,
                        it.originalFileName,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                        subDirs = "/files"
                    )
                    it.fullPath = "/files/${it.fileName}.${it.mimeType}"
                    db.fileListDao().insert(it)
                    Log.i("Tag", "onCreate: File ${it.toString()}")
                    if (it.fileHash == result)
                        Log.i("Tag", "onCreate: File good hash")
                }

                delay(500)

                Log.i("Tag2", "onCreate: chatPics size  ${chatsProfiles.size}")
                chatsProfiles.forEach {
                    val result = storeFilesFromRemote(
                        context,
                        it.originalFileName,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                        subDirs = "/files"
                    )
                    it.fullPath = "/files/${it.fileName}.${it.mimeType}"
                    db.fileListDao().insert(it)
                    Log.i("Tag2", "onCreate: chatPic ${it.toString()}")
                    if (it.fileHash == result)
                        Log.i("Tag2", "onCreate: File good hash")
                }

                delay(500)

                messagesFiles.forEach {
                    val result = storeFilesFromRemote(
                        context,
                        it.originalFileName,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                        subDirs = "/files"
                    )
                    it.fullPath = "/files/${it.fileName}.${it.mimeType}"
                    db.fileListDao().insert(it)
                    Log.i("Tag", "onCreate: File ${it.toString()}")
                    if (it.fileHash == result)
                        Log.i("Tag", "onCreate: File good hash")
                }

                runBlocking {
                    chats.forEach { item ->
                        if (chatsProfiles.find { it.fRelatedId == item.chatId } == null) {
                            val bitmapEntity = BitMapSpecsEntity.extractBitmapSpecs(
                                bitmap = generateColoredBitmap(width = 240, height = 240),
                                relatedId = item.chatId ,
                                purpose = BitMapSpecsEntity.Purpose.PROFILE
                            )
                            db.bitMapsDao().insertSpec(bitmapEntity)
                            Log.i("TAG", "addMockData: bitmapAdded ${bitmapEntity}")
                        }
                    }

                    users.forEach { item ->
                        if(userProfiles.find{it.fRelatedId == item.userUuid} == null) {
                            val bitmapEntity = BitMapSpecsEntity.extractBitmapSpecs(
                                bitmap = generateColoredBitmap(width = 240, height = 240),
                                relatedId = item.userUuid ,
                                purpose = BitMapSpecsEntity.Purpose.PROFILE
                            )
                            db.bitMapsDao().insertSpec(bitmapEntity)
                            Log.i("TAG", "addMockData: bitmapAdded userProfile ${bitmapEntity}")
                        }
                    }
                }
                val x = users.toTypedArray()
                Log.i("TAG", "addMockData: ${x.size}")
                db.userDao().insert(*x)
                db.userDao().insert(mainUser)
                Log.i("Tag", "onCreate: Users")
                db.chatDao().insert(*chats.toTypedArray())
                Log.i("Tag", "onCreate: Chats")
                db.messageDao().insert(*messages.toTypedArray())
                Log.i("Tag", "onCreate: Messages")
                db.messageDao().insert(*replayMessages.toTypedArray())
                Log.i("Tag", "onCreate: ReplayMessages")
                db.lastMessageDao().insert(*lastMessages.toTypedArray())
                db.vLanDao().insert(*vLands.toTypedArray())
                Log.i("Tag", "onCreate: LastMessages")
                context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE).edit()
                    .apply {
                        putBoolean("oneTimeMock", true)
                        apply()
                        commit()
                    }
            }
        }
    }
}


/*
*
*
* bject Data {

    private val random = java.util.Random()

    val mainUser: UserEntity by lazy {
        UserEntity(
            uuid = "dfeba835-8d62-40b3-b142-dedad5e3c925",
            name = "Ahmad",
            username = "SomeBody",
            publicKey = "",
            scmNumber = "11111111",
            isContacted = true
        )
    }

    val users: List<UserEntity> by lazy {
        List(30) {
            UserEntity(
                userId = random.nextInt(300),
                uuid = UUID.randomUUID().toString(),
                name = generateRandomString(10),
                username = generateRandomString(6),
                publicKey = generateRandomString(15),
                scmNumber = generateRandomScm(8),
                isContacted = random.nextBoolean()
            )
        }
    }

    val fileItems: List<FileItemEntity> by lazy {
        val relatedChatIds = chats.map { it.chatId }
        val relatedMessageIds = messages.map { it.messageId }

        List(20) {
            val purpose = FileItemEntity.Purpose.values().random()
            FileItemEntity(
                fileId = it + 1,
                uuid = UUID.randomUUID().toString(),
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                originalFileName = "file_${it + 1}",
                mimeType = listOf("jpg", "png", "txt", "pdf").random(),
                fileHash = UUID.randomUUID().toString(),
                fullPath = "/files/file_${it + 1}.${listOf("jpg", "png", "txt", "pdf").random()}",
                relatedId = when (purpose) {
                    FileItemEntity.Purpose.PROFILE -> users.random().uuid
                    FileItemEntity.Purpose.CHAT -> relatedChatIds.random()
                    FileItemEntity.Purpose.CHAT_MESSAGES -> relatedMessageIds.random()
                    else -> "unknown"
                },
                purpose = purpose,
                misc = if (purpose == FileItemEntity.Purpose.CHAT_MESSAGES) relatedMessageIds.random() else null
            )
        }
    }

    val chats: List<ChatEntity> by lazy {
        List(10) {
            val chatType = ChatEntity.Type.values().random()
            val participantUUIDs = if (chatType == ChatEntity.Type.PEER) {
                listOf(users.filter { it.isContacted }.random().uuid)
            } else {
                users.shuffled().take(random.nextInt(2, 6)).map { it.uuid }
            }

            ChatEntity(
                id = random.nextInt(300),
                chatId = UUID.randomUUID().toString(),
                type = chatType,
                chatName = generateRandomString(10),
                participantUUIDs = participantUUIDs,
                participant = emptyList()
            )
        }
    }

    val messages: List<MessageEntity> by lazy {
        chats.flatMap { chat ->
            List(20) {
                MessageEntity(
                    id = random.nextInt(1000),
                    messageId = UUID.randomUUID().toString(),
                    messageType = MessageEntity.Type.values().random(),
                    content = generateRandomString(random.nextInt(10, 50)),
                    state = MessageEntity.State.values().random(),
                    mode = random.nextInt(2),
                    sendTime = Date(System.currentTimeMillis() - random.nextLong(1_000_000_000)),
                    sendTimeInMillis = System.currentTimeMillis(),
                    chatId = chat.chatId,
                    sender = chat.participantUUIDs.random()
                )
            }
        }
    }

    val lastMessages: List<LastMessageEntity> by lazy {
        chats.map { chat ->
            messages.filter { it.chatId == chat.chatId }
                .maxByOrNull { it.sendTime.time }
                ?.let { LastMessageEntity.convert(it) } ?: throw IllegalStateException("No messages for chat ${chat.chatId}")
        }
    }

    private fun generateRandomString(length: Int): String {
        val chars = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }

    private fun generateRandomScm(length: Int): String {
        val digits = "0123456789"
        return (1..length).map { digits[random.nextInt(digits.length)] }.joinToString("")
    }
}

*
*
*
* */