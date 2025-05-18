package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SendNewMessageResponse(
    @SerialName("message")
    val message: String = "",
    @SerialName("message_id")
    val messageId: String = "",
    @SerialName("ok")
    val ok: Boolean = false,
    @SerialName("status")
    val status: Int = 0
)