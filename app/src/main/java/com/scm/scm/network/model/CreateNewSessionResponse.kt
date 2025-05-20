package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class CreateNewSessionResponse(
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("session_id")
    val sessionId: String = "",
    @SerializedName("status")
    val status: Int = 0
)