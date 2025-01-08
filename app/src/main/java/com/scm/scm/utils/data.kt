package com.scm.scm.utils

import android.content.Context
import android.util.Log
import com.scm.scm.data.datasource.local.db.AppDatabase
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
import java.util.Date
import java.util.UUID
import kotlin.arrayOf
import kotlin.random.Random
import kotlin.random.nextInt

object data {

    /*val users : List<UserEntity> by lazy {
        listOf(
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = true),
            ///////////////////////////////////////////////////////////////////////////
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = -1 , isContacted = true),
            //////////////////////////////////////////////////////////////////////////////
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = false),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = false),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = false),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = false),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = false),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = false),
            UserEntity(id = Random.nextInt(300) , uuid = UUID.randomUUID().toString(), name = generateRandomString(10) , username = generateRandomString(6) , publicKey = generateRandomString(15) , scmNumber =  generateRandomScm(8) , profilePicFileId = Random.nextInt(3) , isContacted = false),
        )
    }*/


    val mainUser: UserEntity by lazy {
        UserEntity(
            uuid = "dfeba835-8d62-40b3-b142-dedad5e3c925",
            name = "Ahmad",
            username = "SomeBody",
            publicKey = "",
            scmNumber = "11111111",
            profilePicFileId = 1,
            isContacted = true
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
                uuid = UUID.randomUUID().toString(), // Random UUID
                name = generateRandomString(10), // Random name
                username = generateRandomString(6), // Random username
                publicKey = generateRandomString(15), // Random publicKey
                scmNumber = generateRandomScm(8), // Random SCM number
                profilePicFileId = when (Random.nextInt(1, 5)) {
                    4,5 -> null
                    else -> Random.nextInt(1, 3)
                }, // Random profilePicFileId ( 1, or 2)
                isContacted = Random.nextBoolean() // Randomize isContacted (true or false)
            )
        }
    }

    val fileItem: List<FileItemEntity> by lazy {
        listOf(
            FileItemEntity(
                fileId = 1,
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = "d803fd3781ea87d7553456e21947ba2c",
                fullPath = "",
                originalFileName = "image_1"
            ),
            FileItemEntity(
                fileId = 2,
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = "4270b6d0db6c6992883f595d8b748058",
                fullPath = "",
                originalFileName = "image_2"
            ),
            FileItemEntity(
                fileId = 3,
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = "f7da466e3161e506725f938a52e21667",
                fullPath = "",
                originalFileName = "image_3"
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
                    listOf(contactedUser.uuid)
                }

                ChatEntity.Type.GP -> {
                    // For GP, participants can be multiple users
                    /*users.filter { it.isContacted }.take(Random.nextInt(2, 6)) // Random number of participants
                        .map { it.uuid }*/
                    users.shuffled().take(Random.nextInt(2, 6)).map { it.uuid }
                }

                else -> emptyList()
            }

            Logger.i(
                "chats",
                "type ${chatType.value} new participants ${participantUUIDs.toString()}"
            )

            val imageFileId = when (chatType) {
                ChatEntity.Type.PEER -> {
                    // For PEER, use the profilePicFileId of the participant user
                    val contactedUser = users.first { it.uuid == participantUUIDs.first() }
                    contactedUser.profilePicFileId
                }

                ChatEntity.Type.GP -> {
                    // For GP, randomly select an image from fileItem list
                    when (Random.nextInt(1, 5)) {
                        4,5 -> null
                        else -> fileItem.random().fileId
                    }
                }

                else -> null
            }

            Logger.i("lazyLoadChats", "random id of $imageFileId")

            ChatEntity(
                id = Random.nextInt(300),
                chatId = UUID.randomUUID().toString(),
                type = chatType,
                chatName = if (chatType == ChatEntity.Type.PEER) {
                    users.find { it.uuid == participantUUIDs[0] }?.name ?: generateRandomString(
                        10
                    )
                } else generateRandomString(10),
                participantUUIDs = participantUUIDs,
                participant = emptyList(), // We can later populate this if needed
                imageFileId = imageFileId
            )
        }
    }

    val messages: List<MessageEntity> by lazy {
        chats.flatMap { chat ->
            val mainUserUuid = mainUser.uuid // Replace this with your actual main user UUID.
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
                    fileId = if (Random.nextBoolean()) {
                        val list = mutableListOf<Int>()
                        for(i in 0 .. Random.nextInt(4)) {
                            list.add(Random.nextInt(1,3))
                        }
                        list.toTypedArray()
                    } else arrayOf<Int>(),
                    state = MessageEntity.State.values().random(),
                    mode = Random.nextInt(0, 2),
                    sendTime = sendTime ,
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


    val vLands : List<VLanEntity> by lazy {
        val existingVlanIds = mutableSetOf<String>()
        val activeVLanIndex = Random.nextInt(10)
        List(10) {index ->
            var uniqueVlanId: String
            do {
                uniqueVlanId = (1..6).joinToString("") { Random.nextInt(16).toString(16).uppercase() } // // Generate 6-digit hex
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
                    Date(System.currentTimeMillis() - Random.nextLong(3_600_000, 1_000_000_000)) // Random past date
                },
                ipAddress = generateRandomIp(),
                netmask = generateRandomIp(),
                gateway = generateRandomIp(),
                dns = generateRandomIp(),
                activePeers = if (isActive) Random.nextInt(5, 20) else Random.nextInt(0, 5) // More peers for active VLAN
            )
        }
    }




    fun addMockData(scope : CoroutineScope = CoroutineScope(Dispatchers.IO + Job()), context : Context) {
        if (!context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                .getBoolean("oneTimeMock", false)) {
            scope.launch(Dispatchers.IO) {
                val db = AppDatabase.getInstance(context.applicationContext)
                Log.i("Tag", "onCreate: Starting")
                val files = data.fileItem
                files.forEach {
                    val result = storeFilesFromRemote(
                        context,
                        it.originalFileName,
                        fileName = it.fileName,
                        mimeType = it.mimeType,
                        subDirs = "/files"
                    )
                    it.fullPath = "/files/${it.fileName}.${it.mimeType}"
                    db.fileListDao().insert(it)
                    delay(1000)
                    Log.i("Tag", "onCreate: File ${it.toString()}")
                    if (it.fileHash == result)
                        Log.i("Tag", "onCreate: File good hash")
                }
                db.userDao().insert(*data.users.toTypedArray())
                db.userDao().insert(data.mainUser)
                Log.i("Tag", "onCreate: Users")
                db.chatDao().insert(*data.chats.toTypedArray())
                Log.i("Tag", "onCreate: Chats")
                db.messageDao().insert(*data.messages.toTypedArray())
                Log.i("Tag", "onCreate: Messages")
                db.lastMessageDao().insert(*data.lastMessages.toTypedArray())
                db.vLanDao().insert(*data.vLands.toTypedArray())
                Log.i("Tag", "onCreate: LastMessages")
                context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE).edit().apply {
                    putBoolean("oneTimeMock" , true)
                    apply()
                    commit()
                }
            }
        }
    }
}