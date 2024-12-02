package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.domain.model.UiChatModel
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Insert
    suspend fun insert(chat : ChatEntity)

    @Insert
    suspend fun insert(vararg chats : ChatEntity)

    @Update
    suspend fun update(chat : ChatEntity)

    @Update
    suspend fun update(vararg chats : ChatEntity)

    @Delete
    suspend fun delete(chat : ChatEntity)

    @Delete
    suspend fun delete(vararg chat : ChatEntity)

    @Query("SELECT * FROM chats")
    suspend fun getAllChats() : Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE chatName LIKE :searchQuery")
    fun searchChatNamesByFlow(searchQuery : String) : Flow<List<ChatEntity>>

    @Query("""
        SELECT m.* , c.* 
        FROM last_messages AS m 
        INNER JOIN chats AS c 
        ON m.chatId = c.chatId
    """)
    fun getUiChats() : Flow<List<UiChatModel>>









    //we have to add queries to search for anything.
    // like search by userids
    // like search by keywords in message contents
    // like search for chat names (id)



}