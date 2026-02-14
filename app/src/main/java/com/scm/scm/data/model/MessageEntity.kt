package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.util.TableInfo
import java.util.Date
import java.util.UUID

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["chatId"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )  ,
        ForeignKey(
            entity = MessageEntity::class,
            parentColumns = ["messageId"] ,
            childColumns = ["repliedToMessageId"] ,
            onDelete = ForeignKey.SET_NULL
        )
    ] ,
    indices = [
        Index(value = ["messageId"], unique = true),
        Index(value = ["repliedToMessageId"])
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var messageId: String = "",
    val messageType: Type = Type.TEXT,
    var content: String,
    var state: State = State.SENDING,
    var mode: Boolean = true, // true encrypted false plain
    val sendTime: Date, // this send time is when the message acc from server
    val sendTimeInMillis: Long,
    @ColumnInfo(index = true) val chatId: String,
    val sender: String , // sender uuid
    var repliedToMessageId: String? = null , // the message that we replay to
    var localMessageId : String = UUID.randomUUID().toString()
) {

    companion object {
        fun MessageEntity.toBuffered(): BufferedMessageEntity = BufferedMessageEntity(
            messageId = this.messageId,
            chatId = this.chatId,
            sender = this.sender,
            content = this.content,
            messageType = this.messageType.ordinal,
            sendTimeInMillis = this.sendTimeInMillis,
            repliedToMessageId = this.repliedToMessageId,
            encrypted = this.mode
        )
    }

    enum class Type(val value: Int) {
        TEXT(0), PHOTO(1), MUSIC(2), FILE(3), VIDEO(4), VOICE(5) , CALL(6)
    }

    enum class State(val value: Int) {
        SENDING(0) ,
        SENT(1), // single check
        RECEIVE(2) , // when message get received    -------------------------------------------------------------------->  not implemented yet
        SEEN(3), // colored double check  ------------------------------------------------------------------------------->  not implemented yet
        EDITED(4) // if edited at is filled the state is edited -> take this state out and make it a separate field/ ---->  not implemented yet
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MessageEntity) return false
        return messageId == other.messageId &&
                // fix this issue
                id == other.id &&
                content == other.content &&
                state == other.state &&
                mode == other.mode &&
                sendTime == other.sendTime &&
                chatId == other.chatId &&
                sender == other.sender
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + mode.hashCode()
        result = 31 * result + sendTimeInMillis.hashCode()
        result = 31 * result + messageId.hashCode()
        result = 31 * result + messageType.hashCode()
        result = 31 * result + content.hashCode()
        result = 31 * result + state.hashCode()
        result = 31 * result + sendTime.hashCode()
        result = 31 * result + chatId.hashCode()
        result = 31 * result + sender.hashCode()
        result = 31 * result + (repliedToMessageId?.hashCode() ?: 0)
        result = 31 * result + localMessageId.hashCode()
        return result
    }


}
