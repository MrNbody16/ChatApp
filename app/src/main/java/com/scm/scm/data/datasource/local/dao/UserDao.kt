package com.scm.scm.data.datasource.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.domain.model.Chat
import com.scm.scm.domain.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user : User)

    @Insert
    suspend fun insert(vararg users : User)

    @Update
    suspend fun update(user : User)

    @Update
    suspend fun update(vararg chats : Chat)

    @Delete
    suspend fun delete(user : User)

    @Delete
    suspend fun delete(vararg user : User)

    @Query("SELECT * FROM users")
    fun getAllUsers() : Flow<List<User>>

    @Query("SELECT * FROM users WHERE uuid = :uuid LIMIT 1")
    suspend fun getUserById(uuid : String) : User

}