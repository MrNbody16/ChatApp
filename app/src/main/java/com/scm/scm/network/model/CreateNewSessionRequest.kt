package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateNewSessionRequest(
    @SerialName("deviceId")
    val deviceId: String = "",
    @SerialName("platform")
    val platform: String = ""
)