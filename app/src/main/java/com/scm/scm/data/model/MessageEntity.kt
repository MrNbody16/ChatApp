package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "messages" ,
    foreignKeys = [
        ForeignKey(
            entity = ChatEntity::class ,
            parentColumns = ["chatId"],
            childColumns = ["chatId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
class MessageEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(index = true) val id : Int,
    var messageId : String = "",
    val messageType : Type = Type.TEXT,
    var content : String,
    @ColumnInfo(name = "messageFiles") var fileId : Array<Int> = arrayOf(),
    var state : State = State.SENDING,
    var mode : Int = 0, // we have to decide the value we have encrypted and plain mode
    val sendTime : Date,
    val sendTimeInMillis : Long,
    @ColumnInfo(index = true)val chatId : String ,
    val sender : String
    ) {
   enum class Type(val value : Int) {
       TEXT(0) , PHOTO (1), MUSIC(2) , FILE(3) , VIDEO(4) , VOICE(5)
   }
    enum class State(val value : Int) {
        SENDING(0) , SENT(1) , RECEIVE(2) , SEEN (3), EDITED(4)
    }
}
