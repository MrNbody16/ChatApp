package com.scm.scm.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.lighten

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)



val NileBlue = Color(0xFF192A4D)
val Chambray = Color(0xFF3D5A8A)
val ShipCove = Color(0xFF7A9BC2)
val RegentStBlue = Color(0xFFA3C7E0)
val LinkWater = Color(0xFFD0E4F1)
val IconsColor = Color(0xFF50A7EA)
//val IconsColorLighter = Color(0xFF87CEEB)
val IconsColorLighter = Color(0xFF79C4FC)
val DarkerWhite = Color(0xFFF0F0F0)
//val DarkModeColor = Color(0xFF1D2733)
val DarkModeColor = Color(0xFF151E27)
val DarkModeColorTopBars = Color(0xFF263244)
val DarkModeColorTopBarsLighter = Color(0xFF1D2733)
val LightMessageStatusColor = Color(0xFF68935E)
val NameColor = Color(0xFFE8AB5A)
val ErrorRedOrange = Color(0xFFDA4F3F)


@Composable
fun iconsTint()
    = MaterialTheme.colorScheme.onSurface.lesserAlpha(
        0.6f
    )


fun replayGradientBrush() = Brush.horizontalGradient(
    colors = listOf(
        NameColor.lesserAlpha(0.6f), // start (lighter)
        NameColor.lesserAlpha(0.6f) // end (base color)
    )
)

