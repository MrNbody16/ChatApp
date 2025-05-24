package com.scm.scm.network.model


import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


sealed class MessageContent(){
    data class TextMessage(
        @SerializedName("text")
        val text: String = ""
    ) : MessageContent() { override fun toString(): String = Gson().toJson(this) }
    data class Photo(
        @SerializedName("text")
        val text : String = "" ,
        @SerializedName("caption")
        val caption : String = "" ,
        @SerializedName("file_id")
        val fileUuid : String = ""
    ) : MessageContent() { override fun toString(): String = Gson().toJson(this) }
    class Voice() : MessageContent()
    class Music () : MessageContent()
    class Video() : MessageContent()
    class File() : MessageContent()
    class Call() : MessageContent()
    class Error() : MessageContent()
}
