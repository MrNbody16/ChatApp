package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(chat: ChatEntity) : Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg chats: ChatEntity) : Array<Long>

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(chat: ChatEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg chats: ChatEntity)

    @Delete
    suspend fun delete(chat: ChatEntity)

    @Delete
    suspend fun delete(vararg chat: ChatEntity)

    @Query("SELECT * FROM chats")
    fun getAllChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE chatName LIKE :searchQuery")
    fun searchChatNamesByFlow(searchQuery: String): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE chatId = :chatId LIMIT 1")
    fun getChatById(chatId: String): Flow<List<ChatEntity>>


    @Query("SELECT * FROM chats WHERE chatId = :chatId LIMIT 1")
    fun getChatByIdSingle(chatId: String): ChatEntity

    @Query("SELECT * FROM ProfiledChat WHERE chatId =:chatId ")
    fun getProfiledChatModel(chatId: String): Flow<ProfiledChat>

    @Query(" SELECT * FROM ProfiledChat ")
    fun getProfiledChatModel(): Flow<List<ProfiledChat>>


    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun clearChat(chatId: String)

    @Query("DELETE FROM chats WHERE chatId = :chatId")
    suspend fun deleteChat(chatId: String)

    @Query("DELETE FROM files WHERE fRelatedId = :chatId AND fPurpose != :profilePurpose")
    suspend fun deleteChatFiles(
        chatId: String,
        profilePurpose: Int = FileItemEntity.Purpose.CHAT.value
    )

    @Query("UPDATE chats SET isCleared = :isCleared WHERE chatId = :chatId")
    suspend fun updateChatById(chatId: String, isCleared: Boolean)


    @Query("SELECT * FROM users WHERE scmNumber IN (:numbers)")
    fun getUserByNumber(numbers : List<String>) : List<UserEntity>

    @Query("SELECT * FROM users WHERE userUuid IN (:userUuids)")
    fun getUsersByIds(userUuids: List<String>): List<UserEntity>
    fun getChatWithUsers(chatId : String) : ChatEntity {
        val chat = getChatByIdSingle(chatId)
        chat.also { it.participant = getUsersByIds(chat.participants) }
        return chat.also { it.participant = mutableListOf<UserEntity>().apply { addAll(it.participant);addAll(getUserByNumber(it.participants))}}
    }


   /* @Query(
        """
        SELECT chatId FROM chats
        WHERE participantUUIDs LIKE '%' || :currentUserUuid || '%'
        AND participantUUIDs LIKE '%' || :targetUserUuid || '%'
        LIMIT 1
    """
    )*/ // this is the real query that should be execute

    @Query(
        """
        SELECT chatId FROM chats
        WHERE participants LIKE '%' || :targetUserUuid || '%'
        AND type = 0
        LIMIT 1
    """
    )
    suspend fun getChatIdByParticipants(
//        currentUserUuid: String,
        targetUserUuid: String
    ): String?


}