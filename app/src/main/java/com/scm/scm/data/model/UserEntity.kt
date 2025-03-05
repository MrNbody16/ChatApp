package com.scm.scm.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    var userId : Int = 0,
    val userUuid: String,
    var name: String,
    var username: String,
    val publicKey: String,
    val scmNumber: String ,
//    var profilePicFileId : Int ? = null,
    var isContacted : Boolean = true ,
    var status : String = "Last Seen Recently"
)
