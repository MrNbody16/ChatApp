package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName

data class WsEventChatVerify(
    @SerializedName("chat_id")
    val chatId: String,
    @SerializedName("ok")
    val ok: Boolean,
//    @SerializedName("random")
//    val random: String ,
    @SerializedName("peer_id")
    val peerId : String = ""
)