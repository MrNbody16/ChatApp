package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.network.model.RequestNewChatRequest
import com.scm.scm.network.model.RequestNewChatResponse
import com.scm.scm.network.model.ZstageRequest
import com.scm.scm.network.model.ZstageResponse
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.data
import com.scm.scm.utils.exceptionResponse

class ContactsRepo(override val context: Context) : Repository{
    init {
        Initialize.provide(context)
    }
    private val apiService = Initialize.apiService
    private val database =  AppDatabase.getInstance(context)
    fun getAllContacts() = database.userDao().getAllContacts()




    suspend fun requestZStage(number : String) : ZstageResponse? {
        return with(apiService.zstage(ZstageRequest(number))) {
            if(isSuccessful) {
                body()
            } else
                throw errorBody().exceptionResponse()
        }
    }


    suspend fun requestChat(number : String , random : String) : RequestNewChatResponse? {
        return with(apiService.requestNewChat(RequestNewChatRequest(number , random))) {
            if(isSuccessful)
                body()
            else
                throw errorBody().exceptionResponse()
        }
    }


    suspend fun createNewLocalChat(chat : ChatEntity)
        = database.chatDao().insert(chat)

    suspend fun newContact(contact : UserEntity) = database.userDao().insert(contact)


    suspend fun addProfiles(file : FileItemEntity?=null , bitMapSpecsEntity: BitMapSpecsEntity?=null) {
        if (file == null && bitMapSpecsEntity == null)
            throw Exception("Both items are null")
        if(file != null)
            database.fileListDao().insert(file)
        else if (bitMapSpecsEntity != null)
            database.bitMapsDao().insertSpec(bitMapSpecsEntity)
    }

}