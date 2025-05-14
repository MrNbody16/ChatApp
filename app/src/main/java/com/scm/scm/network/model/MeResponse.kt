package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MeResponse(
    @SerialName("access")
    val access: Int = 0,
    @SerialName("message")
    val message: String = "",
    @SerialName("name")
    val name: String = "",
    @SerialName("number")
    val number: String = "",
    @SerialName("ok")
    val ok: Boolean = false,
    @SerialName("private")
    val `private`: String = "",
    @SerialName("public")
    val `public`: String = "",
    @SerialName("status")
    val status: Int = 0,
    @SerialName("username")
    val username: String = "",
    @SerialName("uuid")
    val uuid: String = ""
)