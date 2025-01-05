package com.scm.scm.domain.model

import androidx.room.Embedded
import androidx.room.Ignore
import com.google.gson.Gson
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageCountModel


data class UiChatModel(
    @Embedded var chat : ChatEntity,
    @Embedded var lastMessage : LastMessageEntity = LastMessageEntity() ,
    @Embedded var chatProfile : FileItemEntity? = null ,
    var newMessageCount : Int?  = null
) {
}
