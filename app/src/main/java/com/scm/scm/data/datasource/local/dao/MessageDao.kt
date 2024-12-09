package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.MessageCountModel
import com.scm.scm.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message : MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg messages : MessageEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(message: MessageEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg message: MessageEntity)

    @Delete
    suspend fun delete(message : MessageEntity)

    @Delete
    suspend fun delete(vararg  message : MessageEntity)

    @Query("SELECT * FROM messages WHERE content LIKE :searchQuery")
    fun queryMessagesContent(searchQuery : String) : Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE chatId = :chatId")
    fun getChatMessages(chatId : Int) : Flow<List<MessageEntity>>

    @Query("""
    SELECT c.chatId, COUNT(m.id) AS messageCount
    FROM messages AS m
    INNER JOIN chats AS c
    ON m.chatId = c.chatId
    WHERE m.state = 2  -- State.RECEIVE
    GROUP BY c.chatId
""")
    fun getNewMessagesCountAsFlow(): Flow<List<MessageCountModel>>



}