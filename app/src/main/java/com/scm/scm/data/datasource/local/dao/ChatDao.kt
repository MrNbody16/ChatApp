package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.domain.model.ProfiledChatModel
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

   /* @Query("""
        SELECT c.* , f.*
        FROM chats AS c 
        LEFT JOIN files AS f 
        ON c.chatId = f.relatedId
        WHERE f.purpose =:purpose
    """)
    fun getUiChats(purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.CHAT) : Flow<List<UiChatModel>>*/



   /* @Query("""
        SELECT c.* , f.*
        FROM chats AS c 
        LEFT JOIN files AS f 
        ON c.chatId = f.relatedId
        WHERE f.purpose =:purpose AND c.chatId =:chatId
        LIMIT 1
    """)
    suspend fun getUiChat(chatId:String , purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.CHAT) : UiChatModel*/



    @Query("SELECT * FROM chats WHERE chatId = :chatId LIMIT 1")
    fun getChatById(chatId : String) : Flow<List<ChatEntity>>


    /*
    *
    * these comments are placed here because i got and idea right now ,
    * because there might be any updates any time we have to have each field values as flows to
    * keep track and react it might be better to host a remembered state of the object and then
    * use it in somewhere like chats page
    * but needs more thoughts and tests
    * for now i do create a join
    * */
   /* @Query("""
        SELECT c.* , f.* 
        FROM chats AS c 
        LEFT JOIN files AS f 
        ON c.imageFileId = f.fileId 
        WHERE c.chatId = :chatId
        LIMIT 1
    """)*/
    @Query("""
        SELECT c.* , f.*
        FROM chats AS c 
        LEFT JOIN files AS f 
        ON c.chatId = f.fRelatedId
        WHERE f.fPurpose =:purpose AND c.chatId =:chatId
        LIMIT 1
    """)
    fun getProfiledChatModel(chatId:String , purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.CHAT) : Flow<ProfiledChatModel>

    @Query("""
        SELECT c.* , f.*
        FROM chats AS c 
        LEFT JOIN files AS f 
        ON c.chatId = f.fRelatedId
        WHERE f.fPurpose =:purpose
    """)
    fun getProfiledChatModel(purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.CHAT) : Flow<List<ProfiledChatModel>>

}