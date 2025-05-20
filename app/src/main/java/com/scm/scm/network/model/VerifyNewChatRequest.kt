package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName

data class VerifyNewChatRequest(
    @SerializedName("random")
    val random: String = "",
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("chat_id")
    val chatId: String = ""
)