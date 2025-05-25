package com.scm.scm.network

import android.content.Context
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(context: Context) : Interceptor {

    private val _jwtFlow = MutableStateFlow<String?>(null)
    private val jwtFlow = _jwtFlow.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
            DataStoreActions.jwt(context).collect {
                _jwtFlow.value = it
            }
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder() //jwtFlow.value?:""
            .addHeader("Authorization", "Bearer ${
                runBlocking {
                    withTimeoutOrNull(2000) { 
                        jwtFlow.firstOrNull()?:""
                    }
                }
            }")
            .build()
        return chain.proceed(request)
    }
}