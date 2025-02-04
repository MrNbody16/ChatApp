package com.scm.scm.presentation.navigation

import android.content.Context
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.internal.composableLambda
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.scm.scm.LocalNavAnimatedVisibilityScope
import com.scm.scm.LocalNavController
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.presentation.screens.chats.ChatScreen
import com.scm.scm.presentation.screens.contacts.ContactsScreen
import com.scm.scm.presentation.screens.login.LogInStates
import com.scm.scm.presentation.screens.login.LoginScreen
import com.scm.scm.presentation.screens.main.MainScreen
import com.scm.scm.presentation.screens.vlan.VLanScreen
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.ContactsViewModel
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.presentation.viewmodel.VLanViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatsVmFactory
import com.scm.scm.presentation.viewmodel.factories.ContactsVmFactory
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import com.scm.scm.presentation.viewmodel.factories.VLanVmFactory
import com.scm.scm.utils.nonSpatialExpressiveSpring
import kotlinx.serialization.Serializable


enum class Screen {
    SPLASH, LOGIN, ACTIVATE, HOME, CHAT, CHAT_DETAILS, PROFILE, SETTINGS , CONTACTS , VLAN
}

@Serializable
sealed class NavigationItem(val route: String) {
    @Serializable
    object LOGIN : NavigationItem(Screen.LOGIN.name)

    @Serializable
    object Activate : NavigationItem(Screen.ACTIVATE.name)

    @Serializable
    object Contacts : NavigationItem(Screen.CONTACTS.name)

    @Serializable
    object HOME : NavigationItem(Screen.HOME.name)

    @Serializable
    object CHAT : NavigationItem(Screen.CHAT.name)

    @Serializable
    object VLan : NavigationItem(Screen.VLAN.name)

    @Serializable
    object CHAT_DETAILS : NavigationItem(Screen.CHAT_DETAILS.name)

    @Serializable
    object PROFILE : NavigationItem(Screen.PROFILE.name)

    @Serializable
    object SETTINGS : NavigationItem(Screen.SETTINGS.name)
}

fun NavGraphBuilder.composableWithCompositionLocal(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    enterTransition: (
    @JvmSuppressWildcards
    AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?
    )? = {
        fadeIn(nonSpatialExpressiveSpring())
    },
    exitTransition: (
    @JvmSuppressWildcards
    AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?
    )? = {
        fadeOut(nonSpatialExpressiveSpring())
    },
    popEnterTransition: (
    @JvmSuppressWildcards
    AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?
    )? =
        enterTransition,
    popExitTransition: (
    @JvmSuppressWildcards
    AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?
    )? =
        exitTransition,
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit
) {
    composable(
        route,
        arguments,
        deepLinks,
        enterTransition,
        exitTransition,
        popEnterTransition,
        popExitTransition
    ) {
        CompositionLocalProvider(
            LocalNavAnimatedVisibilityScope provides this@composable
        ) {
            content(it)
        }
    }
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
            composableWithCompositionLocal( route = NavigationItem.LOGIN.route) {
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
            composableWithCompositionLocal(NavigationItem.HOME.route) {

                MainScreen(viewModel = viewModel<MainScreenViewModel>(
                    factory = MainScreenVwFactory(
                        LocalContext.current,
                        MainVmRepo(LocalContext.current),
                        RemoteRepo(LocalContext.current)
                    )
                ), updateTitle = {})
            }
            composableWithCompositionLocal(NavigationItem.CHAT.route + "/{chatId}",
                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
            ) { backStackEntry ->
                val chatScreenViewModel = viewModel<ChatsViewModel>(
                    factory = ChatsVmFactory(
                        backStackEntry.arguments?.getString("chatId") ?: "",
                        LocalContext.current,
                        ChatsRepo(LocalContext.current)
                    )
                )
                ChatScreen(viewModel = chatScreenViewModel)
            }
            composableWithCompositionLocal(NavigationItem.Contacts.route) {
                val contactsVm = viewModel<ContactsViewModel>(
                    factory = ContactsVmFactory(LocalContext.current)
                )
                ContactsScreen(viewModel = contactsVm)
            }

            composableWithCompositionLocal(NavigationItem.VLan.route) {
                val vlanVm = viewModel<VLanViewModel>(factory = VLanVmFactory(LocalContext.current))
                VLanScreen(vlanVm)
            }
        }
    }
}

