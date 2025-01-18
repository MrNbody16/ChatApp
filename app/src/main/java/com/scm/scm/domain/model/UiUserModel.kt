package com.scm.scm.domain.model

import androidx.room.Embedded
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.UserEntity

data class UiUserModel(
    @Embedded val user: UserEntity,
    @Embedded val profileFile: FileItemEntity? = null,
    @Embedded var profileBitmapColor: BitMapSpecsEntity? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is UiUserModel) return false
        return user.equals(other.user) &&
                if (profileFile != null && other.profileFile != null) {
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
}
