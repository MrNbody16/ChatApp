package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "files"
)
data class FileItemEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(index = true) var id : Int = 0,
    var fileName : String,
    var originalFileName : String,
    var mimeType : String,
    var fileHash : String ,
    var fullPath : String
)
