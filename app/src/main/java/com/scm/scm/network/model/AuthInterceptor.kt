package com.scm.scm.network.model

import android.content.Context
import com.scm.scm.utils.DataStoreActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(context: Context) : Interceptor {

    private var _jwt: String? = ""

    init {
        CoroutineScope(Dispatchers.IO).launch {
            DataStoreActions.jwt(context).collect {
                _jwt = it
            }
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer $_jwt")
            .build()
        return chain.proceed(request)
    }
}