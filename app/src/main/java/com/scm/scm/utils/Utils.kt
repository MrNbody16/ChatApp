package com.scm.scm.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.scm.scm.dataStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map


fun generateRandomString(length: Int): String {
    val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    return (1..length)
        .map { chars.random() }
        .joinToString("")
}

fun generateRandomScm(length: Int) : String {
    val chars = "0123456789"
    return (1 .. length)
        .map { chars.random() }
        .joinToString("")
}

object DataStoreActions {
     private val scope : CoroutineScope by lazy {
         CoroutineScope(Dispatchers.IO + Job())
     }
    fun saveUsername(context : Context, username : String) {
        scope.launch {
            context.dataStore.edit {
                it[stringPreferencesKey("username")] = username
            }
        }
    }

    fun savePassword(context : Context , password : String) {
        scope.launch{
            context.dataStore.edit {
                it[stringPreferencesKey("password")] = password
            }
        }
    }

    fun username(context : Context) : Flow<String?> {
        return context.dataStore.data.map { preferences ->
            preferences[stringPreferencesKey("username")]
        }
    }

    fun password(context : Context) : Flow<String?> {
        return  context.dataStore.data.map { preferences ->
            preferences[stringPreferencesKey("password")]
        }
    }
}