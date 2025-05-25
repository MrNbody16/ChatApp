package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.SendNewMessageRequest
import com.scm.scm.network.model.SendNewMessageResponse
import com.scm.scm.network.model.VerifyNewChatRequest
import com.scm.scm.network.model.VerifyNewChatResponse
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.data
import java.util.UUID

class ChatsRepo(
    override val context: Context,
) : Repository {

    init {
        Initialize.provide(context)
    }

    private val database = AppDatabase.getInstance(context)
    private val remoteRepo = ScmRepository(Initialize.apiService)

    fun chatInfo(chatId: String) = database.bitMapsDao().getProfiledChatAsFlow(chatId)
    fun messages(chatId: String) = database.messageDao().getMessageModelsAsFlow(chatId)
    fun chatParticipants(participants: List<String>) =
        database.bitMapsDao().getProfileUsersAsFlow(participants)
    fun getUserWithNumber(number : List<String> ) = database.userDao().getSingleUserWithNumber(number)

    fun userInfoFlow(userId: String) = database.bitMapsDao().getProfiledUserAsFlow(userId)

    suspend fun userInfo(userId: String) = database.bitMapsDao().getProfiledUser(userId)
    suspend fun updateMessage(message: MessageEntity) = database.messageDao().update(message)
    suspend fun updateMessageWithLocalMessageId(message : MessageEntity) = database.messageDao().updateBasedLocalMessageId(message)
    suspend fun sendNewMessage(message: MessageEntity) = database.messageDao().insert(message)
    suspend fun updateChat(chat : ChatEntity) = database.chatDao().update(chat)
    suspend fun updateUser(user : UserEntity) = database.userDao().insert(user)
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
        return database.chatDao().getChatIdByParticipants(userUuid)
    }

    suspend fun createNewChatWithUser(userUuid: String, nameOfUser: String): String {
        val chatEntity = ChatEntity(
            chatId = UUID.randomUUID().toString(),
            chatName = nameOfUser,
            type = ChatEntity.Type.PEER,
            participants = listOf(userUuid , (context as MainActivity).me.value.uuid),
            state = ChatEntity.State.REQUESTED,
            creator = (context as MainActivity).me.value.uuid,
        )
        database.chatDao().insert(chatEntity)
        return chatEntity.chatId
    }

    suspend fun verifyChat(state : Boolean , chatId : String , random : String?) : VerifyNewChatResponse? {
        return remoteRepo.verify(VerifyNewChatRequest(random = random?:"" , ok = state , chatId = chatId))
    }
    suspend fun sendNewMessageToServer(sendNewMessageRequest: SendNewMessageRequest): SendNewMessageResponse? {
        return remoteRepo.sendMessage(sendNewMessageRequest)
    }

}