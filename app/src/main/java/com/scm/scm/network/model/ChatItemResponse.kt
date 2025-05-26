package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName
import com.scm.scm.data.datasource.local.db.converters.Converters
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.sha256


data class ChatListResponse(
    @SerializedName("ok")
    val ok : Boolean ,
    @SerializedName("status")
    val status : Int ,
    @SerializedName("chats")
    val chats : List<ChatItemResponse>?
)

data class ChatItemResponse(
    @SerializedName("chat_id")
    val chatId: String,
    @SerializedName("chat_name")
    val chatName: String,
    @SerializedName("chat_type")
    val chatType: Int,
    @SerializedName("created_at")
    val createdAt: Int,
    @SerializedName("creator")
    val creator: String,
    @SerializedName("deleted_at")
    val deletedAt: Int,
    @SerializedName("description")
    val description: String,
    @SerializedName("members")
    val members: List<ChatListUsers>,
    @SerializedName("psk")
    val psk: String?=null,
    @SerializedName("status")
    val status: String // "pending|rejected|ban|accepted"
) {
    fun toChatEntity(me: MeModel): ChatEntity {
        return ChatEntity(
            chatId = this.chatId,
            type = Converters().toChatType(this.chatType),
            chatName = this.chatName,
            participants = this.members.map { it.userUuid },
            state = when (this.status) {
                "pending" -> if (this.creator == me.uuid) ChatEntity.State.PENDING else ChatEntity.State.REQUESTED
                else -> ChatEntity.State.APPROVED
            },
            creator = this.creator,
            description = this.description,
            psk = this.psk?.let {
                AES256CBC.decrypt(it, sha256("${me.username}${me.password}"))
            } ?: ""
        )
    }
}

data class ChatListUsers(
    @SerializedName("member_id")
    val userUuid : String ,
    @SerializedName("name")
    val name : String ,
    @SerializedName("public")
    val public : String ,
    @SerializedName("number")
    val number : String
)