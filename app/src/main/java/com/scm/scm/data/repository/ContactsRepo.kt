package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.UserEntity
import com.scm.scm.utils.data

class ContactsRepo(override val context: Context) : Repository{

    private val database =  AppDatabase.getInstance(context)
    fun getAllContacts() = database.userDao().getAllContacts()
    suspend fun newContact(contact : UserEntity) = database.userDao().insert(contact)
}