package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "files"
)
data class FileItemEntity(
    @PrimaryKey(autoGenerate = true)
    var fileId: Int = 0,
    var fileUuid: String? = null,
    var fileName: String,
    var originalFileName: String,
    var mimeType: String,
    var fileHash: String,
    var fullPath: String,
    @ColumnInfo(index = true)
    var fRelatedId: String,
    var fPurpose: Purpose,
    var misc: String? = null
) {
    enum class Purpose(val value: Int) {
        PROFILE(0),
        CHAT(1),
        CHAT_MESSAGES(3),
        OTHER(4)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FileItemEntity) return false
        return fileUuid == other.fileUuid &&
                fileName == other.fileName &&
                originalFileName == other.originalFileName &&
                mimeType == other.mimeType &&
                fileHash == other.fileHash &&
                fRelatedId == other.fRelatedId &&
                fPurpose == other.fPurpose &&
                if (misc != null && other.misc != null) misc == other.misc else false
    }

}
