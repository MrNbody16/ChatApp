package com.scm.scm.utils.ext

import android.R
import android.content.Context
import android.util.TypedValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.scm.scm.LocalLightMode
import com.scm.scm.presentation.theme.IconsColor
import kotlinx.coroutines.CoroutineScope
import kotlin.random.Random


fun Color.lesserAlphaText(value : Float = 0.5f) = copy(alpha = value)


object SnackBarLauncher {
    lateinit var snackbarHostState: SnackbarHostState
    lateinit var snackbarRunScop : CoroutineScope
}


@Composable
fun Context.actionBarSize() : Dp {
        with(LocalContext.current) {
            val typedValue = TypedValue()
            val mTheme = theme
            val attr = R.attr.actionBarSize
            mTheme.resolveAttribute(attr , typedValue , true)
            return TypedValue.complexToDimensionPixelSize(typedValue.data , resources.displayMetrics).dp
        }
}


fun formatNewMessages(value : Int): String {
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
    cursorColor = IconsColor ,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface ,
    focusedContainerColor = Color.Transparent ,
    unfocusedContainerColor = Color.Transparent ,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
)



