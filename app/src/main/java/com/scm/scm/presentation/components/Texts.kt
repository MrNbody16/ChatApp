package com.scm.scm.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.views.MessageModel
import com.scm.scm.data.datasource.local.db.views.ProfiledUser
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.presentation.screens.chats.MessageStatusAndSendTime
import com.scm.scm.presentation.screens.chats.MessagesStatusType
import com.scm.scm.presentation.theme.LightMessageStatusColor
import com.scm.scm.presentation.theme.NameColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.MessageBoxGradientColor
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.formatDateToTimeWithAMPM
import com.scm.scm.utils.generateRandomScm
import com.scm.scm.utils.generateRandomString
import kotlinx.coroutines.delay
import java.util.Date
import java.util.UUID

enum class MessageTextPosition {
    RIGHT, LEFT
}

@Composable
fun MessageText(
    modifier: Modifier = Modifier,
    message: UiMessageModel,
    position: MessageTextPosition = MessageTextPosition.RIGHT
) {
    Box(modifier = Modifier.widthIn(max = Consts.MessageBlobMaxWidth)) {
        Column(
            modifier = Modifier
                .then(modifier)
                .padding(
                    if (position == MessageTextPosition.RIGHT) PaddingValues(
                        start = 32.dp,
                        top = 1.dp,
                    ) else PaddingValues( end = 32.dp, top = 1.dp)
                )
                .clip(
                    if (position == MessageTextPosition.RIGHT)
                        RoundedCornerShape(
                            topStart = Consts.MessageTopStartRadius,
                            topEnd = Consts.MessageTopEndRadius,
                            bottomStart = Consts.MessageTopStartRadius
                        )
                    else
                        RoundedCornerShape(
                            topStart = Consts.MessageTopStartRadius,
                            topEnd = Consts.MessageTopEndRadius,
                            bottomEnd = Consts.MessageTopStartRadius
                        )
                )
                .background(MessageBoxGradientColor(position))
        ) {
            if (position == MessageTextPosition.LEFT)
                Text(
                    modifier = Modifier.padding(
                        top = 8.dp,
                        start = 8.dp, end = 8.dp
                    ),
                    text = message.senderInfo!!.user.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NameColor,
                    fontWeight = FontWeight.Bold,
                )
            else Spacer(modifier = modifier.height(8.dp))
            Text(
                modifier = Modifier.padding(horizontal = 8.dp),
                text = message.messageModel.message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            MessageStatusAndSendTime(modifier = Modifier.align(Alignment.End) , position , message ,
                MessagesStatusType.TEXT)
            /*Row(
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 2.dp, start = 8.dp, bottom = 2.dp, end = 8.dp)
            ) {
                Text(
                    text = formatDateToTimeWithAMPM(message.messageModel.message.sendTime),
                    color = if (position == MessageTextPosition.LEFT) MaterialTheme.colorScheme.onSurface.lesserAlpha(
                        0.5f
                    ) else {
                        if (LocalLightMode.current.value) LightMessageStatusColor else Color.White
                    },
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.width(2.dp))
                if (position == MessageTextPosition.RIGHT)
                    MessageStateImage(message.messageModel.message)
            }*/
        }
    }
}


@Preview(showSystemUi = true)
@Composable
private fun MessageTextPrev() {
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
        )
    )
    Scaffold(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(R.drawable.light_background),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
            Row(modifier = Modifier.padding(it)) {
                MessageText(
                    modifier = Modifier,
                    message = uiMessage,
                    position = MessageTextPosition.LEFT
                )
            }

        }

    }

}

@Composable
fun CountUpTimer(startDate: Date) {
    var elapsedTime by remember { mutableStateOf(0L) }
    // LaunchedEffect to continuously update the elapsed time
    LaunchedEffect(startDate) {
        while (true) {
            // Calculate the duration between the current time and the start date
            elapsedTime = Date().time - startDate.time
            // Delay for a short time before updating again
            delay(1000)
        }
    }

    val animatedHours =
        animateFloatAsState(targetValue = (elapsedTime.toFloat() / (1000 * 60 * 60)) % 24)
    val animatedMinutes =
        animateFloatAsState(targetValue = (elapsedTime.toFloat() / (1000 * 60)) % 60)
    val animatedSeconds = animateFloatAsState(targetValue = (elapsedTime.toFloat() / 1000) % 60)

    // Display the elapsed time in a Text composable with animated values
    Text(
        text = "${animatedHours.value.toInt()} : ${animatedMinutes.value.toInt()} : ${animatedSeconds.value.toInt()} ago",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(16.dp),
        color = MaterialTheme.colorScheme.onSurface
    )
}


@Preview(showBackground = true)
@Composable
fun CountUpTimerPreview() {
    // Example start time
    val startDate =
        Date(System.currentTimeMillis() - (2 * 60 * 60 * 1000 + 45 * 60 * 1000)) // 2 hours 45 minutes ago
    Row {
        CountUpTimer(startDate = startDate)
    }
}