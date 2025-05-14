package com.scm.scm.network.model

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("Authorization" , "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJleHAiOjE3NDc0NzA0MzksInJvbGUiOjAsInVzZXJuYW1lIjoiaGkiLCJ1dWlkIjoiYjZhMDBkOGQtMDM0MS00ZTcyLWE1NTgtNzJlODUzNzE4YjU2In0.hVCG0wztItoV4LD68htjvee7EeR54K1edrfEEvRP534")
            .build()
        return chain.proceed(request)
    }
}