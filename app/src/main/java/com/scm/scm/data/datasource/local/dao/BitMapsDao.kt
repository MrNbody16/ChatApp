package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.BitMapSpecsEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface BitMapsDao {
    @Insert(onConflict = REPLACE)
    suspend fun insertSpec(spec: BitMapSpecsEntity)

    @Insert(onConflict = REPLACE)
    suspend fun insertSpec(vararg spec: BitMapSpecsEntity) : Array<Long>


    @Delete
    suspend fun delete(spec: BitMapSpecsEntity)

    @Delete
    suspend fun delete(vararg spec: BitMapSpecsEntity)

    @Query("SELECT * FROM bitmaps")
    suspend fun getAllSpecs(): List<BitMapSpecsEntity>

    @Query("SELECT * FROM bitmaps")
    fun getAllSpecsAsFlow(): Flow<List<BitMapSpecsEntity>>

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId AND bitmapPurpose  = :purpose")
    suspend fun getSpecs(
        relatedId: String,
        purpose: BitMapSpecsEntity.Purpose
    ): List<BitMapSpecsEntity>?

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId  AND bitmapPurpose  = :purpose")
    fun getSpecsAsFlow(
        relatedId: String,
        purpose: BitMapSpecsEntity.Purpose
    ): Flow<List<BitMapSpecsEntity>?>


    @Query("SELECT * FROM bitmaps WHERE bitmapPurpose  = :purpose")
    suspend fun getSpecs(purpose: BitMapSpecsEntity.Purpose): List<BitMapSpecsEntity>?

    @Query("SELECT * FROM bitmaps WHERE bitmapPurpose  = :purpose")
    fun getSpecsAsFlow(purpose: BitMapSpecsEntity.Purpose): Flow<List<BitMapSpecsEntity>>

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId AND bitmapPurpose  = :purpose")
    suspend fun getSingleSpecs(
        relatedId: String,
        purpose: BitMapSpecsEntity.Purpose
    ): BitMapSpecsEntity?

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId  AND bitmapPurpose  = :purpose")
    fun getSingleSpecsAsFlow(
        relatedId: String,
        purpose: BitMapSpecsEntity.Purpose
    ): Flow<BitMapSpecsEntity?>


    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = (:relatedId) AND bitmapPurpose  = :purpose")
    suspend fun getSpecs(
        relatedId: List<String>,
        purpose: BitMapSpecsEntity.Purpose
    ): List<BitMapSpecsEntity>

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = (:relatedId)  AND bitmapPurpose  = :purpose")
    fun getSpecsAsFlow(
        relatedId: List<String>,
        purpose: BitMapSpecsEntity.Purpose
    ): Flow<List<BitMapSpecsEntity>>

    /*
    * Keep in mind that if you want to get a fully completed obj that
    * has either profile image file or coloredBitmap you have to use this .
    * */
    @Query(
        """
        SELECT * FROM ProfiledChat AS p
         LEFT JOIN bitmaps AS b
         ON p.chatId = b.bitmapRelatedId
         WHERE chatId = :chatId
         LIMIT 1
    """
    )
    fun getProfiledChatAsFlow(chatId: String): Flow<ProfiledChat?>

    /*
        * Keep in mind that if you want to get a fully completed obj that
        * has either profile image file or coloredBitmap you have to use this .
        * */
    @Query(
        """
        SELECT * FROM ProfiledChat AS p
         LEFT JOIN bitmaps as b
         ON p.chatId = b.bitmapRelatedId
         WHERE chatId = :chatId
         LIMIT 1
    """
    )
    suspend fun getProfiledChat(chatId: String): ProfiledChat?

    /*
    * Keep in mind that if you want to get a fully completed obj that
    * has either profile image file or coloredBitmap you have to use this .
    * */
    @Query(
        """
        SELECT * FROM ProfiledChat AS p
         LEFT JOIN bitmaps AS b
         ON p.chatId = b.bitmapRelatedId
    """)
    fun getProfiledChatAsFlow(): Flow<List<ProfiledChat>>

    /*
        * Keep in mind that if you want to get a fully completed obj that
        * has either profile image file or coloredBitmap you have to use this .
        * */
    @Query(
        """
        SELECT * FROM ProfiledChat AS p
         LEFT JOIN bitmaps as b
         ON p.chatId = b.bitmapRelatedId
    """
    )
    suspend fun getProfiledChat(): List<ProfiledChat>

    /////////////////////////////////////////////////////////////

    /*
    * Final form of data of a user
    * with its file or bitmapColor values
    * */
    @Query("""
        SELECT * FROM ProfiledUser AS p
        LEFT JOIN bitmaps AS b 
        ON p.scmNumber = b.bitmapRelatedId
    """)
    suspend fun getProfiledUser() : List<ProfiledUser>

    /*
       * Final form of data of a user
       * with its file or bitmapColor values
       * */
    @Query("""
        SELECT * FROM ProfiledUser AS p
        LEFT JOIN bitmaps AS b 
        ON p.scmNumber = b.bitmapRelatedId
    """)
    fun getProfiledUserAsFlow() : Flow<List<ProfiledUser>>
    /////////////////////////////////////////////////////////////

    /*
    * Final form of data of a user
    * with its file or bitmapColor values
    * */
    @Query("""
        SELECT * FROM ProfiledUser AS p
        LEFT JOIN bitmaps AS b 
        ON p.scmNumber = b.bitmapRelatedId
        WHERE p.scmNumber = :userId
        LIMIT 1
    """)
    suspend fun getProfiledUser(userId : String ) : ProfiledUser?

    /*
    * Final form of data of a user
    * with its file or bitmapColor values
    * */
    @Query("""
        SELECT * FROM ProfiledUser AS p
        LEFT JOIN bitmaps AS b 
        ON p.scmNumber = b.bitmapRelatedId
        WHERE p.scmNumber = :userId
        LIMIT 1
    """)
    fun getProfiledUserAsFlow(userId : String ) : Flow<ProfiledUser?>

    /////////////////////////////////////////////////////////////
    /*
       * Final form of data of a user
       * with its file or bitmapColor values
       * */
    @Query("""
        SELECT * FROM ProfiledUser AS p
        LEFT JOIN bitmaps AS b 
        ON p.scmNumber = b.bitmapRelatedId
        WHERE p.scmNumber IN (:userIds)
    """)
    fun getProfileUsersAsFlow(userIds : List<String>) : Flow<List<ProfiledUser>>

    /*
       * Final form of data of a user
       * with its file or bitmapColor values
       * */
    @Query("""
        SELECT * FROM ProfiledUser AS p
        LEFT JOIN bitmaps AS b 
        ON p.scmNumber = b.bitmapRelatedId
        WHERE p.scmNumber IN (:userIds)
    """)
    suspend fun getProfileUsers(userIds : List<String>) : List<ProfiledUser>
    /////////////////////////////////////////////////////////////


}