package com.scm.scm.network.model


import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

data class WsEventNewMessage(
    @SerializedName("author")
    val author: String,
    @SerializedName("chat_id")
    val chatId: String,
    @SerializedName("content")
    val content: JsonObject,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("deleted_at")
    val deletedAt: Int,
    @SerializedName("editet_at")
    val editetAt: Int,
    @SerializedName("encrypted")
    val encrypted: Boolean,
    @SerializedName("message_id")
    val messageId: String,
    @SerializedName("message_type")
    val messageType: Int,
    @SerializedName("reply")
    val reply: String?=null,
    @SerializedName("status")
    val status: Int
)