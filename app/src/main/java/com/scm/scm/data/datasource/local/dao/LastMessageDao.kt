package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.LastMessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LastMessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message : LastMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg messages : LastMessageEntity): Array<Long>

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(message: LastMessageEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg message: LastMessageEntity)

    @Delete
    suspend fun delete(message : LastMessageEntity)

    @Delete
    suspend fun delete(vararg  message : LastMessageEntity)

    @Query("SELECT * FROM last_messages")
    fun getAllLastMessages() : Flow<List<LastMessageEntity>>

    @Query("SELECT * FROM last_messages WHERE last_msg_chat_id = :chatId")
    suspend fun getLastMessage(chatId : String) : LastMessageEntity

}