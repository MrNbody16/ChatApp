package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class SessionListResponse(
    @SerializedName("current_page")
    val currentPage: Int,
    @SerializedName("ok")
    val ok: Boolean,
    @SerializedName("session")
    val session: List<SessionModel>,
    @SerializedName("status")
    val status: Int,
    @SerializedName("total_page")
    val totalPage: Int,
    @SerializedName("total_result")
    val totalResult: Int
)