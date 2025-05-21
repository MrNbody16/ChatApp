package com.scm.scm.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    var userId : Int = 0,
    var userUuid : String = "",
    val scmNumber: String = "",
    var name: String = "",
    var username: String = "",
    val publicKey: String = "",
    var isContacted : ContactStates = ContactStates.UNKNOWN,
    var status : String = "Last Seen Recently"
) {

    enum class ContactStates(val value : Int) {
        CONTACTED(1) , PENDING(0) , UNKNOWN(-1) , SELF(-2), BLOCKED(2)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UserEntity) return false
        return  scmNumber == other.scmNumber &&
                name == other.name &&
                username == other.username &&
                publicKey == other.publicKey &&
                isContacted.value == other.isContacted.value &&
                status == other.status &&
                userUuid == other.userUuid
    }


    override fun hashCode(): Int {
        var result = userId
        result = 31 * result + userUuid.hashCode()
        result = 31 * result + scmNumber.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + username.hashCode()
        result = 31 * result + publicKey.hashCode()
        result = 31 * result + isContacted.hashCode()
        result = 31 * result + status.hashCode()
        return result
    }


}
