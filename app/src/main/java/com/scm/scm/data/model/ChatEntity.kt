package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    val id: Int,
    @PrimaryKey(autoGenerate = false) @ColumnInfo(index = true) val chatId: String,
    val type: Types,
    var chatName: String,
    var imageFileId : Int,
    // the list of user uuids
    var participantUUIDs: List<String>,
    // ignore
    @Ignore var participant: List<UserEntity>,
) {
    enum class Types {
        PEER, GP, CHAN, BOT
    }
}

