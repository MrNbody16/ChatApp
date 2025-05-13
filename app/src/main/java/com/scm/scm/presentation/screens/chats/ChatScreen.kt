package com.scm.scm.presentation.screens.chats

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.util.Log
import android.view.ViewTreeObserver
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetDefaults
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import coil.request.ImageRequest
import coil3.request.crossfade
import coil3.video.VideoFrameDecoder
import coil3.video.videoFrameMillis
import com.scm.scm.Application
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavAnimatedVisibilityScope
import com.scm.scm.LocalNavController
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.R
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.repository.ChatsRepo
import com.scm.scm.domain.model.Emoji
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.domain.model.media.MediaFile
import com.scm.scm.domain.model.media.MediaTypes
import com.scm.scm.presentation.components.AnimatedIconButton
import com.scm.scm.presentation.components.BottomSelectableNav
import com.scm.scm.presentation.components.CameraPreview
import com.scm.scm.presentation.components.DropdownMenuWithDetails
import com.scm.scm.presentation.components.IcBack
import com.scm.scm.presentation.components.IconType
import com.scm.scm.presentation.components.MenuItems
import com.scm.scm.presentation.components.MessageTextPosition
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.screens.setting.SetItem
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.presentation.viewmodel.ChatsViewModel
import com.scm.scm.presentation.viewmodel.factories.ChatsVmFactory
import com.scm.scm.utils.Consts
import com.scm.scm.utils.Keyboard
import com.scm.scm.utils.Logger
import com.scm.scm.utils.PermissionDialog
import com.scm.scm.utils.Permissions
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.getCameraProvider
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.ext.textAlpha
import com.scm.scm.utils.extractFrameFromVideo
import com.scm.scm.utils.generateColoredBitmap
import com.scm.scm.utils.generateRandomString
import com.scm.scm.utils.handleBackspace
import com.scm.scm.utils.imageProxyToBitmap
import com.scm.scm.utils.insertEmojiAtCursor
import com.scm.scm.utils.keyboardAsState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType
import kotlin.random.Random
import kotlin.random.nextInt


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
    val profiledChat by viewModel.chat.collectAsState()
    val uiMessages by viewModel.uiMessageItems.collectAsState()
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
    // camera size state
    var isCameraFullScreen by remember { mutableStateOf(false) }
    var gridBounds = remember { mutableStateOf<Rect?>(null) }
    var cameraController = remember { mutableStateOf<LifecycleCameraController?>(null) }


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
                                                    ChatEntity.Type.CHAN -> (chat.participantUUIDs.size + 1).toString()
                                                    ChatEntity.Type.GP -> (chat.participantUUIDs.size + 1).toString()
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
                                            showClearHistoryDialog =
                                                true // Show confirmation dialog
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
                            viewModel.sendNewMessages(
                                input.text,
                                replyTo = if (replyMessage == null) null else replyMessage!!.messageModel.message
                            )
                            replyMessage = null
                        },
                        onRecordClick = {},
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
                        onReplyMessage = replyMessage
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
                            androidx.compose.animation.AnimatedVisibility(visible = selectedMediaIndex == 0) {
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
                                if (message.senderInfo!!.user.userUuid == data.mainUser.userUuid)
                                    MessageTextPosition.RIGHT
                                else MessageTextPosition.LEFT,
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

            if (isCameraFullScreen && cameraController.value != null) {
                gridBounds?.let { bounds ->
                    FullScreenCameraPreview(
                        enabled = isCameraFullScreen,
                        startBounds = bounds as MutableState<Rect>,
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
fun ConfirmationDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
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
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start
                )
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

@Composable
private fun LazyGridItemScope.SmallCameraPreview(
    totalWidth: Dp,
    context: Context,
    onClick: (controller: LifecycleCameraController, MutableState<LayoutCoordinates?>) -> Unit
) {
    var coordinates = remember {
        mutableStateOf<LayoutCoordinates?>(null)
    }
    Box(
        modifier = Modifier
            .size((totalWidth / 3))
            .padding(4.dp)
            .clip(RoundedCornerShape(topStart = 8.dp))
            .onGloballyPositioned {
                coordinates.value = it
            }
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        val controller = remember {
            LifecycleCameraController(context.applicationContext).apply {
                setEnabledUseCases(
                    CameraController.IMAGE_CAPTURE or CameraController.VIDEO_CAPTURE
                )
                cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            }
        }
        CameraPreview(
            controller = controller,
            modifier = Modifier.matchParentSize(),
            onClick = {
                onClick(controller, coordinates)
            }
        )
    }
}

@Composable
fun LazyGridItemScope.SmallMediaItems(totalWidth: Dp, index: Int, item: MediaFile) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .padding(vertical = 4.dp)
            .clickable {
                Log.i("CameraClick", "SmallMediaItems: ")
            }
    ) {
        val model = remember {
            if (item.type == MediaTypes.IMAGE) {
                item.uri
            } else {
                item.thumbNail
            }
        }
        if (item.thumbNail == null && item.type == MediaTypes.VIDEO)
            Image(
                modifier = Modifier.size((totalWidth / 3) - 12.dp),
                imageVector = Icons.Outlined.VideoLibrary,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                contentDescription = null
            )
        else
            AsyncImage(
                model,
                modifier = Modifier.size((totalWidth / 3) - 12.dp),
                contentDescription = null,
                contentScale = ContentScale.Crop,
            )
    }
}


@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun FullScreenCameraPreview(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    title: String? = null,
    cameraController: LifecycleCameraController,
    startBounds: MutableState<Rect>,
    onPreClosing: () -> Unit,
    onClose: () -> Unit,
    onSendImage: (TextFieldValue?, Bitmap) -> Unit
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    var preview by remember { mutableStateOf(false) }
    var bitmap by remember { mutableStateOf<Bitmap>(generateColoredBitmap(width = 1, height = 1)) }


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
                .clickable {
                    scope.launch {
                        mOnClose()
                    }
                }
        ) {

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
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(
                                vertical = 32.dp,
                                horizontal = (LocalConfiguration.current.screenWidthDp.dp / 5)
                            )
                            .navigationBarsPadding()
                            .background(Color.Black.lesserAlpha()),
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
                            CaptureButton(
                                modifier = Modifier.size(60.dp),
                                onTakePicture = {
                                    onTakePicture(
                                        context,
                                        cameraController,
                                        isFrontCamera = isSelfieCamera
                                    ) {
                                        bitmap = it
                                        preview = true
                                    }
                                },
                                onStartRecording = {},
                                onStopRecording = {}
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

            AnimatedVisibility(
                visible = preview,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .statusBarsPadding(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IcBack() {
                            preview = false
                            bitmap = createBitmap(width = 1, height = 1)
                        }

                        Spacer(Modifier.width(16.dp))

                        if (title != null)
                            Text(
                                text = title,
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )

                    }
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(4.dp), horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        var sendBtnWidth by remember { mutableStateOf(0.dp) }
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
                            Row(modifier = Modifier.padding(16.dp)
                                .imePadding(), verticalAlignment = Alignment.CenterVertically) {
                                val density = LocalDensity.current
                                TextField(
                                    value = input,
                                    onValueChange = { input = it },
                                    modifier = Modifier.weight(1f)
                                        .padding(8.dp)
                                        .background(Color.Black.textAlpha(), RoundedCornerShape(16.dp)),
                                    enabled = true,
                                    placeholder = {
                                        Text(
                                            stringResource(R.string.addCaption),
                                            color = Color.White.textAlpha(),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(if (isEmojiOpen) Icons.Outlined.KeyboardAlt else Icons.Outlined.EmojiEmotions,
                                            tint = Color.White.textAlpha(),
                                            modifier = Modifier
                                                .size(
                                                    Consts.IconSize
                                                )
                                                .clickable { isEmojiOpen = !isEmojiOpen },
                                            contentDescription = stringResource(R.string.icEmoji))
                                    } ,

                                    colors = TextFieldDefaults.colors(
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedContainerColor =  Color.Transparent,
                                        cursorColor = Color.White,
                                        selectionColors = TextSelectionColors(Color.Gray.textAlpha(),Color.Gray.textAlpha()) ,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent ,
                                    )
                                )
                                Spacer(Modifier.width(16.dp))
                                IconButton(
                                    onClick = {},
                                    modifier = Modifier
                                        .background(IconsColor, shape = CircleShape)
                                        .clip(CircleShape)
                                        .onGloballyPositioned { coordination ->
                                            sendBtnWidth =
                                                with(density) { coordination.size.width.toDp() }
                                            Log.i("WidthOfBtn", "FullScreenCameraPreview: ${sendBtnWidth}")
                                        }){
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
                Log.e("CameraScm", "Error capturing image", exception)
            }
        }
    )
}


@Composable
fun CaptureButton(
    modifier: Modifier = Modifier,
    onTakePicture: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit
) {


    var isRecording by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val centerColor by animateColorAsState(
        targetValue = when {
            isRecording -> Color.Red
            isPressed -> Color.White
            else -> Color.Transparent
        }
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(Color.Transparent, shape = CircleShape)
            .border(width = 4.dp, color = Color.White, shape = CircleShape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        var didRecord = false
                        val job = scope.launch {
                            delay(1000)
                            isRecording = true
                            onStartRecording()
                            didRecord = true
                        }
                        val success = tryAwaitRelease()
                        job.cancel()
                        isPressed = false
                        if (!didRecord && success)
                            onTakePicture()
                        else {
                            isRecording = false
                            onStopRecording()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (isPressed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp) // Space between center and border
                    .background(centerColor, shape = CircleShape)
            )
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


@Composable
fun CustomBottomSheet(
    modifier: Modifier = Modifier,
    visible: Boolean,
    onDismissRequest: () -> Unit,
    sheetContent: @Composable BoxScope.() -> Unit
) {
    val transition = updateTransition(targetState = visible, label = "Sheet Transition")

    val offsetY by transition.animateDp(
        transitionSpec = { tween(durationMillis = 300) },
        label = "Offset Animation"
    ) { isVisible ->
        if (isVisible) 0.dp else 300.dp // Adjust based on screen height
    }

    val alpha by transition.animateFloat(
        transitionSpec = { tween(300) },
        label = "Alpha Animation"
    ) { isVisible -> if (isVisible) 0.5f else 0f }

    if (visible || transition.currentState || transition.targetState) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent()
                        }
                    }
                }
        ) {
            // Dimming background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = alpha))
                    .clickable { onDismissRequest() }
            )

            // Bottom sheet
            Surface(
                modifier = modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = offsetY)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                tonalElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .wrapContentHeight(),
                    content = sheetContent
                )
            }
        }
    }
}


@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun Test() {
    ScmTheme {
        var showMediaSelection by remember { mutableStateOf(false) }
        var isCameraFullScreen by remember { mutableStateOf(false) }
        var mediaSelectedIndex by remember { mutableIntStateOf(0) }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val emojis = (LocalContext.current.applicationContext as Application).emojiMap
        val emojisValues = emojis.keys
        var cameraController = remember { mutableStateOf<LifecycleCameraController?>(null) }
        var input by remember { mutableStateOf(TextFieldValue()) }
        val listItems by remember {
            mutableStateOf(MutableList(Random.nextInt(20)) {
                generateRandomString(Random.nextInt(300))
            })
        }
        var cameraItemRect = remember { mutableStateOf<Rect?>(null) }
        val conf = LocalConfiguration.current
        val density = LocalDensity.current
        val x = LocalContext.current
        (x as Activity).let {
            it.setTheme(R.style.Theme_Scm)
        }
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
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .animateContentSize(),
                topBar = {
                    TopAppBar(
                        modifier = Modifier.safeClickable {
//                            navigation.navigate(route = NavigationItem.CHAT_DETAILS.route + "/${chat.chatId}")
                        },
                        // use the extension
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(
                                0.9f
                            ) else DarkModeColorTopBars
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
//                                                    navigation.popBackStack()
                                            }
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text("TestPage")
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
//                                            showClearHistoryDialog =
//                                                true // Show confirmation dialog
                                        },
                                        contentDescription = null
                                    ),
                                    MenuItems(
                                        textField = "Delete chat",
                                        icon = IconType.VectorIcon(Icons.Outlined.Delete),
                                        onClick = {
//                                            showDeleteChatDialog = true // Show confirmation dialog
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
                            listItems.addFirst(input.text)
                            input = TextFieldValue()
                        },
                        onRecordClick = {},
                        onAttachFileClick = {
                            mediaSelectedIndex = 0
                            showMediaSelection = true
                        },
                        onClearReply = {
                        },
                        onReplyMessage = null
                    )
                },
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .imePadding()
                        .navigationBarsPadding()
                ) {
                    LazyColumn {
                        itemsIndexed(listItems) { index, item ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp)
                                    .background(Color.White, RoundedCornerShape(8.dp))
                            ) {
                                Text(item, fontSize = 24.sp)
                                for (i in 0..Random.nextInt(3)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            (emojis[emojisValues.random()]?.random())?.emoji
                                                ?: "N/A"
                                        )
                                        Text(
                                            (emojis[emojisValues.random()]?.random())?.emoji
                                                ?: "N/A"
                                        )
                                        Spacer(Modifier.width(conf.screenWidthDp.dp / 3))
                                        Spacer(Modifier.width(conf.screenWidthDp.dp / 3))
                                        Text(
                                            (emojis[emojisValues.random()]?.random())?.emoji
                                                ?: "N/A"
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (showMediaSelection) {
                        ModalBottomSheet(
                            sheetMaxWidth = conf.screenWidthDp.dp,
                            onDismissRequest = { showMediaSelection = false },
                            sheetState = sheetState,
                            containerColor = if (LocalLightMode.current.value) Color.White else DarkModeColorTopBars,
                            properties = ModalBottomSheetProperties(shouldDismissOnBackPress = true),
                        ) {
                            var bottomBarHeight by remember { mutableStateOf(0.dp) }
                            Box(
                                propagateMinConstraints = true
                            ) {

                                androidx.compose.animation.AnimatedVisibility(visible = mediaSelectedIndex == 0) {
                                    var totalWidth by remember { mutableStateOf(0.dp) }
//                                    Box(modifier = Modifier
//                                        .heightIn(
//                                            min = conf.screenHeightDp.dp * (2/3) - bottomBarHeight ,
//                                            max = LocalConfiguration.current.screenHeightDp.dp - bottomBarHeight
//                                        )
//                                    ) {
                                    LazyVerticalGrid(
                                        modifier = Modifier
                                            .fillMaxWidth()
//                                            .heightIn(
//                                                min = LocalConfiguration.current.screenHeightDp.dp / 2,
//                                                max = LocalConfiguration.current.screenHeightDp.dp - bottomBarHeight - 68.dp
//                                            )
                                            .heightIn(
                                                min = conf.screenHeightDp.dp * (2 / 3) - bottomBarHeight,
                                                max = LocalConfiguration.current.screenHeightDp.dp - bottomBarHeight
                                            )
                                            .padding(bottom = bottomBarHeight + 4.dp)

                                            .onGloballyPositioned {
                                                totalWidth = with(density) { it.size.width.toDp() }
                                            },
                                        columns = GridCells.Fixed(3)
                                    ) {
                                        item {
                                            SmallCameraPreview(
                                                totalWidth, x
                                            ) { controller, coordination ->
                                                cameraController.value = controller
                                                coordination.value?.let {
                                                    val position = it.localToWindow(Offset.Zero)
                                                    val size = it.size
                                                    cameraItemRect.value = Rect(
                                                        position.x,
                                                        position.y,
                                                        position.x + size.width,
                                                        position.y + size.height
                                                    )
                                                    isCameraFullScreen = true
                                                }
                                            }
                                        }
                                        itemsIndexed(listItems) { index, item ->
                                            Column(
                                                modifier = Modifier.size((totalWidth / 3) - 12.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    item,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.width((totalWidth / 3) - 12.dp)
                                                )
                                                Text(
                                                    (emojis[emojisValues.random()]?.random())?.emoji
                                                        ?: "N/A",
                                                    modifier = Modifier.width((totalWidth / 3) - 12.dp)
                                                )
                                            }
                                        }
                                    }
//                                    }
                                }

                                //give some elevation maybe and make it stick out and then pass the position of the selected item lively usig remember state
                                if (isCameraFullScreen && cameraItemRect != null) {
                                    Surface(
                                        tonalElevation = 4.dp,
                                        modifier = Modifier.background(Color.Red)
                                    ) {
                                        FullScreenCameraPreview(
                                            enabled = isCameraFullScreen,
                                            startBounds = cameraItemRect as MutableState<Rect>,
                                            onPreClosing = {

                                            },
                                            onClose = {
                                                isCameraFullScreen = false
                                            },
                                            cameraController = cameraController.value!!,
                                            onSendImage = { text, image ->

                                            }
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .padding(top = 18.dp, bottom = 4.dp)
                                        .align(Alignment.BottomCenter)
                                        .onGloballyPositioned { coordinations ->
                                            bottomBarHeight =
                                                with(density) { 4.dp + coordinations.size.height.toDp() }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    BottomSelectableNav(
                                        items = SetItem.chatMediaSelectTabs(),
                                        selectedIndex = mediaSelectedIndex,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        onItemSelectChange = { mediaSelectedIndex = it }
                                    )
                                }

                            }
                        }
                    }
                }
            }
        }
    }
}

