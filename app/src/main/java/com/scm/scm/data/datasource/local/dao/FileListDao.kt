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
    suspend fun insert(vararg fileItem : FileItemEntity)

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun update(fileItem : FileItemEntity)

    @Delete
    suspend fun delete(fileItem: FileItemEntity)

    @Delete
    suspend fun delete(vararg fileItem: FileItemEntity)

    @Query("SELECT * FROM files")
    fun getAllFiles() : Flow<List<FileItemEntity>>

    @Query("SELECT * FROM files WHERE fileId IN (:ids)")
    suspend fun getFilesByIds(ids : List<Int>) : List<FileItemEntity>

    @Query("SELECT * FROM files WHERE fileId = :id")
    fun getFileItem(id : Int) : Flow<FileItemEntity>


}