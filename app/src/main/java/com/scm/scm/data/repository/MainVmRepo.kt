package com.scm.scm.data.repository

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity

class MainVmRepo(override val context: Context) : Repository {

    private val db = AppDatabase.getInstance(context)

    // fetches all the messages last message to preview in the chats list
    fun getAllLastMessages() = db.lastMessageDao().getAllLastMessages()
    // each chat's new messages counter
    fun newMessagesCountAsFlow() = db.messageDao().getNewMessagesCountAsFlow()
    // fetches chats with their info about their profile
    fun chats () = db.chatDao().getAllChats()
    fun profiles () = db.fileListDao().getFilesAsFlow(FileItemEntity.Purpose.CHAT)
    // we use this to search contacts
    fun getContacts() = db.userDao().getAllContacts()
    fun profileBitmapColors() = db.bitMapsDao().getSpecsAsFlow(purpose = BitMapSpecsEntity.Purpose.PROFILE)
    // for mainUser profile.
    fun getFileAsFlow (related : String , purpose: FileItemEntity.Purpose) = db.fileListDao().getFileAsFlow(purpose , related)


    suspend fun getFile(related : String , purpose: FileItemEntity.Purpose) = db.fileListDao().getFile(purpose , related)
    suspend fun messageCountFor(chatId : String) = db.messageDao().getNewMessageCount(chatId)
    suspend fun addProfileBitmapColor(specs : BitMapSpecsEntity) = db.bitMapsDao().insertSpec(specs)
    suspend fun insertChats(vararg chats : ChatEntity) = db.chatDao().insert(*chats)
    suspend fun insertMessages(vararg messages : MessageEntity) = db.messageDao().insert(*messages)
    suspend fun insertProfile(bitmap : BitMapSpecsEntity)= db.bitMapsDao().insertSpec(bitmap)
    suspend fun getSingleSpecs(realtedId : String ) = db.bitMapsDao().getSingleSpecs(realtedId ,
        BitMapSpecsEntity.Purpose.PROFILE)
    suspend fun insertMe(me : UserEntity) = db.userDao().insert(me)
    suspend fun getUserByIdUiUser(uuid : String) = db.userDao().getUserByIdUiUser(uuid)

    suspend fun upsertMessageByMessageId(user: UserEntity) {
        val existing = db.userDao().getUserByIdUiUser(user.userUuid)
        if (existing != null) {
            user.userId = existing.user.userId // retain primary key for update
            db.userDao().update(user)
        } else {
            db.userDao().insert(user)
        }
    }

    suspend fun insertUser(user : UserEntity) = db.userDao().insert(user)
}
