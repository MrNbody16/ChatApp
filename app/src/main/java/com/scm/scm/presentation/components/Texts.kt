package com.scm.scm.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.scm.scm.LocalLightMode
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.data.model.UserEntity
import com.scm.scm.domain.model.UiMessageModel
import com.scm.scm.domain.model.UiUserModel
import com.scm.scm.presentation.theme.NileBlue
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlphaText
import com.scm.scm.utils.formatDateToTimeWithAMPM
import com.scm.scm.utils.generateRandomScm
import com.scm.scm.utils.generateRandomString
import java.util.Date

enum class MessageTextPosition {
    RIGHT, LEFT
}

@Composable
fun MessageText(
    modifier: Modifier = Modifier,
    message: UiMessageModel,
    position: MessageTextPosition = MessageTextPosition.RIGHT
) {
        Box( modifier = Modifier.widthIn(max = Consts.messageBlobMaxWidth) ) {
            Column(
                modifier = Modifier
                    .then(modifier)
                    .padding(8.dp)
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
                    .background(color = if (LocalLightMode.current.value) Color.White else NileBlue)
            )
            {
                Text(
                    modifier = Modifier.padding(
                        top = 8.dp,
                        start = 8.dp, end = 8.dp
                    ),
                    text = message.senderInfo!!.user.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    text = message.message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row (
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 2.dp, start = 2.dp, bottom = 2.dp, end = 8.dp)
                ) {
                    Text(
                        text = formatDateToTimeWithAMPM(message.message.sendTime),
                        color = MaterialTheme.colorScheme.onSurface.lesserAlphaText(0.5f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.width(2.dp))
                    MessageStateImage(message.message)
                }
            }
        }
}


@Preview(showSystemUi = true)
@Composable
private fun MessageTextPrev() {
    val sendTime = 1734723050665L
    val message = UiMessageModel(
        message = MessageEntity(
            id = 2,
            messageId = generateRandomString(10),
            messageType = MessageEntity.Type.TEXT,
            content = generateRandomString(15),
            fileId = emptyArray(),
            state = MessageEntity.State.SENT,
            mode = 0,
            sendTime = Date(sendTime),
            sendTimeInMillis = sendTime,
            chatId = "ed6c08c8-a7ea-494e-b417-314baa0741c6",
            sender = "3f475866-1654-41ea-ac2a-515a50657b2b"
        ),
        null
    ).also {
        it.senderInfo = UiUserModel(
            UserEntity(
                userId = 0,
                uuid = "3f475866-1654-41ea-ac2a-515a50657b2b",
                name = "Ahmadreza",
                username = "AR",
                publicKey = "",
                scmNumber = generateRandomScm(8),
                profilePicFileId = 2,
                isContacted = true,
            ),
            profileFile = FileItemEntity(
                fileId = 2,
                fileName = "qjfGw1735048399699",
                mimeType = "jpg",
                originalFileName = "image_2",
                fileHash = "4270b6d0db6c6992883f595d8b748058",
                fullPath = "/files/qjfGw1735048399699.jpg"
            )
        )
    }
    Scaffold(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(com.scm.scm.R.drawable.light_background),
                contentScale = ContentScale.Crop,
                contentDescription = null
            )
            Row(modifier = Modifier.padding(it)) {
                MessageText(
                    modifier = Modifier,
                    message = message,
                    position = MessageTextPosition.LEFT
                )
            }

        }

    }

}