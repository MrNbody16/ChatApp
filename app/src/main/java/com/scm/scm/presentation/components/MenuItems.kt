package com.scm.scm.presentation.components

import android.graphics.drawable.Drawable
import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.vector.ImageVector

sealed class IconType {
    data class VectorIcon(val imageVector: ImageVector) : IconType()
    data class DrawableResource(val resId: Int) : IconType()
}


data class MenuItems(
    var textField: String,
    var contentDescription :String? ,
    var icon : IconType,
    var onClick:    (() -> Unit)
)