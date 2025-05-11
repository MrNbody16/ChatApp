package com.scm.scm.presentation.components

import android.net.Uri
import android.view.View
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults.contentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.presentation.screens.setting.SetItem
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.formatDateWithAt
import java.util.InputMismatchException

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
fun ZoomableBox(
    modifier: Modifier = Modifier,
    minScale: Float = 0.1f,
    maxScale: Float = 5f,
    onTab: ((Offset) -> Unit)? = null,
    onDoubleTab: ((Offset) -> Unit)? = null,
    content: @Composable ZoomableBoxScope.() -> Unit
){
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
                    onDoubleTap = {offset ->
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
            }.pointerInput(Unit) {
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





