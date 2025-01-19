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
        ON u.userUuid = f.fRelatedId
        WHERE f.fPurpose = 0
    """
)
data class ProfiledUser(
    @Embedded var user : UserEntity ,
    @Embedded var profileFile : FileItemEntity? = null ,
    @Embedded var profileBitmapColor : BitMapSpecsEntity? = null
) {
    override fun equals(other: Any?): Boolean {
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
    }
}
