package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ActivateResponse(
    @SerialName("number")
    val number: String = "",
    @SerialName("ok")
    val ok: Boolean = false,
    @SerialName("session_id")
    val sessionId: String = "",
    @SerialName("status")
    val status: Int = 0,
    @SerialName("uuid")
    val uuid: String = ""
)