package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RequestRequest(
    @SerialName("number")
    val number: String = "",
    @SerialName("random")
    val random: String = ""
)