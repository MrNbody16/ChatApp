package com.scm.scm.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.data.model.MessageEntity
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.LightMessageStatusColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.generateColoredBitmap
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding

@Composable
fun ProfileImage(
    modifier: Modifier = Modifier,
    profileFileItem: ProfileModel ,
    imageSize : Dp? = null,
    name: String
) {
    val context = LocalContext.current
    val imageSrc by remember(profileFileItem) {
        mutableStateOf(
            when (profileFileItem.file) {
                null -> {
                    if(profileFileItem.bitSpecs !=null)
                        BitMapSpecsEntity.extractBitmapSpecs(profileFileItem.bitSpecs!!)
                    else
                        generateColoredBitmap(width = 240 , height = 240)
                }
                else -> {
                    "${context.filesDir.absoluteFile}/$FILES_DIR/${profileFileItem.file!!.fileName}.${profileFileItem.file!!.mimeType}"
                }
            }
        )
    }
    Box(
        modifier = Modifier
            .then(modifier)
            .wrapContentSize(),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            modifier = Modifier
                .size(if (imageSize !=null) imageSize else Consts.SmallProfileImageSize)
                .clip(CircleShape),
            model = imageSrc,
            contentDescription = stringResource(R.string.chatProfileImage),
            contentScale = ContentScale.FillBounds
        )
        if (profileFileItem.file == null) {
            Text(
                if (name.isNotEmpty()) name.slice(0..1)
                    .uppercase() else "N/A" ,
                color = Color.White ,
                style = MaterialTheme.typography.titleLarge)
        }
    }
}


@Composable
fun MotionLayoutProfileImage(
    modifier: Modifier = Modifier,
    profileFileItem: ProfileModel ,
    name: String
) {
    val context = LocalContext.current
    val imageSrc by remember(profileFileItem) {
        mutableStateOf(
            when (profileFileItem.file) {
                null -> {
                    if(profileFileItem.bitSpecs !=null)
                        BitMapSpecsEntity.extractBitmapSpecs(profileFileItem.bitSpecs!!)
                    else
                        generateColoredBitmap(width = 240 , height = 240)
                }
                else -> {
                    "${context.filesDir.absoluteFile}/$FILES_DIR/${profileFileItem.file!!.fileName}.${profileFileItem.file!!.mimeType}"
                }
            }
        )
    }
    Box(
        modifier = Modifier
            .then(modifier),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            modifier = Modifier
//                .size(Consts.SmallProfileImageSize)
                .matchParentSize()
//                .clip(CircleShape)
            ,
            model = imageSrc,
            contentDescription = stringResource(R.string.chatProfileImage),
            contentScale = ContentScale.FillBounds
        )
        if (profileFileItem.file == null) {
            Text(
                if (name.isNotEmpty()) name.slice(0..1)
                    .uppercase() else "N/A",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}


@Composable
fun MessageStateImage(message: MessageEntity) {
    when (message.state) {
        MessageEntity.State.SENDING, MessageEntity.State.SENT, MessageEntity.State.RECEIVE ->
            Icon(
                modifier = Modifier.size(16.dp),
                tint = if(LocalLightMode.current.value) LightMessageStatusColor else Color.White ,
                imageVector = if (message.state == MessageEntity.State.SENDING) Icons.Rounded.AccessTime else Icons.Rounded.Check,
                contentDescription = if (message.state == MessageEntity.State.SENDING) "Sending" else if (message.state == MessageEntity.State.SENT) "Sent" else "Received"
            )
        MessageEntity.State.SEEN, MessageEntity.State.EDITED ->
            Icon(
                painter = painterResource(R.drawable.double_check),
                contentDescription = when (message.state) {
                    MessageEntity.State.SEEN -> "Seen"
                    MessageEntity.State.EDITED -> "Edited"
                    else -> null
                },
                tint = if(LocalLightMode.current.value) LightMessageStatusColor else Color.White ,
                modifier = Modifier.size(16.dp),
            )
    }
}

@Composable
fun AnimatedIconButton(
    modifier: Modifier = Modifier,
    icon: State<ImageVector>,
    onClick: () -> Unit
) {
    IconButton(onClick = { onClick() }, modifier = Modifier.then(modifier)
        .padding(4.dp)) {
        AnimatedContent(
            targetState = icon.value,
            transitionSpec = {
                val exit = (slideOutVertically { height -> height } + fadeOut())
                val enter = (slideInVertically { height -> -height } + fadeIn())
                enter togetherWith exit
            },
            label = "IconChangeAnimation"
        ) { targetIcon ->
            Icon(
                modifier = modifier,
                imageVector = targetIcon,
                contentDescription = null,
                tint = Color.White
            )
        }

    }
}