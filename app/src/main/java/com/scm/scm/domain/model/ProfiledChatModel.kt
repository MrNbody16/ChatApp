package com.scm.scm.domain.model

import androidx.room.Embedded
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity

data class ProfiledChatModel(
    @Embedded var chat : ChatEntity = ChatEntity(),
    @Embedded var chatProfileImage: FileItemEntity? = null,
    @Embedded var bitMapSpecs : BitMapSpecsEntity?= null
)
