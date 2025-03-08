package com.scm.scm.data.datasource.local.db.views

import androidx.room.DatabaseView
import androidx.room.Embedded
import androidx.room.Ignore
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity


@DatabaseView("""
    SELECT * , m.chatId AS mChatId 
        FROM messages AS m 
        LEFT JOIN files AS f 
        ON m.messageId = f.misc AND f.fPurpose = 3
        GROUP BY m.messageId 
        ORDER BY m.sendTimeInMillis ASC 
""")
data class MessageModel(
     @Embedded val message: MessageEntity,
     val mChatId : String,
    // what should we do if a message does not have a
     @Embedded var fileData : FileItemEntity? = null,
     // may cause problems
) {
     override fun equals(other: Any?): Boolean {
          if(this === other) return true
          if (other !is MessageModel) return false
          return message == other.message &&
                  if(fileData != null && other.fileData == null) {
                       false
                  } else if (fileData == null && other.fileData != null) {
                       false
                  } else
                       true
     }
     override fun hashCode(): Int {
          var result = super.hashCode()
          result = 31 * result + message.hashCode()
          result = 31 * result + mChatId.hashCode()
          result = 31 * result + (fileData?.hashCode() ?: 0)
          return result
     }
}


