package com.scm.scm.broadcasts

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

object WebSocketManager {
    private var webSocket: WebSocket? = null
    private val client = OkHttpClient()
    private const val SOCKET_URL = "wss://195.160.221.79:8000/api/ws/SESSION_ID/JWT_TOKEN/"

    private var isConnected = false

    fun connect(context: Context) {
        if (isConnected) return

        val request = Request.Builder()
            .url(SOCKET_URL)
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                isConnected = true
                Log.d("WebSocketManager", "WebSocket connected")
                BootReceiver.sendNotificationSample("WebSocket connected", context)
                ws.send("Hello from Singleton")
            }

            override fun onMessage(ws: WebSocket, text: String) {
                Log.d("WebSocketManager", "Received: $text")
                BootReceiver.sendNotificationSample("Received: $text", context)
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                isConnected = false
                Log.e("WebSocketManager", "WebSocket error: ${t.message}")
                BootReceiver.sendNotificationSample("Error: ${t.message}", context)
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                isConnected = false
                Log.d("WebSocketManager", "Closed: $reason")
            }
        })
    }

    fun send(message: String) {
        webSocket?.send(message)
    }

    fun close() {
        webSocket?.close(1000, "Closing from app")
        isConnected = false
    }

}