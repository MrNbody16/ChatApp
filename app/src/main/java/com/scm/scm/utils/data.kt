package com.scm.scm.utils

import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import java.util.Date
import java.util.UUID
import kotlin.random.Random

object data {

    val users : List<UserEntity> by lazy {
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
    }

    val fileItem : List<FileItemEntity> by lazy {
        listOf(
            FileItemEntity(id = 1 , fileName = generateRandomString(5) + System.currentTimeMillis(), mimeType = "jpg", fileHash = generateRandomString(24), fullPath = "", originalFileName = "image_1"),
            FileItemEntity(id = 2 , fileName = generateRandomString(5) + System.currentTimeMillis(), mimeType = "jpg", fileHash = generateRandomString(24), fullPath = "", originalFileName = "image_2"),
            FileItemEntity(id = 3 , fileName = generateRandomString(5) + System.currentTimeMillis(), mimeType = "jpg", fileHash = generateRandomString(24), fullPath = "", originalFileName = "image_3"),
        )
    }

    val chats: List<ChatEntity> by lazy {
        List(10) { // Create 10 chats
            val chatType = if (Random.nextBoolean()) ChatEntity.Types.PEER else ChatEntity.Types.GP
            val participantUUIDs = when (chatType) {
                ChatEntity.Types.PEER -> {
                    // For PEER, select one user who has isContacted = true
                    val contactedUser = users.filter { it.isContacted }.random()
                    listOf(contactedUser.uuid)
                }
                ChatEntity.Types.GP -> {
                    // For GP, participants can be multiple users
                    users.filter { it.isContacted }.take(Random.nextInt(2, 6)) // Random number of participants
                        .map { it.uuid }
                }
                else -> emptyList()
            }

            val imageFileId = when (chatType) {
                ChatEntity.Types.PEER -> {
                    // For PEER, use the profilePicFileId of the participant user
                    val contactedUser = users.first { it.uuid == participantUUIDs.first() }
                    contactedUser.profilePicFileId
                }
                ChatEntity.Types.GP -> {
                    // For GP, randomly select an image from fileItem list
                    fileItem.random().id
                }
                else -> -1
            }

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
            val mainUserUuid = "main-user-uuid" // Replace this with your actual main user UUID.
            List(20) { messageIndex ->
                val sender = if (chat.type == ChatEntity.Types.PEER) {
                    listOf(mainUserUuid, chat.participantUUIDs[0]).random() // Only main user and one other participant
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