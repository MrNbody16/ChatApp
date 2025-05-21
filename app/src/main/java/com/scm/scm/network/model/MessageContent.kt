package com.scm.scm.network.model


import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


sealed class MessageContent(){
    data class TextMessage(
        @SerializedName("text")
        val text: String = ""
    ) : MessageContent()
    data class Photo(
        @SerializedName("text")
        val text : String = "" ,
        @SerializedName("caption")
        val caption : String = "" ,
        @SerializedName("file_id")
        val fileUuid : String = ""
    ) : MessageContent()
}
