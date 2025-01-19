package com.scm.scm.data.datasource.local.db.views

import androidx.room.DatabaseView
import androidx.room.Embedded
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity


@DatabaseView("""
    SELECT * , m.chatId AS mChatId , GROUP_CONCAT(
            '{"fileId":' || f.fileId || ',' ||
            '"fileUuid":"' || f.fileUuid || '",' ||
            '"fileName":"' || f.fileName || '",' ||
            '"originalFileName":"' || f.originalFileName || '",' ||
            '"mimeType":"' || f.mimeType || '",' ||
            '"fileHash":"' || f.fileHash || '",' ||
            '"fullPath":"' || f.fullPath || '",' ||
            '"fRelatedId":"' || f.fRelatedId || '",' ||
            '"fPurpose":' || f.fPurpose || ',' ||
            '"misc":"' || f.misc || '"}'
        , '|') AS fileData
        FROM messages AS m 
        LEFT JOIN files AS f 
        ON m.chatId = f.fRelatedId AND f.fPurpose = 3 
        LEFT JOIN users As u 
        ON m.sender = u.userUuid
        GROUP BY m.messageId 
        ORDER BY m.sendTimeInMillis ASC 
""")
data class MessageModel(
     @Embedded val message: MessageEntity,
     val mChatId : String,
    // what should we do if a message does not have a
     var fileData : String? = null,
) {
     override fun equals(other: Any?): Boolean {
          if(this === other) return true
          if (other !is MessageModel) return false
          return message == other.message &&
                  fileData !=null && other.fileData !=null
     }

     override fun hashCode(): Int {
          var result = super.hashCode()
          result = 31 * result + message.hashCode()
          result = 31 * result + mChatId.hashCode()
          result = 31 * result + (fileData?.hashCode() ?: 0)
          return result
     }
}


