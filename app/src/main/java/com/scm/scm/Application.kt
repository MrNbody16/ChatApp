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
import com.scm.scm.utils.data
import kotlin.random.Random


val Context.dataStore by preferencesDataStore(name = "settings")
val LocalLightMode = compositionLocalOf { mutableStateOf(true)}
val LocalNavController = compositionLocalOf<NavHostController> {
    error("No NavController provided")
}
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalNavAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }
class Application : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}