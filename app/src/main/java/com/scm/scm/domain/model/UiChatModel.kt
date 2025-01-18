package com.scm.scm.domain.model

import androidx.room.Embedded
import androidx.room.Ignore
import com.google.gson.Gson
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.LastMessageEntity
import com.scm.scm.data.model.MessageCountModel


data class UiChatModel(
    @Embedded var chat: ChatEntity,
    @Embedded var lastMessage: LastMessageEntity = LastMessageEntity(),
    @Embedded var chatProfile: FileItemEntity? = null,
    @Embedded var profileBitmapColor : BitMapSpecsEntity? = null,
    var newMessageCount: Int = 0
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UiChatModel) return false
        return chat == other.chat && lastMessage == other.lastMessage &&
                if (chatProfile != null && other.chatProfile != null) {
                    chatProfile == other.chatProfile
                } else {
                    false
                } &&
                newMessageCount == other.newMessageCount
    }
}
