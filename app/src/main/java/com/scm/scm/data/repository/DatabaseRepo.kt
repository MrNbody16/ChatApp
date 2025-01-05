package com.scm.scm.data.repository

import com.scm.scm.data.datasource.local.db.AppDatabase

class DatabaseRepo(private val db : AppDatabase) {

    fun uiChatsAsFlow() = db.chatDao().getUiChats()
    suspend fun uiChat(chatId :String) = db.chatDao().getUiChat(chatId)
    fun newMessagesCountFlow() = db.messageDao().getNewMessagesCountAsFlow()

    suspend fun messageCountFor(chatId : String) = db.messageDao().getNewMessageCount(chatId)

}