package com.scm.scm.presentation.activities

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.R
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.presentation.navigation.Navigation
import com.scm.scm.presentation.viewmodel.MainScreenViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        setTheme(if (getSharedPreferences(packageName, Context.MODE_PRIVATE)
                .getBoolean("lightMode", true)) R.style.Theme_Scm_Splash else R.style.Theme_Scm_Splash_Dark)
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setTheme(R.style.Theme_Scm)
        setContent {
            StartViews()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun StartViews() {

    SnackBarLauncher.apply {
        snackbarHostState = remember {
            SnackbarHostState()
        }
        snackbarRunScop = rememberCoroutineScope()
    }
    val context = LocalContext.current
    var lightMode = remember {
        mutableStateOf(
            context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                .getBoolean("lightMode", true)
        )
    }
    LaunchedEffect(lightMode.value) {
        context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE).edit().apply {
            putBoolean("lightMode" , lightMode.value)
            apply()
        }
    }
    CompositionLocalProvider(LocalLightMode provides lightMode) {
    ScmTheme(darkTheme = !LocalLightMode.current.value) {
        SharedTransitionLayout {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {

            }
        }
        /*val mainViewModel = viewModel<MainScreenViewModel>(
            factory = MainScreenVwFactory(
                LocalContext.current, DatabaseRepo(
                    AppDatabase.getInstance(
                        LocalContext.current.applicationContext
                    )
                ), RemoteRepo()
            )
        )*/

//            MainScreen(viewModel = mainViewModel) { }
        /*val chatsViewModel = viewModel<ChatsViewModel>(
            factory = ChatsViewModelFactory("d788a2ce-c021-4cf0-81ea-da37136dc838" ,
                LocalContext.current ,
                ChatsRepo(AppDatabase.getInstance(LocalContext.current.applicationContext))
        ))
        ChatScreen(viewModel = chatsViewModel)*/
        Navigation()
    }
    }
}

@Preview(showBackground = true)
@Composable
private fun TopAppBarStatePrev() {
    val context = LocalContext.current
    val viewModel = remember {
        MainScreenViewModel(context, MainVmRepo(context), RemoteRepo(context))
    }
    StartViews()
}




