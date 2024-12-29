package com.scm.scm.domain.model

import androidx.room.Embedded
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.UserEntity

data class UiUserModel(
    @Embedded val user : UserEntity ,
    @Embedded val profileFile : FileItemEntity? = null
)
