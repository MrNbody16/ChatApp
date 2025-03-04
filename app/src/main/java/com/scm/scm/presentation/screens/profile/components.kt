package com.scm.scm.presentation.screens.profile

import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout
import androidx.constraintlayout.compose.MotionScene
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.views.ProfiledChat
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlpha
import kotlinx.coroutines.launch

@OptIn(ExperimentalMotionApi::class)
@Composable
fun Profile(
    profileItem : ProfileModel,
    status : String,
    name : String ,
    mainContent: LazyListScope.() -> Unit,
) {
    val context = LocalContext.current
    val motionScene = remember {
        context.resources.openRawResource(R.raw.final_profile_scene)
            .readBytes()
            .decodeToString()
    }
    val lightMode = LocalLightMode.current
    var cScope = rememberCoroutineScope()
    var motionProgress by remember { mutableFloatStateOf(0f) }
    val listState = rememberLazyListState()
    val isAtTop = remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }
    var isTracking by remember { mutableStateOf(false) }
    var motionTargetValue by remember { mutableFloatStateOf(0f) }
    val animatedValueProgress = remember {
        Animatable(0f)
    }
    var touchState by remember { mutableStateOf(PointerEventType.Unknown)}
    LaunchedEffect(animatedValueProgress.value) {
        motionProgress = animatedValueProgress.value
    }
    val nestedScrollConnection by remember {
        mutableStateOf(object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                Log.i("some111132344", "onPreScroll: something")
                // Only allow MotionLayout progress to change if first item is visible
                if (isAtTop.value && motionProgress in 0f..1f) {
                    Log.i("some111132344", "onPreScroll: first if ")
                    val scrollDelta =
                        available.y / 1000f // 🔄 Removed negative sign to reverse behavior
                    val newProgress = (motionProgress + scrollDelta).coerceIn(0f, 1f)
                    // If progress has changed, consume the scroll to keep updating it
                    if (newProgress != motionProgress) {
                        Log.i("some111132344", "onPreScroll: second if")
                        motionProgress = newProgress
                        isTracking = true
                        return available // Consume the scroll
                    }
                }
                return Offset.Zero
            }
            /*var recentPostScrollC = Offset.Zero
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                Log.i("some111132344", "onPostScroll: $consumed")
                Log.i("some111132344", "onPostScroll: y ${consumed.y}")
                Log.i("some111132344", "onPostScroll: x ${consumed.x}")
                Log.i("some111132344", "onPostScroll: a.y ${available.y}")
                Log.i("some111132344", "onPostScroll: a.x ${available.x}")
                Log.i("some111132344", "onPostScroll: a ${available}")
                if (motionProgress in 0.01 .. 9.99) {
                    if(touchState == PointerEventType.Scroll && touchState != PointerEventType.Release ) {
                        if(isTracking) {
                            isTracking = false
                            cScope.launch {
                                animatedValueProgress.snapTo(motionProgress)
                            }
                            motionTargetValue = if ( consumed.y < 0 ) 1f else 0f
                            var tempValue = motionProgress
                            while (tempValue != motionTargetValue) {
                                tempValue = if (motionTargetValue > motionProgress) {
                                    (tempValue + 0.1f).coerceAtMost(motionTargetValue)
                                } else
                                    (tempValue - 0.1f).coerceAtLeast(motionTargetValue)
                                cScope.launch {
                                    animatedValueProgress.animateTo(
                                        tempValue,
                                        animationSpec = tween(100)
                                    )
                                }
                            }
                        }
                    }
                }

                return super.onPostScroll(consumed, available, source)
            }*/

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                // Only allow MotionLayout progress to change if first item is visible
                if (isAtTop.value && motionProgress in 0f..1f) {
                    val scrollDelta = available.y / 2000f // Adjust sensitivity for fling response
                    val newProgress = (motionProgress + scrollDelta).coerceIn(0f, 1f)

                    // If progress has changed, update it
                    if (newProgress != motionProgress) {
                        motionProgress = newProgress
                        isTracking = false // Stop tracking user scroll
                    }
                }
                return Velocity.Zero // Indicate that we've handled the fling
            }
        })
    }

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
            .nestedScroll(nestedScrollConnection)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        touchState = event.type
                        Log.i("some111132344", "ProfileScreenMain: ${event.type}")
                        when (event.type) {
                            PointerEventType.Release -> {
                                Log.i("some111132344", "EventRelease ${isTracking}")
                                if (isTracking) {
                                    isTracking = false
                                    cScope.launch {
                                        animatedValueProgress.snapTo(motionProgress)
                                    }
                                    motionTargetValue = if (motionProgress <= 0.5f) 0f else 1f
                                    var tempValue = motionProgress
                                    while (tempValue != motionTargetValue) {
                                        tempValue = if (motionTargetValue > motionProgress) {
                                            (tempValue + 0.1f).coerceAtMost(motionTargetValue)
                                        } else
                                            (tempValue - 0.1f).coerceAtLeast(motionTargetValue)
                                        cScope.launch {
                                            animatedValueProgress.animateTo(
                                                tempValue,
                                                animationSpec = tween(100)
                                            )
                                        }
                                    }
                                }
                            }
                            /*PointerEventType.Scroll -> {
                                Log.i("some111132344", "ScrollEvent ")
                                cScope.launch {
                                    animatedValueProgress.snapTo(motionProgress)
                                }
                                motionTargetValue = if (motionProgress <= 0.5f) 0f else 1f
                                var tempValue = motionProgress
                                while (tempValue != motionTargetValue) {
                                    tempValue = if (motionTargetValue > motionProgress) {
                                        (tempValue + 0.1f).coerceAtMost(motionTargetValue)
                                    } else
                                        (tempValue - 0.1f).coerceAtLeast(motionTargetValue)
                                    cScope.launch {
                                        animatedValueProgress.animateTo(
                                            tempValue,
                                            animationSpec = tween(100)
                                        )
                                    }
                                }
                            }*/
                            else -> {}
                        }
                    }
                }
            },
        progress = motionProgress,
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
            text = name,
            modifier = Modifier
                .zIndex(1f)
                .layoutId("profile_name"),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )
        val roundState = customProperties("profile_pic")
        /*Image(
            painter = painterResource(R.drawable.image_1),
            contentDescription = null,
            modifier = Modifier
                .clip(RoundedCornerShape(if (roundState.float("roundPercent") == 0f) 0.dp else 50.dp))
                .zIndex(0f)
                .layoutId("profile_pic"),
            contentScale = ContentScale.FillBounds
        )*/
        ProfileImage(
            modifier = Modifier
            .clip(RoundedCornerShape(if (roundState.float("roundPercent") == 0f) 0.dp else 50.dp))
            .zIndex(0f)
            .layoutId("profile_pic") ,
            profileFileItem = profileItem ,
            name = name
            )
        Text(
            text = status,
            modifier = Modifier
                .zIndex(1f)
                .layoutId("profile_status"),
            color = Color.White.lesserAlpha(0.5f),
            style = MaterialTheme.typography.bodySmall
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
            state = listState,
            modifier = Modifier.layoutId("content")
        ) {
            mainContent()
        }
    }
}