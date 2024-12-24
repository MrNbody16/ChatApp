package com.scm.scm.presentation.navigation

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import kotlinx.serialization.Serializable


enum class Screen {
    SPLASH, LOGIN, ACTIVATE, HOME, CHAT, CHAT_DETAILS, PROFILE, SETTINGS
}

sealed class NavigationItem(val route: String, val bundle: Bundle? = null) {
    @Serializable
    object LOGIN : NavigationItem(Screen.LOGIN.name)

    @Serializable
    object Activate : NavigationItem(Screen.ACTIVATE.name)

    @Serializable
    object HOME : NavigationItem(Screen.HOME.name)

    @Serializable
    object CHAT : NavigationItem(Screen.CHAT.name)

    @Serializable
    object CHAT_DETAILS : NavigationItem(Screen.CHAT_DETAILS.name)

    @Serializable
    object PROFILE : NavigationItem(Screen.PROFILE.name)

    @Serializable
    object SETTINGS : NavigationItem(Screen.SETTINGS.name)
}


// LOGIN - SCREEN
/*LoginScreen(
    verificationState = loginVerificationState,
    modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
    onLightModeChanged = {
        lightMode = it
    }, lightModel = lightMode
) { user, pass ->
    lifecycleScope.launch(Dispatchers.IO) {
        delay(3000)
        if (Random.nextBoolean()) {
            Logger.i("loginState" , "ture")
            loginVerificationState = LogInStates.APPROVED
        } else {
            Logger.i("loginState" , "false")
            loginVerificationState = LogInStates.WRONG_CREDENTIALS
        }
    }
}*/

@Composable
fun AppNavHost(
    navController: NavController,
    startDestination: NavigationItem = NavigationItem.LOGIN,
) {
   /* NavHost(

        navController = navController,
        startDestination = startDestination.route
    ) {

    }*/
}