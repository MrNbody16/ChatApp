package com.scm.scm.utils

import android.util.Log
import com.google.gson.Gson
import com.scm.scm.network.model.ExceptionResponse
import okhttp3.ResponseBody

fun ResponseBody?.exceptionResponse(): ExceptionResponse {
    try {
        val errorBodyMassage = this?.string()
        Log.i("errorUtil", errorBodyMassage!!)
        return if (errorBodyMassage.isNullOrEmpty()) {
            ExceptionResponse(error = "No Response body", ok = false, status = -1)
        } else {
            val x = Gson()
            val y = this?.string()!!
            x.fromJson(errorBodyMassage, ExceptionResponse::class.java)
        }
    } catch (e: Exception) {
//        Log.i("exeptio" , toString().0)
//        Log.e(MainViewModel.TAG, e.toString())
//        Log.e(MainViewModel.TAG, this?.string() ?: "")
        return ExceptionResponse("dfgjgl", false, 499)
    }
}
