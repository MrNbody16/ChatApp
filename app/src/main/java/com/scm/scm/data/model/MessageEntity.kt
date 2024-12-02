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
            parentColumns = ["id"],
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
    var fileId : Array<Int> = arrayOf(),
    var state : State = State.SENDING,
    var mode : Int = 0, // we have to decide the value we have encrypted and plain mode
    val sendTime : Date,
    val chatId : String ,
    val sender : String
    ) {
   enum class Type {
       TEXT , PHOTO , MUSIC , FILE , VIDEO , VOICE
   }
    enum class State {
        SENDING , SENT , RECEIVE , SEEN , EDITED
    }
}
