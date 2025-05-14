package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ZstageResponse(
    @SerialName("ok")
    val ok: Boolean = false,
    @SerialName("public")
    val `public`: String = "",
    @SerialName("status")
    val status: Int = 0
)