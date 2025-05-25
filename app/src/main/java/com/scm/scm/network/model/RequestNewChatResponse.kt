package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class RequestNewChatResponse(
    @SerializedName("chat_id")
    val chatId: String = "",
    @SerializedName("peer_id")
    val peerId : String ,
    @SerializedName("message")
    val message: String = "",
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("status")
    val status: Int = 0
)