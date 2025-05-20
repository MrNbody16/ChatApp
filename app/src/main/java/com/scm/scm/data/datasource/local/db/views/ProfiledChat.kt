package com.scm.scm.data.datasource.local.db.views

import androidx.room.DatabaseView
import androidx.room.Embedded
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity

@DatabaseView(
    """
        SELECT c.*, f.*
        FROM chats AS c
        LEFT JOIN files AS f
        ON c.chatId = f.fRelatedId AND f.fPurpose = 1
    """
)
data class ProfiledChat(
    @Embedded var chat : ChatEntity = ChatEntity(),
    @Embedded var chatProfileImage: FileItemEntity? = null,
    @Embedded var bitMapSpecs : BitMapSpecsEntity?= null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProfiledChat

        if (chat != other.chat) return false
        if (chatProfileImage != other.chatProfileImage) return false
        if (bitMapSpecs != other.bitMapSpecs) return false

        return true
    }

    override fun hashCode(): Int {
        var result = chat.hashCode()
        result = 31 * result + (chatProfileImage?.hashCode() ?: 0)
        result = 31 * result + (bitMapSpecs?.hashCode() ?: 0)
        return result
    }
}
