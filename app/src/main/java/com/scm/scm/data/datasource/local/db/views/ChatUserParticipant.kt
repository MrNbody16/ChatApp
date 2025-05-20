package com.scm.scm.data.datasource.local.db.views

import androidx.room.DatabaseView
import androidx.room.Embedded
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.UserEntity

@DatabaseView("""
    SELECT * FROM chats AS c 
""")
data class ChatUserParticipant(
    @Embedded var chat : ChatEntity = ChatEntity(),
    @Embedded var user : UserEntity = UserEntity(),
)
