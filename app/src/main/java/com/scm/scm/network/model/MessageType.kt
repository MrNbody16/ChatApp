package com.scm.scm.network.model

enum class MessageType(val type: Int) {
    TEXT(0),
    PHOTO(1),
    VOICE(2),
    MUSIC(3),
    VIDEO(4),
    FILE(5),
    CALL(6),

}