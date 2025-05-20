package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName

data class VerifyNewChatRequest(
    @SerializedName("number")
    val number: String = "",
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("random")
    val random: String = ""
)