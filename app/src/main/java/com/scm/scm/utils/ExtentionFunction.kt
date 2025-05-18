package com.scm.scm.utils

import android.util.Log
import com.google.gson.Gson
import com.scm.scm.network.model.ExceptionResponse
import okhttp3.ResponseBody

fun ResponseBody?.exceptionResponse(): ExceptionResponse {
    try {

        // handle jwt expiration
        val errorBodyMassage = this?.string()
        Logger.e("ContactsViewModel" , "Conversion" , Exception(errorBodyMassage?:""))
        return if (errorBodyMassage.isNullOrEmpty()) {
            ExceptionResponse(error = "No Response body", ok = false, status = -1)
        } else {
            val x = Gson()
            val y = this.string()
            Logger.i("exceptionResponse" , "Conversion : $y")
            x.fromJson(errorBodyMassage, ExceptionResponse::class.java)
        }
    } catch (e: Exception) {
        Logger.e("exceptionResponse" , "Conversion Error : ${this?.string()}" , e)
        return ExceptionResponse("N/A", false, 499)
    }
}
