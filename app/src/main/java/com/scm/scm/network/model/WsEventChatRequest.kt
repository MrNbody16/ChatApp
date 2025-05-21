package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName

data class WsEventChatRequest(
    @SerializedName("chat_id")
    val chatId: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("number")
    val number: String,
    @SerializedName("public")
    val `public`: String,
    @SerializedName("random")
    val random: String ,
    @SerializedName("peer_id")
    val peerId : String = ""
)