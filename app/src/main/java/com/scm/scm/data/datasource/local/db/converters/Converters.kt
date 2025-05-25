package com.scm.scm.data.datasource.local.db.converters

import androidx.room.TypeConverter
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.utils.Logger
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class Converters {

    private val dateFormat by lazy(mode = LazyThreadSafetyMode.SYNCHRONIZED) {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }  // Define the date format

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return value?.joinToString(",") ?: ""
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        return value?.split(",")?.map { it.trim() }?.toList() ?: emptyList()
    }

    @TypeConverter
    fun fromIntList(value: List<Int>?): String {
        return value?.joinToString(",") ?: ""
    }

    @TypeConverter
    fun toIntList(value: String?): List<Int> {
        return value?.split(",")?.map { it.trim() }?.toList() as List<Int>
    }

    @TypeConverter
    fun fromArrayInt(value : Array<Int> ? ) : String {
        return if (value.isNullOrEmpty()) {
            ""
        } else
            value.joinToString(",")
    }

    @TypeConverter
    fun toArrayInt(value : String?): Array<Int> {
        return if (value.isNullOrEmpty()) {
            emptyArray()
        } else
            value.split(",").map { it.trim().toInt() }.toTypedArray()
    }


    @TypeConverter
    fun fromDate(value: Date?): String {
        return value?.let { dateFormat.format(it) } ?: ""
    }

    @TypeConverter
    fun toDate(value: String?): Date {
        return if (!value.isNullOrEmpty()) {
            try {
                dateFormat.parse(value) ?: defaultDate()
            } catch (e: Exception) {
                Logger.e("Converter", "cannot convert date", e)
                defaultDate()
            }
        } else
            defaultDate()
    }

    @TypeConverter
    fun fromChatType(value: ChatEntity.Type): Int = value.value

    @TypeConverter
    fun toChatType(value: Int) = when (value) {
        0 -> ChatEntity.Type.PEER
        1 -> ChatEntity.Type.GP
        2 -> ChatEntity.Type.CHAN
        else -> ChatEntity.Type.BOT
    } as ChatEntity.Type

    @TypeConverter
    fun fromMessageType(value: MessageEntity.Type): Int = value.value

    @TypeConverter
    fun toMessageType(value: Int) = when (value) {
        0 -> MessageEntity.Type.TEXT
        1 -> MessageEntity.Type.PHOTO
        2 -> MessageEntity.Type.MUSIC
        3 -> MessageEntity.Type.FILE
        4 -> MessageEntity.Type.VIDEO
        else -> MessageEntity.Type.VOICE
    } as MessageEntity.Type



    @TypeConverter
    fun fromMessageState(value: MessageEntity.State) = value.value

    @TypeConverter
    fun toMessageState(value: Int) = when (value) {
        0 -> MessageEntity.State.SENDING
        1 -> MessageEntity.State.SENT
        2 -> MessageEntity.State.RECEIVE
        3 -> MessageEntity.State.SEEN
        else -> MessageEntity.State.EDITED
    } as MessageEntity.State

    private fun defaultDate() = Date(0)



    @TypeConverter
    fun fromFilePurpose(value : FileItemEntity.Purpose) = value.value

    @TypeConverter
    fun toFilePurpose(value : Int) = when(value) {
        0 -> FileItemEntity.Purpose.PROFILE
        1 -> FileItemEntity.Purpose.CHAT
        2 -> FileItemEntity.Purpose.CHAT_MESSAGES
        else -> FileItemEntity.Purpose.OTHER
    } as FileItemEntity.Purpose


    @TypeConverter
    fun fromBitMapPurpose(value : BitMapSpecsEntity.Purpose) = value.value

    @TypeConverter
    fun toBitMapPurpose(value : Int) = when(value) {
        0 -> BitMapSpecsEntity.Purpose.PROFILE
        else -> BitMapSpecsEntity.Purpose.OTHER
    } as BitMapSpecsEntity.Purpose

    @TypeConverter
    fun fromChatState(value : ChatEntity.State) = value.value


    @TypeConverter
    fun toChatState(value : Int) = when(value) {
        0 -> ChatEntity.State.REQUESTED
        1 -> ChatEntity.State.APPROVED
        3 -> ChatEntity.State.PENDING
        else -> ChatEntity.State.CLEARED_HISTORY
    } as ChatEntity.State


    @TypeConverter
    fun fromContactState(value : UserEntity.ContactStates) = value.value

    @TypeConverter
    fun toContactState(value : Int) = when(value) {
        0  -> UserEntity.ContactStates.PENDING
        1 -> UserEntity.ContactStates.CONTACTED
        2 -> UserEntity.ContactStates.BLOCKED
        else -> UserEntity.ContactStates.UNKNOWN
    } as UserEntity.ContactStates

}