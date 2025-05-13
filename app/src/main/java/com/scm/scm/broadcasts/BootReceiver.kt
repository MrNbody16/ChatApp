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
                sendNotificationSample("Device booted", context)

                val client = OkHttpClient()
                val request = Request.Builder()
                    .url("ws://195.160.221.79:8000") // Public echo test server
                    .build()

                client.newWebSocket(request, object : WebSocketListener() {
                    override fun onOpen(webSocket: WebSocket, response: Response) {
//                        ws = webSocket
                        Log.d("BootReceiver", "WebSocket opened")
                        sendNotificationSample("opening", context)
                        webSocket.send("Hello from BootReceiver!")
                    }

                    override fun onMessage(webSocket: WebSocket, text: String) {
                        Log.d("BootReceiver", "Received: $text")
                        sendNotificationSample(text, context)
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

    companion object {
        fun sendNotificationSample(textContent: String, context: Context) {
            var builder = NotificationCompat.Builder(context, "123456")
                .setSmallIcon(R.drawable.ic_scm_launcher_foreground)
                .setContentTitle("stvp")
                .setContentText(textContent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)

            // Create the NotificationChannel, but only on API 26+ because
            // the NotificationChannel class is not in the Support Library.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val name = "socket"
                val descriptionText = "socket chanel test"
                val importance = NotificationManager.IMPORTANCE_DEFAULT
                val channel = NotificationChannel("123456", name, importance).apply {
                    description = descriptionText
                }
                // Register the channel with the system.
                val notificationManager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.createNotificationChannel(channel)
            }

            with(NotificationManagerCompat.from(context)) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    // TODO: Consider calling
                    // ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    // public fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>,
                    //                                        grantResults: IntArray)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.

                    return@with
                }
                // notificationId is a unique int for each notification that you must define.
                notify(Random.nextInt(), builder.build())
            }
        }
    }

}

