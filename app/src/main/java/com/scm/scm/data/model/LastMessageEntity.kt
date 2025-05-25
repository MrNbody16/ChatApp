package com.scm.scm.data.model

import android.icu.util.Calendar
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date


@Entity(
    tableName = "last_messages" ,
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class ,
            parentColumns = ["chatId"],
            childColumns = ["last_msg_chat_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class LastMessageEntity (
    @ColumnInfo(index = true , name = "last_msg_chat_id") @PrimaryKey(autoGenerate = false) var chatId : String = "",
    @ColumnInfo(name = "last_msg_id")var id : Int = 0,
    var messageId : String = "",
    var messageEntityType : MessageEntity.Type = MessageEntity.Type.TEXT,
    var content : String = "",
    var state : MessageEntity.State = MessageEntity.State.SENDING,
    var mode : Boolean = true,
    var sender : String = "",
    var sendTime : Date = Date(),
    var sendTimeMillis : Long = sendTime.time
){
    companion object {
        fun convert(messageEntity : MessageEntity) : LastMessageEntity {
            with(messageEntity) {
                return LastMessageEntity(
                    chatId = chatId ,
                    messageId = messageId ,
                    messageEntityType = messageType ,
                    content = content ,
                    state = state ,
                    mode = mode ,
                    sendTime = sendTime,
                    sendTimeMillis = sendTime.time ,
                    sender = sender
                )
            }
        }

        fun chatRequestMessage(chatId : String , pending : Boolean , pendingName : String , sender : String) : LastMessageEntity {
            return LastMessageEntity(
                chatId = chatId ,
                messageId = "" ,
                messageEntityType = MessageEntity.Type.TEXT ,
                content = if(pending) "Your request chat has been sent to $pendingName" else "New chat request from $pendingName" ,
                state = if(pending) MessageEntity.State.SEEN else MessageEntity.State.RECEIVE ,
                mode = false ,
                sendTime = Calendar.getInstance().time,
                sendTimeMillis = Calendar.getInstance().time.time ,
                sender = sender
            )
        }

    }

    override fun equals(other: Any?): Boolean {
        if (this === other ) return true
        if (other !is LastMessageEntity) return false
        return chatId == other.chatId &&
                messageId == other.messageId &&
                content == other.content &&
                state == other.state
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + mode.hashCode()
        result = 31 * result + sendTimeMillis.hashCode()
        result = 31 * result + chatId.hashCode()
        result = 31 * result + messageId.hashCode()
        result = 31 * result + messageEntityType.hashCode()
        result = 31 * result + content.hashCode()
        result = 31 * result + state.hashCode()
        result = 31 * result + sender.hashCode()
        result = 31 * result + sendTime.hashCode()
        return result
    }


}
