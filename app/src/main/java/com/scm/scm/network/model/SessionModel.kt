package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SessionModel(
    @SerialName("address")
    val address: String,
    @SerialName("created_at")
    val createdAt: Int,
    @SerialName("deleted_at")
    val deletedAt: Int,
    @SerialName("deviceid")
    val deviceid: String,
    @SerialName("last_connection")
    val lastConnection: Int,
    @SerialName("online")
    val online: Boolean,
    @SerialName("platform")
    val platform: String,
    @SerialName("sessionid")
    val sessionid: String
)