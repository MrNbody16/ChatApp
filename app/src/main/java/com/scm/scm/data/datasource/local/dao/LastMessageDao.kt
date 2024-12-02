package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.LastMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LastMessageDao {

    @Insert
    suspend fun insert(message : LastMessageEntity)

    @Insert
    suspend fun insert(vararg messages : LastMessageEntity)

    @Update
    suspend fun update(message: LastMessageEntity)

    @Update
    suspend fun update(vararg message: LastMessageEntity)

    @Delete
    suspend fun delete(message : LastMessageEntity)

    @Delete
    suspend fun delete(vararg  message : LastMessageEntity)

    @Query("SELECT * FROM last_messages")
    fun getAllLastMessages() : Flow<List<LastMessageEntity>>

    @Query("SELECT * FROM last_messages WHERE chatId = :chatId")
    suspend fun getLastMessage(chatId : String) : LastMessageEntity

}