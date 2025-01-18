package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.utils.data

class ChatsRepo(override val context: Context) : Repository {

    private val database = AppDatabase.getInstance(context)

    fun chatInfo(chatId : String) = database.chatDao().getProfiledChatModel(chatId)
    fun chatMessages(chatId : String) = database.messageDao().getMessagesByChat( chatId)
    fun chatParticipants(participants : List<String>) = database.userDao().getUsersWithProfileIds(participants)
    fun chatFiles(chatId : String) = database.fileListDao().getFilesAsFlow(related =  chatId , purpose = FileItemEntity.Purpose.CHAT_MESSAGES)
    fun chatProfileBitmapSpecs(ids : List<String>) = database.bitMapsDao().getSpecsAsFlow(relatedId = ids , purpose = BitMapSpecsEntity.Purpose.PROFILE)

    suspend fun getUserInfo(userId : String)= database.userDao().getUserByIdUiUser(userId)
    suspend fun updateMessage(message : MessageEntity) = database.messageDao().update(message)
    suspend fun sendNewMessage(message : MessageEntity) = database.messageDao().insert(message)
    suspend fun messageFiles(messageId : String , chatId : String) = database.fileListDao().getFilesByMisc(purpose = FileItemEntity.Purpose.CHAT_MESSAGES , chatId , messageId)


}