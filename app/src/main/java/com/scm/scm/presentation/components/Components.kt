package com.scm.scm.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.safeClickable
import java.util.InputMismatchException

object Components {

    @Composable
    fun RowWithIcon(
        image: Any,
        titleText: String,
        onClick:
            () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeClickable {
                onClick.invoke()
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                if (image is ImageVector) {
                    Icon(
                        modifier = Modifier.size(Consts.IconSize),
                        imageVector = image,
                        contentDescription = titleText,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                } else if (image is Painter) {
                    Icon(
                        modifier = Modifier.size(Consts.IconSize),
                        painter = image,
                        contentDescription = titleText,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                } else throw InputMismatchException("Image should be either VectorImage or Painter")
                Spacer(Modifier.width(16.dp))
                Text(
                    text = titleText,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RowWithIconPrev() {
    Components.RowWithIcon(Icons.Outlined.Group, titleText = "New Group") {}
}