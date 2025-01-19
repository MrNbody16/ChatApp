package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class,
            parentColumns = ["chatId"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    var messageId: String = "",
    val messageType: Type = Type.TEXT,
    var content: String,
//    @ColumnInfo(name = "messageFiles") var fileId : Array<Int> = arrayOf(),
    var state: State = State.SENDING,
    var mode: Int = 0, // we have to decide the value we have encrypted and plain mode
    val sendTime: Date,
    val sendTimeInMillis: Long,
    @ColumnInfo(index = true) val chatId: String,
    val sender: String
) {
    enum class Type(val value: Int) {
        TEXT(0), PHOTO(1), MUSIC(2), FILE(3), VIDEO(4), VOICE(5)
    }

    enum class State(val value: Int) {
        SENDING(0), SENT(1), RECEIVE(2), SEEN(3), EDITED(4)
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
        var result = super.hashCode()
        result = 31 * result + id
        result = 31 * result + messageId.hashCode()
        result = 31 * result + messageType.hashCode()
        result = 31 * result + content.hashCode()
        result = 31 * result + state.hashCode()
        result = 31 * result + mode
        result = 31 * result + sendTime.hashCode()
        result = 31 * result + sendTimeInMillis.hashCode()
        result = 31 * result + chatId.hashCode()
        result = 31 * result + sender.hashCode()
        return result
    }

}
