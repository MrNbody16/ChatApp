package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user : UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg users : UserEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(user : UserEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg users : UserEntity)

    @Delete
    suspend fun delete(user : UserEntity)

    @Delete
    suspend fun delete(vararg user : UserEntity)

    @Query("SELECT * FROM users")
    fun getAllUsers() : Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE uuid = :uuid LIMIT 1")
    suspend fun getUserById(uuid : String) : UserEntity

}