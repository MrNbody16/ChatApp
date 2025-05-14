package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ActivateRequest(
    @SerialName("deviceId")
    val deviceId: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("password")
    val password: String = "",
    @SerialName("platform")
    val platform: String = "",
    @SerialName("private")
    val `private`: String = "",
    @SerialName("public")
    val `public`: String = ""
)