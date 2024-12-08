package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.domain.model.UiChatModel
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chat : ChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg chats : ChatEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(chat : ChatEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg chats : ChatEntity)

    @Delete
    suspend fun delete(chat : ChatEntity)

    @Delete
    suspend fun delete(vararg chat : ChatEntity)

    @Query("SELECT * FROM chats")
    fun getAllChats() : Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE chatName LIKE :searchQuery")
    fun searchChatNamesByFlow(searchQuery : String) : Flow<List<ChatEntity>>

    @Query("""
        SELECT m.* , c.* , f.*
        FROM last_messages AS m 
        INNER JOIN chats AS c 
        ON m.last_msg_chat_id = c.chatId
        LEFT JOIN files AS f 
        ON c.imageFileId = f.id
    """)
    fun getUiChats() : Flow<List<UiChatModel>>









    //we have to add queries to search for anything.
    // like search by userids
    // like search by keywords in message contents
    // like search for chat names (id)



}