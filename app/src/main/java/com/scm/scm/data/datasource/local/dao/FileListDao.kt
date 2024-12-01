package com.scm.scm.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.scm.scm.domain.model.FileItem
import kotlinx.coroutines.flow.Flow

@Dao
interface FileListDao {
    @Insert
    suspend fun insert(fileItem : FileItem)

    @Insert
    suspend fun insert(vararg fileItems : FileItem)

    @Update
    suspend fun update(fileItem : FileItem)

    @Delete
    suspend fun delete(fileItem: FileItem)

    @Delete
    suspend fun delete(vararg fileItem: FileItem)

    @Query("SELECT * FROM files")
    fun getAllFiles() : Flow<List<FileItem>>

    @Query("SELECT * FROM files WHERE id IN (:ids)")
    suspend fun getFilesByIds(ids : List<Int>) : List<FileItem>



}