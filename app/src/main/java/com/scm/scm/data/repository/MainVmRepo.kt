package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase

class MainVmRepo(override val context: Context) : Repository {

    private val db = AppDatabase.getInstance(context)

    fun uiChatsAsFlow() = db.chatDao().getUiChats()
    suspend fun uiChat(chatId :String) = db.chatDao().getUiChat(chatId)
    fun newMessagesCountFlow() = db.messageDao().getNewMessagesCountAsFlow()

    suspend fun messageCountFor(chatId : String) = db.messageDao().getNewMessageCount(chatId)
    fun getAllMessages () = db.messageDao().getAllMessages()
    fun getAllChats() = db.chatDao().getAllChats()
    fun getAllLastMessages() = db.lastMessageDao().getAllLastMessages()
    fun getAllFilesList() = db.fileListDao().getAllFiles()
    fun getFile(fileId : Int) = db.fileListDao().getFileItem(fileId)
    fun getContacts() = db.userDao().getAllContacts()

}