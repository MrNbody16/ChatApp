package com.scm.scm

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.preferencesDataStore


val Context.dataStore by preferencesDataStore(name = "settings")
class Application : Application() {
    override fun onCreate() {
        super.onCreate()
    }



}