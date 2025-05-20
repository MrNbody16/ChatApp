package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class LoginResponse(
    @SerializedName("action")
    val action: String = "",
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("status")
    val status: Int = 0,
    @SerializedName("token")
    val token: String = ""
)