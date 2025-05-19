package com.scm.scm

import android.app.Application
import android.content.Context
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.datastore.preferences.preferencesDataStore
import androidx.navigation.NavHostController
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.scm.scm.domain.model.Emoji
import com.scm.scm.network.WebSocketManager
import com.scm.scm.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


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

    lateinit var webSocketManager : WebSocketManager

    val emojiMap: Map<String, List<Emoji>> by lazy {
        loadEmojis()
    }


    override fun onCreate() {
        super.onCreate()
        webSocketManager = WebSocketManager(this@Application)
        if(getSharedPreferences(packageName, Context.MODE_PRIVATE)
                .getBoolean("loginState", false)) {
            initiateWebSocket()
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
    fun initiateWebSocket() {
        CoroutineScope(Dispatchers.IO).launch(Dispatchers.IO) {
            webSocketManager.connectWebSocketWhenReady()
        }
    }

}