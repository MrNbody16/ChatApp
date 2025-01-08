package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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

    @Query("SELECT * FROM users WHERE uuid = :uuid LIMIT 1")
    suspend fun getUserById(uuid: String): UserEntity

    @Query(
        """
        SELECT u.* , f.* 
        FROM users as u 
        LEFT JOIN files AS f ON u.profilePicFileId = f.fileId
        WHERE u.uuid IN (:uuid)
    """
    )
    suspend fun getUserByIdUiUser(uuid: String): UiUserModel

    @Query(
        """
        SELECT u.* , f.* 
        FROM users as u 
        LEFT JOIN files AS f ON u.profilePicFileId = f.fileId
        WHERE u.uuid IN (:userIds)
    """
    )
    fun getUsersWithProfileIds(userIds: List<String>): Flow<List<UiUserModel>>

    @Query(
        """
        SELECT u.* , f.* 
        FROM users as u 
        LEFT JOIN files AS f ON u.profilePicFileId = f.fileId
        WHERE isContacted = 1
    """
    )
    fun getAllContacts(): Flow<List<UiUserModel>>

    @Query(
        """
        SELECT u.* , f.* 
        FROM users as u 
        LEFT JOIN files AS f ON u.profilePicFileId = f.fileId
    """
    )
    fun getAllUiUsers() : Flow<List<UiUserModel>>

}