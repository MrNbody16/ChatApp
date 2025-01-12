package com.scm.scm.presentation.screens.main

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ModeNight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.scm.scm.LocalLightMode
import com.scm.scm.domain.model.UiChatModel
import com.scm.scm.utils.data
import com.scm.scm.R
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageCountModel
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.domain.model.UiUserModel
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.chatDateFormatter
import com.scm.scm.utils.ext.formatNewMessages
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.generateColoredBitmap
import com.scm.scm.utils.generateRandomString

@Composable
fun ChatItemModel(
    modifier: Modifier = Modifier,
    uiChatModel: UiChatModel,
    onItemClicked: (String) -> Unit,
) {
    if (uiChatModel.newMessageCount == null)
        uiChatModel.newMessageCount = 0
    val imageSrc = when (uiChatModel.chatProfile) {
        null -> {
            val bitmap = generateColoredBitmap(width = 240, height = 240)
//            BitmapPainter(bitmap.asImageBitmap())
            bitmap
        }

        else -> {
            "${LocalContext.current.filesDir.absoluteFile}/$FILES_DIR/${uiChatModel.chatProfile!!.fileName}.${uiChatModel.chatProfile!!.mimeType}"
        }
    }
    Row(modifier = Modifier.safeClickable() {
        onItemClicked(uiChatModel.chat.chatId)
    }) {
        Row(
            modifier = Modifier
                .then(modifier)
                .padding(8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.wrapContentSize(),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape),
                    model = imageSrc,
                    contentDescription = stringResource(R.string.chatProfileImage),
                    contentScale = ContentScale.FillBounds
                )
                if (uiChatModel.chat.imageFileId == null) {
                    Text(uiChatModel.chat.chatName.slice(0..1).uppercase()  ,
                        color = Color.White)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(2f)) {
                Text(
                    uiChatModel.chat.chatName,
                    style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1 ,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    uiChatModel.lastMessage.content + generateRandomString(4534),
                    color = MaterialTheme.colorScheme.onSurface.lesserAlpha(),
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
            Column(
                modifier = Modifier.weight(0.5f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = chatDateFormatter(uiChatModel.lastMessage.sendTime),
                    color = MaterialTheme.colorScheme.onSurface.lesserAlpha(),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(4.dp))
                if (uiChatModel.newMessageCount != null)
                    if (uiChatModel.newMessageCount!! > 0)
                        Row(
                            modifier = Modifier
                                .background(IconsColor, shape = RoundedCornerShape(32.dp))
                                .wrapContentHeight()
                                .fillMaxWidth(0.7f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                formatNewMessages(uiChatModel.newMessageCount ?: 0),
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(4.dp),
                            )
                        }
            }

        }
    }

}


@Preview(showBackground = true)
@Composable
private fun ChatItemModelPrev() {
    val users = data.users
    val files = data.fileItem
    val chats = data.chats
    val messages = data.messages
    val last = data.lastMessages
    var chatUnSeenCounter: MessageCountModel = MessageCountModel("", 837477)
    val selectedChatWithLastMessage = chats.firstOrNull { chat ->
        // Find the corresponding last message for the chat
        last.any { it.chatId == chat.chatId }
    }?.let { chat ->
        // Pair the chat with its corresponding last message
        val lastMessage = last.first { it.chatId == chat.chatId }
        val profileFile = files.first { it.fileId == chat.imageFileId }
        val counter =
            messages.filter { it.chatId == chat.chatId && it.state == MessageEntity.State.RECEIVE }
                .count()
        chatUnSeenCounter = MessageCountModel(chat.chatId, counter)
        UiChatModel(
            chat = chat, lastMessage = lastMessage,
            chatProfile = profileFile,
        ).apply {
            newMessageCount = chatUnSeenCounter.messageCount
        }
    }
    val imageFileName = selectedChatWithLastMessage?.let { chat ->
        val file = files.find { it.fileId == chat.chat.imageFileId }
        file?.fileName
    }
    ChatItemModel(
        uiChatModel = selectedChatWithLastMessage!!,
    ) {

    }
}


@Composable
fun DrawerProfilePreview(
    modifier: Modifier = Modifier,
    mainUserProfile: FileItemEntity? = null,
    username: String,
    userFullName: String,
    scmNum: String
) {
    val lightMode = LocalLightMode.current

    var isRotating by remember {
        mutableStateOf(false)
    }
    val rotation by animateFloatAsState(
        targetValue = if (isRotating) 0f else 360f,
        animationSpec = tween(durationMillis = 400, easing = LinearEasing),
        finishedListener = {
            if (isRotating) {
                lightMode.value = !lightMode.value
                isRotating = false
            }
        }
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(if (LocalLightMode.current.value) Chambray.lesserAlpha(
                0.9f
            ) else DarkModeColorTopBars)
    ) {
        ProfileImage(
            profileFileItem = mainUserProfile,
            name = username,
            modifier = Modifier
                .padding(end = 32.dp , top = 32.dp , bottom = 32.dp, start = 24.dp)
                .align(Alignment.TopStart),
            imageSize = Consts.BiggerProfileImageSize
        )
        Icon(
            imageVector = if (lightMode.value) Icons.Outlined.LightMode else Icons.Outlined.ModeNight,
            contentDescription = stringResource(R.string.lightModeSwitch),
            modifier = Modifier
                .rotate(30f)
                .graphicsLayer(rotationZ = rotation)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .padding(end = 24.dp , top = 32.dp , start = 32.dp , bottom = 32.dp)
                .size(Consts.IconSize)
                .safeClickable {
                    isRotating = true
                },
            tint = Color.White
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp , bottom = 8.dp)
                .align(Alignment.BottomStart),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(userFullName, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(
                scmNum,
                color = Color.White.lesserAlpha(0.5f),
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}


@Composable
fun ContactItemModel(
    modifier: Modifier = Modifier,
    uiUserModel: UiUserModel,
    onItemClicked: (String) -> Unit,
) {

    Row(modifier = Modifier.safeClickable() {
        onItemClicked("")
    }) {
        Row(
            modifier = Modifier
                .then(modifier)
                .padding(8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.wrapContentSize(),
                contentAlignment = Alignment.Center
            ) {
                ProfileImage(modifier = Modifier , profileFileItem = uiUserModel.profileFile , name =uiUserModel.user.name )
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(2f)) {
                Text(
                    uiUserModel.user.name, style = MaterialTheme.typography.titleMedium,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "state",
                    color = MaterialTheme.colorScheme.onSurface.lesserAlpha(),
                    style = MaterialTheme.typography.bodySmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )
            }
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun DrawerProfilePreviewPrev() {
    DrawerProfilePreview(
        username = data.mainUser.username,
        userFullName = data.mainUser.name,
        scmNum = data.mainUser.scmNumber
    )
}