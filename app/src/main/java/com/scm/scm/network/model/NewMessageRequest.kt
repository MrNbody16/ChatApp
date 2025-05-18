package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NewMessageRequest(
    @SerialName("caption")
    val caption: MessageType,
    @SerialName("file_id")
    val fileId: String = "",
    @SerialName("text")
    val text: String = ""
)