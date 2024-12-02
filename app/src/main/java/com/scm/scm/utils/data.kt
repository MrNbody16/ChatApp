package com.scm.scm.utils

import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import java.util.Date
import java.util.UUID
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
            uuid = UUID.randomUUID().toString(),
            name = "Ahmad",
            username = "SomeBody",
            publicKey = "",
            scmNumber = "11111111",
            profilePicFileId = -1,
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
                profilePicFileId = Random.nextInt(1, 4), // Random profilePicFileId ( 1, or 2)
                isContacted = Random.nextBoolean() // Randomize isContacted (true or false)
            )
        }
    }

    val fileItem: List<FileItemEntity> by lazy {
        listOf(
            FileItemEntity(
                id = 1,
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = generateRandomString(24),
                fullPath = "",
                originalFileName = "image_1"
            ),
            FileItemEntity(
                id = 2,
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = generateRandomString(24),
                fullPath = "",
                originalFileName = "image_2"
            ),
            FileItemEntity(
                id = 3,
                fileName = generateRandomString(5) + System.currentTimeMillis(),
                mimeType = "jpg",
                fileHash = generateRandomString(24),
                fullPath = "",
                originalFileName = "image_3"
            ),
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

            Logger.i("chats" , "type ${chatType.value} new participants ${participantUUIDs.toString()}")

            val imageFileId = when (chatType) {
                ChatEntity.Type.PEER -> {
                    // For PEER, use the profilePicFileId of the participant user
                    val contactedUser = users.first { it.uuid == participantUUIDs.first() }
                    contactedUser.profilePicFileId
                }

                ChatEntity.Type.GP -> {
                    // For GP, randomly select an image from fileItem list
                    fileItem.random().id
                }

                else -> -1
            }

            Logger.i("lazyLoadChats", "random id of $imageFileId")

            ChatEntity(
                id = Random.nextInt(300),
                chatId = UUID.randomUUID().toString(),
                type = chatType,
                chatName = generateRandomString(10),
                participantUUIDs = participantUUIDs,
                participant = emptyList(), // We can later populate this if needed
                imageFileId = imageFileId
            )
        }
    }

    val messages: List<MessageEntity> by lazy {
        chats.flatMap { chat ->
            val mainUserUuid = mainUser.uuid // Replace this with your actual main user UUID.
            Logger.i("message" , "$chat")
            List(20) { messageIndex ->
                val sender = if (chat.type == ChatEntity.Type.PEER) {
                    listOf(
                        mainUserUuid,
                        chat.participantUUIDs[0]
                    ).random() // Only main user and one other participant
                } else {
                    (chat.participantUUIDs + mainUserUuid).random() // GP chat can include any participant or the main user
                }
                MessageEntity(
                    id = messageIndex + 1,
                    messageId = UUID.randomUUID().toString(),
                    messageType = MessageEntity.Type.values().random(),
                    content = generateRandomString(Random.nextInt(10, 50)),
                    fileId = if (Random.nextBoolean()) arrayOf(Random.nextInt(1, 4)) else arrayOf(),
                    state = MessageEntity.State.values().random(),
                    mode = Random.nextInt(0, 2),
                    sendTime = Date(System.currentTimeMillis() - Random.nextLong(0, 1_000_000_000)),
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


}