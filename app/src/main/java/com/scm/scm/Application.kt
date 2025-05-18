package com.scm.scm

import android.app.Application
import android.content.Context
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.preferencesDataStore
import androidx.navigation.NavHostController
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.scm.scm.domain.model.Emoji
import com.scm.scm.network.MyWebsocketManger
import com.scm.scm.utils.data
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlin.random.Random


val Context.dataStore by preferencesDataStore(name = "settings")
val Context.authDataStore by preferencesDataStore(name = "auth")
val LocalLightMode = compositionLocalOf { mutableStateOf(true)}
val LocalNavController = compositionLocalOf<NavHostController> {
    error("No NavController provided")
}
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

class Application : Application() {



    interface NetworkController {
        var token : String
        var sessionId : String
//        fun Context.onNewToken(newToken : String)
//        fun Context.onNewSessionId(newSessionId : String)
    }

    val emojiMap: Map<String, List<Emoji>> by lazy {
        loadEmojis()
    }

    val networkController : NetworkController by lazy {
        initializeNtC()
    }

    override fun onCreate() {
        super.onCreate()

        CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
            MyWebsocketManger(this@Application).connectWebSocketWhenReady()
        }

    }

    private fun initializeNtC(): NetworkController {
        val sp = getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        return object : NetworkController {
            override var token: String
                get() = sp.getString("token", "") ?: ""
                set(value) {
                    sp.edit().putString("token", value).apply()
                }
            override var sessionId: String
                get() = sp.getString("session_id", "") ?: ""
                set(value) {
                    sp.edit().putString("session_id", value).apply()
                }
        }
    }

    private fun loadEmojis(): Map<String, List<Emoji>> {
        val jsonString = assets.open("utils/emoji.json").bufferedReader().use { it.readText() }
        val emojis = Gson().fromJson<List<Emoji>>(jsonString , object : TypeToken<List<Emoji>> (){}.type)
        val orderedCategories = listOf(
            "Smileys & Emotion",
            "People & Body",
            "Animals & Nature",
            "Food & Drink",
            "Activities",
            "Travel & Places",
            "Objects",
            "Symbols",
            "Flags"
        )
        val groupedEmojis = emojis
            .filter { it.emoji != null }
            .groupBy { it.category ?: "Other" }
        return mutableMapOf<String , List<Emoji>>().also {
            for ( category in orderedCategories) {
                it[category] = groupedEmojis[category]?:emptyList()
            }
        }
    }
}