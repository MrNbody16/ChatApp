package com.scm.scm.domain.model

import androidx.room.Embedded
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.LastMessageEntity

data class UiChatModel(
    @Embedded var chat : ChatEntity,
    @Embedded var lastMessage : LastMessageEntity
)
