package com.scm.scm.network.model


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ZstageRequest(
    @SerialName("number")
    var number: String = ""
)