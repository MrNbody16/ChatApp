package com.scm.scm.network.model

import android.content.Context
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
        Logger.i("/me" , "${jwtFlow.value}")
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer ${jwtFlow.value?:""}")
            .build()
        return chain.proceed(request)
    }
}