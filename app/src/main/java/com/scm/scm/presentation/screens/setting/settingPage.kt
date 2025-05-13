package com.scm.scm.presentation.screens.setting

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.Application
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.R
import com.scm.scm.presentation.activities.CompositionRequirement
import com.scm.scm.presentation.components.IconType
import com.scm.scm.presentation.screens.profile.Profile
import com.scm.scm.presentation.screens.profile.ProfileFab
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.DarkModeColorTopBarsLighter
import com.scm.scm.presentation.theme.DarkerWhite
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.IconsColorLighter
import com.scm.scm.presentation.theme.iconsTint
import com.scm.scm.presentation.viewmodel.SettingsViewModel
import com.scm.scm.presentation.viewmodel.factories.SettingsVmFactory
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import java.util.InputMismatchException

data class SetItem(
    var textField: String,
    var contentDescription: String?,
    var icon: IconType,
    var onClick: (() -> Unit)
) {
    companion object {
        fun chatMediaSelectTabs() = listOf<SetItem>(
            SetItem(textField = "Gallery" , contentDescription = "Gallery" , icon = IconType.VectorIcon(Icons.Rounded.Image) , onClick = {}),
            SetItem(textField = "File" , contentDescription = "File" , icon = IconType.VectorIcon(Icons.Rounded.InsertDriveFile) , onClick = {}),
            SetItem(textField = "Music" , contentDescription = "Music" , icon = IconType.VectorIcon(Icons.Rounded.MusicNote) , onClick = {}),
            SetItem(textField = "Contacts" , contentDescription = "Contacts" , icon = IconType.VectorIcon(Icons.Rounded.Person) , onClick = {})
        )
    }
}

@Composable
fun SettingItem(
    setItems: List<SetItem>,
    title: String
) {
    Box(
        modifier = Modifier.background(color = if (LocalLightMode.current.value) Color.White else DarkModeColorTopBarsLighter)
    ) {
        Column(modifier = Modifier.padding(start = 20.dp, end = 0.dp)
            .background(if (LocalLightMode.current.value) Color.White else DarkModeColorTopBarsLighter)) {
            Text(
                text = title,
                modifier = Modifier.padding(start = 0.dp, top = 16.dp, bottom = 8.dp, end = 16.dp),
                fontSize = 18.sp,
                color = IconsColor
            )
            setItems.forEach {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (it.icon is IconType.VectorIcon) {
                        Icon(
                            modifier = Modifier.size(Consts.IconSize),
                            imageVector = (it.icon as IconType.VectorIcon).imageVector,
                            contentDescription = it.textField,
                            tint = iconsTint()
                        )
                    } else if (it.icon is IconType.DrawableResource) {
                        Icon(
                            modifier = Modifier.size(Consts.IconSize),
                            painter = painterResource((it.icon as IconType.DrawableResource).resId),
                            contentDescription = it.textField,
                            tint = iconsTint()
                        )
                    } else throw InputMismatchException("Image should be either VectorImage or Painter")
                    Spacer(Modifier.width(18.dp))
                    Column() {
                        Text(
                            text = it.textField,
                            modifier = Modifier.padding(top = 20.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(top = 20.dp),
                            thickness = 1.dp,
                            color = if (LocalLightMode.current.value) DarkerWhite else DarkModeColor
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
        SetItem(
            "Notifications and Sounds",
            null,
            IconType.VectorIcon(Icons.Outlined.Notifications),
            {}),
        SetItem("Data and Storage", null, IconType.VectorIcon(Icons.Outlined.AccessTime), {}),
        SetItem("Power Saving", null, IconType.DrawableResource(R.drawable.ic_battery), {}),
        SetItem("Chat Folders", null, IconType.VectorIcon(Icons.Outlined.Folder), {}),
        SetItem("Devices", null, IconType.VectorIcon(Icons.Outlined.Devices), {}),
        SetItem("Language", null, IconType.VectorIcon(Icons.Outlined.Language), {})
    )
    var settingItem2 = listOf(
        SetItem(
            "Ask a Question",
            null,
            IconType.DrawableResource(R.drawable.ic_chat_round_dots),
            {}),
        SetItem("Telegram FAQ", null, IconType.DrawableResource(R.drawable.ic_question_circle), {}),
        SetItem(
            "Privacy Policy",
            null,
            IconType.DrawableResource(R.drawable.ic_secure_shield_password),
            {}),
    )

    Column() {
        SettingItem(settingItem1, "Setting")
        Spacer(modifier = Modifier.height(20.dp))
        SettingItem(settingItem2, "Help")
    }


}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPrev() {
    CompositionRequirement {
        SettingsScreen(
            viewModel = viewModel<SettingsViewModel>(factory = SettingsVmFactory(context = LocalContext.current))
        )
    }
}

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel
) {
    val mainUserProfile by viewModel.mainUserProfile.collectAsStateWithLifecycle()
    val mainUser by viewModel.mainUser.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navigation = LocalNavController.current
    val userStatus by viewModel.userStatus.collectAsStateWithLifecycle()
    val lightMode by LocalLightMode.current

    var settingItem1 = listOf(
        SetItem("Chat Setting", null, IconType.DrawableResource(R.drawable.ic_chat), {}),
        SetItem("Privacy and Security", null, IconType.VectorIcon(Icons.Outlined.Lock), {}),
        SetItem(
            "Notifications and Sounds",
            null,
            IconType.VectorIcon(Icons.Outlined.Notifications),
            {}),
        SetItem("Data and Storage", null, IconType.VectorIcon(Icons.Outlined.AccessTime), {}),
//        SetItem("Power Saving", null, IconType.DrawableResource(R.drawable.ic_battery), {}),
//        SetItem("Chat Folders", null, IconType.VectorIcon(Icons.Outlined.Folder), {}),
//        SetItem("Devices", null, IconType.VectorIcon(Icons.Outlined.Devices), {}),
        SetItem("Language", null, IconType.VectorIcon(Icons.Outlined.Language), {})
    )


    Column(modifier = Modifier.fillMaxSize()) {
        // this box prevents the status bar color being white
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .background(
                    if (LocalLightMode.current.value) Chambray.lesserAlpha(
                        0.9f
                    ) else DarkModeColorTopBars
                )
        )
        Profile(
            mainContent = {
                item {
                    Column(
                        Modifier
                            .background(if (LocalLightMode.current.value) Color.White else DarkModeColorTopBarsLighter)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                        )
                        {
                            Text(
                                text = stringResource(R.string.account),
                                color = IconsColor,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(top = 16.dp, start = 24.dp)
                            )
                            Box(modifier = Modifier
                                .fillMaxWidth()
                                .safeClickable {

                                }) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = mainUser.scmNumber,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = stringResource(R.string.scmNumber),
                                        color = MaterialTheme.colorScheme.onSurface.lesserAlpha(
                                            0.6f
                                        ),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                        }
                    }

                }
                item {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth(), 16.dp, if (LocalLightMode.current.value) DarkerWhite else Color.Transparent
                    )
                }
                item {
                    SettingItem(settingItem1, "Setting")
                }
            },
            profileItem = mainUserProfile,
            status = userStatus,
            name = mainUser.name,
            actions = listOf(),
            onBackPress = {
                navigation.popBackStack()
            },
            profileFab = ProfileFab(Icons.Outlined.AddAPhoto, {
                Toast.makeText(context, "Adding new profile Image not implemented yet", Toast.LENGTH_LONG).show()
            })
        )
    }
}
