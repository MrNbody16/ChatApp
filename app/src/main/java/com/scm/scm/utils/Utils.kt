package com.scm.scm.utils

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.view.ViewTreeObserver
import androidx.camera.core.ImageProxy
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FrontHand
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import android.graphics.Matrix
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.scm.scm.authDataStore
import com.scm.scm.dataStore
import com.scm.scm.network.model.MeResponse
import com.scm.scm.presentation.screens.chats.ChatInputRow
import com.scm.scm.presentation.screens.chats.EmojiPicker
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.text.BreakIterator
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.random.Random


fun generateRandomString(length: Int): String {
    val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
    return (1..length)
        .map { chars.random() }
        .joinToString("")
}


// Helper function to generate random IP addresses
fun generateRandomIp(): String {
    return (1..4).joinToString(".") { Random.nextInt(0, 256).toString() }
}


fun generateRandomScm(length: Int): String {
    val chars = "0123456789"
    return (1..length)
        .map { chars.random() }
        .joinToString("")
}

object DataStoreActions {
    private val scope: CoroutineScope by lazy {
        CoroutineScope(Dispatchers.IO + Job())
    }

    fun saveUsername(context: Context, username: String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("username")] = username
            }
        }
    }

    fun saveCredentials(context: Context , username : String , pass : String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("username")] = username
                it[stringPreferencesKey("password")] = pass
            }

        }
    }

    fun savePassword(context: Context, password: String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("password")] = password
            }
        }
    }

    fun saveScmNumber(context : Context , scmNumber :String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("scmNumber")] = scmNumber
            }
        }
    }

    fun saveMasterKey(context : Context , master : String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("master")] = master
            }
        }
    }

    fun saveUserId(context : Context , id :String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("id")] = id
            }
        }
    }

    fun saveName(context : Context , name :String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("name")] = name
            }
        }
    }

    fun saveAccess(context : Context , access :Int) {
        scope.launch {
            context.authDataStore.edit {
                it[intPreferencesKey("access")] = access
            }
        }
    }

    fun savePublic(context : Context , public : String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("public")] = public
            }
        }
    }

    fun savePrivate(context : Context , private : String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("private")] = private
            }
        }
    }

    fun saveMe(context : Context , me : MeResponse) {
        scope.launch {
            saveUsername(context , me.username)
            saveUserId(context , me.uuid)
            saveScmNumber(context , me.number)
            saveName(context , me.name)
            saveAccess(context , me.access)
            savePublic(context , me.public)
            savePrivate(context , me.private)
        }
    }

    fun userPublic(context: Context): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("public")]
        }
    }

    fun userPrivate(context: Context): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("private")]
        }
    }

    fun masterKey(context: Context): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("master")]
        }
    }


    fun name(context: Context): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("name")]
        }
    }

    fun access(context: Context): Flow<Int?> {
        return context.authDataStore.data.map { preferences ->
            preferences[intPreferencesKey("access")]
        }
    }




    fun userId(context: Context): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("id")]
        }
    }

    fun username(context: Context): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("username")]
        }
    }

    fun scmNumber(context : Context) : Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("scmNumber")]
        }
    }





    fun password(context: Context): Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("password")]
        }
    }

    fun sessionId(context : Context) : Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("sessionId")]
        }
    }

    fun saveSessionId(context: Context, session: String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("sessionId")] = session
            }
        }
    }

    fun jwt(context : Context) : Flow<String?> {
        return context.authDataStore.data.map { preferences ->
            preferences[stringPreferencesKey("jwt")]
        }
    }

    fun saveJwt(context: Context, jwt: String) {
        scope.launch {
            context.authDataStore.edit {
                it[stringPreferencesKey("jwt")] = jwt
            }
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


fun lighten(color: Color, factor: Float = 0.7f, alpha: Float): Color {
    return Color(
        red = color.red + (1 - color.red) * factor,
        green = color.green + (1 - color.green) * factor,
        blue = color.blue + (1 - color.blue) * factor,
        alpha = alpha
    )
}

fun generateColoredBitmap(
    color: Color = randomColor(),
    width: Int,
    height: Int
): android.graphics.Bitmap {
    val bitmap = android.graphics.Bitmap.createBitmap(
        width,
        height,
        android.graphics.Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint().apply {
        setColor(
            android.graphics.Color.rgb(
                (color.red * 255).toInt(),
                (color.green * 255).toInt(),
                (color.blue * 255).toInt()
            )
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
    return bitmap
}

// has bug
fun chatDateFormatter(date: Date): String {
    val calendar = Calendar.getInstance().apply { time = date }
    val now = Calendar.getInstance()
    return when {
        // Case 1: Same day
        calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR) -> {
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date)
        }
        // Case 2: Same week (and same year)
        calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                calendar.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR) -> {
            SimpleDateFormat("EEE", Locale.getDefault()).format(date)
        }
        // Case 3: Same year, different week
        calendar.get(Calendar.YEAR) == now.get(Calendar.YEAR) -> {
            SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
        }
        // Case 4: Different year
        else -> {
            SimpleDateFormat("dd:MM:yy", Locale.getDefault()).format(date)
        }
    }
}

fun formatDateToTimeWithAMPM(date: Date): String {
    // Create a SimpleDateFormat instance with the desired format
    val dateFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
    // Format the date to a string
    dateFormat.timeZone = TimeZone.getDefault()
    return dateFormat.format(date)
}

fun normalizeAmplitudes(input: List<Int>): List<Int> {
    val max = input.maxOrNull()?.takeIf { it > 0 } ?: 1
    return input.map { (it * 100) / max }
}

fun formatDateWithAt(date: Date): String {
    // Define the pattern for formatting the date
    val dateFormat = SimpleDateFormat("MMM dd 'at' h:mm a", Locale.getDefault())

    // Format the date
    return dateFormat.format(date)
}

const val FILES_DIR = "/files"

/**
 * Stores the given file into app dirs
 * this fun can be modified later into something that shows progress and download a file from remote
 * **/
fun storeFilesFromRemote(
    context: Context,
    originalFileName: String,
    fileName: String,
    mimeType: String,
    subDirs: String
): String? {
    var inputStream: InputStream? = null
    var outputStream: OutputStream? = null
    return try {
        val subDirsFile = File(context.filesDir, subDirs)
        if (!subDirsFile.exists()) subDirsFile.mkdirs()
        if (!subDirsFile.canRead()) subDirsFile.setReadable(true)
        val outputFile = File(subDirsFile, "$fileName.$mimeType")
        inputStream = context.assets.open("$originalFileName.$mimeType")
        //skis the already downloaded parts
        if (outputFile.exists())
            inputStream.skip(if (outputFile.exists()) outputFile.length() else 0L)
        else
            outputFile.createNewFile()
        outputStream = FileOutputStream(outputFile, true)
        inputStream.copyTo(outputStream)
        outputStream.flush()
        getMD5HashForFile(outputFile)
    } catch (e: IOException) {
        Logger.e("storeFileFromResources", "Failed to download file ", e)
        null
    } finally {
        inputStream?.close()
        outputStream?.close()
    }
}


fun getMD5HashForFile(file: File): String? {
    return try {
        val digest = MessageDigest.getInstance("MD5")
        val buffer = ByteArray(1024)
        val inputStream = FileInputStream(file)

        var bytesRead: Int
        while (inputStream.read(buffer).also { bytesRead = it } != -1) {
            digest.update(buffer, 0, bytesRead)
        }

        val md5Bytes = digest.digest()
        md5Bytes.joinToString("") { "%02x".format(it) } // Convert byte array to hex string
    } catch (e: IOException) {
        Logger.e("getMD5HashForFile", "Failed to calculate MD5 hash", e)
        null
    }
}


enum class Keyboard {
    Opened, Closed
}

@Composable
fun keyboardAsState(): State<Keyboard> {
    val keyboardState = remember { mutableStateOf(Keyboard.Closed) }
    val view = LocalView.current
    DisposableEffect(view) {
        val onGlobalListener = ViewTreeObserver.OnGlobalLayoutListener {
            val rect = Rect()
            view.getWindowVisibleDisplayFrame(rect)
            val screenHeight = view.rootView.height
            val keypadHeight = screenHeight - rect.bottom
            keyboardState.value = if (keypadHeight > screenHeight * 0.15) {
                Keyboard.Opened
            } else {
                Keyboard.Closed
            }
        }
        view.viewTreeObserver.addOnGlobalLayoutListener(onGlobalListener)

        onDispose {
            view.viewTreeObserver.removeOnGlobalLayoutListener(onGlobalListener)
        }
    }
    return keyboardState
}


@Composable
fun categoryToIcon(category: String): ImageVector {
    return when (category) {
        "Smileys & Emotion" -> Icons.Rounded.Mood
        "Animals & Nature" -> Icons.Rounded.Pets
        "People & Body" -> Icons.Rounded.FrontHand
        "Food & Drink" -> Icons.Rounded.Restaurant
        "Activities" -> Icons.Rounded.SportsSoccer
        "Travel & Places" -> Icons.Rounded.DirectionsCar
        "Objects" -> Icons.Rounded.Lightbulb
        "Symbols" -> Icons.Rounded.Star
        "Flags" -> Icons.Rounded.Flag
        else -> Icons.AutoMirrored.Rounded.Help
    }
}


@Composable
fun rememberKeyboardHeight(): State<Int> {
    val context = LocalContext.current
    val view = LocalView.current
    val keyboardHeight = remember { mutableStateOf(0) }

    DisposableEffect(view) {
        val rootView = view.rootView
        val rect = android.graphics.Rect()

        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            rootView.getWindowVisibleDisplayFrame(rect)
            val screenHeight = rootView.height
            val visibleHeight = rect.height()
            val heightDiff = screenHeight - visibleHeight

            // Threshold to filter out status/nav bars
            if (heightDiff > screenHeight * 0.15) {
                keyboardHeight.value = heightDiff
            } else {
                keyboardHeight.value = 0
            }
        }

        rootView.viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose {
            rootView.viewTreeObserver.removeOnGlobalLayoutListener(listener)
        }
    }

    return keyboardHeight
}

fun extractFrameFromVideo(context: Context, videoUri: Uri, timeMs: Long): Bitmap? {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, videoUri) // Use URI as the data source
        retriever.getFrameAtTime(timeMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    } finally {
        retriever.release()
    }
}

fun imageProxyToBitmap(image: ImageProxy, mirrorHorizontally: Boolean = false): Bitmap {
    val buffer = image.planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)

    val originalBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

    val rotationDegrees = image.imageInfo.rotationDegrees
    val matrix = Matrix().apply {
        postRotate(rotationDegrees.toFloat())
        if (mirrorHorizontally) {
            postScale(-1f, 1f) // Flip horizontally
        }
    }

    val rotatedBitmap = Bitmap.createBitmap(
        originalBitmap,
        0, 0,
        originalBitmap.width,
        originalBitmap.height,
        matrix,
        true
    )

    originalBitmap.recycle() // Recycle old bitmap to free memory
    return rotatedBitmap
}


/**
 * handles each backSpace press in the [EmojiPicker] and removes the corresponding character (its either a character or emoji)
 * */
fun handleBackspace(input: TextFieldValue): TextFieldValue {
    val text = input.text
    val cursor = input.selection.start
    if (cursor <= 0) return input
    val iterator = BreakIterator.getCharacterInstance(Locale.getDefault())
    iterator.setText(text)
    val prevBoundary = iterator.preceding(cursor)
    if (prevBoundary == BreakIterator.DONE) return input
    val newText = text.removeRange(prevBoundary, cursor)
    return TextFieldValue(
        text = newText,
        selection = TextRange(prevBoundary)
    )
}

/**
 * enters a new emoji into the [ChatInputRow]
 * */
fun insertEmojiAtCursor(input: TextFieldValue, emoji: String): TextFieldValue {
    val text = input.text
    val cursor = input.selection.start
    val newText = buildString {
        append(text.substring(0, cursor))
        append(emoji)
        append(text.substring(cursor))
    }
    val newCursor = cursor + emoji.length
    return TextFieldValue(
        text = newText,
        selection = TextRange(newCursor)
    )
}


fun Context.checkVideosCacheDir() : File {
    return File(cacheDir , "videos").also {
        if(!it.exists())
            it.mkdirs()
    }
}

fun createVideoFile(context : Context , filename : String) : File {
    val videoCache = context.checkVideosCacheDir()
    return File(videoCache , filename).also {
        if (it.exists())
            it.delete()
    }
}

@Composable
fun statusBarHeight() : Dp {
    val insets = WindowInsets.statusBars
    return with(LocalDensity.current) {
        insets.getTop(this).toDp()
    }
}




