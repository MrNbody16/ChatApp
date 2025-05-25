package com.scm.scm.presentation.activities

import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.scm.scm.Application
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.R
import com.scm.scm.broadcasts.BootReceiver
import com.scm.scm.broadcasts.connectivityObserver.ConnectivityObserver
import com.scm.scm.broadcasts.connectivityObserver.NetworkConnectivityObserver
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.ChatEntity.Companion.getPeer
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.domain.model.Emoji
import com.scm.scm.encryption.AES256CBC
import com.scm.scm.encryption.ECDHUtils
import com.scm.scm.encryption.ECDSAUtils
import com.scm.scm.encryption.sha256
import com.scm.scm.network.ScmRepository
import com.scm.scm.network.model.MeModel
import com.scm.scm.presentation.navigation.Navigation
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.utils.DataStoreActions
import com.scm.scm.utils.Initialize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.io.encoding.ExperimentalEncodingApi

class MainActivity : ComponentActivity() {

    // Expose a public StateFlow
    private val _me = MutableStateFlow(MeModel())
    val me: StateFlow<MeModel> = _me


    @OptIn(ExperimentalEncodingApi::class)
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {

        BootReceiver.sendNotificationSample("hi", this)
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
                DataStoreActions.password(this)
            )
        ) { flows ->
            MeModel(
                name = flows[0] ?: "",
                number = flows[1] ?: "",
                uuid = flows[2] ?: "",
                private = flows[3] ?: "",
                public = flows[4] ?: "",
                username = flows[5] ?: ""
            ).also {
                it.password = flows[6] ?: ""
            }
        }
            .onEach { _me.value = it }
            .launchIn(lifecycleScope)


 /*       lifecycleScope.launch(Dispatchers.IO) {
            try {
                val txt = "DO4stG8WOqWNfbiw3r29JxmQjpr4jXlO08J5scS1NTL7xsaDso6d/itRiNHJjTxJ"
                val db = AppDatabase.getInstance(this@MainActivity)
                val chats = db.chatDao().getChatByIdSingle("fb60e437-80b6-4c19-a1fa-ca06cf4bdad2")
                val txt1 = "hello fucker"
//                val ec1 = AES256CBC.encrypt(txt1 , chats.psk)
//                println("fuck you " + ec1)
//                try {
//                    println("fuck you " + AES256CBC.decrypt(ec1, chats.psk))
//                } catch (e : Exception) {
//                    e.printStackTrace()
//                }
                val x =AES256CBC.decrypt(
                    "/Q0qH/wlyazg6+k9PuYC6AG8P3ug5y4aioZ0e6Eq3OPmLyqDj6fuYYLaEnF8cm9woI5ONc5oCfRIR6h2yF72wQCP8sv79XLV1TOgKFtwh2Q=",
                    sha256("midas1234"))
                val dc = AES256CBC.decrypt(txt, x)
                println("fuck you " + dc)
            } catch (e : Exception) {
                e.printStackTrace()
            }
        }*/
/*
        lifecycleScope.launch(Dispatchers.IO) {
            while (true) {
                val db = AppDatabase.getInstance(this@MainActivity)
//                val chats = db.chatDao().getChatWithUsers("536b2606-2854-472a-8d4f-0e7603313bf8")
//                chats.participant.forEach {
//                    println("UserData $it")
//                }
                val chat =
                    db.chatDao().getChatWithUsers("536b2606-2854-472a-8d4f-0e7603313bf8")
                val peerUser =
                    chat.participant.first()
//                println("UserData $peerUser")
//                println("UserData ${chat.participant}")
//                println("UserData ${me.value}")
                println("UserData ${chat.participant.firstOrNull { it.userUuid != me.value.uuid }}")
                println("selected UserData ${chat.participant.getPeer(me.value)}")
                delay(5000)
            }
        }*/


        setContent {
            val status by NetworkConnectivityObserver(applicationContext).observe()
                .collectAsStateWithLifecycle(
                    initialValue = ConnectivityObserver.Status.Unavailable
                )
            StartViews()
        }
    }

    /*
    * implemented to generate some random emojis for chars in hash
    *  */
    private fun generateRandomEmojisForKeys() {

        class test(
            var char: Char = ' ',
            var emoji: Emoji? = null
        )

        lifecycleScope.launch(Dispatchers.IO) {
            val hexes = mutableListOf<String>()
            for (i in 0..50) {
                val keys = ECDSAUtils.generateECDSAKeyPair()
                hexes.add(sha256(keys.public.encoded))
            }
            val emojis = mutableListOf<Emoji>()
            (application as Application).emojiMap.forEach { map, items ->
                emojis.addAll(items)
            }


            var tests = mutableListOf<test>()

            val allItems = mutableMapOf<Int, List<test>>()
            hexes.forEachIndexed { index,hex ->
                tests = mutableListOf()
                hex.toSet().forEach { char ->
                    if ( tests.find { it.char == char } == null )
                        tests.add(test(char, emojis.random()))
                }
                allItems.put(index , tests)
            }

            allItems.forEach { index , hexs ->
                var st = ""
                print("hash text : $index : ")
                hexs.forEach {
                    st = "$st ${it.char} ${it.emoji?.emoji} - "
                }
                println("$st")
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




