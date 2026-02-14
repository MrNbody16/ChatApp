package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.scm.scm.data.model.BufferedMessageEntity

@Dao
interface BufferedMessagesDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBufferedMessage(message: BufferedMessageEntity)

    @Query("SELECT * FROM message_buffer")
    suspend fun getAllBufferedMessages(): List<BufferedMessageEntity>

    @Query("DELETE FROM message_buffer WHERE messageId = :id")
    suspend fun deleteBufferedMessage(id: String)

}