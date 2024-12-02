package com.scm.scm.presentation.activities

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.data
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch(Dispatchers.IO) {

            val db = AppDatabase.getInstance(this@MainActivity.applicationContext)
            Log.i("Tag", "onCreate: Starting")

            db.userDao().insert(*data.users.toTypedArray())
            Log.i("Tag", "onCreate: Users")

            db.fileListDao().insert(*data.fileItem.toTypedArray())
            Log.i("Tag", "onCreate: Files")

            db.chatDao().insert(*data.chats.toTypedArray())
            Log.i("Tag", "onCreate: Chats")

            db.messageDao().insert(*data.messages.toTypedArray())
            Log.i("Tag", "onCreate: Messages")

            db.lastMessageDao().insert(*data.lastMessages.toTypedArray())
            Log.i("Tag", "onCreate: LastMessages")
        }

        enableEdgeToEdge()
        setContent {
            ScmTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//
//                }



            }
        }
    }
}

