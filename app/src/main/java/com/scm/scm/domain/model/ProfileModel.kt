package com.scm.scm.domain.model

import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.utils.generateColoredBitmap

data class ProfileModel(
    var file : FileItemEntity?= null,
    var bitSpecs : BitMapSpecsEntity? = null
)
