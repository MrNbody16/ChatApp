package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

data class SendNewMessageRequest(
    @SerializedName("chat_id")
    val chatId: String = "",
    @SerializedName("conetnt")
    val conetnt: MessageContent = MessageContent.TextMessage(""),
    @SerializedName("encrypted")
    val encrypted: Boolean = false,
    @SerializedName("message_type")
    val messageType: Int = 0,
    @SerializedName("reply")
    val reply: String? = ""
)