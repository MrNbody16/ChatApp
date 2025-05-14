package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class verifyRequest(
    @SerialName("number")
    val number: String = "",
    @SerialName("ok")
    val ok: Boolean = false,
    @SerialName("random")
    val random: String = ""
)