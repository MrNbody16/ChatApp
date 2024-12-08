package com.scm.scm.utils.ext

import android.content.Context
import android.util.TypedValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope


fun Color.lesserAlphaText() = copy(alpha = 0.5f)


object SnackBarLauncher {
    lateinit var snackbarHostState: SnackbarHostState
    lateinit var snackbarRunScop : CoroutineScope
}


@Composable
fun Context.actionBarSize() : Dp {
        with(LocalContext.current) {
            val typedValue = TypedValue()
            val mTheme = theme
            val attr = android.R.attr.actionBarSize
            mTheme.resolveAttribute(attr , typedValue , true)
            return TypedValue.complexToDimensionPixelSize(typedValue.data , resources.displayMetrics).dp
        }
}