package com.scm.scm.data.model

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
//    @ColumnInfo(name = "lastMessageFiles")var fileId : Array<Int> = arrayOf(),
    var state : MessageEntity.State = MessageEntity.State.SENDING,
    var mode : Int = 0,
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
//                    fileId = fileId ,
                    state = state ,
                    mode = mode ,
                    sendTime = sendTime,
                    sendTimeMillis = sendTime.time
                )
            }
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

}
