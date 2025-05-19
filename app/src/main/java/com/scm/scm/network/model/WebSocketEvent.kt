package com.scm.scm.network.model

import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

data class WebSocketEvent(
    @SerializedName("update_id")
    val updateId: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("update_type")
    val updateType: String,

    @SerializedName("date")
    val date: Long,

    @SerializedName("content")
    val content: JsonObject
)
