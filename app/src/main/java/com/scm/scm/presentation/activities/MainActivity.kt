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
import androidx.lifecycle.lifecycleScope
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.R
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDSAUtils
import com.scm.scm.presentation.navigation.Navigation
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.utils.Permissions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.bouncycastle.util.encoders.Base64
import java.security.PrivateKey
import java.security.PublicKey
import kotlin.io.encoding.ExperimentalEncodingApi

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalEncodingApi::class)
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {

        // just to test the cryptographic algorithm
        lifecycleScope.launch(Dispatchers.IO) {
            var encrypted = AES256CBC.encrypt("salam", "hihi")
            Log.i("encrypt", encrypted)
            Log.i("decrypt", AES256CBC.decrypt(encrypted, "hihi"))
            println("encrypt" + encrypted)
            println("decrypt" + AES256CBC.decrypt(encrypted, "hihi"))
            var myPublic = ECDSAUtils.generateECDSAKeyPair().public
            Log.i("public", myPublic.toString())
//            Log.i("public", java.util.Base64.getEncoder().encodeToString(myPublic.encoded))


            var myPrivate = ECDSAUtils.generateECDSAKeyPair().private
            Log.i("private", myPrivate.toString())

            var encodedPublic = AES256CBC.ECDHUtils.encodePublicKeyToBase64(myPublic)
            var encodedPrivate = AES256CBC.ECDHUtils.encodePrivateKeyToBase64(myPrivate)

            val decodedPublicKey: PublicKey =
                AES256CBC.ECDHUtils.decodePublicKeyFromBase64(encodedPublic)
            val decodedPrivateKey: PrivateKey =
                AES256CBC.ECDHUtils.decodePrivateKeyFromBase64(encodedPrivate)


            Log.i("encodedpublic", encodedPublic)
            Log.i("encodedprivate", encodedPrivate)
            Log.i("decodedpublic", decodedPublicKey.toString())
            Log.i("decodedpublic", decodedPrivateKey.toString())
//            Log.i("decodedprivate", java.util.Base64.getEncoder().encodeToString(AES256CBC.ECDHUtils.decodePrivateKeyFromBase64(encodedPrivate).encoded))

            Log.i(
                "shared",
                AES256CBC.ECDHUtils.generateSharedSecret(myPrivate, myPublic).toString()
            )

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
fun CompositionRequirement(content: @Composable () -> Unit) {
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




