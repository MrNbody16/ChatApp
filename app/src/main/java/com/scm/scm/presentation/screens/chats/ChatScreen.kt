package com.scm.scm.presentation.screens.chats

import android.util.Log
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavAnimatedVisibilityScope
import com.scm.scm.LocalNavController
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.R
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.presentation.components.DropdownMenuWithDetails
import com.scm.scm.presentation.components.IconType
import com.scm.scm.presentation.components.MenuItems
import com.scm.scm.presentation.components.MessageTextPosition
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatsVmFactory
import com.scm.scm.utils.Consts
import com.scm.scm.utils.Keyboard
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.ext.textAlpha
import com.scm.scm.utils.generateRandomString
import com.scm.scm.utils.keyboardAsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatsViewModel
) {

    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteChatDialog by remember { mutableStateOf(false) }
    var firstTimeUpdate = false
    val profiledChat by viewModel.chat.collectAsState()
    val uiMessages by viewModel.uiMessageItems.collectAsState()
    val navigation = LocalNavController.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val visibleItems = remember { mutableStateOf(emptyList<Int>()) }
    var replyMessage by remember { mutableStateOf<UiMessageModel?>(null) }
    val isKeyboardOpen by keyboardAsState()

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
    LaunchedEffect(isKeyboardOpen) {
        if(isKeyboardOpen == Keyboard.Opened) {
            if (visibleItems.value.last() == uiMessages.size - 1) {
                scope.launch(Dispatchers.IO) {
                    delay(70)
                    scope.launch {
                        listState.animateScrollToItem(uiMessages.size - 1)
                    }
                }
            }
        }
    }

    val light = LocalLightMode.current
    val sharedTransitionScope = LocalSharedTransitionScope.current
        ?: throw IllegalStateException("No Scope found")
    val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
        ?: throw IllegalStateException("No Scope found")

    profiledChat.chat.let { chat ->
        var input by remember { mutableStateOf(TextFieldValue("")) }

        Box() {
            Image(
                modifier = Modifier
                    .fillMaxSize(),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                painter = painterResource(if (LocalLightMode.current.value) R.drawable.light_background else R.drawable.background_dark)
            )
            Scaffold(
                containerColor = Color.Transparent,
                modifier = modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .animateContentSize(),
                // remove this snackbar
                snackbarHost = { SnackbarHost(SnackBarLauncher.snackbarHostState) },
                topBar = {
                    TopAppBar(
                        modifier = Modifier.safeClickable{
                            navigation.navigate(route = NavigationItem.CHAT_DETAILS.route + "/${chat.chatId}")
                        },
                        // use the extension
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(
                                0.9f
                            ) else DarkModeColorTopBars
                        ),
                        title = {
                            with(sharedTransitionScope) {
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
                                        modifier = Modifier.sharedElement(
                                            rememberSharedContentState(key = "ProfileImage"),
                                            animatedVisibilityScope = animatedVisibilityScope ,
                                        ),
                                        profileFileItem = ProfileModel(
                                            file = profiledChat.chatProfileImage,
                                            bitSpecs = profiledChat.bitMapSpecs
                                        ),
                                        name = chat.chatName
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))

                                    Column {
                                        Text(
                                            text = chat.chatName,
                                            color = Color.White,
                                            modifier = Modifier
                                                /* .sharedElement(rememberSharedContentState(key = chat.chatName) ,
                                                     animatedVisibilityScope)*/
                                                .padding(start = 8.dp) ,
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        if (chat.type != ChatEntity.Type.PEER) {
                                            Text(
                                                text = when (chat.type) {
                                                    ChatEntity.Type.CHAN -> (chat.participantUUIDs.size+ 1).toString()
                                                    ChatEntity.Type.GP -> (chat.participantUUIDs.size+ 1).toString()
                                                    ChatEntity.Type.BOT -> "Bot Status"
                                                    else -> {
                                                        generateRandomString(10)
                                                    }
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.textAlpha(),
                                                modifier = Modifier
                                                    /*.sharedElement(rememberSharedContentState(key = chat.chatName) ,
                                                        animatedVisibilityScope)*/
                                                    .padding(start = 8.dp)
                                            )
                                        } else {
                                            Text(
                                                text = "User status",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.lesserAlpha(0.5f),
                                                modifier = Modifier
                                                    /*.sharedElement(rememberSharedContentState(key = chat.chatName) ,
                                                        animatedVisibilityScope)*/
                                                    .padding(start = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        },
                        actions = {
                            DropdownMenuWithDetails(
                                items = listOf(
                                    MenuItems(
                                        textField = "Search",
                                        icon = IconType.VectorIcon(Icons.Outlined.Search),
                                        onClick = { println("Home clicked!") },
                                        contentDescription = null
                                    ),
                                    MenuItems(
                                        textField = "Clear history",
                                        icon = IconType.DrawableResource(R.drawable.broom),
                                        onClick = {
                                            showClearHistoryDialog = true // Show confirmation dialog
                                        },
                                        contentDescription = null
                                    ),
                                    MenuItems(
                                        textField = "Delete chat",
                                        icon = IconType.VectorIcon(Icons.Outlined.Delete),
                                        onClick = {
                                            showDeleteChatDialog = true // Show confirmation dialog
                                        },
                                        contentDescription = null
                                    )
                                )
                            )
                        },
                    )
                },
                bottomBar = {
                    ChatInputRow(
                        input = input,
                        onInputChanged = { input = it },
                        emptyList(),
                        onSendClick = {
                            viewModel.sendNewMessages(input.text , replyTo = if(replyMessage == null) null else replyMessage!!.messageModel.message)
                            replyMessage = null
                        },
                        onRecordClick = {},
                        onAttachFileClick = {},
                        onClearReply = {
                            replyMessage = null
                        },
                        onReplyMessage = replyMessage
                    )
                },
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(bottom = 1.dp)
                            .imePadding()
                            .navigationBarsPadding()
                        ,
                        state = listState
                    ) {
                        itemsIndexed(uiMessages) { index, message ->
                                MessageItemModel(
                                    message = message, chatType = chat.type,
                                    showProfile = chat.type != ChatEntity.Type.PEER,
                                    position =
                                    if (message.senderInfo!!.user.userUuid == data.mainUser.userUuid)
                                        MessageTextPosition.RIGHT
                                    else MessageTextPosition.LEFT ,
                                    onReplayAction = { replayOnMessage ->
                                        replyMessage = replayOnMessage
                                    }
                                )
                            if (visibleItems.value.contains(uiMessages.indexOf(message)) &&
                                message.messageModel.message.sender != data.mainUser.userUuid && message.messageModel.message.state == MessageEntity.State.RECEIVE
                            ) {
                                LaunchedEffect(message.messageModel.message.messageId) {
                                    val visibleItems = listState.layoutInfo.visibleItemsInfo
                                    if (visibleItems.any { it.index == uiMessages.indexOf(message) }) {
                                        Logger.i(
                                            "chatLazy - LaunchEffect",
                                            "index of ${uiMessages.indexOf(message)} lazy index "
                                        )
                                        delay(100L)
                                        if (message.messageModel.message.state == MessageEntity.State.RECEIVE) {
                                            Logger.i(
                                                "chatLazy - LaunchEffect",
                                                "changed state of ${message.messageModel.message.content}"
                                            )
                                            message.messageModel.message.state =
                                                MessageEntity.State.SEEN
                                            viewModel.updateMessage(message.messageModel.message)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }


        // Confirmation Dialogs
        if (showClearHistoryDialog) {
            ConfirmationDialog(
                title = "Clear Chat History",
                message = "Are you sure you want to clear the chat history?",
                onConfirm = {
                    viewModel.clearChat(chat.chatId)
                    showClearHistoryDialog = false
                },
                onDismiss = { showClearHistoryDialog = false }
            )
        }

        if (showDeleteChatDialog) {
            ConfirmationDialog(
                title = "Delete Chat",
                message = "Are you sure you want to delete this chat?",
                onConfirm = {
                    viewModel.deleteChat(chat.chatId)
                    navigation.popBackStack()
                    showDeleteChatDialog = false
                },
                onDismiss = { showDeleteChatDialog = false }
            )
        }
    }
}

@Composable
fun ConfirmationDialog(title: String, message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold , textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = message, textAlign = TextAlign.Start)
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    TextButton(onClick = onConfirm) {
                        Text("Delete", color = Color.Red)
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
        factory = ChatsVmFactory(
            "913a6403-a98c-4dd3-8078-9a195ffd0f46",
            LocalContext.current,
            ChatsRepo(LocalContext.current)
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