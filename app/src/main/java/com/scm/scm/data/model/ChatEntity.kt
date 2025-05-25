package com.scm.scm.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.scm.scm.network.model.MeModel

@Entity(tableName = "chats")
data class ChatEntity(
    @ColumnInfo(name = "chat_id")var id: Int = 0,
    @PrimaryKey(autoGenerate = false) @ColumnInfo(index = true) var chatId: String = "",
    var type: Type = Type.PEER,
    var chatName: String = "",
    var participants: List<String> = emptyList<String>(), // main user and the other users scm numbers
    // remove
    var isCleared: Boolean = false,
    var state : State = State.REQUESTED,
    var creator : String = "", // scm number of the creator
    var description : String = "",
    var psk : String = "",
) {

    companion object {
        fun List<UserEntity>.getPeer(me : MeModel , type : ChatEntity.Type = ChatEntity.Type.PEER) : UserEntity? {
            return if(type == ChatEntity.Type.PEER) {
                for (entity in this) {
                    if(entity.userUuid != me.uuid)
                        return entity
                }
                null
            } else null
        }
    }

    @Ignore var participant: List<UserEntity> = emptyList<UserEntity>()


    enum class Type(val value : Int) {
        PEER(0), GP(1), CHAN(2), BOT(3)
    }

    enum class State(val value : Int) {
        REQUESTED(0) , PENDING(3) , APPROVED(1) , CLEARED_HISTORY(2)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if( other !is ChatEntity) return false
        return chatId == other.chatId &&
                chatName == other.chatName &&
                isCleared == other.isCleared &&
                state.value == other.state.value &&
                psk == other.psk &&
                description == other.description &&
                isCleared == other.isCleared
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + isCleared.hashCode()
        result = 31 * result + chatId.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + chatName.hashCode()
        result = 31 * result + participants.hashCode()
        result = 31 * result + state.hashCode()
        result = 31 * result + creator.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + psk.hashCode()
        return result
    }


}



