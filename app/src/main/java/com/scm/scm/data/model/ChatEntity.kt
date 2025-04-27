package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @ColumnInfo(name = "chat_id")var id: Int = 0,
    @PrimaryKey(autoGenerate = false) @ColumnInfo(index = true) var chatId: String = "",
    var type: Type = Type.PEER,
    var chatName: String = "",
//    var imageFileId : Int? = null,
    // the list of user uuids
    var participantUUIDs: List<String> = emptyList<String>(), // we add the main user to participants
    //remove this and update state to cleared_history
    // remove
    var isCleared: Boolean = false  ,
    var state : State = State.REQUESTED,
    // add this creator : String (uuid)
    // description
    // ignore
    @Ignore var participant: List<UserEntity> = emptyList<UserEntity>(),
) {
    enum class Type(val value : Int) {
        PEER(0), GP(1), CHAN(2), BOT(3)
    }

    enum class State(val value : Int) {
        REQUESTED(0) , APPROVED(1) , CLEARED_HISTORY(2)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if( other !is ChatEntity) return false
        return chatId == other.chatId &&
                chatName == other.chatName &&
                isCleared == other.isCleared
    }

}



