package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    @SerialName("action")
    val action: String = "",
    @SerialName("ok")
    val ok: Boolean = false,
    @SerialName("status")
    val status: Int = 0,
    @SerialName("token")
    val token: String = ""
)