package com.scm.scm.data.repository

import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.utils.data

class ChatsRepo(private val database : AppDatabase) {

    fun getChat(chatId : String) = database.chatDao().getProfiledChatModel(chatId)
    fun getChatMessages(chatId : String) = database.messageDao().getMessagesWithTheirFiles( chatId)
    fun getParticipantsInfo(participants : List<String>) = database.userDao().getUsersWithProfileIds(participants)

    suspend fun getUserInfo(userId : String)= database.userDao().getUserByIdUiUser(userId)
    suspend fun updateMessage(message : MessageEntity) = database.messageDao().update(message)
    suspend fun sendNewMessage(message : MessageEntity) = database.messageDao().insert(message)

}