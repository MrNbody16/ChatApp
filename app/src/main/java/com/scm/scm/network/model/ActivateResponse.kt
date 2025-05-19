package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class ActivateResponse(
    @SerializedName("number")
    val number: String = "",
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("session_id")
    val sessionId: String = "",
    @SerializedName("status")
    val status: Int = 0,
    @SerializedName("uuid")
    val uuid: String = ""
)