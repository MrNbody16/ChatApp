package com.scm.scm.domain.model

import androidx.room.Embedded
import androidx.room.Ignore
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity

data class UiMessageModel(
     val message: MessageEntity,
    // what should we do if a message does not have a
     var file: List<FileItemEntity>? = null,
     var senderInfo: UiUserModel? = null
)
