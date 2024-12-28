package com.scm.scm.presentation.navigation

import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.repository.DatabaseRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.presentation.screens.login.LogInStates
import com.scm.scm.presentation.screens.login.LoginScreen
import com.scm.scm.presentation.screens.main.MainScreen
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import kotlinx.serialization.Serializable
import kotlin.getValue


enum class Screen {
    SPLASH, LOGIN, ACTIVATE, HOME, CHAT, CHAT_DETAILS, PROFILE, SETTINGS
}

@Serializable
sealed class NavigationItem(val route: String, ) {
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
fun Navigation(){
    val navController = rememberNavController()
    val state = false
    NavHost(navController = navController , startDestination = NavigationItem.LOGIN.route){



        composable(route = NavigationItem.LOGIN.route){
            LoginScreen(onLoginConfirmed = {user , pass -> LogInStates.APPROVED } , onLightModeChanged = { boolean -> }  , navController = navController)
        }

        composable(NavigationItem.HOME.route){

            MainScreen(viewModel = viewModel<MainScreenViewModel>(factory = MainScreenVwFactory(LocalContext.current ,
                DatabaseRepo(AppDatabase.getInstance(LocalContext.current)) , RemoteRepo())), updateTitle = {})

        }


    }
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