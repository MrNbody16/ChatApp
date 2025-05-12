package com.scm.scm.presentation.screens.chats

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.ViewTreeObserver
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.KeyboardVoice
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SubdirectoryArrowLeft
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil.compose.AsyncImage
import com.scm.scm.Application
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.domain.model.media.MediaFile
import com.scm.scm.domain.model.media.MediaTypes
import com.scm.scm.presentation.components.CameraPreview
import com.scm.scm.presentation.components.ChatInputEditText
import com.scm.scm.presentation.components.FadeInFadeoutAnimatedVisibility
import com.scm.scm.presentation.components.MessageStateImage
import com.scm.scm.presentation.components.MessageText
import com.scm.scm.presentation.components.MessageTextPosition
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.components.VoiceRecordingButton
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.DarkModeColorTopBarsLighter
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.LightMessageStatusColor
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.presentation.theme.iconsTint
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.categoryToIcon
import com.scm.scm.utils.ext.MessageBoxGradientColor
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.ext.textAlpha
import com.scm.scm.utils.formatDateToTimeWithAMPM
import com.scm.scm.utils.generateRandomScm
import com.scm.scm.utils.generateRandomString
import com.scm.scm.utils.handleBackspace
import com.scm.scm.utils.insertEmojiAtCursor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.BreakIterator
import java.util.Date
import java.util.Locale
import java.util.UUID


/*
* We have to add a fun that skips to a certain part of the recorded voice .
* */
interface RecordVoiceActions {
    fun onRecordStarted ()
    fun onRecordStopped ()
    fun onSendRecordedVoice ()
    fun onRecordDiscarded ()
    fun onPausePlayRecordedVoice()
    fun onSkipToVoicePart (second : Float)
    val recordAmplitude : MutableState<Int>
    val recordProgress : MutableState<Float>
    val recordedVoiceAmplitude : MutableState<MutableList<Int>>
}

@Composable
fun ChatInputRow(
    input: TextFieldValue,
    onInputChanged: (TextFieldValue) -> Unit,
    selectedFilesInfo: List<FileItemEntity>,
    onSendClick: () -> Unit,
    recordVoiceActions: RecordVoiceActions,
    onAttachFileClick: () -> Unit,
    onClearReply: () -> Unit,
    onReplyMessage: UiMessageModel? = null ,
) {

    var replayHeight by remember { mutableStateOf(0) }
    var showEmojis by remember { mutableStateOf(false) }
    var isKeyboardOpen by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isRecording by remember { mutableStateOf(false) }
    var hasRecorded by remember { mutableStateOf(false) }
    val view = LocalView.current
    val viewTreeObserver = view.viewTreeObserver
    DisposableEffect(viewTreeObserver) {
        val listener = ViewTreeObserver.OnGlobalLayoutListener {
            isKeyboardOpen = ViewCompat.getRootWindowInsets(view)
                ?.isVisible(WindowInsetsCompat.Type.ime()) ?: true
            if (isKeyboardOpen) {
                if (showEmojis) {
                    showEmojis = false
                }
            }
            // ... do anything you want here with `isKeyboardOpen`
        }
        viewTreeObserver.addOnGlobalLayoutListener(listener)
        onDispose {
            viewTreeObserver.removeOnGlobalLayoutListener(listener)
        }
    }


    BackHandler(enabled = showEmojis) {
        if (showEmojis)
            showEmojis = false
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (LocalLightMode.current.value) Color.White else DarkModeColor)
    ) {

        AnimatedVisibility(
            visible = onReplyMessage != null,
            enter = expandVertically(
                expandFrom = Alignment.Top,
                animationSpec = tween(300)
            ),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Top,
                animationSpec = tween(300)
            )
        )
        {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(6.dp)
                        .onGloballyPositioned { cordinate ->
                            replayHeight = cordinate.size.height
                        },
                    verticalAlignment = Alignment.CenterVertically
                )
                {
                    Icon(Icons.Rounded.SubdirectoryArrowLeft,
                        tint = IconsColor,
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp)
                            .graphicsLayer {
                                scaleY = -1f
                            })
                    Spacer(modifier = Modifier.width(8.dp))

                    if (!onReplyMessage?.file.isNullOrEmpty()) {
                        Icon(
                            Icons.Rounded.Image,
                            tint = IconsColor,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            modifier = Modifier.padding(
                                top = 4.dp,
                                start = 8.dp, end = 8.dp
                            ),
                            text = "Replying to ${onReplyMessage?.senderInfo?.user?.name ?: "N/A"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IconsColor,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            modifier = Modifier.padding(
                                start = 8.dp, end = 8.dp,
                                bottom = 4.dp
                            ),
                            text = onReplyMessage?.messageModel?.message?.content ?: "N/A",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.textAlpha(),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onClearReply) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.textAlpha(),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 2.dp,
                    color = if (LocalLightMode.current.value) Color.Black.textAlpha() else DarkModeColorTopBars
                )
            }
        }

        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(top = 16.dp, end = 16.dp, start = 16.dp, bottom = 24.dp)
        ) {
            if(!hasRecorded) {
                Icon(
                    imageVector = if (showEmojis) Icons.Rounded.Keyboard else Icons.Rounded.Mood,
                    tint = (if (LocalLightMode.current.value) Color.Black else Color.White).lesserAlpha(
                        0.5f
                    ),
                    contentDescription = stringResource(R.string.icEmoji),
                    modifier = Modifier
                        .clip(CircleShape)
                        .safeClickable {
                            if (showEmojis)
                                keyboardController?.show()
                            else
                                keyboardController?.hide()
                            showEmojis = !showEmojis
                        }
                        .size(Consts.IconSize)
                )
            } else {
                var isVoicePlaying by remember { mutableStateOf(false) }
                Icon(
                    imageVector = Icons.Rounded.Close,
                    tint = (if (LocalLightMode.current.value) Color.Black else Color.White).lesserAlpha(
                        0.5f
                    ),
                    contentDescription = stringResource(R.string.icEmoji),
                    modifier = Modifier
                        .clip(CircleShape)
                        .safeClickable {
                            // discard the recording
                            recordVoiceActions.onRecordDiscarded()
                            hasRecorded = false
                        }
                        .clip(CircleShape)
                        .size(Consts.IconSize)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = if(isVoicePlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow ,
                    tint = (if (LocalLightMode.current.value) Color.Black else Color.White).lesserAlpha(
                        0.5f
                    ),
                    contentDescription = null ,
                    modifier = Modifier
                        .safeClickable {
                            recordVoiceActions.onPausePlayRecordedVoice()
                        }
                        .clip(CircleShape)
                        .size(Consts.IconSize)
                )
            }

            if(!isRecording && !hasRecorded) {
                ChatInputEditText(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(max = 180.dp) // Set the maximum height
                        .padding(horizontal = 8.dp),
                    input = input,
                    onInputChanged = onInputChanged,
                )
            } else if (isRecording) {
                Row(horizontalArrangement = Arrangement.Start , verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    Text("Recording" , color = MaterialTheme.colorScheme.onSurface , modifier = Modifier.weight(1f)
                        , style = MaterialTheme.typography.bodySmall)
                }
            } else if (hasRecorded) {
                VoicePlaybackBar(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    amplitudes = recordVoiceActions.recordedVoiceAmplitude.value,
                    progress = recordVoiceActions.recordProgress.value,
                    onSeek = {
                        recordVoiceActions.onSkipToVoicePart(it)
                    })
            }


            AnimatedVisibility(input.text.isNotEmpty() || hasRecorded ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Send,
                    contentDescription = stringResource(R.string.icSend),
                    modifier = Modifier
                        .clip(CircleShape)
                        .size(Consts.IconSize)
                        .safeClickable {
                            if (!hasRecorded) {
                                onSendClick()
                                onInputChanged(TextFieldValue(""))
                            } else {
                                recordVoiceActions.onSendRecordedVoice()
                                hasRecorded = false
                            }
                        }
                        .clip(CircleShape),
                    tint = IconsColor
                )
            }
            AnimatedVisibility(input.text.isEmpty() && !hasRecorded) {
                Row {
                    FadeInFadeoutAnimatedVisibility(!isRecording) {
                        Icon(
                            imageVector = Icons.Rounded.AttachFile, // Replace with your pin clip icon
                            contentDescription = stringResource(R.string.icAttachFile),
                            modifier = Modifier
                                .size(Consts.IconSize)
                                .rotate(37f)
                                .clip(CircleShape)
                                .safeClickable {
                                    onAttachFileClick()
                                },
                            tint = (if (LocalLightMode.current.value) Color.Black else Color.White).lesserAlpha(
                                0.5f
                            )  // Fixed size for the pin clip icon
                        )
                    }
                    // Microphone Icon
                    Spacer(modifier = Modifier.width(24.dp))
                    VoiceRecordingButton(
                        amplitude = recordVoiceActions.recordAmplitude.value,
                        onStartRecording = {
                            recordVoiceActions.onRecordStarted()
                            isRecording = true
                        }, onStopRecording = {
                            recordVoiceActions.onRecordStopped()
                            isRecording = false
//                            hasRecorded = true
                        })
                }
            }
        }
        AnimatedVisibility(
            visible = showEmojis,
            enter = expandVertically(expandFrom = Alignment.Bottom, animationSpec = tween(300)),
            exit = shrinkVertically(shrinkTowards = Alignment.Top, animationSpec = tween(300))
        ) {
            EmojiPicker(
                enabled = showEmojis,
                onBackspacePress = {
                    onInputChanged(handleBackspace(input))
                }
            ) {
                onInputChanged(insertEmojiAtCursor(input, it))
            }
        }
    }
}


@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun VoicePlaybackBar(
    amplitudes: List<Int>,
    progress: Float,
    modifier: Modifier = Modifier,
    onSeek: (Float) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier
            .height(48.dp)
            .fillMaxWidth()
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val x = change.position.x
                    val seek = (x / size.width).coerceIn(0f, 1f)
                    onSeek(seek)
                }
            }
    ) {
        val density = LocalDensity.current
        val barWidth = with(density) {4.dp.toPx()}
        val space = with(density) {2.dp.toPx()}
        val totalBars = (with(density) {maxWidth.toPx()} / (barWidth + space)).toInt()
        val sampled = amplitudes.chunked(amplitudes.size / totalBars.coerceAtLeast(1)).map {
            it.maxOrNull() ?: 0
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barHeightFactor = size.height / 100f
            sampled.forEachIndexed { index, amp ->
                val x = index * (barWidth + space)
                val barHeight = amp * barHeightFactor
                drawRoundRect(
                    color = if (index.toFloat() / sampled.size < progress) IconsColor else Color.Gray,
                    topLeft = Offset(x, size.height - barHeight),
                    size = Size(barWidth, barHeight) ,
                    cornerRadius = CornerRadius(barWidth / 2 , barWidth / 2)
                )
            }
        }
    }
}





@Preview(showBackground = true)
@Composable
private fun ChatInputRowPrev() {
    val sendTime = 1734723050665L
    val message = MessageModel(
        message = MessageEntity(
            id = 2,
            messageId = generateRandomString(10),
            messageType = MessageEntity.Type.TEXT,
            content = generateRandomString(15),
            state = MessageEntity.State.SENT,
            mode = 0,
            sendTime = Date(sendTime),
            sendTimeInMillis = sendTime,
            chatId = "ed6c08c8-a7ea-494e-b417-314baa0741c6",
            sender = "3f475866-1654-41ea-ac2a-515a50657b2b"
        ),
        mChatId = "ed6c08c8-a7ea-494e-b417-314baa0741c6"
    )
    val user = ProfiledUser(
        UserEntity(
            userId = 0,
            userUuid = "3f475866-1654-41ea-ac2a-515a50657b2b",
            name = "Ahmadreza",
            username = "AR",
            publicKey = "",
            scmNumber = generateRandomScm(8),
            isContacted = true,
        ),
        profileFile = FileItemEntity(
            fileId = 2,
            fileName = "qjfGw1735048399699",
            mimeType = "jpg",
            originalFileName = "image_2",
            fileHash = "4270b6d0db6c6992883f595d8b748058",
            fullPath = "/files/qjfGw1735048399699.jpg",
            fileUuid = UUID.randomUUID().toString(),
            fRelatedId = "3f475866-1654-41ea-ac2a-515a50657b2b",
            fPurpose = FileItemEntity.Purpose.PROFILE,
        )
    )
    val uiMessage = UiMessageModel(
        message,
        ProfiledUser(
            UserEntity(
                userId = 0,
                userUuid = "3f475866-1654-41ea-ac2a-515a50657b2b",
                name = "Ahmadreza",
                username = "AR",
                publicKey = "",
                scmNumber = generateRandomScm(8),
                isContacted = true,
            ),
            profileFile = FileItemEntity(
                fileId = 2,
                fileName = "qjfGw1735048399699",
                mimeType = "jpg",
                originalFileName = "image_2",
                fileHash = "4270b6d0db6c6992883f595d8b748058",
                fullPath = "/files/qjfGw1735048399699.jpg",
                fileUuid = UUID.randomUUID().toString(),
                fRelatedId = "3f475866-1654-41ea-ac2a-515a50657b2b",
                fPurpose = FileItemEntity.Purpose.PROFILE,
            )
        ),
        replayMessage = message.copy(message.message.copy(content = "this is a replay")),
        replaySenderInfo = user.copy(user = user.user.copy(name = "Replay User"))
    )
    val recordAmplitude = remember { mutableStateOf(0) }
    ChatInputRow(
        input = TextFieldValue(),
        onInputChanged = {},
        emptyList(),
        onSendClick = {},
        recordVoiceActions = object : RecordVoiceActions{
            override fun onRecordStarted() {}
            override fun onRecordStopped() {}
            override fun onSendRecordedVoice() {}
            override val recordAmplitude: MutableState<Int>
                get() = recordAmplitude
            override val recordProgress: MutableState<Float>
                get() = TODO("Not yet implemented")
            override val recordedVoiceAmplitude: MutableState<MutableList<Int>>
                get() = TODO("Not yet implemented")
            override fun onRecordDiscarded() {}
            override fun onPausePlayRecordedVoice() {}
            override fun onSkipToVoicePart(second: Float) {}
        },
        onAttachFileClick = {},
        onClearReply = {},
        onReplyMessage = uiMessage
    )
}


@Composable
fun MessageItemModel(
    modifier: Modifier = Modifier,
    message: UiMessageModel,
    chatType: ChatEntity.Type = ChatEntity.Type.PEER,
    showProfile: Boolean = false,
    position: MessageTextPosition = MessageTextPosition.RIGHT,
    onReplayAction: (UiMessageModel) -> Unit ,
    onMediaClicked : (UiMessageModel , LayoutCoordinates?) -> Unit
    // we need to show options when they hold the message box
) {
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    var showMenu by remember { mutableStateOf(false) }
    var menuOffset by remember { mutableStateOf(Offset.Zero) }
    val clipBoard = LocalClipboardManager.current
    val context = LocalContext.current
    Box {
        Row(
            modifier = Modifier
                .then(modifier)
                .fillMaxWidth()
                .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                .safeClickable {
                    showMenu = true
                },
            horizontalArrangement = if (position == MessageTextPosition.RIGHT) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        )
        {
            when (position) {
                MessageTextPosition.LEFT -> {
                    if (showProfile)
                        if (message.senderInfo != null)
                            ProfileImage(
                                profileFileItem = ProfileModel(
                                    file = message.senderInfo.profileFile,
                                    bitSpecs = message.senderInfo.profileBitmapColor
                                ),
                                name = message.senderInfo.user.username,
                                imageSize = Consts.SmallerProfileImageSize
                            )
                    Spacer(modifier = Modifier.width(4.dp))
                    when (message.messageModel.message.messageType) {
                        MessageEntity.Type.TEXT -> {
                            LeftPointingTriangle()
                            MessageText(message = message, position = position)
                        }

                        MessageEntity.Type.PHOTO -> {
                            ImageMessageModel(uiMessageModel = message, position = position , onImageClicked = onMediaClicked)
                        }

                        else -> {
                            LeftPointingTriangle()
                            MessageText(message = message, position = position)
                        }
                    }
                }

                MessageTextPosition.RIGHT -> {
                    when (message.messageModel.message.messageType) {
                        MessageEntity.Type.TEXT -> {
                            MessageText(message = message, position = position)
                            RightPointingTriangle()
                        }

                        MessageEntity.Type.PHOTO -> {
                            ImageMessageModel(uiMessageModel = message, position = position, onImageClicked = onMediaClicked)
                        }

                        else -> {
                            MessageText(message = message, position = position)
                            RightPointingTriangle()
                        }
                    }
//                Spacer(modifier = Modifier.width(4.dp))
                    /*if (showProfile)
                        if (message.senderInfo != null)
                            ProfileImage(
                                profileFileItem = ProfileModel(
                                    file = message.senderInfo!!.profileFile,
                                    bitSpecs = message.senderInfo!!.profileBitmapColor
                                ),
                                name = message.senderInfo!!.user.username ,
                                imageSize = Consts.SmallerProfileImageSize
                            )*/
                }
            }
        }
        DropdownMenu(
            modifier = Modifier
                .background(if (LocalLightMode.current.value) Color.White else DarkModeColorTopBars)
                .width(172.dp),
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            offset = DpOffset(
                with(density) { configuration.screenWidthDp.dp / 2 },
                with(density) { menuOffset.y.toDp() })
        ) {
            DropdownMenuItem(text = { Text("Reply") }, onClick = {
                onReplayAction(message)
            },
                leadingIcon = {
                    Icon(Icons.Rounded.SubdirectoryArrowLeft,
                        tint = iconsTint(),
                        contentDescription = null,
                        modifier = Modifier.graphicsLayer {
                            scaleY = -1f
                        })
                })
            DropdownMenuItem(text = { Text("Copy") }, onClick = {
                if (message.messageModel.message.content.isNotEmpty()) clipBoard.setText(
                    AnnotatedString(message.messageModel.message.content)
                ) else
                    Toast.makeText(context, "your message is empty", Toast.LENGTH_SHORT).show()
            },
                leadingIcon = {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        tint = iconsTint(),
                        contentDescription = null
                    )
                })
        }
    }

}

@Preview(showSystemUi = true)
@Composable
private fun SendMessageItemModelPrev() {
    val sendTime = 1734723050665L
    val message = MessageModel(
        message = MessageEntity(
            id = 2,
            messageId = generateRandomString(10),
            messageType = MessageEntity.Type.TEXT,
            content = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop",
            state = MessageEntity.State.SENT,
            mode = 0,
            sendTime = Date(sendTime),
            sendTimeInMillis = sendTime,
            chatId = "ed6c08c8-a7ea-494e-b417-314baa0741c6",
            sender = "3f475866-1654-41ea-ac2a-515a50657b2b"
        ),
        mChatId = "ed6c08c8-a7ea-494e-b417-314baa0741c6"
    )
    val file = FileItemEntity(
        fileId = 2,
        fileName = "0DQL8K1737362428128",
        mimeType = "jpg",
        originalFileName = "image_2",
        fileHash = "4270b6d0db6c6992883f595d8b748058",
        fullPath = "/files/0DQL8K1737362428128.jpg",
        fileUuid = UUID.randomUUID().toString(),
        fRelatedId = "3f475866-1654-41ea-ac2a-515a50657b2b",
        fPurpose = FileItemEntity.Purpose.PROFILE
    )
    val color = BitMapSpecsEntity.extractBitmapSpecs(relatedId = message.mChatId)
    val ui = UiMessageModel(
        message,
        ProfiledUser(
            user = UserEntity(
                userId = 0,
                userUuid = "3f475866-1654-41ea-ac2a-515a50657b2b",
                name = "Ahmadreza",
                username = "AR",
                publicKey = "",
                scmNumber = generateRandomScm(8),
                isContacted = true,
            ),
            profileFile = null,
            profileBitmapColor = color
        ),
        replayMessage = message
    )
    Scaffold(modifier = Modifier.fillMaxSize()) {
        Box() {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.light_background),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(it)
                    .verticalScroll(rememberScrollState())
            ) {
                MessageItemModel(
                    message = ui.copy(
                        messageModel = ui.messageModel.copy(
                            message = ui.messageModel.message.copy(
                                content = generateRandomString(12)
                            )
                        )
                    ),
                    showProfile = true,
                    position = MessageTextPosition.RIGHT,
                    onReplayAction = {} ,
                    onMediaClicked = { message , coordinates ->  }
                )
                MessageItemModel(
                    message = ui.copy(
                        messageModel = ui.messageModel.copy(
                            message = ui.messageModel.message.copy(
                                content = generateRandomString(12)
                            )
                        )
                    ),
                    showProfile = true,
                    position = MessageTextPosition.LEFT,
                    onReplayAction = {},
                    onMediaClicked = {message , coordinates -> }
                )
                MessageItemModel(
                    message = ui,
                    showProfile = true,
                    position = MessageTextPosition.RIGHT,
                    onReplayAction = {} ,
                    onMediaClicked = { message , coordinates ->  }
                )
                MessageItemModel(
                    message = ui,
                    showProfile = true,
                    position = MessageTextPosition.RIGHT,
                    onReplayAction = {} ,
                    onMediaClicked = { message , coordinates ->  }
                )
                MessageItemModel(
                    message = ui,
                    showProfile = true,
                    position = MessageTextPosition.RIGHT,
                    onReplayAction = {} ,
                    onMediaClicked = { message , coordinates ->  }
                )
            }
        }
    }

}

@Preview(showBackground = true)
@Composable
private fun Some() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Icon(imageVector = Icons.Default.AccessTime, contentDescription = "Sending")
        Icon(imageVector = Icons.Rounded.Check, contentDescription = "Sending")
        Icon(painter = painterResource(R.drawable.double_check), contentDescription = "Sending")
        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Sent")
        Icon(imageVector = Icons.Default.Visibility, contentDescription = "Seen")
        Icon(imageVector = Icons.Default.VisibilityOff, contentDescription = "Not Seen")
        val messageState = MessageEntity.State.SENDING // Example state
        when (messageState) {
            MessageEntity.State.SENDING -> Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Sending"
            )

            MessageEntity.State.SENT -> Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Sent"
            )

            MessageEntity.State.SEEN -> Icon(
                imageVector = Icons.Default.Visibility,
                contentDescription = "Seen"
            )

            else -> {}
        }

    }
}

@Composable
fun RightPointingTriangle(size: Dp = Consts.DefaultBubbleTailSize) {
    val brush = MessageBoxGradientColor(MessageTextPosition.RIGHT)
    Canvas(modifier = Modifier.size(size)) {
        val pxSize = with(density) { size.toPx() }
        val path = Path().apply {
            moveTo(0f, 0f) // Start at the top-left corner
            // Replace the straight line with a curved line
            quadraticTo(
                x1 = pxSize / 2, // Control point X (middle of the width)
                y1 = pxSize, // Control point Y (upward curve)
                x2 = pxSize, // End point X
                y2 = pxSize // End point Y (middle-right corner)
            )
            lineTo(0f, pxSize) // Draw line to the bottom-left corner
            close() // Close the path
        }
        drawPath(path = path, brush = brush, style = Fill)
    }
}

@Composable
fun LeftPointingTriangle(size: Dp = Consts.DefaultBubbleTailSize) {
    val brush = MessageBoxGradientColor(
        MessageTextPosition.LEFT
    )
    Canvas(modifier = Modifier.size(size)) {
        val path = Path().apply {
            val pxSize = with(density) {
                size.toPx()
            }
            moveTo(pxSize, 0f) // Top-right corner
//            lineTo(0f, pxSize) // Point to the middle-left
            quadraticTo(
                x1 = pxSize / 2, // Control point X (middle of the width)
                y1 = pxSize, // Control point Y (below the path for a downward dip)
                x2 = 0f, // End point X
                y2 = pxSize // End point Y (bottom-left corner)
            )
            lineTo(pxSize, pxSize) // Bottom-right corner
            close() // Close the path to the starting point
        }
        drawPath(path = path, brush = brush, style = Fill)
    }
}

enum class MessagesStatusType {
    IMAGE, TEXT
}

@Composable
fun MessageStatusAndSendTime(
    modifier: Modifier,
    position: MessageTextPosition,
    uiMessage: UiMessageModel,
    type: MessagesStatusType
) {
    Row(
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .then(modifier)
            .padding(top = 2.dp, start = 8.dp, bottom = 2.dp, end = 8.dp)
    ) {
        Text(
            text = formatDateToTimeWithAMPM(uiMessage.messageModel.message.sendTime),
            color = when (type) {
                MessagesStatusType.TEXT -> {
                    if (position == MessageTextPosition.LEFT) MaterialTheme.colorScheme.onSurface.lesserAlpha(
                        0.5f
                    ) else {
                        if (LocalLightMode.current.value) LightMessageStatusColor else Color.White
                    }
                }

                MessagesStatusType.IMAGE -> {
                    Color.White
                }
            },
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp)
        )
        Spacer(Modifier.width(2.dp))
        if (position == MessageTextPosition.RIGHT)
            MessageStateImage(uiMessage.messageModel.message)
        Spacer(Modifier.width(4.dp))
    }
}

@Composable
fun ImageMessageModel(
    modifier: Modifier = Modifier,
    uiMessageModel: UiMessageModel,
    position: MessageTextPosition = MessageTextPosition.RIGHT,
    onImageClicked : (UiMessageModel, LayoutCoordinates?) -> Unit,
) {
    Box(
        modifier = Modifier
            .widthIn(max = Consts.MessageBlobMaxWidth)
            .background(MessageBoxGradientColor(position), RoundedCornerShape(Consts.MessageRadius))
    ) {
        Column {
            var coornidations by remember { mutableStateOf<LayoutCoordinates?>(null) }
            if (uiMessageModel.file?.isNotEmpty() == true) {
                val imageItem =
                    "${LocalContext.current.filesDir.absoluteFile}$FILES_DIR/${uiMessageModel.file!!.first().fileName}.${uiMessageModel.file!!.first().mimeType}"
                AsyncImage(
                    model = imageItem,
                    modifier = Modifier
                        .heightIn(max = Consts.ImageFileMessageMaxHeight)
                        .widthIn(max = Consts.MessageBlobMaxWidth)
                        .padding(2.dp)
                        .clip(
                            RoundedCornerShape(
                                topStart = Consts.MessageRadius,
                                topEnd = Consts.MessageRadius
                            )
                        )
                        .safeClickable {
                            onImageClicked(uiMessageModel, coornidations)
                        }
                        .onGloballyPositioned { coordinates ->
                            coornidations = coordinates
                        },
                    contentDescription = null,
                    contentScale = ContentScale.Inside
                )
            }
            if (!uiMessageModel.messageModel.message.content.isEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    text = uiMessageModel.messageModel.message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                MessageStatusAndSendTime(
                    modifier = Modifier.align(Alignment.End), position, uiMessageModel,
                    MessagesStatusType.TEXT
                )
            }
        }
        if (uiMessageModel.messageModel.message.content.isEmpty())
            MessageStatusAndSendTime(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(
                        color = Color.Black.lesserAlpha(),
                        RoundedCornerShape(Consts.MessageRadius)
                    ),
                position, uiMessageModel, MessagesStatusType.IMAGE
            )
    }
}

@Preview
@Composable
private fun ImageMessageModelPrev() {
    val sendTime = 1734723050665L
    val message = MessageModel(
        message = MessageEntity(
            id = 2,
            messageId = generateRandomString(10),
            messageType = MessageEntity.Type.TEXT,
            content = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged. It was popularised in the 1960s with the release of Letraset sheets containing Lorem Ipsum passages, and more recently with desktop",
            state = MessageEntity.State.SENT,
            mode = 0,
            sendTime = Date(sendTime),
            sendTimeInMillis = sendTime,
            chatId = "ed6c08c8-a7ea-494e-b417-314baa0741c6",
            sender = "3f475866-1654-41ea-ac2a-515a50657b2b"
        ),
        mChatId = "ed6c08c8-a7ea-494e-b417-314baa0741c6"
    )
    val file = FileItemEntity(
        fileId = 2,
        fileName = "0DQL8K1737362428128",
        mimeType = "jpg",
        originalFileName = "image_2",
        fileHash = "4270b6d0db6c6992883f595d8b748058",
        fullPath = "/files/0DQL8K1737362428128.jpg",
        fileUuid = UUID.randomUUID().toString(),
        fRelatedId = "3f475866-1654-41ea-ac2a-515a50657b2b",
        fPurpose = FileItemEntity.Purpose.PROFILE
    )
    val color = BitMapSpecsEntity.extractBitmapSpecs(relatedId = message.mChatId)
    val ui = UiMessageModel(
        message,
        ProfiledUser(
            user = UserEntity(
                userId = 0,
                userUuid = "3f475866-1654-41ea-ac2a-515a50657b2b",
                name = "Ahmadreza",
                username = "AR",
                publicKey = "",
                scmNumber = generateRandomScm(8),
                isContacted = true,
            ),
            profileFile = null,
            profileBitmapColor = color
        ),
        file = listOf(file)
    )
    ScmTheme {
        Scaffold(
            Modifier
                .systemBarsPadding()
                .fillMaxSize()
        ) {
            Column(modifier = Modifier.padding(it)) {
                Spacer(Modifier.height(16.dp))
                Row {
                    Spacer(Modifier.width(16.dp))
                    ImageMessageModel(uiMessageModel = ui) { message , coordinates ->  }
                }
            }
        }
    }
}

/**
 * Launches the emojiPicker composable that displays emojis and lets user click on them and select them
 * keep in mind that you have to handle the soft keyboard state
 * */
@Composable
fun EmojiPicker(
    modifier : Modifier = Modifier,
    enabled: Boolean,
    onBackspacePress: () -> Unit,
    onEmojiSelected: (String) -> Unit,
) {
    val emojis = (LocalContext.current.applicationContext as Application).emojiMap
    val listState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    var emojiListHeight by remember { mutableStateOf(250.dp) }
    var backSpaceRowHeight by remember { mutableStateOf(16.dp) }
    val density = LocalDensity.current
    val categories = emojis.keys.toList()
    val itemsIndexMap = remember {
        var index = 0
        buildMap {
            categories.forEach { category ->
                put(category, index)
                index += 1 + (emojis[category]?.size ?: 0)
            }
        }
    }

    AnimatedVisibility(
        visible = enabled,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(modifier = Modifier
            .then(modifier)
            .fillMaxWidth()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordination ->
                        emojiListHeight =
                            with(density) { 250.dp - coordination.size.height.toDp() - backSpaceRowHeight }
                    }, horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(categories) { category ->
                    Icon(
                        imageVector = categoryToIcon(category),
                        contentDescription = category,
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(CircleShape)
                            .clickable(enabled) {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(itemsIndexMap[category] ?: 0)
                                }
                            },
                        tint = MaterialTheme.colorScheme.onSurface.textAlpha()

                    )
                }
            }
            LazyVerticalGrid(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(emojiListHeight),
                state = listState,
                columns = GridCells.Fixed(8)
            ) {
                emojis.forEach { (category, emojiList) ->
                    item(span = { GridItemSpan(8) }) {
                        Text(
                            text = category,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.textAlpha()
                        )
                    }
                    items(emojiList) { emoji ->
                        Text(
                            text = emoji.emoji,
                            fontSize = 24.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(4.dp)
                                .clickable(enabled) {
                                    onEmojiSelected(emoji.emoji)
                                }
                        )
                    }
                }
            }
            Row(modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordination ->
                    backSpaceRowHeight = with(density) { coordination.size.height.toDp() }
                }
                .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onBackspacePress , enabled = enabled) {
                    Icon(
                        imageVector = Icons.Rounded.Backspace,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.textAlpha()
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun EmojiPreview() {
    var x by remember { mutableStateOf("Item") }
    Column {
        Text(
            text = x, modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
        EmojiPicker(
            enabled = true,
            onBackspacePress = {}) {
            x = it
        }
    }
}



@Composable
internal fun LazyGridItemScope.SmallCameraPreview(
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
internal fun LazyGridItemScope.SmallMediaItems(totalWidth: Dp, index: Int, item: MediaFile) {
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



@Composable
fun CameraCaptureButton(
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










