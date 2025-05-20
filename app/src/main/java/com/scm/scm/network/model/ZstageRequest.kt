package com.scm.scm.network.model

import com.google.gson.annotations.SerializedName


data class ZstageRequest(
    @SerializedName("number")
    var number: String = ""
)