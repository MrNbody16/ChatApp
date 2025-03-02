package com.scm.scm.domain.model.shared

import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity

data class SharedProfileKey(
    var file : FileItemEntity?= null,
    var bitSpecs : BitMapSpecsEntity? = null ,
    var name : String
)
