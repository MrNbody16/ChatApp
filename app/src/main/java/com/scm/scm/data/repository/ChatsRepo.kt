package com.scm.scm.data.repository

import android.content.Context
import android.util.Log
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.utils.data
import java.util.UUID

class ChatsRepo(override val context: Context) : Repository {

    private val database = AppDatabase.getInstance(context)

    fun chatInfo(chatId: String) = database.bitMapsDao().getProfiledChatAsFlow(chatId)
    fun messages(chatId: String) = database.messageDao().getMessageModelsAsFlow(chatId)
    fun chatParticipants(participants: List<String>) =
        database.bitMapsDao().getProfileUsersAsFlow(participants)

    fun userInfoFlow(userId: String) = database.bitMapsDao().getProfiledUserAsFlow(userId)

    suspend fun userInfo(userId: String) = database.bitMapsDao().getProfiledUser(userId)
    suspend fun updateMessage(message: MessageEntity) = database.messageDao().update(message)
    suspend fun sendNewMessage(message: MessageEntity) = database.messageDao().insert(message)
    suspend fun sendMessageFiles(vararg files: FileItemEntity) =
        database.fileListDao().insert(*files)

    suspend fun messageFiles(messageId: String, chatId: String) = database.fileListDao()
        .getFilesByMisc(purpose = FileItemEntity.Purpose.CHAT_MESSAGES, chatId, messageId)

    suspend fun updateChatApproveState(state: Boolean, chat: ChatEntity) {
        chat.state = if (state) ChatEntity.State.APPROVED else ChatEntity.State.REQUESTED
        database.chatDao().update(chat)
    }

    suspend fun clearChat(chatId: String) {
        database.chatDao().clearChat(chatId)
        database.chatDao().deleteChatFiles(chatId)
//        database.messageDao().deleteLastMassageByChatId(chatId)
        database.chatDao().updateChatById(chatId = chatId, isCleared = true)
    }

    suspend fun deleteChat(chatId: String) {
        database.chatDao().clearChat(chatId)
        database.chatDao().deleteChatFiles(chatId)
        database.chatDao().deleteChat(chatId)
    }

    suspend fun updateLastMessage(message: LastMessageEntity) =
        database.lastMessageDao().update(message)

    suspend fun insertLastMessage(message: LastMessageEntity) =
        database.lastMessageDao().insert(message)

    suspend fun getChatIdByUser(userUuid: String): String? {
        Log.i(
            "get chat for user in repo",
            "getChatIdByUser: " + database.chatDao().getChatIdByParticipants(userUuid)
        )
        return database.chatDao().getChatIdByParticipants(userUuid)
    }

    suspend fun createNewChatWithUser(userUuid: String, nameOfUser: String): String {
        val chatEntity = ChatEntity(
            chatId = UUID.randomUUID().toString(),
            chatName = nameOfUser,
            type = ChatEntity.Type.PEER,
//            participantUUIDs = listOf(data.mainUser.userUuid, userUuid),
            participantUUIDs = listOf(userUuid),
            state = ChatEntity.State.REQUESTED
        )
        database.chatDao().insert(chatEntity)
        return chatEntity.chatId
    }


}