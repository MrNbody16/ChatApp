package com.scm.scm.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController


enum class Screen {
    SPLASH , LOGIN, HOME, CHAT, PROFILE, SETTINGS
}

sealed class NavigationItem(val route: String) {
    object LOGIN : NavigationItem(Screen.LOGIN.name)
    object HOME : NavigationItem(Screen.HOME.name)
    object CHAT : NavigationItem(Screen.CHAT.name)
    object PROFILE : NavigationItem(Screen.PROFILE.name)
    object SETTINGS : NavigationItem(Screen.SETTINGS.name)
}


@Composable
fun AppNavHost(
    modifier: Modifier = Modifier ,
    navController: NavController ,
    startDestination : String = NavigationItem.LOGIN.route
) {

}