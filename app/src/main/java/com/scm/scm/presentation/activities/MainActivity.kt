package com.scm.scm.presentation.activities

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.R
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDSAUtils
import com.scm.scm.presentation.navigation.Navigation
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        // just to test the cryptographic algorithm
        lifecycleScope.launch(Dispatchers.IO) {
            var encrypted = AES256CBC.encrypt("salam" , "hihi")
            Log.i("encrypt",  encrypted)
            Log.i("decrypt",  AES256CBC.decrypt(encrypted , "hihi"))
            println("encrypt" + encrypted)
            println("decrypt" + AES256CBC.decrypt(encrypted , "hihi"))
        }

        setTheme(
            if (getSharedPreferences(packageName, Context.MODE_PRIVATE)
                    .getBoolean("lightMode", true)
            ) R.style.Theme_Scm_Splash else R.style.Theme_Scm_Splash_Dark
        )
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

    CompositionRequirement {
        Navigation()
    }


    
}


@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun CompositionRequirement( content :@Composable () -> Unit) {
    val context = LocalContext.current
    var lightMode = remember {
        mutableStateOf(
            context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE)
                .getBoolean("lightMode", true)
        )
    }
    LaunchedEffect(lightMode.value) {
        context.getSharedPreferences(context.packageName, Context.MODE_PRIVATE).edit().apply {
            putBoolean("lightMode", lightMode.value)
            apply()
        }
    }
    CompositionLocalProvider(LocalLightMode provides lightMode) {
        ScmTheme(darkTheme = !LocalLightMode.current.value) {
            SharedTransitionLayout {
                CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                    content()
                }
            }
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




