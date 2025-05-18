package com.scm.scm.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    var userId : Int = 0,
    val scmNumber: String,
    var name: String,
    var username: String,
    val publicKey: String,
    var isContacted : ContactStates = ContactStates.UNKNOWN,
    var status : String = "Last Seen Recently"
) {
    enum class ContactStates(val value : Int) {
        CONTACTED(1) , PENDING(0) , UNKNOWN(-1) , SELF(-2), BLOCKED(2)
    }
}
