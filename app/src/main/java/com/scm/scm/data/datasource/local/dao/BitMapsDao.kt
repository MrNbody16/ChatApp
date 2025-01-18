package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.scm.scm.data.model.BitMapSpecsEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface BitMapsDao {
    @Insert
    suspend fun insertSpec(spec: BitMapSpecsEntity)

    @Insert
    suspend fun insertSpec(vararg spec : BitMapSpecsEntity)


    @Delete
    suspend fun delete(spec : BitMapSpecsEntity)
    @Delete
    suspend fun delete(vararg spec : BitMapSpecsEntity)

    @Query("SELECT * FROM bitmaps")
    suspend fun getAllSpecs() : List<BitMapSpecsEntity>

    @Query("SELECT * FROM bitmaps")
     fun getAllSpecsAsFlow() : Flow<List<BitMapSpecsEntity>>

     @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId AND bitmapPurpose  = :purpose")
     suspend fun getSpecs(relatedId : String , purpose: BitMapSpecsEntity.Purpose) : List<BitMapSpecsEntity>?

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId  AND bitmapPurpose  = :purpose")
    fun getSpecsAsFlow(relatedId : String , purpose: BitMapSpecsEntity.Purpose) : Flow<List<BitMapSpecsEntity>?>


    @Query("SELECT * FROM bitmaps WHERE bitmapPurpose  = :purpose")
    suspend fun getSpecs(purpose: BitMapSpecsEntity.Purpose) : List<BitMapSpecsEntity>?

    @Query("SELECT * FROM bitmaps WHERE bitmapPurpose  = :purpose")
    fun getSpecsAsFlow(purpose: BitMapSpecsEntity.Purpose) : Flow<List<BitMapSpecsEntity>>

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId AND bitmapPurpose  = :purpose")
    suspend fun getSingleSpecs(relatedId : String , purpose: BitMapSpecsEntity.Purpose) : BitMapSpecsEntity?

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = :relatedId  AND bitmapPurpose  = :purpose")
    fun getSingleSpecsAsFlow(relatedId : String , purpose: BitMapSpecsEntity.Purpose) : Flow<BitMapSpecsEntity?>


    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = (:relatedId) AND bitmapPurpose  = :purpose")
    suspend fun getSpecs(relatedId : List<String>, purpose: BitMapSpecsEntity.Purpose) : List<BitMapSpecsEntity>

    @Query("SELECT * FROM bitmaps WHERE bitmapRelatedId  = (:relatedId)  AND bitmapPurpose  = :purpose")
    fun getSpecsAsFlow(relatedId : List<String>, purpose: BitMapSpecsEntity.Purpose) : Flow<List<BitMapSpecsEntity>>




}