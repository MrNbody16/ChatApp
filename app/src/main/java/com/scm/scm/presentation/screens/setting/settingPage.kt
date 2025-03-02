package com.scm.scm.presentation.screens.setting

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.presentation.components.IconType
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlpha
import java.util.InputMismatchException

data class SetItem(
    var textField: String,
    var contentDescription: String?,
    var icon: IconType,
    var onClick: (() -> Unit)
)

@Composable
fun SettingItem(
    setItems: List<SetItem>,
    title: String
) {

        Box(
            modifier = Modifier.background(color = if (LocalLightMode.current.value) Color.White else DarkModeColor)
        ) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 0.dp)) {
                Text(text = title , modifier = Modifier.padding(start = 0.dp , top = 16.dp, bottom = 8.dp , end = 16.dp) , fontSize = 18.sp , color = IconsColor )
                setItems.forEach {
                    Row(verticalAlignment = Alignment.CenterVertically) {
//                    Icon(imageVector = Default.Lock, contentDescription = null)
                        if (it.icon is IconType.VectorIcon) {
                            Icon(
                                modifier = Modifier.size(Consts.IconSize),
                                imageVector = (it.icon as IconType.VectorIcon).imageVector,
                                contentDescription = it.textField,
                                tint = if (LocalLightMode.current.value) MaterialTheme.colorScheme.onSurface.lesserAlpha(0.6f) else MaterialTheme.colorScheme.surface.lesserAlpha(0.6f)
                            )
                        } else if (it.icon is IconType.DrawableResource) {
                            Icon(
                                modifier = Modifier.size(Consts.IconSize),
                                painter = painterResource((it.icon as IconType.DrawableResource).resId),
                                contentDescription = it.textField,
                                tint = if (LocalLightMode.current.value) MaterialTheme.colorScheme.onSurface.lesserAlpha(0.6f) else MaterialTheme.colorScheme.surface.lesserAlpha(0.6f)
                            )
                        } else throw InputMismatchException("Image should be either VectorImage or Painter")
                        Spacer(Modifier.width(18.dp))
                        Column() {
                            Text(text = it.textField, modifier = Modifier.padding(top = 20.dp) , color = if (LocalLightMode.current.value) DarkModeColor else Color.White)
                            HorizontalDivider(
                                modifier = Modifier.padding(top = 20.dp),
                                thickness = 1.dp,
                                color = Color.Black
                            )

                        }

                    }
                }


            }

        }

//        Spacer(modifier = Modifier.height(20.dp))





}

@Preview
@Composable
private fun SettingItemPrev() {
    var settingItem1 = listOf(
        SetItem("Chat Setting", null, IconType.DrawableResource(R.drawable.ic_chat), {}),
        SetItem("Privacy and Security", null, IconType.VectorIcon(Icons.Outlined.Lock), {}),
        SetItem("Notifications and Sounds", null, IconType.VectorIcon(Icons.Outlined.Notifications), {}),
        SetItem("Data and Storage", null, IconType.VectorIcon(Icons.Outlined.AccessTime), {}),
        SetItem("Power Saving", null, IconType.DrawableResource(R.drawable.ic_battery), {}),
        SetItem("Chat Folders", null, IconType.VectorIcon(Icons.Outlined.Folder), {}),
        SetItem("Devices", null, IconType.VectorIcon(Icons.Outlined.Devices), {}),
        SetItem("Language", null, IconType.VectorIcon(Icons.Outlined.Language), {})
    )
    var settingItem2 = listOf(
        SetItem("Ask a Question", null, IconType.DrawableResource(R.drawable.ic_chat_round_dots), {}),
        SetItem("Telegram FAQ", null, IconType.DrawableResource(R.drawable.ic_question_circle), {}),
        SetItem("Privacy Policy", null, IconType.DrawableResource(R.drawable.ic_secure_shield_password), {}),
    )

    Column() {
        SettingItem(settingItem1 , "Setting")
        Spacer(modifier = Modifier.height(20.dp))
        SettingItem(settingItem2 , "Help")
    }


}


@Composable
fun SettingPage(modifier: Modifier = Modifier) {


}