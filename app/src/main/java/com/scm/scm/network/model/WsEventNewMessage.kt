package com.scm.scm.network.model


import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.utils.Logger
import java.util.Date

data class WsEventNewMessage(
    @SerializedName("author")
    val author: String,
    @SerializedName("chat_id")
    val chatId: String,
    @SerializedName("content")
    val content: JsonObject,
    @SerializedName("created_at")
    val createdAt: Long,
    @SerializedName("deleted_at")
    val deletedAt: Int,
    @SerializedName("editet_at")
    val editetAt: Int,
    @SerializedName("encrypted")
    val encrypted: Boolean,
    @SerializedName("message_id")
    val messageId: String,
    @SerializedName("message_type")
    val messageType: Int,
    @SerializedName("reply")
    val reply: String?=null,
    @SerializedName("status")
    val status: Int
) {
    fun toMessageEntity(chat: ChatEntity, gson: Gson): MessageEntity? {
        val content = gson.fromJson(
            this.content,
            when (this.messageType) {
                0 -> MessageContent.TextMessage::class.java
                1 -> MessageContent.Photo::class.java
                2 -> MessageContent.Voice::class.java
                3 -> MessageContent.Music::class.java
                4 -> MessageContent.Video::class.java
                5 -> MessageContent.File::class.java
                6 -> MessageContent.Call::class.java
                else -> {
                    Logger.e("MainViewModel", this.content.toString(), Exception("Unknown messageType"))
                    return null
                }
            }
        )

        val decryptedContent = try {
            when (content) {
                is MessageContent.TextMessage -> AES256CBC.decrypt(content.text, chat.psk)
                is MessageContent.Photo -> AES256CBC.decrypt(content.text, chat.psk)
                else -> "Unsupported"
            }
        } catch (e: Exception) {
            Logger.e("Decrypt", "Failed to decrypt", e)
            "Decryption failed"
        }

        return MessageEntity(
            messageId = this.messageId,
            messageType = MessageEntity.Type.values().getOrNull(this.messageType) ?: MessageEntity.Type.TEXT,
            content = decryptedContent,
            state = MessageEntity.State.RECEIVE,
            mode = this.encrypted,
            sendTime = Date(this.createdAt * 1000),
            sendTimeInMillis = this.createdAt.toLong(),
            chatId = this.chatId,
            sender = this.author,
            repliedToMessageId = this.reply,
            localMessageId = "",
        )
    }
}