package com.scm.scm.network

import android.util.Log
import com.scm.scm.network.model.ActivateRequest
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.network.model.LoginResponse
import com.scm.scm.utils.exceptionResponse
import retrofit2.Response

class ScmRepository(
    private val apiService: ApiService
) {

    suspend fun login(loginRequest: LoginRequest){
        val response = apiService.login(loginRequest)
        if(response.isSuccessful){
            Log.i("login" , response.body().toString())
        }else{

            Log.i("login" , response.errorBody()?.exceptionResponse().toString())
        }
    }

    suspend fun activate(activateRequest: ActivateRequest){
        val response = apiService.activate(activateRequest)
        if(response.isSuccessful){
            Log.i("login" , response.body().toString())
        }else{

            Log.i("login" , response.errorBody()?.exceptionResponse().toString())
        }
    }
    suspend fun getMe(){
        val response = apiService.getUserData()
        if(response.isSuccessful){
            Log.i("login" , response.body().toString())
        }else{

            Log.i("login" , response.errorBody()?.exceptionResponse().toString())
        }
    }


}