package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class LoginRequest(
    @SerializedName("password")
    val password: String = "",
    @SerializedName("username")
    val username: String = "",
    @SerializedName("session_id")
    val sessionId: String? = null // Optional field
)