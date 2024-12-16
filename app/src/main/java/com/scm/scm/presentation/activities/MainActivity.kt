package com.scm.scm.presentation.activities

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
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
import com.scm.scm.data.repository.DatabaseRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.presentation.screens.login.LoginScreen
import com.scm.scm.presentation.screens.main.MainScreen
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import com.scm.scm.utils.Logger
import com.scm.scm.utils.ext.lesserAlphaText
import kotlin.getValue
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch(Dispatchers.IO) {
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
            Log.i("Tag", "onCreate: Users")

            db.chatDao().insert(*data.chats.toTypedArray())
            Log.i("Tag", "onCreate: Chats")

            db.messageDao().insert(*data.messages.toTypedArray())
            Log.i("Tag", "onCreate: Messages")

            db.lastMessageDao().insert(*data.lastMessages.toTypedArray())
            Log.i("Tag", "onCreate: LastMessages")
        }
        enableEdgeToEdge()
        setContent {
            val mainViewModel by viewModels<MainScreenViewModel> {
                MainScreenVwFactory(
                    this,
                    DatabaseRepo(AppDatabase.getInstance(this.applicationContext)), RemoteRepo()
                )
            }
            StartViews(mainViewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartViews(mainViewModel: MainScreenViewModel) {
    SnackBarLauncher.apply {
        snackbarHostState = remember {
            SnackbarHostState()
        }
        snackbarRunScop = rememberCoroutineScope()
    }
    var lightMode by remember {
        mutableStateOf(true)
    }
    var loginVerificationState by remember {
        mutableStateOf(LogInStates.NONE)
    }
    ScmTheme(darkTheme = !lightMode) {

    }
}

@Preview(showBackground = true)
@Composable
private fun TopAppBarStatePrev() {
    val context = LocalContext.current
    val viewModel = remember {
        MainScreenViewModel(context, DatabaseRepo(AppDatabase.getInstance(context)), RemoteRepo())
    }
    StartViews(viewModel)
}




