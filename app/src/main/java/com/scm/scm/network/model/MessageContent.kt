package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


sealed class MessageContent(){
    data class TextMessage(
        @SerializedName("text")
        val text: String = ""
    ) : MessageContent()
}
