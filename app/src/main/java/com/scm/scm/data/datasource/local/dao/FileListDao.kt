package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.data.model.FileItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FileListDao {
    @Insert
    suspend fun insert(fileItem : FileItemEntity)

    @Insert
    suspend fun insert(vararg fileItem : FileItemEntity)

    @Update
    suspend fun update(fileItem : FileItemEntity)

    @Delete
    suspend fun delete(fileItem: FileItemEntity)

    @Delete
    suspend fun delete(vararg fileItem: FileItemEntity)

    @Query("SELECT * FROM files")
    fun getAllFiles() : Flow<List<FileItemEntity>>

    @Query("SELECT * FROM files WHERE id IN (:ids)")
    suspend fun getFilesByIds(ids : List<Int>) : List<FileItemEntity>



}