package com.scm.scm.data.repository

import com.scm.scm.data.datasource.local.db.AppDatabase

class DatabaseRepo(private val db : AppDatabase) {

    fun uiChatsAsFlow() = db.chatDao().getUiChats()

    fun newMessagesCountFlow() = db.messageDao().getNewMessagesCountAsFlow()

}