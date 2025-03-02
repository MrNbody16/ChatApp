package com.scm.scm.presentation.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scm.scm.R
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable


@Preview
@Composable
private fun ChatProfileScreen() {
    ScmTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Profile(
                mainContent = {
                    item {
                        var notificationState = remember {
                            mutableStateOf(true)
                        }
                        Text(
                            text = stringResource(R.string.info),
                            color = IconsColor,
                            style = MaterialTheme.typography.titleMedium,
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
                                    style = MaterialTheme.typography.bodyLarge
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
                                    style = MaterialTheme.typography.bodyLarge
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

                },
            )
        }
    }

}