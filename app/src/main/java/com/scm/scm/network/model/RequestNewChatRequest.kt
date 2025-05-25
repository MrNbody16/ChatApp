package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class RequestNewChatRequest(
    @SerializedName("number")
    var number: String = "",
    @SerializedName("psk")
    var random: String = ""
)