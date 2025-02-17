package com.scm.scm.presentation.screens.profile

import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout
import androidx.constraintlayout.compose.MotionScene
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import kotlinx.coroutines.launch
import kotlin.math.round

@OptIn(ExperimentalMotionApi::class)
@Composable
fun ProfileScreenMain(
    modifier: Modifier = Modifier,
//    content: @Composable () -> Unit,
//    infoContent: @Composable () -> Unit ,
    mainContent : LazyListScope.() -> Unit,
) {
    val context = LocalContext.current
    val motionScene = remember {
        context.resources.openRawResource(R.raw.final_profile_scene)
            .readBytes()
            .decodeToString()
    }
    val lightMode = LocalLightMode.current

    val motionProgress = remember {
//        mutableStateOf(0f)
        Animatable(0f)
    }

    val scrollState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val progressThreshold = 75f // Adjust threshold for better experience

    // Track scroll offset
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y // Vertical scroll distance
                val firstItemVisible = scrollState.firstVisibleItemIndex == 0 && scrollState.firstVisibleItemScrollOffset == 0
                // to the top
                if (firstItemVisible) {
                    when {
                        delta > progressThreshold && motionProgress.value == 0f -> {
                            // Dragging down → Expand (progress to 1f)
                            coroutineScope.launch {
                                motionProgress.animateTo(1f, animationSpec = tween(300))
                            }
                            return Offset.Zero
                        }
                        delta < -progressThreshold && motionProgress.value == 1f -> {
                            // Dragging up → Collapse (progress to 0f)
                            coroutineScope.launch {
                                motionProgress.animateTo(0f, animationSpec = tween(300))
                            }
                            return Offset.Zero
                        }
                    }
                }

                return Offset.Zero // Allow normal scrolling when needed
            }
        }
    }

//    val nestedScrollConnection = remember {
//        object : NestedScrollConnection {
//            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
//                val delta = available.y // Scroll movement (negative = up, positive = down)
//                val firstItemVisible = scrollState.firstVisibleItemIndex == 0 && scrollState.firstVisibleItemScrollOffset == 0
//
//                return if (delta < 0) { // Scrolling UP
//                    if (motionProgress.value < 1f) {
//                        motionProgress.value = (motionProgress.value - delta / 1000f).coerceIn(0f, 1f)
//                        Offset.Zero // Block list scrolling until fully expanded
//                    } else {
//                        Offset.Unspecified // Allow normal list scrolling
//                    }
//                } else { // Scrolling DOWN
//                    if (firstItemVisible && motionProgress.value > 0f) {
//                        motionProgress.value = (motionProgress.value - delta / 1000f).coerceIn(0f, 1f)
//                        Offset.Zero // Block list scrolling until fully collapsed
//                    } else {
//                        Offset.Unspecified // Allow normal list scrolling
//                    }
//                }
//            }
//        }
//    }





//  /*  Column(
//        modifier = Modifier
//            .fillMaxSize()
//            .background(if (LocalLightMode.current.value)  Color.White.lesserAlpha(0.2f) else DarkModeColorTopBars.lesserAlpha(0.2f) )
//    ) {*/
        MotionLayout(
            motionScene = MotionScene(motionScene),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .background(
                    if (LocalLightMode.current.value) Color.White.lesserAlpha(0.2f) else DarkModeColorTopBars.lesserAlpha(
                        0.2f
                    )
                )
                .nestedScroll(nestedScrollConnection),
            progress = motionProgress.value,
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .layoutId("app_bar")
                    .background(
                        if (lightMode.value) Chambray.lesserAlpha(
                            0.9f
                        ) else DarkModeColorTopBars
                    )
            )
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = null,
                modifier = Modifier
                    .size(Consts.IconSize)
                    .zIndex(1f)
                    .layoutId("ic_back"),
                tint = Color.White
            )
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                modifier = Modifier
                    .size(Consts.IconSize)
                    .zIndex(1f)
                    .layoutId("ic_search"),
                tint = Color.White
            )
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                modifier = Modifier
                    .size(Consts.IconSize)
                    .layoutId("ic_search"),
                tint = Color.White
            )
//            Icon(
//                imageVector = Icons.Outlined.QrCode2,
//                contentDescription = null,
//                modifier = Modifier
//                    .size(Consts.IconSize)
//                    .zIndex(1f)
//                    .layoutId("ic_qr_code"),
//                tint = Color.White
//            )
            FloatingActionButton(
                onClick = {},
                shape = CircleShape,
                containerColor = IconsColor,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 16.dp),
                modifier = Modifier
                    .zIndex(3f)
                    .layoutId("fab")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Message,
                    contentDescription = stringResource(R.string.newChat),
                    tint = Color.White
                )
            }
            Text(
                text = "Something",
                modifier = Modifier
                    .zIndex(1f)
                    .layoutId("profile_name"),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            val roundState = customProperties("profile_pic")
            Image(
                painter = painterResource(R.drawable.image_1),
                contentDescription = null,
                modifier = Modifier
                    .clip(RoundedCornerShape(if (roundState.float("roundPercent") == 0f) 0.dp else 50.dp))
                    .zIndex(0f)
                    .layoutId("profile_pic"),
                contentScale = ContentScale.FillBounds
            )
            Text(
                text = "Last Seen Recently",
                modifier = Modifier
                    .zIndex(1f)
                    .layoutId("profile_status"),
                color = Color.White.lesserAlpha(0.5f),
                style  = MaterialTheme.typography.bodySmall
            )
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = null,
                modifier = Modifier
                    .size(Consts.IconSize)
                    .zIndex(1f)
                    .layoutId("ic_more"),
                tint = Color.White
            )
            LazyColumn(
                state = scrollState ,
                modifier = Modifier.layoutId("content")
            ) {
                mainContent()
            }


//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .background(if (LocalLightMode.current.value) Color.White else DarkModeColor)
//                    .layoutId("info_content")
//            ) {
//                infoContent()
//            }
//
//


        }
//    }
}


@Preview
@Composable
private fun ProfileScreenMainPrev() {
    val list = rememberLazyListState()
    val items = mutableListOf<Int>()
    for (i in 0..100)
        items.add(i)
    ProfileScreenMain(
        mainContent = {
            item {
                var notificationState = remember {
                    mutableStateOf(true)
                }
                Text(
                    text = stringResource(R.string.info),
                    color = IconsColor,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp, start = 16.dp)
                )
                Box(modifier = Modifier.safeClickable {

                }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "+42777",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "Mobile",
                            color = MaterialTheme.colorScheme.onSurface.lesserAlpha(0.6f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                Box(modifier = Modifier
                    .fillMaxWidth()
                    .safeClickable {
                        notificationState.value = !notificationState.value
                    }) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.notifications),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = if (notificationState.value) "On" else "Off",
                            color = MaterialTheme.colorScheme.onSurface.lesserAlpha(0.6f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Row(modifier = Modifier.align(Alignment.CenterEnd), Arrangement.Center , verticalAlignment = Alignment.CenterVertically) {
                        VerticalDivider(modifier = Modifier.height(24.dp) ,
                            thickness = 1.dp , color = MaterialTheme.colorScheme.onSurface.lesserAlpha(0.5f))
                        // change into custom
                        Switch(checked = notificationState.value,
                            onCheckedChange = { notificationState.value = it },
                            modifier = Modifier
                                .padding(start = 16.dp, end = 16.dp) ,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = IconsColor,
                                checkedBorderColor = IconsColor ,
                            )
                        )
                    }
                }
            }
            items(items.size) { value ->
                Text(
                    text = "${items[value]}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth() ,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },)
}