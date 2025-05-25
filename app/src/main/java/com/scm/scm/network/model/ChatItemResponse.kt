package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName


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
)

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