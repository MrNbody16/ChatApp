package com.scm.scm.domain.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class Chat(
    @PrimaryKey(autoGenerate = true) val id : Int ,
    val chatId : String ,
    val type : Types ,
    var chatName : String ,
    var participantUUIDs : List<String> ,
    @Ignore var participant : List<User> ,
) {
    enum class Types {
        PEER , GP , CHAN , BOT
    }
}

