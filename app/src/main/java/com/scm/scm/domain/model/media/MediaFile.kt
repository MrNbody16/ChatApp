package com.scm.scm.domain.model.media

import android.graphics.Bitmap
import android.net.Uri

data class MediaFile(
    val uri : Uri ,
    val name : String ,
    val type : MediaTypes ,
    var duration : Int = 0 ,
    var thumbNail : Bitmap? = null
)
