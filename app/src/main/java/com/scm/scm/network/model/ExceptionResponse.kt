package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class ExceptionResponse (
    @SerializedName("error")
    val error: String ,
    @SerializedName("ok")
    val ok: Boolean ,
    @SerializedName("status")
    val status: Int
): Exception()
