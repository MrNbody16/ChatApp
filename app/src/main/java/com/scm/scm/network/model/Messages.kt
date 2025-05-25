package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class MessagesRequest(
    @SerializedName("chat_id")
    val chatId : String
)

data class MessagesResponse(
    @SerializedName("ok")
    val ok : Boolean,
    @SerializedName("status")
    val status : Int ,
    @SerializedName("messages")
    val messages : List<WsEventNewMessage>?
)