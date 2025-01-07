package com.scm.scm.presentation.activities

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.LocalLightMode
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.presentation.screens.login.LogInStates
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.storeFilesFromRemote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.scm.scm.R
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.data.repository.DatabaseRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.presentation.navigation.Navigation
import com.scm.scm.presentation.screens.chats.ChatScreen
import com.scm.scm.presentation.screens.main.MainScreen
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatsViewModelFactory
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import kotlinx.coroutines.GlobalScope
import kotlin.getValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getInstance(this@MainActivity.applicationContext)
            Log.i("Tag", "onCreate: Starting")
            val files = data.fileItem
            files.forEach {
                val result = storeFilesFromRemote(
                    this@MainActivity,
                    it.originalFileName,
                    fileName = it.fileName,
                    mimeType = it.mimeType,
                    subDirs = "/files"
                )
                it.fullPath = "/files/${it.fileName}.${it.mimeType}"
                db.fileListDao().insert(it)
                delay(1000)
                Log.i("Tag", "onCreate: File ${it.toString()}")
                if (it.fileHash == result)
                    Log.i("Tag", "onCreate: File good hash")
            }
            db.userDao().insert(*data.users.toTypedArray())
            db.userDao().insert(data.mainUser)
            Log.i("Tag", "onCreate: Users")

            db.chatDao().insert(*data.chats.toTypedArray())
            Log.i("Tag", "onCreate: Chats")

            db.messageDao().insert(*data.messages.toTypedArray())
            Log.i("Tag", "onCreate: Messages")

            db.lastMessageDao().insert(*data.lastMessages.toTypedArray())
            Log.i("Tag", "onCreate: LastMessages")
        }*/
        enableEdgeToEdge()
        setContent {
            StartViews()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartViews() {
    var loginVerificationState by remember {
        mutableStateOf(LogInStates.NONE)
    }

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
        MainScreenViewModel(context, DatabaseRepo(AppDatabase.getInstance(context)), RemoteRepo())
    }
    StartViews()
}




