package com.scm.scm.presentation.activities

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import com.scm.scm.presentation.screens.main.MainScreen
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory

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
                delay(2000)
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
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//
//                }
                val mainViewModel by viewModels<MainScreenViewModel>{
                    MainScreenVwFactory(this ,
                        DatabaseRepo(AppDatabase.getInstance(this.applicationContext)), RemoteRepo())
                }
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(hostState = SnackBarLauncher.snackbarHostState) },
                    //topBar
                    )
                { paddingValues ->

                    MainScreen(modifier = Modifier.padding(paddingValues) ,
                        viewModel = mainViewModel ,
                        ) {

                    }

                    // LOGIN - SCREEN
                    /*LoginScreen(
                        verificationState = loginVerificationState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        onLightModeChanged = {
                            lightMode = it
                        }, lightModel = lightMode
                    ) { user, pass ->
                        lifecycleScope.launch(Dispatchers.IO) {
                            delay(3000)
                            if (Random.nextBoolean()) {
                                Logger.i("loginState" , "ture")
                                loginVerificationState = LogInStates.APPROVED
                            } else {
                                Logger.i("loginState" , "false")
                                loginVerificationState = LogInStates.WRONG_CREDENTIALS
                            }
                        }
                    }*/


                }


            }
        }
    }
}

