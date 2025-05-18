package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.FileItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FileListDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fileItem : FileItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg fileItem : FileItemEntity): Array<Long>

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(fileItem : FileItemEntity)

    @Delete
    suspend fun delete(fileItem: FileItemEntity)

    @Delete
    suspend fun delete(vararg fileItem: FileItemEntity)

    @Query("SELECT * FROM files")
    fun getAllFiles() : Flow<List<FileItemEntity>>

    @Query("SELECT * FROM files WHERE fileId IN (:ids)")
    fun getFilesByIds(ids : List<Int>) : Flow<List<FileItemEntity>>

    @Query("SELECT * FROM files WHERE fileId = :id")
    fun getFileItem(id : Int) : Flow<FileItemEntity>


    @Query("SELECT * FROM files WHERE fPurpose = :purpose AND fRelatedId =:related")
    fun getFilesAsFlow(purpose : FileItemEntity.Purpose , related : String) : Flow<List<FileItemEntity>>

    @Query("SELECT * FROM files WHERE fPurpose =:purpose AND fRelatedId = :related AND misc = :misc")
    fun getFilesByMiscAsFlow(purpose: FileItemEntity.Purpose , related: String , misc : String) : Flow<List<FileItemEntity>>

    
    @Query("SELECT * FROM files WHERE fPurpose = :purpose AND fRelatedId =:related")
    suspend fun getFiles(purpose : FileItemEntity.Purpose , related : String) : List<FileItemEntity>

    @Query("SELECT * FROM files WHERE fPurpose =:purpose AND fRelatedId = :related AND misc = :misc")
    suspend fun getFilesByMisc(purpose: FileItemEntity.Purpose , related: String , misc : String) : List<FileItemEntity>


    @Query("SELECT * FROM files WHERE fPurpose = :purpose AND fRelatedId =:related LIMIT 1")
    suspend fun getFile(purpose : FileItemEntity.Purpose , related : String) : FileItemEntity?


    @Query("SELECT * FROM files WHERE fPurpose = :purpose AND fRelatedId =:related LIMIT 1")
    fun getFileAsFlow(purpose : FileItemEntity.Purpose , related : String) : Flow<FileItemEntity?>


    @Query("SELECT * FROM files WHERE fPurpose =:purpose")
    fun getFilesAsFlow(purpose: FileItemEntity.Purpose) : Flow<List<FileItemEntity>>

    @Query("SELECT * FROM files WHERE fPurpose =:purpose")
    suspend fun getFiles(purpose: FileItemEntity.Purpose) : List<FileItemEntity>?




}