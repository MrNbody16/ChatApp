package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class CreateNewSessionRequest(
    @SerializedName("deviceId")
    val deviceId: String = "",
    @SerializedName("platform")
    val platform: String = ""
)