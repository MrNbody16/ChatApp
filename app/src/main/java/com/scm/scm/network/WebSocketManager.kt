package com.scm.scm.network

import android.content.Context
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.encryption.stringToBase64UrlSafe
import com.scm.scm.network.model.AuthInterceptor
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.Initialize.getUnsafeSslSocketFactory
import com.scm.scm.utils.Initialize.getUnsafeTrustManager
import com.scm.scm.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

class WebSocketManager(
    private val context: Context
) {

    companion object {
        private const val WS_URL =
            "wss://195.160.221.79:18000/api/ws/" // Replace with your WebSocket URL
        private const val TIMEOUT = 45L

    }

    private lateinit var webSocket: WebSocket
    private val _jwtFlow = MutableStateFlow<String?>(null)
    private val jwtFlow = _jwtFlow.asStateFlow()
    private var isRunning = false
    private val database = AppDatabase.Companion.getInstance(context)

    init {
        CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
            DataStoreActions.jwt(context).collect {
                _jwtFlow.value = it
            }
        }
    }

    suspend fun connectWebSocketWhenReady() {
        if (!isRunning) {
            jwtFlow.filterNotNull().first().let { jwt ->
                val client = OkHttpClient.Builder()
                    .connectTimeout(TIMEOUT, TimeUnit.SECONDS)
                    .readTimeout(TIMEOUT, TimeUnit.SECONDS)
                    .writeTimeout(TIMEOUT, TimeUnit.SECONDS)
                    .sslSocketFactory(
                        getUnsafeSslSocketFactory(),
                        getUnsafeTrustManager()
                    ) // SSL configuration
                    .hostnameVerifier { _, _ -> true } // Accept any hostname
                    .addInterceptor(AuthInterceptor(context))
                    .build()
                val request = Request.Builder().url(WS_URL + stringToBase64UrlSafe(jwt)).build()
                val listener = object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
                        super.onOpen(webSocket, response)
                        isRunning = true
                        println("WebSocket connected")
                    }

                    override fun onMessage(webSocket: WebSocket, text: String) {
                        super.onMessage(webSocket, text)
                        println("Web Message received: $text")
                    }

                    override fun onFailure(
                        webSocket: WebSocket,
                        t: Throwable,
                        response: Response?
                    ) {
                        super.onFailure(webSocket, t, response)
                        println("WebSocket error: ${t.toString()}")
                    }

                    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                        println("WebSocket closing: $reason")
                        super.onClosing(webSocket, code, reason)
                    }
                }
                webSocket = client.newWebSocket(request, listener)
            }
        }
    }

    private fun sendMessage(message: String) {
        webSocket?.send(message)
    }

    fun closeWebSocket() {
        Logger.i("WebSocket", "websocket ${webSocket?.close(1000, "Goodbye!")}")
    }
}