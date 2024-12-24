package com.scm.scm.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil.compose.AsyncImage
import com.scm.scm.R
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.generateColoredBitmap

@Composable
fun ProfileImage(modifier: Modifier = Modifier,
                 profiledChat : FileItemEntity? = null,
                 name : String) {
    val imageSrc = when (profiledChat) {
        null -> {
            val bitmap = generateColoredBitmap(width = 240, height = 240)
            bitmap
        }

        else -> {
            "${LocalContext.current.filesDir.absoluteFile}/$FILES_DIR/${profiledChat.fileName}.${profiledChat.mimeType}"
        }
    }
    Box(
        modifier = Modifier.then(modifier).wrapContentSize(),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            modifier = Modifier.then(modifier)
                .size(Consts.SmallProfileImageSize)
                .clip(CircleShape),
            model = imageSrc,
            contentDescription = stringResource(R.string.chatProfileImage),
            contentScale = ContentScale.FillBounds
        )
        if (profiledChat == null) {
            Text(
                if (name.isNotEmpty()) name.slice(0..1)
                    .uppercase() else "CH"
            )
        }
    }
}