package com.scm.scm.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults.contentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import java.util.InputMismatchException

object Components {

    val menuItems = listOf(
        MenuItems(
            textField = "Search",
            icon = IconType.VectorIcon(Icons.Outlined.Search),
            onClick = { println("Home clicked!") },
            contentDescription = null
        ),
        MenuItems(
            textField = "Clear history",
            icon = IconType.DrawableResource(R.drawable.broom),
            onClick = { println("Profile clicked!") },
            contentDescription = null
        ),
        MenuItems(
            textField = "Delete chat",
            icon = IconType.VectorIcon(Icons.Outlined.Delete),
            onClick = { println("Profile clicked!") },
            contentDescription = null
        )
    )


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



@Composable
fun DropdownMenuWithDetails(items: List<MenuItems>) {
    var expanded by remember { mutableStateOf(false) }
    val light = LocalLightMode.current



    Box(
        modifier = Modifier
//            .padding(16.dp)
    ) {
        IconButton(onClick = { expanded = !expanded }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Color.White)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(if(LocalLightMode.current.value) Color.White else DarkModeColorTopBars).width(172.dp),
//            offset = DpOffset(x = 0.dp, y = (-4).dp)
        ) {
            items.forEach{
                DropdownMenuItem(
                    text = { Text(text = it.textField, color = contentColor , fontSize = 16.sp )  },
                    leadingIcon = {
                        when(it.icon){
                            is IconType.DrawableResource -> Icon(
                                painter = painterResource((it.icon as IconType.DrawableResource).resId),
                                contentDescription = it.contentDescription,
                                tint = if(LocalLightMode.current.value) Color.Black.lesserAlpha(0.6f) else Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                            is IconType.VectorIcon -> Icon(
                                imageVector = (it.icon as IconType.VectorIcon).imageVector,
                                contentDescription = null,
                                tint = if(LocalLightMode.current.value) Color.Black.lesserAlpha(0.6f) else Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    },
                    onClick = {
                        println("Dropdown item clicked: ${it.textField}") // Debug log
                        it.onClick()
                        expanded = false
                    }
                )

            }

        }
    }
}
