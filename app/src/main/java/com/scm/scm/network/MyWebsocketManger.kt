package com.scm.scm.network

import android.content.Context
import com.scm.scm.encryption.stringToBase64UrlSafe
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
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

class MyWebsocketManger(private val context: Context) {

    companion object {
        private const val WS_URL = "wss://195.160.221.79:18000/api/ws/" // Replace with your WebSocket URL
    }

    lateinit var webSocket : WebSocket
    private val _jwtFlow = MutableStateFlow<String?>(null)
    private val jwtFlow = _jwtFlow.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
            DataStoreActions.jwt(context).collect {
                _jwtFlow.value = it
            }
        }
    }

    /*fun connectWebSocket() {


//        val client = OkHttpClient()
        Initialize.provide(context)
        val client = Initialize.okHttpClient
        val x = WS_URL + stringToBase64UrlSafe(jwtFlow.value?:"")
        println("Web  url is : $x")
        val request = Request.Builder().url(x).build()
        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                super.onOpen(webSocket, response)
                println("WebSocket connected")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                super.onMessage(webSocket, text)
                // Process received JSON data here
                println("Web  Message received: $text")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                super.onFailure(webSocket, t, response)
                println("Web WebSocket error: ${t.message}")
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                super.onClosing(webSocket, code, reason)
                println("Web WebSocket closing: $reason")
            }
        }

        // Create WebSocket connection
        webSocket = client.newWebSocket(request, listener)
    }*/


    private var isRunning = false

    suspend fun connectWebSocketWhenReady() {
        Initialize.provide(context)
        // Wait until JWT is non-null
        jwtFlow.filterNotNull().first().let { jwt ->
            if(!isRunning) {
                val client = Initialize.okHttpClient
//                val x = WS_URL + stringToBase64UrlSafe(jwt)
                val x = WS_URL + "ZXlKaGJHY2lPaUpJVXpJMU5pSXNJblI1Y0NJNklrcFhWQ0o5LmV5SmxlSEFpT2pFM05EYzRORE0wT0RVc0luSnZiR1VpT2pBc0luTnBaQ0k2SW1VMk16YzVabUV4TFdaak9USXRORFZpWmkxaU5XUTNMVGcxWlRZeE5qRTRPRGxtWmlJc0luVnpaWEp1WVcxbElqb2lkWE5sY2pNaUxDSjFkV2xrSWpvaU16Vmhaak00WkRNdFlqQXhPUzAwWmpBNExXRXhZMk10TTJFd05tVTJPV1kxWXpNMkluMC44R1FJVkM4Z1BMZmNDTTNTT2tnWWowOS1hUk56MEFId0k0WnFYMUhwNGlN"
                println("Web  url is : $x")
                val request = Request.Builder().url(x).build()
                val listener = object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
                        isRunning = true
                        println("WebSocket connected")
                    }

                    override fun onMessage(webSocket: WebSocket, text: String) {

                        println("Web Message received: $text")
                    }

                    override fun onFailure(
                        webSocket: WebSocket,
                        t: Throwable,
                        response: Response?
                    ) {

                        println("WebSocket error: ${t.message}")
                    }

                    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {

                        println("WebSocket closing: $reason")
                    }
                }

                webSocket = client.newWebSocket(request, listener)
            }
        }
    }

    fun sendMessage(message: String) {
        webSocket?.send(message)
    }

    fun closeWebSocket() {
        webSocket?.close(1000, "Goodbye!")
    }
}