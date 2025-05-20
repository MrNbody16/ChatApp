package com.scm.scm.network

import android.content.Context
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.scm.scm.Application
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.encryption.ECDHUtils
import com.scm.scm.encryption.sha256
import com.scm.scm.encryption.stringToBase64UrlSafe
import com.scm.scm.network.model.AuthInterceptor
import com.scm.scm.network.model.MeModel
import com.scm.scm.network.model.WebSocketEvent
import com.scm.scm.network.model.WsEventChatRequest
import com.scm.scm.network.model.WsEventChatVerify
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.Initialize.getUnsafeSslSocketFactory
import com.scm.scm.utils.Initialize.getUnsafeTrustManager
import com.scm.scm.utils.Logger
import com.scm.scm.utils.ext.actionBarSize
import com.scm.scm.utils.generateColoredBitmap
import com.scm.scm.utils.generateRandomString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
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
    private val gson = Gson()
    private val scope = CoroutineScope(Dispatchers.IO)
    private val meScope = CoroutineScope(Dispatchers.IO)

    // Expose a public StateFlow
    private val _me = MutableStateFlow(MeModel())
    private val me: StateFlow<MeModel> = _me

    init {
        CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
            DataStoreActions.jwt(context).collect {
                _jwtFlow.value = it
            }
        }
        combine(
            listOf(
                DataStoreActions.name(context),
                DataStoreActions.scmNumber(context),
                DataStoreActions.userId(context),
                DataStoreActions.userPrivate(context),
                DataStoreActions.userPublic(context),
                DataStoreActions.username(context),
                DataStoreActions.password(context)
            )
        ) { flows ->
            MeModel(
                name = flows[0] ?: "",
                number = flows[1] ?: "",
                uuid = flows[2] ?: "",
                private = flows[3] ?: "",
                public = flows[4] ?: "",
                username = flows[5] ?: ""
            ).also {
                it.password = flows[6] ?: ""
            }
        }
            .onEach { _me.value = it }
            .launchIn(meScope)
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
                        scope.launch(Dispatchers.IO) {
                            super.onMessage(webSocket, text)
                            println("Web Message received: $text")
                            gson.fromJson(text, WebSocketEvent::class.java).also { event ->
                                when (event.updateType) {
                                    "update.chat.request" -> {
                                        val chatRequest =
                                            gson.fromJson(
                                                event.content,
                                                WsEventChatRequest::class.java
                                            )
                                        val peerPublicKey = ECDHUtils.decodePublicKeyFromBase64(chatRequest.public)
                                        val mePrivateKey = ECDHUtils.decodePrivateKeyFromBase64(me.value.private)
                                        val sharedSecret = ECDHUtils.generateSharedSecret(mePrivateKey ,peerPublicKey)
                                        val aesKey = ECDHUtils.deriveAesKeyFromSecret(sharedSecret)
                                        val decryptedRandom = ECDHUtils.decryptWithAes(aesKey , chatRequest.random)
                                        val newChat = ChatEntity(
                                            chatId = chatRequest.chatId,
                                            chatName = chatRequest.name,
                                            participants = listOf(
                                                me.first().number,
                                                chatRequest.number
                                            ),
                                            state = ChatEntity.State.REQUESTED,
                                            creator = chatRequest.number,
                                            random = decryptedRandom
                                        )

                                        val generatedColorChat =  BitMapSpecsEntity.extractBitmapSpecs(
                                            bitmap = generateColoredBitmap(width = 240, height = 240),
                                            relatedId = chatRequest.chatId ,
                                            purpose = BitMapSpecsEntity.Purpose.PROFILE
                                        )

                                        val user = UserEntity(
                                            scmNumber = chatRequest.number,
                                            name = chatRequest.name,
                                            username = chatRequest.name,
                                            publicKey = chatRequest.public,
                                            // this should be like chat state too pending and requested
                                            // pendings are the one we request and requesteds are the ones comming from ws
                                            isContacted = UserEntity.ContactStates.PENDING,
                                        )

                                        val generatedColorUser =  BitMapSpecsEntity.extractBitmapSpecs(
                                            bitmap = generateColoredBitmap(width = 240, height = 240),
                                            relatedId = chatRequest.number ,
                                            purpose = BitMapSpecsEntity.Purpose.PROFILE
                                        )

                                        scope.launch(Dispatchers.IO) {
                                            database.chatDao().insert(newChat)
                                            database.userDao().insert(user)
                                            database.bitMapsDao().also {
                                                it.insertSpec(generatedColorChat)
                                                it.insertSpec(generatedColorUser)
                                            }
                                            scope.launch(Dispatchers.Main) {
                                                notificationHandler()
                                            }
                                        }
                                    }

                                    "update.chat.verify" -> {
                                        val chatVerify =
                                            gson.fromJson(
                                                event.content,
                                                WsEventChatVerify::class.java
                                            )
                                        val chat =
                                            database.chatDao().getChatWithUsers(chatVerify.chatId)
                                        val peerUser =
                                            chat.participant.first()
                                        val peerPublicKey = ECDHUtils.decodePublicKeyFromBase64(peerUser.publicKey)
                                        val mePrivateKey = ECDHUtils.decodePrivateKeyFromBase64(me.value.private)
                                        val sharedSecret = ECDHUtils.generateSharedSecret(mePrivateKey ,peerPublicKey)
                                        val aesKey = ECDHUtils.deriveAesKeyFromSecret(sharedSecret)
                                        val psk = ECDHUtils.decryptWithAes(aesKey , chatVerify.random)
                                        scope.launch(Dispatchers.IO) {
                                            database.chatDao().update(chat.copy(random = psk , state = ChatEntity.State.APPROVED ))
                                            peerUser?.let {
                                                database.userDao().update(it.copy(isContacted = UserEntity.ContactStates.CONTACTED))
                                            }
                                            scope.launch(Dispatchers.Main) {
                                                notificationHandler()
                                            }
                                        }
                                    }
                                }
                            }
                        }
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

    fun notificationHandler() {

    }
}