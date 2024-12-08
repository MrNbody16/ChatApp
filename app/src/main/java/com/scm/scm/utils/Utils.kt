package com.scm.scm.utils

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.scm.scm.dataStore
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random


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

fun randomColor(): Color {
    val randomColor = Color(
        red = Random.nextFloat(),
        green = Random.nextFloat(),
        blue = Random.nextFloat(),
        alpha = 1f // Fully opaque
    )
    return randomColor
}


fun generateColoredBitmap(color : Color = randomColor() , width : Int , height : Int) : android.graphics.Bitmap {
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint().apply {
        setColor(android.graphics.Color.rgb(
            (color.red * 255).toInt() ,
            (color.green * 255).toInt() ,
            (color.blue * 255).toInt()
        ))
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    return bitmap
}


fun chatDateFormatter(date : Date) : String {
    val calendar = Calendar.getInstance()
    calendar.time = date
    val currentCalender = Calendar.getInstance()
    if (calendar.get(Calendar.YEAR) == currentCalender.get(Calendar.YEAR) &&
        calendar.get(Calendar.DAY_OF_YEAR) == currentCalender.get(Calendar.DAY_OF_YEAR)) {
        val timeFormat = SimpleDateFormat("hh:mm a" , Locale.getDefault())
        return timeFormat.format(date)
    }

    val diffInMillis = currentCalender.timeInMillis  - calendar.timeInMillis
    val oneDayInMillis = 1000 * 60 * 60 * 24
    if (diffInMillis <= (oneDayInMillis * 7)) {
        val dayOfWeek = SimpleDateFormat("EEE" , Locale.getDefault())
        return dayOfWeek.format(date)
    }

    if (calendar.get(Calendar.YEAR) == currentCalender.get(Calendar.YEAR)) {
        val monthDayFormat = SimpleDateFormat("mmm dd" , Locale.getDefault())
        return monthDayFormat.format(date)
    }

    val yearFormat = SimpleDateFormat("dd:MM:yy" , Locale.getDefault())
    return yearFormat.format(date)

}