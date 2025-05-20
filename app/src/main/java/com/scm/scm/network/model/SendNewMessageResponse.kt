package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class SendNewMessageResponse(
    @SerializedName("message")
    val message: String = "",
    @SerializedName("message_id")
    val messageId: String = "",
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("status")
    val status: Int = 0
)