package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SessionListResponse(
    @SerialName("current_page")
    val currentPage: Int,
    @SerialName("ok")
    val ok: Boolean,
    @SerialName("session")
    val session: List<SessionModel>,
    @SerialName("status")
    val status: Int,
    @SerialName("total_page")
    val totalPage: Int,
    @SerialName("total_result")
    val totalResult: Int
)