package com.scm.scm.domain.model

import androidx.room.Embedded
import androidx.room.Ignore
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity

data class UiChatModel(
    @Embedded var chat : ChatEntity,
    @Embedded var lastMessage : LastMessageEntity ,
    @Embedded var chatProfile : FileItemEntity ,
)
