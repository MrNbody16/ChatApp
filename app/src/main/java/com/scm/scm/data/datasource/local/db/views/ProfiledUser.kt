package com.scm.scm.data.datasource.local.db.views

import androidx.room.DatabaseView
import androidx.room.Embedded
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.UserEntity

@DatabaseView(
    """
        SELECT  u.* , f.* 
        FROM users AS u 
        LEFT JOIN files AS f 
        ON u.scmNumber = f.fRelatedId
    """
)
data class ProfiledUser(
    @Embedded var user : UserEntity ,
    @Embedded var profileFile : FileItemEntity? = null ,
    @Embedded var profileBitmapColor : BitMapSpecsEntity? = null
) {
    /*override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ProfiledUser) return false
        return user.equals(other.user) &&
                if (profileFile != null && other.profileBitmapColor != null) {
                    profileFile == other.profileFile
                } else {
                    false
                } &&
                if (profileBitmapColor != null && other.profileBitmapColor != null) {
                    profileBitmapColor == other.profileBitmapColor
                } else {
                    false
                }
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + user.hashCode()
        result = 31 * result + (profileFile?.hashCode() ?: 0)
        result = 31 * result + (profileBitmapColor?.hashCode() ?: 0)
        return result
    }*/

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProfiledUser

        if (user != other.user) return false
        if (profileFile != other.profileFile) return false
        if (profileBitmapColor != other.profileBitmapColor) return false

        return true
    }

    override fun hashCode(): Int {
        var result = user.hashCode()
        result = 31 * result + (profileFile?.hashCode() ?: 0)
        result = 31 * result + (profileBitmapColor?.hashCode() ?: 0)
        return result
    }
}
