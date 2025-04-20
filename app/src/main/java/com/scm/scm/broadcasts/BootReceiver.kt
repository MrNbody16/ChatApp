package com.scm.scm.broadcasts

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.scm.scm.R
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import kotlin.random.Random

class BootReceiver : BroadcastReceiver() {
    private lateinit var ws: WebSocket
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Device booted. BootReceiver triggered.")

            // Start a service, schedule a job, or trigger any init logic here

            if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
                Log.d("BootReceiver", "Device booted. BootReceiver triggered.")

                val client = OkHttpClient()
                val request = Request.Builder()
                    .url("ws://195.160.221.79:8000") // Public echo test server
                    .build()

                client.newWebSocket(request, object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
//                        ws = webSocket
                        Log.d("BootReceiver", "WebSocket opened")
                        webSocket.send("Hello from BootReceiver!")
                    }

                    override fun onMessage(webSocket: WebSocket, text: String) {
                        Log.d("BootReceiver", "Received: $text")
                    }

                    override fun onFailure(
                        webSocket: WebSocket,
                        t: Throwable,
                        response: Response?
                    ) {
                        Log.e("BootReceiver", "WebSocket error: ${t.message}")
                    }
                })

                client.dispatcher.executorService.shutdown() // optional for cleanup
            }
        }
    }
}


