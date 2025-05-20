package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class NewMessageRequest(
    @SerializedName("caption")
    val caption: MessageType,
    @SerializedName("file_id")
    val fileId: String = "",
    @SerializedName("text")
    val text: String = ""
)