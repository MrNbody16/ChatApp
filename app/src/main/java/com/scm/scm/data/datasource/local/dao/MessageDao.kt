package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface MessageDao {

    @Insert
    suspend fun insert(message : MessageEntity)

    @Insert
    suspend fun insert(vararg messages : MessageEntity)

    @Update
    suspend fun update(message: MessageEntity)

    @Update
    suspend fun update(vararg message: MessageEntity)

    @Delete
    suspend fun delete(message : MessageEntity)

    @Delete
    suspend fun delete(vararg  message : MessageEntity)

    @Query("SELECT * FROM messages WHERE content LIKE :searchQuery")
    fun queryMessagesContent(searchQuery : String) : Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE chatId = :chatId")
    fun getChatMessages(chatId : Int) : Flow<List<MessageEntity>>



}