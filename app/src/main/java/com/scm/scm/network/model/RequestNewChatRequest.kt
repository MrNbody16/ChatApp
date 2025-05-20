package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class RequestNewChatRequest(
    @SerializedName("number")
    var number: String = "",
    @SerializedName("random")
    var random: String = ""
)