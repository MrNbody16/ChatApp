package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.domain.model.Chat
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Insert
    suspend fun insert(chat : Chat)

    @Insert
    suspend fun insert(vararg chats : Chat)

    @Update
    suspend fun update(chat : Chat)

    @Update
    suspend fun update(vararg chats : Chat)

    @Delete
    suspend fun delete(chat : Chat)

    @Delete
    suspend fun delete(vararg chat : Chat)

    @Query("SELECT * FROM chats")
    suspend fun getAllChats() : Flow<List<Chat>>

    @Query("SELECT * FROM chats WHERE chatName LIKE :searchQuery")
    fun searchChatNamesByFlow(searchQuery : String) : Flow<List<Chat>>





    //we have to add queries to search for anything.
    // like search by userids
    // like search by keywords in message contents
    // like search for chat names (id)



}