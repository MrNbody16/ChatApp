package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    @SerialName("password")
    val password: String = "",
    @SerialName("username")
    val username: String = "",
    @SerialName("sessionId")
    val sessionId: String? = null // Optional field
)