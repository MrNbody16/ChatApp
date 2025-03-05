package com.scm.scm.presentation.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.DarkModeColorTopBarsLighter
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.presentation.viewmodel.ChatProfileViewModel
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable


@Composable
fun ChatProfileScreen(
    viewModel : ChatProfileViewModel ,
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val chat by viewModel.chat.collectAsStateWithLifecycle()
    val images by viewModel.messages.collectAsStateWithLifecycle()

    Column (modifier = Modifier.fillMaxSize()
        ) {
        // this box prevents the status bar color being white
        Box(modifier = Modifier.fillMaxWidth()
            .height(WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            .background(
                if (LocalLightMode.current.value) Chambray.lesserAlpha(
                    0.9f
                ) else DarkModeColorTopBars
            ))
        Profile(
            mainContent = {
                item {
                    var notificationState = remember {
                        mutableStateOf(true)
                    }
                    Column(
                        Modifier
                        .background(if (LocalLightMode.current.value) Color.White else DarkModeColorTopBarsLighter)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp))

                        {
                            Text(
                                text = stringResource(R.string.info),
                                color = IconsColor,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(top = 16.dp, start = 16.dp)
                            )
                            Box(modifier = Modifier.safeClickable {

                            }) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "+42777",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "Mobile",
                                        color = MaterialTheme.colorScheme.onSurface.lesserAlpha(0.6f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Box(modifier = Modifier
                                .fillMaxWidth()
                                .safeClickable {
                                    notificationState.value = !notificationState.value
                                }) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.notifications),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = if (notificationState.value) "On" else "Off",
                                        color = MaterialTheme.colorScheme.onSurface.lesserAlpha(0.6f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row(
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                    Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VerticalDivider(
                                        modifier = Modifier.height(24.dp),
                                        thickness = 1.dp,
                                        color = MaterialTheme.colorScheme.onSurface.lesserAlpha(0.5f)
                                    )
                                    // change into custom
                                    Switch(
                                        checked = notificationState.value,
                                        onCheckedChange = { notificationState.value = it },
                                        modifier = Modifier
                                            .padding(start = 16.dp, end = 16.dp),
                                        colors = SwitchDefaults.colors(
                                            checkedTrackColor = IconsColor,
                                            checkedBorderColor = IconsColor,
                                        )
                                    )
                                }
                            }
                        }
                    }

                }

                item {
                    Spacer(Modifier.height(4.dp))
                }

                // manually create a gridlayout
                item {

                }




            },
            profileItem = profile,
            status = status,
            name = chat.chat.chatName,
        )
    }
}