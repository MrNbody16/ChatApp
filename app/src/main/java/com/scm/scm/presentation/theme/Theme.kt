package com.scm.scm.presentation.theme

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.scm.scm.LocalLightMode
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.SnackBarLauncher.snackbarHostState
import com.scm.scm.utils.ext.SnackBarLauncher.snackbarRunScop

/*
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    */
/* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    *//*

)

@Composable
fun ScmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}*/

private val DarkColorScheme = darkColorScheme(
    primary = NileBlue, // Darker base color
    secondary = Chambray, // A shade lighter than primary
    tertiary = ShipCove, // A soft complementary color
    background = Color(0xFF101820), // A near-black background
    surface = NileBlue, // Consistent with the dark aesthetic
    onPrimary = LinkWater, // Contrasting text color on primary
    onSecondary = LinkWater, // Contrasting text color on secondary
    onTertiary = Color.White, // Contrasting text on tertiary
    onBackground = Color.White, // Light text on dark background
    onSurface = Color.White, // Light text on dark surface
)

private val LightColorScheme = lightColorScheme(
    primary = RegentStBlue, // A lighter base color
    secondary = LinkWater, // Even lighter secondary
    tertiary = ShipCove, // Adding some contrast
    background = Color(0xFFFFFBFE), // Default light background
    surface = Color(0xFFFFFBFE), // Default light surface
    onPrimary = NileBlue, // Contrasting text on primary
    onSecondary = NileBlue, // Contrasting text on secondary
    onTertiary = NileBlue, // Contrasting text on tertiary
    onBackground = NileBlue, // Dark text on light background
    onSurface = NileBlue // Dark text on light surface
)

lateinit var sendBoxColors: List<Color>


@Composable
fun ScmTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    sendBoxColors = if (darkTheme) listOf(
        Color(0xFF6A4BFF), // Start - Purple
        Color(0xFF4A9CFF)
    ) else
        listOf(
//            Color(0xFFB0F2B6), // Start - Light green
//            Color(0xFFCFF6CF)
//            Color(0xFFD4FBD9), // Start - Lighter Green
//            Color(0xFFE8FEE5)
            Color(0xFFE4FCE7), // Start - Very light green
            Color(0xFFF4FFF5)
        )

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )

}
