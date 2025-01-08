package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.utils.data

class ChatsRepo(override val context: Context) : Repository {

    private val database = AppDatabase.getInstance(context)

    fun getChat(chatId : String) = database.chatDao().getProfiledChatModel(chatId)
    fun getChatMessages(chatId : String) = database.messageDao().getMessagesWithTheirFiles( chatId)
    fun getParticipantsInfo(participants : List<String>) = database.userDao().getUsersWithProfileIds(participants)

    suspend fun getUserInfo(userId : String)= database.userDao().getUserByIdUiUser(userId)
    suspend fun updateMessage(message : MessageEntity) = database.messageDao().update(message)
    suspend fun sendNewMessage(message : MessageEntity) = database.messageDao().insert(message)

}