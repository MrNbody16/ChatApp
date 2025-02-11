package com.scm.scm.presentation.screens.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.InvalidationStrategy
import androidx.constraintlayout.compose.MotionLayout
import androidx.constraintlayout.compose.MotionLayoutScope
import androidx.constraintlayout.compose.MotionScene
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlpha

@OptIn(ExperimentalMotionApi::class)
@Composable
fun ProfileScreenMain(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val motionScene = remember {
        context.resources.openRawResource(R.raw.final_profile_scene)
            .readBytes()
            .decodeToString()
    }
    val lightMode = LocalLightMode.current

    Column(
        modifier = Modifier.fillMaxSize(),
    ) {
        MotionLayout(
            motionScene = MotionScene(motionScene) ,
            modifier = Modifier.fillMaxWidth(),
            progress = 0f
        ) {
            Box(modifier = Modifier.fillMaxWidth()
                .layoutId("app_bar").background( if (lightMode.value) Chambray.lesserAlpha(
                    0.9f
                ) else DarkModeColorTopBars))

            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                modifier = Modifier.size(Consts.IconSize).layoutId("ic_search"),
                tint = MaterialTheme.colorScheme.onSurface
            )

            Icon(
                imageVector = Icons.Outlined.QrCode2,
                contentDescription = null,
                modifier = Modifier.size(Consts.IconSize).layoutId("ic_qr_code"),
                tint = MaterialTheme.colorScheme.onSurface
            )


            FloatingActionButton(
                onClick = {},
                shape = CircleShape,
                containerColor = IconsColor,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier.layoutId("fab")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Message,
                    contentDescription = stringResource(R.string.newChat),
                    tint = Color.White
                )
            }

            Text(
                text = "Something",
                modifier = Modifier.layoutId("profile_name"),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = customProperties("profile_name").fontSize("textSize")
            )

            Image(painter = painterResource(R.drawable.image_1) ,
                contentDescription = null ,
                modifier = Modifier.layoutId("profile_pic"))

            Text(
                text = "Last Seen Recently",
                modifier = Modifier.layoutId("profile_status"),
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = customProperties("profile_status").fontSize("textSize")
            )

            Icon(
                imageVector = Icons.Outlined.MoreVert ,
                contentDescription = null,
                modifier = Modifier.size(Consts.IconSize).layoutId("ic_more"),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }

}


@Preview
@Composable
private fun ProfileScreenMainPrev() {
    ProfileScreenMain()
}