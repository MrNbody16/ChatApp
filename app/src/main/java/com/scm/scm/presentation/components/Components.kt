package com.scm.scm.presentation.components

import android.net.Uri
import android.view.MotionEvent
import android.view.View
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.KeyboardVoice
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults.contentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavAnimatedVisibilityScope
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.presentation.activities.CompositionRequirement
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.screens.chats.ChatInputRow
import com.scm.scm.presentation.screens.chats.MessageItemModel
import com.scm.scm.presentation.screens.chats.RecordVoiceActions
import com.scm.scm.presentation.screens.chats.SmallCameraPreview
import com.scm.scm.presentation.screens.chats.SmallMediaItems
import com.scm.scm.presentation.screens.chats.VoicePlaybackBar
import com.scm.scm.presentation.screens.setting.SetItem
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.Logger
import com.scm.scm.utils.PermissionDialog
import com.scm.scm.utils.Permissions
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.ext.textAlpha
import com.scm.scm.utils.formatDateWithAt
import com.scm.scm.utils.generateColoredBitmap
import com.scm.scm.utils.generateRandomString
import com.scm.scm.utils.normalizeAmplitudes
import kotlinx.coroutines.delay
import java.util.InputMismatchException
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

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
fun DropdownMenuWithDetails(modifier: Modifier = Modifier, items: List<MenuItems>) {
    var expanded by remember { mutableStateOf(false) }
    val light = LocalLightMode.current
    Box(
        modifier = Modifier.then(modifier),
        contentAlignment = Alignment.Center
//            .padding(16.dp)
    ) {
        IconButton(onClick = { expanded = !expanded }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options", tint = Color.White)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(if (LocalLightMode.current.value) Color.White else DarkModeColorTopBars)
                .width(172.dp),
//            offset = DpOffset(x = 0.dp, y = (-4).dp)
        ) {
            items.forEach {
                DropdownMenuItem(
                    text = { Text(text = it.textField, color = contentColor, fontSize = 16.sp) },
                    leadingIcon = {
                        when (it.icon) {
                            is IconType.DrawableResource -> Icon(
                                painter = painterResource((it.icon as IconType.DrawableResource).resId),
                                contentDescription = it.contentDescription,
                                tint = if (LocalLightMode.current.value) Color.Black.lesserAlpha(
                                    0.6f
                                ) else Color.White,
                                modifier = Modifier.size(30.dp)
                            )

                            is IconType.VectorIcon -> Icon(
                                imageVector = (it.icon as IconType.VectorIcon).imageVector,
                                contentDescription = null,
                                tint = if (LocalLightMode.current.value) Color.Black.lesserAlpha(
                                    0.6f
                                ) else Color.White,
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

/**
 * Previews the selected image
 * and allows user to navigate through media list
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewImage(
    media: List<MessageModel>,
    participants: List<ProfiledUser>,
    currentIndex: Int,
    itemsSize: Int,
    onChangeCurrentItem: (Int) -> Unit,
    onClose: () -> Unit
) {

    Scaffold(
        containerColor = Color.Black,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black),
                title = {
                    val x =
                        participants.find { it.user.userUuid == media[currentIndex].message.sender }
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = if (x == null) "Unknown" else x.user.name,
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = formatDateWithAt(media[currentIndex].message.sendTime),
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                navigationIcon = {
                    IcBack(onClick = onClose)
                },
                actions = {

                })
        }) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val context = LocalContext.current
            val imagesSrc by remember {
                derivedStateOf {
                    "${context.filesDir.absoluteFile}/$FILES_DIR/${media[currentIndex].fileData!!.fileName}.${media[currentIndex].fileData!!.mimeType}"
                }
            }
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxHeight(0.2f)) {
                Text(
                    text = "${currentIndex + 1} of $itemsSize",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            AsyncImage(
                model = imagesSrc,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp)
                    .fillMaxHeight(0.6f),
                contentScale = ContentScale.FillBounds,
                contentDescription = null
            )

        }

    }
}

@Composable
fun IcBack(modifier: Modifier = Modifier, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = stringResource(R.string.icBack),
            modifier = Modifier.then(modifier),
            tint = Color.White
        )
    }
}

@Composable
fun BottomSelectableNav(
    modifier: Modifier = Modifier,
    items: List<SetItem>,
    selectedIndex: Int,
    onItemSelectChange: (Int) -> Unit
) {
    LazyRow(
        modifier = Modifier.then(modifier),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(32.dp, alignment = Alignment.Start)
    ) {
        itemsIndexed(items) { index, item ->
            Column(
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }) {
                    onItemSelectChange(index)
                }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .border(
                                width = 3.dp,
                                color = if (index == selectedIndex) IconsColor else Color.Transparent,
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .background(color = IconsColor, shape = CircleShape)
                    ) {
                        Icon(
                            imageVector = (item.icon as IconType.VectorIcon).imageVector,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.textField,
                    color = if (selectedIndex == index) IconsColor else MaterialTheme.colorScheme.onSurface.lesserAlpha(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BottomSelectableNavPrev() {
    var settingItem1 = listOf(
        SetItem("Chat Setting", null, IconType.VectorIcon(Icons.Rounded.FileCopy), {}),
        SetItem("Privacy and Security", null, IconType.VectorIcon(Icons.Outlined.Lock), {}),
        SetItem(
            "Notifications and Sounds",
            null,
            IconType.VectorIcon(Icons.Outlined.Notifications),
            {}),
        SetItem("Data and Storage", null, IconType.VectorIcon(Icons.Outlined.AccessTime), {}),
        SetItem("Language", null, IconType.VectorIcon(Icons.Outlined.Language), {})
    )

    var selectedIndex by remember {
        mutableStateOf(0)
    }

    BottomSelectableNav(
        items = settingItem1, selectedIndex = selectedIndex, modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .zIndex(1f)
    ) {
        selectedIndex = it
    }
}


@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    controller: LifecycleCameraController,
    onClick: (View?) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = {
            PreviewView(it).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                this.controller = controller
                controller.bindToLifecycle(lifecycleOwner)
                setOnClickListener(object : View.OnClickListener {
                    override fun onClick(v: View?) {
                        onClick.invoke(v)
                    }
                })
            }
        },
        modifier = Modifier
            .then(modifier)
            .clipToBounds(),
    )
}


@Preview
@Composable
private fun CameraPreviewPrev() {
    val context = LocalContext.current
    val controller = remember {
        LifecycleCameraController(context.applicationContext).apply {
            setEnabledUseCases(
                CameraController.IMAGE_CAPTURE or CameraController.VIDEO_CAPTURE
            )
            cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
        }
    }
    Box(
    ) {
        CameraPreview(
            controller = controller,
            modifier = Modifier.fillMaxSize(),
            onClick = {

            }
        )
    }
}


@Composable
fun VideoPlayer(
    videoUri: Uri,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Create and manage ExoPlayer instance
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(videoUri)
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
        }
    }

    // Clean up the player when the Composable is removed
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    // AndroidView to host the PlayerView
    AndroidView(
        modifier = modifier,
        factory = {
            PlayerView(context).apply {
                player = exoPlayer
                useController = true
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        }
    )
}


@Composable
fun FadeInFadeoutAnimatedVisibility(
    enabled: Boolean,
    content: @Composable AnimatedVisibilityScope.() -> Unit
) {
    AnimatedVisibility(
        visible = enabled,
        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
        content = content
    )
}


@Composable
fun ZoomableBox(
    modifier: Modifier = Modifier,
    minScale: Float = 0.1f,
    maxScale: Float = 5f,
    onTab: ((Offset) -> Unit)? = null,
    onDoubleTab: ((Offset) -> Unit)? = null,
    content: @Composable ZoomableBoxScope.() -> Unit
) {
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    Box(
        modifier = modifier
            .clip(RectangleShape)
            .onSizeChanged { size = it }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        val targetScale = 2f.coerceIn(minScale, maxScale)
                        val newScale = if (scale < targetScale) targetScale else 1f

                        val relativeX = offset.x - size.width / 2f
                        val relativeY = offset.y - size.height / 2f

                        val scaleChange = newScale / scale
                        offsetX = (offsetX - relativeX) * scaleChange + relativeX
                        offsetY = (offsetY - relativeY) * scaleChange + relativeY
                        scale = newScale

                        onDoubleTab?.invoke(offset)
                    },
                    onTap = onTab
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = maxOf(minScale, minOf(scale * zoom, maxScale))
                    val maxX = (size.width * (scale - 1)) / 2
                    val minX = -maxX
                    offsetX = maxOf(minX, minOf(maxX, offsetX + pan.x))
                    val maxY = (size.height * (scale - 1)) / 2
                    val minY = -maxY
                    offsetY = maxOf(minY, minOf(maxY, offsetY + pan.y))
                }
            }
    ) {
        val scope = ZoomableBoxScopeImpl(scale, offsetX, offsetY)
        scope.content()
    }
}

interface ZoomableBoxScope {
    val scale: Float
    val offsetX: Float
    val offsetY: Float
}

private data class ZoomableBoxScopeImpl(
    override val scale: Float,
    override val offsetX: Float,
    override val offsetY: Float
) : ZoomableBoxScope


@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun VoiceRecordingButton(
    amplitude: Int,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit
) {
    val normalizedAmp = (amplitude / 32767f).coerceIn(0f, 1f)
    val animatedRadius by animateFloatAsState(
        targetValue = 24f + normalizedAmp * 36f, // radius range: 24dp to 60dp
        animationSpec = tween(durationMillis = 100)
    )
    var isRecording by remember { mutableStateOf(false) }

    val bgSize by animateDpAsState(
        targetValue = if (isRecording) 38.dp else 28.dp,
        animationSpec = tween(300)
    )
    val bgColor by animateColorAsState(
        targetValue = if (isRecording) IconsColor.lesserAlpha(0.6f) else Color.Transparent,
        animationSpec = tween(300)
    )

    val wavePhase = remember { Animatable(0f) }
    LaunchedEffect(isRecording) {
        if (isRecording) {
            wavePhase.animateTo(
                1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            wavePhase.snapTo(0f)
        }
    }


    Box(
        modifier = Modifier
            .wrapContentSize()
            .pointerInteropFilter {
                when (it.action) {
                    MotionEvent.ACTION_DOWN -> {
                        isRecording = true
                        onStartRecording()
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        isRecording = false
                        onStopRecording()
                        true
                    }
                    else -> false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Background circle
        Box(
            modifier = Modifier
                .size(bgSize)
                .background(bgColor, shape = CircleShape)
        )
        // Circular waveform
        if (isRecording) {
            Canvas(modifier = Modifier.size(60.dp)) {
                val center = size.center
                val count = 40
                val baseRadius = size.minDimension / 2.2f
                val maxLineLength = 8f + normalizedAmp * 20f

                for (i in 0 until count) {
                    val angle = (i.toFloat() / count) * 2f * PI.toFloat()
                    val phase = wavePhase.value * 2f * PI.toFloat()
                    val animatedLength =
                        maxLineLength * (0.5f + 0.5f * sin(angle + phase)).toFloat()

                    val startX = center.x + cos(angle) * baseRadius
                    val startY = center.y + sin(angle) * baseRadius
                    val endX = center.x + cos(angle) * (baseRadius + animatedLength)
                    val endY = center.y + sin(angle) * (baseRadius + animatedLength)

                    drawLine(
                        color = Color.Cyan,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = 2f
                    )
                }
            }
        }
        // Icon in center (always)
        Icon(
            imageVector = Icons.Outlined.KeyboardVoice, // Replace with your microphone icon
            contentDescription = stringResource(R.string.icRecord),
            modifier = Modifier
                .size(Consts.IconSize)
                .clip(CircleShape),
            tint = if (isRecording) Color.White else {
                (if (LocalLightMode.current.value) Color.Black else Color.White).lesserAlpha(
                    0.5f
                )
            }// Fixed size for the microphone icon
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Preview
@Composable
private fun VoiceRecordingButtonTestPrev() {
    val simulatedAmplitudes = listOf(
        1032, 2548, 3998, 8523, 7048, 6123, 3923, 1823, 943, 2801,
        4598, 7852, 13201, 17230, 15232, 11983, 9321, 7011, 5200, 4310,
        1981, 904, 300, 702, 1301, 1983, 3210, 5198, 7301, 9323,
        11983, 14011, 15830, 17324, 16211, 13890, 11230, 8432, 6211, 4223,
        3050, 2154, 1800, 1411, 1010, 840, 1200, 2084, 3993, 6134,
        8100, 10023, 11890, 13560, 15002, 16345, 17201, 16110, 14032, 12001,
        9423, 7040, 4901, 3601, 2400, 1602, 1004, 600, 900, 1400,
        2301, 3800, 5400, 7230, 9002, 10984, 13001, 14800, 16000, 17222,
        16430, 14782, 13009, 10890, 8323, 6011, 4320, 3001, 2001, 1300,
        800, 500, 950, 1400, 1900, 2500, 3323, 4500, 5832, 7020
    )


    val chat = ChatEntity()
    var input = TextFieldValue()
    var uiMessages = mutableListOf<UiMessageModel>()
    var selectedMediaMessagePosition = remember { mutableStateOf<Rect?>(null) }
    val amplitude = remember { mutableStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }

    val amplitudes = remember { simulatedAmplitudes.shuffled().take(100) }



    // This LaunchedEffect only runs when isRecording becomes true
    LaunchedEffect(isRecording) {
        if (isRecording) {
            // Simulate start of recording (replace with actual start logic)
            // recorder.start()

            while (isRecording) {
                delay(100)
                amplitude.value = simulatedAmplitudes.random() // or use fake data
            }

            // Optional: when recording ends
            amplitude.value = 0
        }
    }

    val light = LocalLightMode.current

    var isPlaying by remember { mutableStateOf(false) }
    var progress = remember { mutableFloatStateOf(0f) }

    val amplitudevalues = remember { mutableStateOf(mutableListOf<Int>()) }



    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier
            .navigationBarsPadding()
            .imePadding()
            .animateContentSize(),
        topBar = {
            TopAppBar(
                modifier = Modifier.safeClickable {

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
                                    }
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        ProfileImage(
                            profileFileItem = ProfileModel(
                                file = null,
                                bitSpecs = BitMapSpecsEntity.extractBitmapSpecs(
                                    generateColoredBitmap(width = 24, height = 24),
                                    ""
                                )
                            ),
                            name = "Test akbar"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Test akbar",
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

                                },
                                contentDescription = null
                            ),
                            MenuItems(
                                textField = "Delete chat",
                                icon = IconType.VectorIcon(Icons.Outlined.Delete),
                                onClick = {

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
                onSendClick = {},
                recordVoiceActions = object : RecordVoiceActions {
                    override fun onRecordStarted() {
                        isRecording = true
                    }
                    override fun onRecordStopped() {
                        isRecording = false
                    }
                    override fun onSendRecordedVoice() {}
                    override val recordAmplitude: MutableState<Int>
                        get() = amplitude
                    override val recordProgress: MutableState<Float>
                        get() = progress
                    override val recordedVoiceAmplitude: MutableState<MutableList<Int>>
                        get() = amplitudevalues
                    override fun onRecordDiscarded() {}
                    override fun onPausePlayRecordedVoice() {
                        isPlaying = !isPlaying
                    }
                    override fun onSkipToVoicePart(second: Float) {}
                },
                onAttachFileClick = fun() {},
                onClearReply = {},
                onReplyMessage = null
            )
        },
    ) { paddingValues ->
    }
}

@Preview
@Composable
fun VoicePlaybackBarWithPlayButton() {
    val simulatedAmplitudes = listOf(
        1032, 2548, 3998, 8523, 7048, 6123, 3923, 1823, 943, 2801,
        4598, 7852, 13201, 17230, 15232, 11983, 9321, 7011, 5200, 4310,
        1981, 904, 300, 702, 1301, 1983, 3210, 5198, 7301, 9323,
        11983, 14011, 15830, 17324, 16211, 13890, 11230, 8432, 6211, 4223,
        3050, 2154, 1800, 1411, 1010, 840, 1200, 2084, 3993, 6134,
        8100, 10023, 11890, 13560, 15002, 16345, 17201, 16110, 14032, 12001,
        9423, 7040, 4901, 3601, 2400, 1602, 1004, 600, 900, 1400,
        2301, 3800, 5400, 7230, 9002, 10984, 13001, 14800, 16000, 17222,
        16430, 14782, 13009, 10890, 8323, 6011, 4320, 3001, 2001, 1300,
        800, 500, 950, 1400, 1900, 2500, 3323, 4500, 5832, 7020
    )

    val amplitudes = remember { normalizeAmplitudes(simulatedAmplitudes.shuffled().take(100)) }

    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (progress < 1f) {
                delay(40L)
                progress += 0.01f
            }
            isPlaying = false
        }
    }

    Column(
        Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(onClick = {
                if (progress >= 1f) progress = 0f
                isPlaying = !isPlaying
            }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }
            VoicePlaybackBar(
                amplitudes = amplitudes,
                progress = progress.coerceIn(0f, 1f),
                onSeek = { newProgress ->
                    progress = newProgress
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        LinearProgressIndicator(progress = progress, modifier = Modifier.fillMaxWidth())
    }
}





