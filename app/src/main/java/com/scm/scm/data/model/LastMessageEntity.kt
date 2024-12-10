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
class LastMessageEntity (
    @ColumnInfo(index = true , name = "last_msg_chat_id") @PrimaryKey(autoGenerate = false) var chatId : String,
    @ColumnInfo(name = "last_msg_id")var id : Int = 0,
    var messageId : String = "",
    var messageEntityType : MessageEntity.Type,
    var content : String,
    var fileId : Array<Int>,
    var state : MessageEntity.State,
    var mode : Int,
    var sendTime : Date,
    var sendTimeMillis : Long
){
    companion object {
        fun convert(messageEntity : MessageEntity) : LastMessageEntity {
            with(messageEntity) {
                return LastMessageEntity(
                    chatId = chatId ,
                    messageId = messageId ,
                    messageEntityType = messageType ,
                    content = content ,
                    fileId = fileId ,
                    state = state ,
                    mode = mode ,
                    sendTime = sendTime,
                    sendTimeMillis = sendTime.time
                )
            }
        }
    }
}
