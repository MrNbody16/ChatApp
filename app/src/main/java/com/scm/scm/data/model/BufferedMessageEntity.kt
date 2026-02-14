package com.scm.scm.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "message_buffer")
data class BufferedMessageEntity(
    @PrimaryKey val messageId: String,
    val chatId: String,
    val sender: String,
    val content: String,
    val messageType: Int,
    val sendTimeInMillis: Long,
    val repliedToMessageId: String? = null,
    val encrypted: Boolean = true
) {

    companion object {
        fun BufferedMessageEntity.toMessageEntity(): MessageEntity = MessageEntity(
            messageId = this.messageId,
            chatId = this.chatId,
            sender = this.sender,
            content = this.content,
            messageType = MessageEntity.Type.values()[this.messageType],
            state = MessageEntity.State.RECEIVE,
            sendTime = Date(this.sendTimeInMillis),
            sendTimeInMillis = this.sendTimeInMillis,
            repliedToMessageId = this.repliedToMessageId,
            localMessageId = "",
            mode = this.encrypted
        )
    }
}
