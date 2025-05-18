package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RequestNewChatRequest(
    @SerialName("number")
    var number: String = "",
    @SerialName("random")
    var random: String = ""
)