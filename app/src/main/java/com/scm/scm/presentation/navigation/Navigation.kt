package com.scm.scm.presentation.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scm.scm.LocalNavController
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.data.repository.DatabaseRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.presentation.screens.chats.ChatScreen
import com.scm.scm.presentation.screens.login.LogInStates
import com.scm.scm.presentation.screens.login.LoginScreen
import com.scm.scm.presentation.screens.main.MainScreen
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatsViewModelFactory
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import com.scm.scm.utils.data
import kotlinx.serialization.Serializable


enum class Screen {
    SPLASH, LOGIN, ACTIVATE, HOME, CHAT, CHAT_DETAILS, PROFILE, SETTINGS
}

@Serializable
sealed class NavigationItem(val route: String) {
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

@Composable
fun Navigation() {
    // login state must be more agile
    val navController = rememberNavController()
    val context = LocalContext.current
    var userLoginState by remember {
        mutableStateOf( context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                .getBoolean("loginState", false))
    }
    CompositionLocalProvider(LocalNavController provides navController) {
        NavHost(navController = navController, startDestination = if(userLoginState) NavigationItem.HOME.route else NavigationItem.LOGIN.route) {
            composable(route = NavigationItem.LOGIN.route) {
                var verificationState by remember {
                    mutableStateOf(LogInStates.NONE)
                }
                LoginScreen(
                    verificationState = verificationState,
                    onLoginConfirmed = { user, pass ->
                   if(user == "admin" && pass == "admin")
                       verificationState = LogInStates.APPROVED
                    else verificationState = LogInStates.WRONG_CREDENTIALS
                })
            }
            composable(NavigationItem.HOME.route) {

                MainScreen(viewModel = viewModel<MainScreenViewModel>(
                    factory = MainScreenVwFactory(
                        LocalContext.current,
                        DatabaseRepo(AppDatabase.getInstance(LocalContext.current)),
                        RemoteRepo()
                    )
                ), updateTitle = {})

            }
            composable(NavigationItem.CHAT.route + "/{chatId}",
                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
            ) { backStackEntry ->
                val chatScreenViewModel = viewModel<ChatsViewModel>(
                    factory = ChatsViewModelFactory(
                        backStackEntry.arguments?.getString("chatId") ?: "",
                        LocalContext.current,
                        ChatsRepo(AppDatabase.getInstance(LocalContext.current))
                    )
                )
                ChatScreen(viewModel = chatScreenViewModel)
            }
        }
    }
}

