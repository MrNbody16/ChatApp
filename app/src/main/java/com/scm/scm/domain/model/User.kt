package com.scm.scm.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    var id : Int,
    val uuid: String,
    var name: String,
    var username: String,
    val publicKey: String,
    val scmNumber: String ,
    var profilePicFileId : Int ,
    var isContacted : Boolean = true
)
