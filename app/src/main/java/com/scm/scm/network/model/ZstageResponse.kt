package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class ZstageResponse(
    @SerializedName("ok")
    val ok: Boolean = false,
    @SerializedName("public")
    val `public`: String = "",
    @SerializedName("status")
    val status: Int = 0
)