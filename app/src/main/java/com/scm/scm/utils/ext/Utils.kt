package com.scm.scm.utils.ext

import android.R
import android.content.Context
import android.util.TypedValue
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.scm.scm.LocalLightMode
import com.scm.scm.presentation.components.MessageTextPosition
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.NileBlue
import com.scm.scm.utils.DataStoreActions
import kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine


fun Color.lesserAlpha(value: Float = 0.5f) = copy(alpha = value)

fun Color.textAlpha() = copy(alpha = 0.5f)


object SnackBarLauncher {
    lateinit var snackbarHostState: SnackbarHostState
    lateinit var snackbarRunScop: CoroutineScope
}


@Composable
fun Context.actionBarSize(): Dp {
    with(LocalContext.current) {
        val typedValue = TypedValue()
        val mTheme = theme
        val attr = R.attr.actionBarSize
        mTheme.resolveAttribute(attr, typedValue, true)
        return TypedValue.complexToDimensionPixelSize(typedValue.data, resources.displayMetrics).dp
    }
}


// Internal state that handles preventing multiple clicks
class ClickState(private val debounceTime: Long) {
    private var lastClickTime: Long = 0
    fun isClickable(): Boolean {
        val currentTime = System.currentTimeMillis()
        return if (currentTime - lastClickTime >= debounceTime) {
            lastClickTime = currentTime
            true
        } else {
            false
        }
    }
}


@Composable
fun Modifier.safeClickable(
    debounceTime: Long = 1000L, // Optional: Set a debounce time (default 1 second)
    onClick: () -> Unit
): Modifier {
    val clickState = remember { ClickState(debounceTime) }
    return clickable(
        onClick = {
            if (clickState.isClickable()) {
                onClick()
            }
        }
    )
}


fun formatNewMessages(value: Int): String {
    return if (value >= 1000 && value < 100000) {
        // Divide by 1000 and format to 1 decimal place
        val formatted = String.format("%.1f", value / 1000.0)
        "$formatted K"
    } else if (value >= 100000) {
        val formatted = String.format("%.1f", value / 100000.0)
        "$formatted M"
    } else {
        // If number is less than 1000, show as is
        value.toString()
    }
}


@Composable
fun TextFieldDefaults.chatTextFieldColors() = colors(
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    cursorColor = IconsColor,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,

    )


@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun TopAppBarDefaults.scmTopAppBarColor() =
    topAppBarColors(
        containerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(
            0.9f
        ) else DarkModeColorTopBars
    )


@Composable
fun MessageBoxGradientColor(position: MessageTextPosition) = Brush.verticalGradient(
    if (position == MessageTextPosition.RIGHT) com.scm.scm.presentation.theme.sendBoxColors
    else if (LocalLightMode.current.value) listOf(Color.White , Color.White) else listOf(NileBlue,NileBlue)
)

@Composable
fun CalculateDpToPx(amount : Dp) = with(LocalDensity.current) {
    amount.toPx()
}


suspend fun Context.getCameraProvider() : ProcessCameraProvider =
    suspendCoroutine { continuation ->
        ProcessCameraProvider.getInstance(this).also {cameraProvider ->
            cameraProvider.addListener({
                continuation.resume(cameraProvider.get())
            } , ContextCompat.getMainExecutor(this))
        }
    }

 fun Context.storeCredentials(username : String , pass : String) {
    // save credentials of the user in encrypted mode
    DataStoreActions.saveUsername(this , username)
    DataStoreActions.savePassword(this, pass)
}

 fun Context.storeJwt(jwt : String) {
    val sp = getSharedPreferences("auth_prefs" , Context.MODE_PRIVATE)
    sp.edit().also {
        it.putString("token" , jwt)
        it.commit()
    }
}

 fun Context.storeSessionId(session : String) {
    val sp = getSharedPreferences("auth_prefs" , Context.MODE_PRIVATE)
    sp.edit().also {
        it.putString("session_id" , session)
        it.commit()
    }
}







