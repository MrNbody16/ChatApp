package com.scm.scm.network.model


import com.google.gson.Gson
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient


open class MeModel(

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
    var uuid: String = "",
) {
    override fun toString(): String {
        return Gson().toJson(this)
    }

    @Transient
    var password: String = ""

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
) : MeModel() {
    fun copy(
        name: String = this.name,
        number: String = this.number,
        `private`: String = this.`private`,
        `public`: String = this.`public`,
        username: String = this.username,
        uuid: String = this.uuid,
        password: String = this.password,
        access: Int = this.access,
        ok: Boolean = this.ok,
        status: Int = this.status,
        message: String = this.message
    ) : MeResponse {
        return MeResponse(
            access = access,
            ok = ok,
            status = status,
            message = message
        ).also {
            it.name = name
            it.number = number
            it.`private` = `private`
            it.`public` = `public`
            it.username = username
            it.uuid = uuid
            it.password = password
        }
    }
}