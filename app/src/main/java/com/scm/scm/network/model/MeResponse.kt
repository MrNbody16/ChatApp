package com.scm.scm.network.model


import com.google.gson.Gson
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


 open class MeModel (

    @SerialName("name")
    var name: String = "",
    @SerialName("number")
    var number: String = "",
    @SerialName("private")
    var `private`: String = "",
    @SerialName("public")
    var `public`: String = "",
    @SerialName("username")
    var username: String = "",
    @SerialName("uuid")
    var uuid: String = ""
) {
    override fun toString(): String {
       return Gson().toJson(this)
    }
 }

 class MeResponse(
    @SerialName("access")
    var access: Int = 0,
    @SerialName("ok")
    var ok: Boolean = false,
    @SerialName("status")
    var status: Int = 0,
    @SerialName("message")
    var message: String = "",
) : MeModel()