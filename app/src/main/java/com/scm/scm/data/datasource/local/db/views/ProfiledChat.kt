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
)
