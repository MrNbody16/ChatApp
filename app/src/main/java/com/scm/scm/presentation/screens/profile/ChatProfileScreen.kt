package com.scm.scm.presentation.screens.profile

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.presentation.components.IconType
import com.scm.scm.presentation.components.MenuItems
import com.scm.scm.presentation.components.PreviewImage
import com.scm.scm.presentation.screens.chats.ConfirmationDialog
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.DarkModeColorTopBarsLighter
import com.scm.scm.presentation.theme.DarkerWhite
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.IconsColorLighter
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.presentation.viewmodel.ChatProfileViewModel
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import kotlinx.coroutines.launch


@Composable
fun ChatProfileScreen(
    viewModel: ChatProfileViewModel,
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()
    val chat by viewModel.chat.collectAsStateWithLifecycle()
    val images by viewModel.messages.collectAsStateWithLifecycle()
    val participants by viewModel.participants.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val navigation = LocalNavController.current
    val groupedImages by remember(images) {
        derivedStateOf { images.chunked(3) }
    }
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp

    var isFullScreenPreview by remember {
        mutableStateOf(false)
    }
    var currentSelectedImage by remember {
        mutableStateOf(-1)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scop = rememberCoroutineScope()

    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteChatDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (isFullScreenPreview) {
            isFullScreenPreview = false
            currentSelectedImage = -1
        } else
            navigation.popBackStack()
    }

    Box(contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxSize()
        )
        {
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
                        var notificationState = remember {
                            mutableStateOf(true)
                        }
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
                                    text = stringResource(R.string.info),
                                    color = IconsColor,
                                    style = MaterialTheme.typography.titleSmall,
                                    modifier = Modifier.padding(top = 16.dp, start = 24.dp)
                                )
                                if (chat.chat.type == ChatEntity.Type.PEER)
                                    Box(modifier = Modifier
                                        .fillMaxWidth()
                                        .safeClickable {

                                        }) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp)
                                        ) {
                                            Text(
                                                text = if(!participants.isNullOrEmpty())participants[0].user.scmNumber else "N/A",
                                                color = MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            Text(
                                                text = "Mobile",
                                                color = MaterialTheme.colorScheme.onSurface.lesserAlpha(
                                                    0.6f
                                                ),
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
                                            .padding(24.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.notifications),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        Text(
                                            text = if (notificationState.value) "On" else "Off",
                                            color = MaterialTheme.colorScheme.onSurface.lesserAlpha(
                                                0.6f
                                            ),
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
                                            color = MaterialTheme.colorScheme.onSurface.lesserAlpha(
                                                0.5f
                                            )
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
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth(),
                            16.dp,
                            if (LocalLightMode.current.value) DarkerWhite else Color.Transparent
                        )
                        if (images.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (LocalLightMode.current.value) Color.White else DarkModeColorTopBarsLighter
                                    ),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                var textWidth by remember { mutableStateOf(0) }
                                Spacer(Modifier.width(24.dp))
                                Column(modifier = Modifier.wrapContentWidth()) {
                                    Spacer(Modifier.height(12.dp))
                                    Text(text = stringResource(R.string.sharedMedia),
                                        color = IconsColorLighter,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.onGloballyPositioned { cordinates ->
                                            textWidth = cordinates.size.width
                                        })
                                    Spacer(Modifier.height(6.dp))
                                    HorizontalDivider(
                                        modifier = Modifier
                                            .width(with(LocalDensity.current) { textWidth.toDp() })
                                            .clip(
                                                RoundedCornerShape(
                                                    topStart = 8.dp,
                                                    topEnd = 8.dp
                                                )
                                            ), thickness = 3.dp, color = IconsColorLighter
                                    )
                                }

                            }
                        }
                    }


                    // manually create a gridlayout
                    items(groupedImages.size) { index ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp),
                            horizontalArrangement = Arrangement.Start,
                        ) {
                            groupedImages[index].forEachIndexed { mIndex, model ->
                                val imagesSrc by remember {
                                    derivedStateOf {
                                        "${context.filesDir.absoluteFile}/$FILES_DIR/${model.fileData!!.fileName}.${model.fileData!!.mimeType}"
                                    }
                                }
                                AsyncImage(
                                    model = imagesSrc,
                                    modifier = Modifier
                                        .size((screenWidth / 3))
                                        .safeClickable {
                                            currentSelectedImage = images.indexOf(model)
                                            isFullScreenPreview = true
                                        },
                                    contentScale = ContentScale.FillBounds,
                                    contentDescription = null
                                )
                                if (mIndex != 2) {
                                    Spacer(Modifier.width(2.dp))
                                }
                            }
                        }
                    }
                },
                profileItem = profile,
                status = status,
                name = chat.chat.chatName,
                onBackPress = {
                    navigation.popBackStack()
                },
                actions = listOf(
                    MenuItems(
                        textField = "Clear history",
                        icon = IconType.DrawableResource(R.drawable.broom),
                        onClick = {
                            if(chat.chat.state != ChatEntity.State.REQUESTED)
                                showClearHistoryDialog = true
                            else {
                                scop.launch {
                                    snackbarHostState.showSnackbar("To perform this action first accept the request")
                                }
                            }
                        },
                        contentDescription = null
                    ),
                    MenuItems(
                        textField = "Delete chat",
                        icon = IconType.VectorIcon(Icons.Outlined.Delete),
                        onClick = {
                            if(chat.chat.state != ChatEntity.State.REQUESTED )
                                showDeleteChatDialog = true
                            else {
                                scop.launch {
                                    snackbarHostState.showSnackbar("To perform this action first accept the request")
                                }
                            }
                        },
                        contentDescription = null
                    )
                ),
                profileFab = ProfileFab(Icons.AutoMirrored.Outlined.Message,{
                    scop.launch {
                        snackbarHostState.showSnackbar("To perform this action first accept the request")
                    }
                })
            )
        }

        // Confirmation Dialogs
        if (showClearHistoryDialog){
            ConfirmationDialog(
                title = "Clear Chat History",
                message = "Are you sure you want to clear the chat history?",
                onConfirm = {
                    viewModel.clearChat(chat.chat.chatId)
                    showClearHistoryDialog = false
                },
                onDismiss = { showClearHistoryDialog = false }
            )
        }

        if (showDeleteChatDialog){
            ConfirmationDialog(
                title = "Delete Chat",
                message = "Are you sure you want to delete this chat?",
                onConfirm = {
                    viewModel.deleteChat(chat.chat.chatId)
                    navigation.popBackStack()
                    showDeleteChatDialog = false
                },
                onDismiss = { showDeleteChatDialog = false }
            )
        }

        AnimatedVisibility(isFullScreenPreview) {
            if (currentSelectedImage != -1)
                PreviewImage(
                    images,
                    participants,
                    currentSelectedImage,
                    images.size,
                    onChangeCurrentItem = {
                        currentSelectedImage = it
                    },
                    onClose = {
                        isFullScreenPreview = false
                        currentSelectedImage = -1
                    })
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp)
        )

    }


}




