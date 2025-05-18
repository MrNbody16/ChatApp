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
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDSAUtils
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.ExceptionResponse
import com.scm.scm.network.model.LoginRequest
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
import kotlinx.coroutines.launch
import org.bouncycastle.util.encoders.Base64
import java.security.PrivateKey
import java.security.PublicKey
import kotlin.io.encoding.ExperimentalEncodingApi

class MainActivity : ComponentActivity() {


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

        setContent {
            val status by NetworkConnectivityObserver(applicationContext).observe().collectAsStateWithLifecycle(
                initialValue = ConnectivityObserver.Status.Unavailable
            )
            StartViews()
        }


        lifecycleScope.launch(Dispatchers.IO) {
            DataStoreActions.jwt(this@MainActivity).collect {
                Log.i("someSome", "newUpdateMain: ${it}")
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            delay(1000)
            Initialize.provide(this@MainActivity)
            val sr = Initialize.apiService
            val netRepo = ScmRepository(sr)
            try {
                val reqRes = netRepo.login(LoginRequest(password = "hi", username = "hi"))
                if(reqRes == null) {
//                    _verificationState.value = LogInStates.ERROR
                    return@launch
                }
                Log.i("someSome", "onCreate: ${reqRes.token}")
                DataStoreActions.saveJwt(this@MainActivity , reqRes.token)
                if (reqRes.action.equals("/api/auth/activate")) {
                    // wee needed to activate
                } else if (reqRes.action.equals("/api/me")) { // login approved
                    DataStoreActions.saveCredentials(this@MainActivity , "hi" , "hi")
                }
            } catch (e : ExceptionResponse) {
                if(e.status != 401) {
                    Logger.e("someSome" , "Error while requesting" , e)
                }
            }
            val res = sr.zstage(ZstageRequest(number = "2028699119"))
            if (res.isSuccessful) {
                Log.i("someSome", "onCreate: ${res.body()}")
            } else {
                Log.i("someSome", "onCreate: ${res.errorBody()?.string()}")
            }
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




