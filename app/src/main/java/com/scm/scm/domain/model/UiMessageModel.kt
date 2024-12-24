package com.scm.scm.domain.model

import androidx.room.Embedded
import androidx.room.Ignore
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity

data class UiMessageModel(
    @Embedded val message: MessageEntity,
    // what should we do if a message does not have a
    @Embedded var file: FileItemEntity? = null
) {
    @Ignore
    var senderInfo: UiUserModel? = null
}
