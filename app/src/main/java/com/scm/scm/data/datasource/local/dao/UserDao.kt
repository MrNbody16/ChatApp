package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg users: UserEntity): Array<Long>

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(user: UserEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg users: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Delete
    suspend fun delete(vararg user: UserEntity)

    @Query("SELECT * FROM users")
    fun getAllUserEntities(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE userUuid = :uuid LIMIT 1")
    suspend fun getUserById(uuid: String): UserEntity?

    @Query("SELECT * FROM ProfiledUser WHERE userUuid =:uuid LIMIT 1 ")
    suspend fun getUserByIdUiUser(uuid: String): ProfiledUser?

    @Query("SELECT * FROM ProfiledUser WHERE userUuid IN (:userIds)")
    fun getUsersWithProfileIds(userIds: List<String>): Flow<List<ProfiledUser>>

    @Query("SELECT * FROM ProfiledUser WHERE scmNumber IN (:scmNumber)")
     fun getSingleUserWithNumber(scmNumber : List<String> ) : Flow<List<ProfiledUser>>

    //    @Query("SELECT * FROM ProfiledUser WHERE isContacted = 1")
    @Query("SELECT * FROM ProfiledUser WHERE isContacted IN (1, 0, -1)")
    fun getAllContacts(): Flow<List<ProfiledUser>>

    @Query("SELECT * FROM ProfiledUser")
    fun getAllUsers(): Flow<List<ProfiledUser>>

    @Query("SELECT * FROM users WHERE userUuid IN (:uuids)")
    suspend fun getUsersByNumbers(uuids: List<String>): List<UserEntity>


}