package com.scm.scm.presentation.navigation

import android.content.Context
import android.os.Bundle
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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
import com.google.gson.Gson
import com.scm.scm.LocalNavAnimatedVisibilityScope
import com.scm.scm.LocalNavController
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.shared.SharedProfileKey
import com.scm.scm.presentation.screens.chats.ChatScreen
import com.scm.scm.presentation.screens.contacts.ContactsScreen
import com.scm.scm.presentation.screens.login.LogInStates
import com.scm.scm.presentation.screens.login.LoginScreen
import com.scm.scm.presentation.screens.main.MainScreen
import com.scm.scm.presentation.screens.profile.ChatProfileScreen
import com.scm.scm.presentation.screens.setting.SettingsScreen
import com.scm.scm.presentation.screens.vlan.VLanScreen
import com.scm.scm.presentation.viewmodel.ChatProfileViewModel
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.ContactsViewModel
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.presentation.viewmodel.SettingsViewModel
import com.scm.scm.presentation.viewmodel.VLanViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatProfileVmFactory
import com.scm.scm.presentation.viewmodel.factories.ChatsVmFactory
import com.scm.scm.presentation.viewmodel.factories.ContactsVmFactory
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import com.scm.scm.presentation.viewmodel.factories.SettingsVmFactory
import com.scm.scm.presentation.viewmodel.factories.VLanVmFactory
import com.scm.scm.utils.nonSpatialExpressiveSpring
import kotlinx.serialization.Serializable


enum class Screen {
    SPLASH, LOGIN, ACTIVATE, HOME, CHAT, CHAT_DETAILS, PROFILE, SETTINGS, CONTACTS, VLAN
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
        mutableStateOf(
            context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                .getBoolean("loginState", false)
        )
    }
    CompositionLocalProvider(LocalNavController provides navController) {
        NavHost(
            navController = navController,
            startDestination = if (userLoginState) NavigationItem.HOME.route else NavigationItem.LOGIN.route
        ) {
            composableWithCompositionLocal(route = NavigationItem.LOGIN.route) {
                var verificationState by remember {
                    mutableStateOf(LogInStates.NONE)
                }
                LoginScreen(
                    verificationState = verificationState,
                    onLoginConfirmed = { user, pass ->
                        if (user == "admin" && pass == "admin")
                            verificationState = LogInStates.APPROVED
                        else verificationState = LogInStates.WRONG_CREDENTIALS
                    })
            }
            composableWithCompositionLocal(
                route = NavigationItem.HOME.route,
                exitTransition = {
                    null
                },
                enterTransition = null,
                popExitTransition = null,
                popEnterTransition = null
            ) {
                MainScreen(viewModel = viewModel<MainScreenViewModel>(
                    factory = MainScreenVwFactory(
                        LocalContext.current,
                        MainVmRepo(LocalContext.current),
                        RemoteRepo(LocalContext.current)
                    )
                ), updateTitle = {})
            }
            composableWithCompositionLocal(
                NavigationItem.CHAT.route + "/{chatId}",
                arguments = listOf(navArgument("chatId") { type = NavType.StringType }),
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it }, // Start from the right
                        animationSpec = tween(durationMillis = 500, easing = FastOutLinearInEasing)
                    ) + fadeIn(
                        initialAlpha = 0.1f,
                        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing)
                    )
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it }, // Exit to the right
                        animationSpec = tween(durationMillis = 500, easing = FastOutLinearInEasing)
                    ) + fadeOut(
                        targetAlpha = 0.1f,
                        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing)
                    )
                },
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
            composableWithCompositionLocal(
                NavigationItem.Contacts.route,
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it }, // Start from the right
                        animationSpec = tween(durationMillis = 500, easing = FastOutLinearInEasing)
                    ) + fadeIn(
                        initialAlpha = 0.1f,
                        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing)
                    )
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it }, // Exit to the right
                        animationSpec = tween(durationMillis = 500, easing = FastOutLinearInEasing)
                    ) + fadeOut(
                        targetAlpha = 0.1f,
                        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing)
                    )
                }
            ) { backStackEntry ->
                val chatScreenViewModel = viewModel<ChatsViewModel>(
                    factory = ChatsVmFactory(
                        backStackEntry.arguments?.getString("chatId") ?: "",
                        LocalContext.current,
                        ChatsRepo(LocalContext.current)
                    )
                )
                val contactsVm = viewModel<ContactsViewModel>(
                    factory = ContactsVmFactory(LocalContext.current)
                )


                ContactsScreen(viewModel = contactsVm , chatsViewModel = chatScreenViewModel)
            }
            composableWithCompositionLocal(
                NavigationItem.VLan.route,
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it }, // Start from the right
                        animationSpec = tween(durationMillis = 500, easing = FastOutLinearInEasing)
                    ) + fadeIn(
                        initialAlpha = 0.1f,
                        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing)
                    )
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it }, // Exit to the right
                        animationSpec = tween(durationMillis = 500, easing = FastOutLinearInEasing)
                    ) + fadeOut(
                        targetAlpha = 0.1f,
                        animationSpec = tween(durationMillis = 500, easing = LinearOutSlowInEasing)
                    )
                }
            ) {
                val vlanVm = viewModel<VLanViewModel>(factory = VLanVmFactory(LocalContext.current))
                VLanScreen(vlanVm)
            }
            composableWithCompositionLocal(
                route = NavigationItem.CHAT_DETAILS.route + "/{chatId}" ,
                arguments = listOf(
                    navArgument("chatId") {type = NavType.StringType}
                )
            ) { backStackEntry ->
                ChatProfileScreen(viewModel = viewModel<ChatProfileViewModel>(factory = ChatProfileVmFactory(backStackEntry.arguments?.getString("chatId") ?: ""  , LocalContext.current ,
                    ChatsRepo(LocalContext.current))))
            }

            composableWithCompositionLocal(
                route = NavigationItem.SETTINGS.route
            ) {
                SettingsScreen(viewModel = viewModel<SettingsViewModel>(factory = SettingsVmFactory(LocalContext.current)))
            }

            composableWithCompositionLocal(
                NavigationItem.CHAT.route + "/{chatId}",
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



        }
    }
}

