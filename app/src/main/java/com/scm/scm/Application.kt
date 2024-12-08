package com.scm.scm

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.preferencesDataStore
import kotlin.random.Random


val Context.dataStore by preferencesDataStore(name = "settings")



class Application : Application() {
    override fun onCreate() {
        super.onCreate()
    }



}