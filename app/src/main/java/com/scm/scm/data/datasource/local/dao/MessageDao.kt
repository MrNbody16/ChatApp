package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.model.MessageCountModel
import com.scm.scm.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface MessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message : MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg messages : MessageEntity): Array<Long>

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
    fun getChatMessages(chatId : String) : Flow<List<MessageEntity>>


    @Query("""
    SELECT chatId, COUNT(m.messageId) AS messageCount
    FROM messages AS m
    WHERE m.state = 2  -- State.RECEIVE
    GROUP BY chatId
    """)
    fun getNewMessagesCountAsFlow(): Flow<List<MessageCountModel>>


    @Query("""
    SELECT chatId, COUNT(m.id) AS messageCount
    FROM messages AS m
    WHERE m.state = 2 AND chatId = :chatId  -- State.RECEIVE
    GROUP BY chatId
    """)
    suspend fun getNewMessageCount(chatId : String): MessageCountModel

    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY sendTimeInMillis ASC")
    fun getMessagesByChat(chatId : String) : Flow<List<MessageEntity>>


    @Query("SELECT * FROM messages")
    fun getAllMessages() : Flow<List<MessageEntity>>


    //////////////////////////////////////////////////////////////////////

    // experimental
    @Query("SELECT * FROM MessageModel WHERE chatId = :chatId")
    suspend fun getMessageModels(chatId : String) : List<MessageModel>

    @Query("SELECT * FROM MessageModel WHERE chatId = :chatId")
    fun getMessageModelsAsFlow(chatId : String) : Flow<List<MessageModel>>

    ///////////////////////////////////////////////////////////////////////

    @Query("DELETE FROM last_messages WHERE last_msg_chat_id = :chatId ")
    suspend fun deleteLastMassageByChatId(chatId: String)




}