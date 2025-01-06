package com.scm.scm.presentation.screens.chats

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.presentation.components.MessageTextPosition
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatsViewModelFactory
import com.scm.scm.utils.Consts
import com.scm.scm.utils.Keyboard
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlphaText
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.generateRandomString
import com.scm.scm.utils.keyboardAsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatsViewModel
) {
    var firstTimeUpdate = false
    val profiledChat by viewModel.chat.collectAsState()
    val uiMessages by viewModel.uiMessageItems.collectAsState()
    val navigation = LocalNavController.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val visibleItems = remember { mutableStateOf(emptyList<Int>())}
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo }
            .collect { visibleItemsInfo ->
                // Extract visible item indices
                visibleItems.value = visibleItemsInfo.map { it.index }
            }
    }

    LaunchedEffect(uiMessages) {
        if (!firstTimeUpdate && uiMessages.size > 0) {
            scope.launch {
                listState.animateScrollToItem(uiMessages.size)
            }
            firstTimeUpdate = true
        }
    }
    val isKeyboardOpen by keyboardAsState()


    LaunchedEffect(isKeyboardOpen) {
        if (isKeyboardOpen == Keyboard.Opened)
            scope.launch {
                if (visibleItems.value.isNotEmpty()) {
                    listState.scrollToItem(visibleItems.value.last())
                }
            }
    }


    profiledChat.chat.let { chat ->
        var input by remember { mutableStateOf(TextFieldValue("")) }
        Scaffold(
            containerColor = if (LocalLightMode.current.value) Color.White else IconsColor,
            modifier = modifier
                .navigationBarsPadding()
                .imePadding(),
            snackbarHost = { SnackbarHost(SnackBarLauncher.snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (LocalLightMode.current.value) Chambray.lesserAlphaText(
                            0.9f
                        ) else MaterialTheme.colorScheme.surface.lesserAlphaText(0.8f)
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                                    contentDescription = stringResource(R.string.icBack),
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(Consts.IconSize)
                                        .clip(CircleShape)
                                        .safeClickable {
                                            navigation.popBackStack()
                                        }
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            ProfileImage(
                                profiledChat = profiledChat.chatProfileImage,
                                name = chat.chatName
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = chat.chatName,
                                    color = Color.White,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                                if (chat.type != ChatEntity.Type.PEER) {
                                    Text(
                                        text = when (chat.type) {
                                            ChatEntity.Type.CHAN -> chat.participantUUIDs.size.toString()
                                            ChatEntity.Type.GP -> chat.participantUUIDs.size.toString()
                                            ChatEntity.Type.BOT -> "Bot Status"
                                            else -> {
                                                generateRandomString(10)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.lesserAlphaText(0.5f),
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                } else {
                                    Text(
                                        text = "User status",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.lesserAlphaText(0.5f),
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            // trigger search action
                        }) {
                            Icon(
                                Icons.Default.MoreVert,
                                tint = Color.White,
                                contentDescription = stringResource(R.string.icMore)
                            )
                        }
                    },
                )
            },
            bottomBar = {
                ChatInputRow(
                    input = input,
                    onInputChanged = { input = it },
                    emptyList(),
                    onSendClick = {
                        viewModel.sendNewMessages(input.text)

                    },
                    onRecordClick = {},
                    onAttachFileClick = {}
                )
            },
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    painter = painterResource(if (LocalLightMode.current.value) R.drawable.light_background else R.drawable.background_dark)
                )
                LazyColumn(
                    modifier = Modifier.imePadding(),
                    state = listState
                ) {
                    itemsIndexed(uiMessages) { index, message ->
                        MessageItemModel(
                            message = message, chatType = chat.type,
                            showProfile = true,
                            position =
                            if (message.senderInfo!!.user.uuid == data.mainUser.uuid)
                                MessageTextPosition.RIGHT
                            else MessageTextPosition.LEFT
                        )

                        if (visibleItems.value.contains(uiMessages.indexOf(message)) &&
                            message.message.sender != data.mainUser.uuid && message.message.state == MessageEntity.State.RECEIVE
                        ) {
                            LaunchedEffect(message.message.messageId) {
                                val visibleItems = listState.layoutInfo.visibleItemsInfo
                                if (visibleItems.any { it.index == uiMessages.indexOf(message) }) {
                                    Logger.i(
                                        "chatLazy - LaunchEffect",
                                        "index of ${uiMessages.indexOf(message)} lazy index "
                                    )
                                    delay(100L)
                                    if (message.message.state == MessageEntity.State.RECEIVE) {
                                        Logger.i(
                                            "chatLazy - LaunchEffect",
                                            "changed state of ${message.message.content}"
                                        )
                                        message.message.state = MessageEntity.State.SEEN
                                        viewModel.updateMessage(message.message)
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }
    }
}


@Preview(showBackground = true)
@Composable
private fun ChatScreenPrev() {
    val context = LocalContext.current
    val chatsViewModel = viewModel<ChatsViewModel>(
        factory = ChatsViewModelFactory(
            "913a6403-a98c-4dd3-8078-9a195ffd0f46",
            LocalContext.current,
            ChatsRepo(AppDatabase.getInstance(LocalContext.current.applicationContext))
        )
    )
    SnackBarLauncher.apply {
        snackbarHostState = remember {
            SnackbarHostState()
        }
        snackbarRunScop = rememberCoroutineScope()
    }
    ChatScreen(viewModel = chatsViewModel)
}