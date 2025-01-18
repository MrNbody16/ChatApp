package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.domain.model.UiUserModel
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg users: UserEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(user: UserEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(vararg users: UserEntity)

    @Delete
    suspend fun delete(user: UserEntity)

    @Delete
    suspend fun delete(vararg user: UserEntity)

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE userUuid = :uuid LIMIT 1")
    suspend fun getUserById(uuid: String): UserEntity

    @Query("""
        SELECT  u.* , f.* 
        FROM users AS u 
        LEFT JOIN files AS f 
        ON u.userUuid = f.fRelatedId
        WHERE f.fPurpose =:purpose AND u.userUuid in (:uuid)
    """)
    suspend fun getUserByIdUiUser(uuid: String , purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.PROFILE): UiUserModel

    @Query("""
        SELECT  u.* , f.* 
        FROM users AS u 
        LEFT JOIN files AS f 
        ON u.userUuid = f.fRelatedId
        WHERE f.fPurpose =:purpose AND u.userUuid in (:userIds)
    """)
    fun getUsersWithProfileIds(userIds: List<String> , purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.PROFILE): Flow<List<UiUserModel>>

    @Query("""
        SELECT  u.* , f.* 
        FROM users AS u 
        LEFT JOIN files AS f 
        ON u.userUuid = f.fRelatedId
        WHERE f.fPurpose =:purpose AND isContacted = 1
    """)
    fun getAllContacts(purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.PROFILE): Flow<List<UiUserModel>>


    @Query("""
        SELECT  u.* , f.* 
        FROM users AS u 
        LEFT JOIN files AS f 
        ON u.userUuid = f.fRelatedId
        WHERE f.fPurpose =:purpose
    """)
    fun getAllUiUsers(purpose: FileItemEntity.Purpose = FileItemEntity.Purpose.PROFILE) : Flow<List<UiUserModel>>

}