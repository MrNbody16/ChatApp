package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RequestNewChatResponse(
    @SerialName("chat_id")
    val chatId: String = "",
    @SerialName("message")
    val message: String = "",
    @SerialName("ok")
    val ok: Boolean = false,
    @SerialName("status")
    val status: Int = 0
)