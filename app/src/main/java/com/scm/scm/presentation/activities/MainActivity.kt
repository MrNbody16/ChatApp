package com.scm.scm.presentation.activities

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.R
import com.scm.scm.broadcasts.BootReceiver
import com.scm.scm.broadcasts.connectivityObserver.ConnectivityObserver
import com.scm.scm.broadcasts.connectivityObserver.NetworkConnectivityObserver
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.UiChatModel
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDSAUtils
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.ExceptionResponse
import com.scm.scm.network.model.LoginRequest
import com.scm.scm.network.model.MeModel
import com.scm.scm.network.model.ZstageRequest
import com.scm.scm.presentation.navigation.Navigation
import com.scm.scm.presentation.viewmodel.LoginViewModel
import com.scm.scm.presentation.viewmodel.LoginViewModel.LogInStates
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.Logger
import com.scm.scm.utils.Permissions
import com.scm.scm.utils.exceptionResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.bouncycastle.util.encoders.Base64
import java.security.PrivateKey
import java.security.PublicKey
import kotlin.io.encoding.ExperimentalEncodingApi

class MainActivity : ComponentActivity() {


    // Expose a public StateFlow
    private val _me = MutableStateFlow(MeModel())
    val me: StateFlow<MeModel> = _me



    @OptIn(ExperimentalEncodingApi::class)
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {

        BootReceiver.sendNotificationSample("hi" , this)
        setTheme(
            if (getSharedPreferences(packageName, Context.MODE_PRIVATE)
                    .getBoolean("lightMode", true)
            ) R.style.Theme_Scm_Splash else R.style.Theme_Scm_Splash_Dark
        )
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setTheme(R.style.Theme_Scm)

        combine(
            listOf(
                DataStoreActions.name(this),
                DataStoreActions.scmNumber(this),
                DataStoreActions.userId(this),
                DataStoreActions.userPrivate(this),
                DataStoreActions.userPublic(this),
                DataStoreActions.username(this),
            )
        ) { flows ->
            MeModel(
                name = flows[0] ?: "",
                number = flows[1] ?: "",
                uuid = flows[2] ?: "",
                private = flows[3] ?: "",
                public = flows[4] ?: "",
                username = flows[5] ?: ""
            )
        }
            .onEach {  _me.value = it }
            .launchIn(lifecycleScope)

        setContent {
            val status by NetworkConnectivityObserver(applicationContext).observe().collectAsStateWithLifecycle(
                initialValue = ConnectivityObserver.Status.Unavailable
            )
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
fun CompositionRequirement(content: @Composable () -> Unit) {
    val context = LocalContext.current
    Initialize.provide(context)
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
        MainScreenViewModel(context, MainVmRepo(context), ScmRepository(Initialize.apiService))
    }
    StartViews()
}




