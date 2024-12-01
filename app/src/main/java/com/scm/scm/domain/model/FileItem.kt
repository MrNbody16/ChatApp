package com.scm.scm.domain.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "files"
)
data class FileItem(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(index = true) val id : Int,
    var fileName : String,
    var originalFileName : String,
    var mimeType : String,
    var fileHash : String ,
    var fullPath : String
)
