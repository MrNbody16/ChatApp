package com.scm.scm.presentation.screens.chats

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import android.view.ViewTreeObserver
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Recording
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.video.AudioConfig
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraFront
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.FlashAuto
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.FlipCameraIos
import androidx.compose.material.icons.outlined.KeyboardAlt
import androidx.compose.material.icons.outlined.NoFlash
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.rounded.Start
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.core.util.Consumer
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.gson.Gson
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavAnimatedVisibilityScope
import com.scm.scm.LocalNavController
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.domain.model.UiState
import com.scm.scm.domain.model.media.MediaFile
import com.scm.scm.encryption.generateEmojis
import com.scm.scm.encryption.sha256
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.presentation.components.AnimatedIconButton
import com.scm.scm.presentation.components.BottomSelectableNav
import com.scm.scm.presentation.components.CameraPreview
import com.scm.scm.presentation.components.DropdownMenuWithDetails
import com.scm.scm.presentation.components.FadeInFadeoutAnimatedVisibility
import com.scm.scm.presentation.components.IcBack
import com.scm.scm.presentation.components.IconType
import com.scm.scm.presentation.components.MenuItems
import com.scm.scm.presentation.components.MessageTextPosition
import com.scm.scm.presentation.components.PreDefinedCircularProgressIndicator
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.components.VideoPlayer
import com.scm.scm.presentation.components.ZoomableBox
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.screens.setting.SetItem
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.ErrorRedOrange
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatsVmFactory
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.Keyboard
import com.scm.scm.utils.Logger
import com.scm.scm.utils.PermissionDialog
import com.scm.scm.utils.Permissions
import com.scm.scm.utils.createVideoFile
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.ext.textAlpha
import com.scm.scm.utils.formatDateWithAt
import com.scm.scm.utils.generateColoredBitmap
import com.scm.scm.utils.generateRandomString
import com.scm.scm.utils.handleBackspace
import com.scm.scm.utils.imageProxyToBitmap
import com.scm.scm.utils.insertEmojiAtCursor
import com.scm.scm.utils.keyboardAsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random


private val TAG = Consts.TAG + "-ChatScreen"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    viewModel: ChatsViewModel
) {


    val context = LocalContext.current
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteChatDialog by remember { mutableStateOf(false) }
    var firstTimeUpdate = false
    val profiledChat by viewModel.chat.collectAsStateWithLifecycle()
    val participants by viewModel.chatParticipants.collectAsStateWithLifecycle()
    val uiMessages by viewModel.uiMessageItems.collectAsStateWithLifecycle()
    val navigation = LocalNavController.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val visibleItems = remember { mutableStateOf(emptyList<Int>()) }
    var replyMessage by remember { mutableStateOf<UiMessageModel?>(null) }
    val isKeyboardOpen by keyboardAsState()
    val density = LocalDensity.current

    // Media Selection
    var showMediaSelection by remember { mutableStateOf(false) }
    var selectedMediaIndex by remember { mutableIntStateOf(0) }
    var closeMediaSelectionSheetTemporary by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedMedia = mutableListOf<MediaFile>()
    val mediaFiles by viewModel.mediaFiles.collectAsStateWithLifecycle()
    var displayMediaDialogPermissions by remember { mutableStateOf(false) }
    var displayCameraDialogPermission by remember { mutableStateOf(false) }
    // Camera Media
    // camera size state
    var isCameraFullScreen by remember { mutableStateOf(false) }
    var gridBounds = remember { mutableStateOf<Rect?>(null) }
    var cameraController = remember { mutableStateOf<LifecycleCameraController?>(null) }
    // MediaSelection Request Permission
    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        perms.forEach {
            Log.i("ahmadTags", "ChatScreen: ${it.key} - ${it.value}")
        }
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { cameraState ->
        Log.i("ahmadTags", "ChatScreen: Camera ${cameraState}")

    }
    // Expandable media preview
    var expandMediaView by remember { mutableStateOf(false) }
    // for now the type of the mediaModel is UiModel
    var selectedMediaModel by remember { mutableStateOf<UiMessageModel?>(null) }
    var selectedMediaMessagePosition = remember { mutableStateOf<Rect?>(null) }
    val currentVoiceRecordingAmplitude = remember { mutableStateOf(0) }
    // Voice Recording
    var recordedVoiceProgressPlayback = remember { mutableStateOf(0f) }
    val recordedVoiceAmplitudes = remember { mutableStateOf(mutableListOf<Int>()) }
    val me by (context as MainActivity).me.collectAsStateWithLifecycle()
    val snackBarHost = remember { SnackbarHostState() }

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
        if (isKeyboardOpen == Keyboard.Opened) {
            if (uiMessages.isNotEmpty() && visibleItems.value.isNotEmpty())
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

    var uiState: UiState? = null
    LaunchedEffect(Unit) {
        scope.launch(Dispatchers.IO) {
            viewModel.uiEvents.collect { event ->
                uiState = event
                scope.launch(Dispatchers.Main) {
                    when (event) {
                        is UiState.Success -> {
                            snackBarHost.showSnackbar(event.data)
                        }

                        is UiState.Error -> {
                            snackBarHost.showSnackbar(event.data)
                        }

                        else -> {

                        }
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


    LaunchedEffect(profiledChat) {
        println("new batch " + Gson().toJson(profiledChat.chat))
    }

    LaunchedEffect(profiledChat) {
        Log.i(TAG, "ChatScreen: ${profiledChat.chat.chatId}")
    }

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
                snackbarHost = { SnackbarHost(snackBarHost) },
                topBar = {
                    TopAppBar(
                        modifier = Modifier.safeClickable {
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
                                            animatedVisibilityScope = animatedVisibilityScope,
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
                                                .padding(start = 8.dp),
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        if (chat.type != ChatEntity.Type.PEER) {
                                            Text(
                                                text = when (chat.type) {
                                                    ChatEntity.Type.CHAN -> (chat.participants.size + 1).toString()
                                                    ChatEntity.Type.GP -> (chat.participants.size + 1).toString()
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
                            if (chat.state != ChatEntity.State.REQUESTED)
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
                                                showClearHistoryDialog =
                                                    true // Show confirmation dialog
                                            },
                                            contentDescription = null
                                        ),
                                        MenuItems(
                                            textField = "Delete chat",
                                            icon = IconType.VectorIcon(Icons.Outlined.Delete),
                                            onClick = {
                                                showDeleteChatDialog =
                                                    true // Show confirmation dialog
                                            },
                                            contentDescription = null
                                        )
                                    )
                                )
                        },
                    )
                },
                bottomBar = {
                    if (chat.state != ChatEntity.State.REQUESTED && chat.state != ChatEntity.State.PENDING)
                        ChatInputRow(
                            input = input,
                            onInputChanged = { input = it },
                            emptyList(),
                            onSendClick = {
                                viewModel.sendNewMessages(
                                    input.text,
                                    replyTo = if (replyMessage == null) null else replyMessage!!.messageModel.message
                                )
                                replyMessage = null
                            },
                            recordVoiceActions = object : RecordVoiceActions {
                                override fun onRecordStarted() {}
                                override fun onRecordStopped() {}
                                override fun onSendRecordedVoice() {}
                                override val recordAmplitude: MutableState<Int>
                                    get() = currentVoiceRecordingAmplitude
                                override val recordProgress: MutableState<Float>
                                    get() = recordedVoiceProgressPlayback
                                override val recordedVoiceAmplitude: MutableState<MutableList<Int>>
                                    get() = recordedVoiceAmplitudes

                                override fun onRecordDiscarded() {}
                                override fun onPausePlayRecordedVoice() {}
                                override fun onSkipToVoicePart(second: Float) {}
                            },
                            onAttachFileClick = fun() {
                                if (!Permissions.checkMediaPermissions(context)) {
                                    // send the dialog
                                    displayMediaDialogPermissions = true
                                    showMediaSelection = false
                                    return
                                }
                                if (!Permissions.checkCameraPermission(context)) {
                                    //send camera dialog
                                    displayCameraDialogPermission = true
                                    showMediaSelection = false
                                    return
                                }
                                viewModel.fetchMediaFiles()
                                // for now we have to handle this problem this way we cant keep modalBottomSheet open
                                selectedMediaIndex = 0
                                showMediaSelection = true
                            },
                            onClearReply = {
                                replyMessage = null
                            },
                            onReplyMessage = replyMessage,
                        )
                },
            ) { paddingValues ->
                if (displayMediaDialogPermissions) {
                    PermissionDialog(
                        permission = Permissions.mediaPermission(context),
                        isPermanentlyDeclined = Permissions.didPermanentlyDeclinedMedia(context),
                        onDismiss = {
                            displayMediaDialogPermissions = false
                        },
                        onGoToAppSettingsClick = {
                            displayMediaDialogPermissions = false
                        },
                        onConfirm = {
                            displayMediaDialogPermissions = false
                            mediaPermissionLauncher.launch(Permissions.mediaPermission(context).permissions)
                        }
                    )
                }
                if (displayCameraDialogPermission) {
                    PermissionDialog(
                        permission = Permissions.cameraPermission(context),
                        isPermanentlyDeclined = Permissions.didPermanentlyDeclinedCamera(context),
                        onDismiss = {
                            displayCameraDialogPermission = false
                        },
                        onGoToAppSettingsClick = {
                            displayCameraDialogPermission = false
                        },
                        onConfirm = {
                            displayCameraDialogPermission = false
                            cameraPermissionLauncher.launch(Permissions.cameraPermission(context).permissions[0])
                        }
                    )
                }
                if (showMediaSelection) {
                    ModalBottomSheet(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    if (dragAmount.y > 0)
                                        showMediaSelection = false
                                }
                            },
                        sheetState = sheetState,
                        onDismissRequest = {
                            //check how many media is selected if there are any selected item in the list then show a dialog and ask user weather they are sure about it or not
                            showMediaSelection = false
                        },
                        containerColor = if (LocalLightMode.current.value) Color.White else DarkModeColorTopBars,
                        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = true),
                    ) {
                        Box() {
                            var bottomBarHeight by remember { mutableStateOf(0.dp) }
                            FadeInFadeoutAnimatedVisibility(enabled = selectedMediaIndex == 0) {
                                var totalWidth by remember { mutableStateOf(0.dp) }
                                androidx.compose.animation.AnimatedVisibility(visible = mediaFiles.isEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(
                                                bottom = 16.dp + bottomBarHeight,
                                                start = 16.dp,
                                                end = 16.dp,
                                                top = 16.dp
                                            ), contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(48.dp),
                                            color = IconsColor
                                        )
                                    }
                                }
                                androidx.compose.animation.AnimatedVisibility(visible = !mediaFiles.isEmpty()) {
                                    LazyVerticalGrid(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(
                                                min = LocalConfiguration.current.screenHeightDp.dp / 2,
                                                max = LocalConfiguration.current.screenHeightDp.dp - bottomBarHeight - 68.dp
                                            )
                                            .padding(bottom = bottomBarHeight + 4.dp)
                                            .onGloballyPositioned { coordiantes ->
                                                totalWidth =
                                                    with(density) { coordiantes.size.width.toDp() }
                                            },
                                        columns = GridCells.Fixed(3)
                                    ) {
                                        item {
                                            SmallCameraPreview(
                                                totalWidth,
                                                context
                                            ) { controller, coordination ->
                                                cameraController.value = controller
                                                coordination.value?.let {
                                                    val position = it.localToWindow(Offset.Zero)
                                                    val size = it.size
                                                    gridBounds.value = Rect(
                                                        position.x,
                                                        position.y,
                                                        position.x + size.width,
                                                        position.y + size.height
                                                    )
                                                    showMediaSelection = false
                                                    closeMediaSelectionSheetTemporary = true
                                                    isCameraFullScreen = true
                                                }
                                            }
                                        }
                                        itemsIndexed(mediaFiles) { index, item ->
                                            SmallMediaItems(totalWidth, index, item)
                                        }
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .padding(top = 18.dp, bottom = 4.dp)
                                    .align(Alignment.BottomCenter),
                                contentAlignment = Alignment.Center
                            ) {
                                BottomSelectableNav(
                                    items = SetItem.chatMediaSelectTabs(),
                                    selectedIndex = selectedMediaIndex,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .onGloballyPositioned { coordinations ->
                                            bottomBarHeight =
                                                with(density) { 4.dp + coordinations.size.height.toDp() }
                                        },
                                    onItemSelectChange = { selectedMediaIndex = it }
                                )
                            }
                        }
                    }
                }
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
                            .navigationBarsPadding(),
                        state = listState
                    ) {
                        itemsIndexed(uiMessages) { index, message ->
                            MessageItemModel(
                                message = message, chatType = chat.type,
                                showProfile = chat.type != ChatEntity.Type.PEER,
                                position =
                                    if (message.senderInfo!!.user.scmNumber == me.number)
                                        MessageTextPosition.RIGHT
                                    else MessageTextPosition.LEFT,
                                onReplayAction = { replayOnMessage ->
                                    replyMessage = replayOnMessage
                                },
                                onMediaClicked = { message, coordinates ->
                                    coordinates?.let {
                                        val position = it.localToWindow(Offset.Zero)
                                        val size = it.size
                                        selectedMediaMessagePosition.value = Rect(
                                            position.x,
                                            position.y,
                                            position.x + size.width,
                                            position.y + size.height
                                        )
                                        selectedMediaModel = message
                                        expandMediaView = true
                                    }
                                }
                            )
                            if (visibleItems.value.contains(uiMessages.indexOf(message)) &&
                                message.messageModel.message.sender != me.number && message.messageModel.message.state == MessageEntity.State.RECEIVE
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


            Box(modifier = Modifier.align(Alignment.Center) ,
                contentAlignment = Alignment.Center) {
                FadeInFadeoutAnimatedVisibility(chat.state != ChatEntity.State.APPROVED && chat.state != ChatEntity.State.CLEARED_HISTORY){
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .wrapContentSize()
                            .padding(16.dp)
                    ) {
                        FadeInFadeoutAnimatedVisibility(chat.state == ChatEntity.State.REQUESTED) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    stringResource(R.string.chatReqTitle),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.width(266.dp),
                                    textAlign = TextAlign.Center
                                )

                                if(chat.type == ChatEntity.Type.PEER && participants.firstOrNull() != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(generateEmojis(sha256(participants.firstOrNull()?.user?.publicKey?:"")) ,  style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        enabled = if (uiState == null) true else {
                                            !(uiState is UiState.Success || uiState is UiState.Loading)
                                        },
                                        onClick = {
                                            viewModel.updateChatApproveState(false)
                                        },
                                        modifier = Modifier.width(130.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRedOrange),
                                    ) {
                                        Text("Deny", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Button(
                                        enabled = if (uiState == null) true else {
                                            !(uiState is UiState.Success || uiState is UiState.Loading)
                                        },
                                        onClick = {
                                            viewModel.updateChatApproveState(true)
                                        },
                                        modifier = Modifier.width(130.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = IconsColor),
                                    ) {
                                        Text("Accept", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                FadeInFadeoutAnimatedVisibility(
                                    if (uiState == null) false else {
                                        uiState is UiState.Loading
                                    }
                                ) {
                                    PreDefinedCircularProgressIndicator()
                                }
                            }
                        }
                        FadeInFadeoutAnimatedVisibility(chat.state == ChatEntity.State.PENDING) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    stringResource(R.string.chatPendingTitle),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.width(266.dp),
                                    textAlign = TextAlign.Center
                                )
                                if(chat.type == ChatEntity.Type.PEER && participants.firstOrNull() != null) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(generateEmojis(sha256(participants.firstOrNull()?.user?.publicKey?:"")) ,  style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center )
                                }
                            }
                        }
                    }
                }
            }

            if (isCameraFullScreen && cameraController.value != null) {
                gridBounds?.let { bounds ->
                    FullScreenCameraPreview(
                        enabled = isCameraFullScreen,
                        startBounds = bounds as MutableState<Rect>,
                        viewModel = viewModel,
                        onClose = {
                            isCameraFullScreen = false
                        },
                        onPreClosing = {
                            showMediaSelection = true
                            if (closeMediaSelectionSheetTemporary) {
                                closeMediaSelectionSheetTemporary = false
                            }
                        },
                        title = profiledChat.chat.chatName,
                        cameraController = cameraController.value!!,
                        onSendImage = { text, image ->

                        }
                    )
                }
            }


            if (expandMediaView && selectedMediaModel != null) {
                selectedMediaMessagePosition?.let { position ->
                    FullScreenMediaPreview(
                        uiMessage = selectedMediaModel!!,
                        startBounds = position as MutableState<Rect>,
                        onClose = {
                            expandMediaView = false
                            selectedMediaModel = null
                            selectedMediaMessagePosition.value = null
                        })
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


@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun FullScreenCameraPreview(
    enabled: Boolean,
    title: String? = null,
    cameraController: LifecycleCameraController,
    viewModel: ChatsViewModel,
    startBounds: MutableState<Rect>,
    onPreClosing: () -> Unit,
    onClose: () -> Unit,
    onSendImage: (TextFieldValue, Bitmap) -> Unit
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    // preview part
    var preview by remember { mutableStateOf(false) }
    var bitmap by remember { mutableStateOf<Bitmap>(generateColoredBitmap(width = 1, height = 1)) }
    var isVideoTaken by remember { mutableStateOf(false) }
    var activeRecording: Recording? by remember { mutableStateOf(null) }
    var tempVideoFile by remember {
        mutableStateOf<File?>(null)
    }
    // permission
    var displayCameraDialogPermission by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { cameraState ->
        Log.i("ahmadTags", "ChatScreen: Camera ${cameraState}")

    }

    var displayVideoDialPermission by remember { mutableStateOf(false) }
    val videoPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        Log.i("ahmadTags", "ChatScreen: Camera ${perms.toString()}")
    }






    BoxWithConstraints() {
        // Convert start bounds (px)
        val startX = startBounds.value.left
        val startY = startBounds.value.top
        val startW = startBounds.value.width
        val startH = startBounds.value.height

        // Max target sizes in px
        val targetW = constraints.maxWidth.toFloat()
        val targetH = constraints.maxHeight.toFloat()

        // Animates the values (floats in px)
        val animX = remember { Animatable(startX) }
        val animY = remember { Animatable(startY) }
        val animW = remember { Animatable(startW) }
        val animH = remember { Animatable(startH) }
        val animAlpha = remember { Animatable(1f) }
        val scope = rememberCoroutineScope()

        var flashState by remember { mutableIntStateOf(0) }
        var flashIcon = remember {
            derivedStateOf {
                when (flashState) {
                    0 -> Icons.Outlined.FlashOn
                    1 -> Icons.Outlined.FlashOff
                    2 -> Icons.Outlined.FlashAuto
                    else -> Icons.Outlined.NoFlash
                }
            }
        }

        var isSelfieCamera by remember { mutableStateOf(cameraController.cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA) }
        var cameraStateIcon = remember {
            derivedStateOf {
                if (isSelfieCamera)
                    Icons.Outlined.FlipCameraIos
                else
                    Icons.Outlined.CameraFront
            }
        }

        var isEmojiOpen by remember { mutableStateOf(false) }
        var isKeyboardOpen by remember { mutableStateOf(false) }


        LaunchedEffect(Unit) {
            coroutineScope {
                launch {
                    animX.animateTo(0f, animationSpec = tween(200))
                }
                launch {
                    animY.animateTo(0f, animationSpec = tween(200))
                }
                launch {
                    animW.animateTo(targetW, animationSpec = tween(200))
                }
                launch {
                    animH.animateTo(targetH, animationSpec = tween(200))
                }
            }
        }

        val offsetX = with(density) { animX.value.toDp() }
        val offsetY = with(density) { animY.value.toDp() }
        val width = with(density) { animW.value.toDp() }
        val height = with(density) { animH.value.toDp() }


        val mOnClose = suspend {
            coroutineScope {
                launch { onPreClosing() }
            }
            // Animate in parallel back to start bounds
            coroutineScope {
                launch { animX.animateTo(startX, tween(150)) }
                launch { animY.animateTo(startY, tween(150)) }
                launch { animW.animateTo(startW, tween(150)) }
                launch { animH.animateTo(startH, tween(150)) }
                launch { animAlpha.animateTo(0f, tween(150)) }
            }
            onClose()
        }

        BackHandler(enabled = enabled) {
            if (!preview)
                scope.launch {
                    mOnClose()
                }
            else {
                if (isEmojiOpen)
                    isEmojiOpen = false
                else {
                    preview = false
                    bitmap = createBitmap(width = 1, height = 1)
                    tempVideoFile = null
                    isVideoTaken = false
                }
            }
        }

        val cornerRadius by remember {
            derivedStateOf {
                val progress = (animW.value - startW) / (targetW - startW)
                val eased = FastOutSlowInEasing.transform(progress.coerceIn(0f, 1f))
                lerp(8.dp, 0.dp, eased)
            }
        }
        Box(
            Modifier
                .offset(offsetX, offsetY)
                .size(width, height)
                .alpha(animAlpha.value)
                .background(Color.Black)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) {}
        ) {
            if (Permissions.checkCameraPermission(context)) {
                AnimatedVisibility(
                    visible = !preview,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box {
                        CameraPreview(
                            controller = cameraController,
                            modifier = Modifier.fillMaxSize(),
                            onClick = {}
                        )

                        IconButton(
                            onClick = {
                                if (!preview)
                                    scope.launch {
                                        mOnClose()
                                    }
                            },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(32.dp, 32.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.4f),
                                    RoundedCornerShape(16.dp)
                                )
                        ) {
                            Icon(
                                modifier = Modifier.size(Consts.IconSize),
                                imageVector = Icons.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.icBack),
                                tint = IconsColor
                            )
                        }

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(
                                    vertical = 32.dp,
                                    horizontal = (LocalConfiguration.current.screenWidthDp.dp / 5)
                                )
                                .navigationBarsPadding(),
                            contentAlignment = Alignment.Center
                        ) {
                            AnimatedIconButton(
                                modifier = Modifier
                                    .size(Consts.SmallerProfileImageSize)
                                    .align(alignment = Alignment.CenterStart), icon = flashIcon
                            ) {
                                flashState = Random.nextInt(0, 3)
                            }

                            Box(
                                modifier = Modifier
                                    .padding(bottom = 32.dp)
                                    .align(Alignment.Center)
                            ) {
                                CameraCaptureButton(
                                    modifier = Modifier.size(60.dp),
                                    onTakePicture = {
                                        cameraController.setEnabledUseCases(CameraController.IMAGE_CAPTURE)
                                        onTakePicture(
                                            context,
                                            cameraController,
                                            isFrontCamera = isSelfieCamera
                                        ) {
                                            bitmap = it
                                            preview = true
                                        }
                                    },
                                    onStartRecording = {
                                        if (Permissions.checkVideoPermission(context)) {
                                            cameraController.setEnabledUseCases(CameraController.VIDEO_CAPTURE)
                                            // we have to handle the video file deleting process
                                            // or we can create a temp dir in cache and then delete its contents
                                            // the second option is much much better and i suggest we do this .
                                            tempVideoFile = createVideoFile(
                                                context,
                                                "${viewModel.chat.value.chat.chatId}_${System.currentTimeMillis()}.mp4"
                                            )
                                            activeRecording = cameraController.startRecording(
                                                FileOutputOptions.Builder(tempVideoFile!!).build(),
                                                AudioConfig.create(true),
                                                ContextCompat.getMainExecutor(context),
                                                object : Consumer<VideoRecordEvent> {
                                                    override fun accept(event: VideoRecordEvent) {
                                                        if (event is VideoRecordEvent.Finalize) {
                                                            if (event.hasError()) {
                                                                Logger.e(
                                                                    TAG,
                                                                    "Error while recording with code ${event.error}",
                                                                    event.cause ?: Throwable()
                                                                )
                                                                // we need to show an error or something
                                                                Toast.makeText(
                                                                    context,
                                                                    "Recording Failed",
                                                                    Toast.LENGTH_LONG
                                                                ).show()
                                                                isVideoTaken = false
                                                                preview = false
                                                                activeRecording?.stop()
                                                                activeRecording = null
                                                            } else {
                                                                // preview the video file and we need to fix the file issues
                                                                preview = true
                                                                isVideoTaken = true
                                                                Toast.makeText(
                                                                    context,
                                                                    "videoSaved",
                                                                    Toast.LENGTH_LONG
                                                                ).show()
                                                            }
                                                        }
                                                    }
                                                }
                                            )
                                        } else {
                                            isVideoTaken = false
                                            displayVideoDialPermission = true
                                        }
                                    },
                                    onStopRecording = {
                                        activeRecording?.stop()
                                        activeRecording = null
                                    }
                                )
                            }

                            AnimatedIconButton(
                                modifier = Modifier
                                    .size(Consts.SmallerProfileImageSize)
                                    .align(Alignment.CenterEnd),
                                icon = cameraStateIcon
                            ) {
                                isSelfieCamera = !isSelfieCamera
                                if (isSelfieCamera)
                                    cameraController.cameraSelector =
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                else cameraController.cameraSelector =
                                    CameraSelector.DEFAULT_BACK_CAMERA
                            }
                        }
                    }
                }
            } else {
                PermissionDialog(
                    permission = Permissions.cameraPermission(context),
                    isPermanentlyDeclined = Permissions.didPermanentlyDeclinedCamera(context),
                    onDismiss = {
                        displayCameraDialogPermission = false
                    },
                    onGoToAppSettingsClick = {
                        displayCameraDialogPermission = false
                    },
                    onConfirm = {
                        displayCameraDialogPermission = false
                        cameraPermissionLauncher.launch(Permissions.cameraPermission(context).permissions[0])
                    }
                )
            }

            if (displayVideoDialPermission) {
                PermissionDialog(
                    permission = Permissions.videoPermission(context),
                    isPermanentlyDeclined = Permissions.didPermanentlyDeclinedVideo(context),
                    onDismiss = {
                        displayVideoDialPermission = false
                    },
                    onGoToAppSettingsClick = {
                        displayVideoDialPermission = false
                    },
                    onConfirm = {
                        displayVideoDialPermission = false
                        videoPermissionLauncher.launch(Permissions.videoPermission(context).permissions)
                    }
                )
            }

            AnimatedVisibility(
                visible = preview,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {}) {
                    var bottomBoxHeight by remember {
                        mutableStateOf(0.dp)
                    }
                    var topBarHeight by remember {
                        mutableStateOf(0.dp)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .onGloballyPositioned { coordination ->
                                topBarHeight = with(density) { coordination.size.height.toDp() }
                            },
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IcBack() {
                            preview = false
                            bitmap = createBitmap(width = 1, height = 1)
                            isVideoTaken = false
                            tempVideoFile = null
                        }

                        Spacer(Modifier.width(16.dp))

                        if (title != null)
                            Text(
                                text = title,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )

                    }
                    if (!isVideoTaken) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                        )
                    } else {

                        tempVideoFile?.let { videoFile ->
                            FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                videoFile
                            )?.let { videoUri ->
                                VideoPlayer(
                                    videoUri = videoUri, modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = bottomBoxHeight, top = topBarHeight)
                                        .systemBarsPadding()
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .animateContentSize()
                            .onGloballyPositioned { coordination ->
                                bottomBoxHeight = with(density) { coordination.size.height.toDp() }
                            }, horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        var input by remember { mutableStateOf(TextFieldValue()) }
                        val keyboardController = LocalSoftwareKeyboardController.current
                        val view = LocalView.current
                        val viewTreeObserver = view.viewTreeObserver
                        DisposableEffect(viewTreeObserver) {
                            val listener = ViewTreeObserver.OnGlobalLayoutListener {
                                isKeyboardOpen = ViewCompat.getRootWindowInsets(view)
                                    ?.isVisible(WindowInsetsCompat.Type.ime()) ?: true
                                if (isKeyboardOpen) {
                                    if (isEmojiOpen) {
                                        isEmojiOpen = false
                                    }
                                }
                            }
                            viewTreeObserver.addOnGlobalLayoutListener(listener)
                            onDispose {
                                viewTreeObserver.removeOnGlobalLayoutListener(listener)
                            }
                        }

                        Column {
                            Row(
                                modifier = Modifier
                                    .padding(8.dp)
                                    .imePadding(), verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextField(
                                    value = input,
                                    onValueChange = { input = it },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(8.dp)
                                        .background(
                                            Color.Black.textAlpha(),
                                            RoundedCornerShape(16.dp)
                                        ),
                                    enabled = true,
                                    placeholder = {
                                        Text(
                                            stringResource(R.string.addCaption),
                                            color = Color.White.textAlpha(),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (isEmojiOpen) Icons.Outlined.KeyboardAlt else Icons.Outlined.EmojiEmotions,
                                            tint = Color.White.textAlpha(),
                                            modifier = Modifier
                                                .size(
                                                    Consts.IconSize
                                                )
                                                .clickable {
                                                    if (isEmojiOpen)
                                                        keyboardController?.show()
                                                    else
                                                        keyboardController?.hide()
                                                    isEmojiOpen = !isEmojiOpen
                                                },
                                            contentDescription = stringResource(R.string.icEmoji)
                                        )
                                    },

                                    colors = TextFieldDefaults.colors(
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        cursorColor = Color.White,
                                        selectionColors = TextSelectionColors(
                                            Color.Gray.textAlpha(),
                                            Color.Gray.textAlpha()
                                        ),
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    )
                                )
                                Spacer(Modifier.width(4.dp))
                                IconButton(
                                    onClick = {
                                        onSendImage(input, bitmap)
                                    },
                                    modifier = Modifier
                                        .background(IconsColor, shape = CircleShape)
                                        .clip(CircleShape)
                                ) {
                                    Icon(
                                        Icons.Outlined.Send,
                                        contentDescription = stringResource(R.string.icSend),
                                        tint = Color.White
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isEmojiOpen,
                                enter = expandVertically(
                                    expandFrom = Alignment.Bottom,
                                    animationSpec = tween(300)
                                ),
                                exit = shrinkVertically(
                                    shrinkTowards = Alignment.Top,
                                    animationSpec = tween(300)
                                )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (LocalLightMode.current.value) Color.White else
                                                DarkModeColor
                                        )
                                ) {
                                    EmojiPicker(
                                        enabled = isEmojiOpen,
                                        onBackspacePress = {
                                            input = handleBackspace(input)
                                        }
                                    ) {
                                        input = insertEmojiAtCursor(input, it)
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

private fun onTakePicture(
    context: Context,
    controller: LifecycleCameraController,
    isFrontCamera: Boolean = false,
    onPhotoTaken: (Bitmap) -> Unit
) {
    controller.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                super.onCaptureSuccess(image)
                onPhotoTaken(imageProxyToBitmap(image, isFrontCamera))
                image.close()
            }

            override fun onError(exception: ImageCaptureException) {
                super.onError(exception)
                Logger.e(TAG, "Failed to capture image", exception)
            }
        }
    )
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


@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun FullScreenMediaPreview(
    modifier: Modifier = Modifier,
    uiMessage: UiMessageModel,
    startBounds: MutableState<Rect>,
    onClose: () -> Unit,
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val conf = LocalConfiguration.current

    BoxWithConstraints {
        val startX = startBounds.value.left
        val startY = startBounds.value.top
        val startW = startBounds.value.width
        val startH = startBounds.value.height

        val targetW = constraints.maxWidth.toFloat()
        // how much the height should be ??
        val targetH = constraints.maxHeight.toFloat()

        val animX = remember { Animatable(startX) }
        val animY = remember { Animatable(startY) }
        val animW = remember { Animatable(startW) }
        val animH = remember { Animatable(startH) }

        val animAlpha = remember { Animatable(1f) }
        val scope = rememberCoroutineScope()

        LaunchedEffect(Unit) {
            coroutineScope {
                launch { animX.animateTo(0f, animationSpec = tween(200)) }
                launch { animY.animateTo(0f, animationSpec = tween(200)) }
                launch { animW.animateTo(targetW, animationSpec = tween(200)) }
                launch { animH.animateTo(targetH, animationSpec = tween(200)) }
            }
        }

        val offsetX = with(density) { animX.value.toDp() }
        val offsetY = with(density) { animY.value.toDp() }
        val width = with(density) { animW.value.toDp() }
        val height = with(density) { animH.value.toDp() }

        val mOnClose = suspend {
            // Animate in parallel back to start bounds
            coroutineScope {
                launch { animX.animateTo(startX, tween(150)) }
                launch { animY.animateTo(startY, tween(150)) }
                launch { animW.animateTo(startW, tween(150)) }
                launch { animH.animateTo(startH, tween(150)) }
                launch { animAlpha.animateTo(0f, tween(150)) }
            }
            onClose()
        }

        BackHandler(enabled = true) {
            scope.launch {
                mOnClose()
            }
        }

        Box(
            modifier = Modifier
                .offset(offsetX, offsetY)
                .size(width, height)
                .alpha(animAlpha.value)
                .background(Color.Black)
                .systemBarsPadding()
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }) {},
            contentAlignment = Alignment.Center
        ) {
            var barsVisibilityState by remember { mutableStateOf(true) }

            // we need to change the file models
            // the models representing the models need to be checked with the server side too
            // in order to determine the media types.
            if (uiMessage.file?.isNotEmpty() == true) {
                val imageItem =
                    "${LocalContext.current.filesDir.absoluteFile}$FILES_DIR/${uiMessage.file!!.first().fileName}.${uiMessage.file!!.first().mimeType}"
                ZoomableBox(
                    onTab = {
                        barsVisibilityState = !barsVisibilityState
                    }
                ) {
                    AsyncImage(
                        model = imageItem,
                        modifier = Modifier
                            .size(width, height)
                            .graphicsLayer {
                                scaleX = this@ZoomableBox.scale
                                scaleY = this@ZoomableBox.scale
                                translationX = this@ZoomableBox.offsetX
                                translationY = this@ZoomableBox.offsetY
                            },
                        contentDescription = null,
                    )
                }
            }



            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
            ) {
                AnimatedVisibility(
                    visible = barsVisibilityState,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .background(Color.Black.textAlpha())
                            .fillMaxWidth()
                    ) {
                        IcBack {
                            scope.launch {
                                mOnClose()
                            }
                        }

                        Spacer(Modifier.width(16.dp))

                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = uiMessage.senderInfo.user.name,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = formatDateWithAt(uiMessage.messageModel.message.sendTime),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                AnimatedVisibility(
                    visible = barsVisibilityState,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (uiMessage.messageModel.message.content.isNotEmpty())
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.textAlpha())
                                .navigationBarsPadding()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = uiMessage.messageModel.message.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                }
            }
        }
    }
}



