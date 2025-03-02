package com.scm.scm.presentation.screens.profile

import android.util.Log
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.More
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ExperimentalMotionApi
import androidx.constraintlayout.compose.MotionLayout
import androidx.constraintlayout.compose.MotionScene
import coil.compose.AsyncImage
import com.scm.scm.LocalLightMode
import com.scm.scm.R
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.ChatEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.Consts
import com.scm.scm.utils.FILES_DIR
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import com.scm.scm.utils.generateColoredBitmap
import com.scm.scm.utils.generateRandomString
import kotlinx.coroutines.launch
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen2(modifier: Modifier = Modifier) {


    val defaultSize = 64.dp
    val maxImageSize = 300.dp
    val minImageSize = Consts.SmallProfileImageSize

    val threshold = maxImageSize * 0.5f
    var targetImageSize by remember { mutableStateOf(minImageSize) }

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


    val scope = rememberCoroutineScope()
    val chat = ChatEntity(chatName = "Something")
    val listState = rememberLazyListState()
    val _tempColor by remember {
        mutableStateOf(BitMapSpecsEntity.extractBitmapSpecs(relatedId = "dfj"))
    }
    // 1 in not in the app bar
    // 0 in embeded in app bar
    // 2 is maxsize
    var imageState by remember {
        mutableIntStateOf(1)
    }

    var cantBeChanged by remember {
        mutableStateOf(false)
    }
    val animatedImageSize = remember { Animatable(minImageSize.value) }
    val animatedCornerRadius = remember { Animatable(50f) }  // Start fully rounded


    var currentImageSize = remember { mutableStateOf(minImageSize) }
    var imageScale by remember { mutableFloatStateOf(1f) }

    val x = ProfileModel(file = null, bitSpecs = _tempColor)

    val nestedScroll by remember {
        mutableStateOf(object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                val newSize =
                    (currentImageSize.value + delta.dp).coerceIn(minImageSize, maxImageSize)

                // Smoothly interpolate between states
                if (delta > 0 && listState.firstVisibleItemIndex == 0) {
                    currentImageSize.value = newSize
                    imageScale = currentImageSize.value / maxImageSize
                    if (currentImageSize.value >= threshold) {
                        imageState = 2
                        targetImageSize = maxImageSize
                        scope.launch {
                            animatedImageSize.animateTo(
                                maxImageSize.value,
                                spring(stiffness = Spring.StiffnessLow)
                            )
                            animatedCornerRadius.animateTo(
                                0f,
                                spring(stiffness = Spring.StiffnessMedium)
                            )
                        }
                    }
                } else if (delta < 0 && currentImageSize.value > minImageSize) {
                    currentImageSize.value = newSize
                    imageScale = currentImageSize.value / maxImageSize
                    if (currentImageSize.value <= threshold) {
                        imageState = 1
                        targetImageSize = minImageSize
                        scope.launch {
                            animatedImageSize.animateTo(
                                minImageSize.value,
                                spring(stiffness = Spring.StiffnessLow)
                            )
                            animatedCornerRadius.animateTo(
                                50f,
                                spring(stiffness = Spring.StiffnessMedium)
                            )
                        }
                    }
                }

                return Offset.Zero
            }
        })
    }
    ConstraintLayout(
        modifier = Modifier
            .then(modifier)
            .fillMaxSize()
            .background(if (LocalLightMode.current.value) Color.Gray else Color.Black)
            .nestedScroll(nestedScroll)
    ) {
        val (topBar, info, list) = createRefs()


        ConstraintLayout(
            modifier = Modifier
                .constrainAs(topBar) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(info.top)
                }
                .background(
                    if (LocalLightMode.current.value) Chambray.lesserAlpha(
                        0.9f
                    ) else DarkModeColorTopBars
                )
                .fillMaxWidth()
                .heightIn(min = defaultSize, max = maxImageSize)

        ) {
            val (icBack, icMore, profileContainer, imageContent, textColumnContent) = createRefs()
            Box(contentAlignment = Alignment.Center,
                modifier = Modifier
                    .constrainAs(icBack) {
                        start.linkTo(parent.start, margin = 8.dp)
                        top.linkTo(parent.top, margin = 16.dp)
                    }
                    .clip(CircleShape)
                    .safeClickable {}
                    .layoutId("icBack")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .size(Consts.IconSize)
                        .clip(CircleShape)
                        .padding(4.dp)
                )
            }

            Box(contentAlignment = Alignment.Center,
                modifier = Modifier
                    .constrainAs(icMore) {
                        end.linkTo(parent.end, margin = 8.dp)
                        top.linkTo(parent.top, margin = 16.dp)
                    }
                    .clip(CircleShape)
                    .safeClickable {}
                    .layoutId("icMore")
            ) {
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier
                        .size(Consts.IconSize)
                        .clip(CircleShape)
                        .padding(4.dp)
                )
            }
            ProfileImage(
                modifier = Modifier
                    .constrainAs(profileContainer) {
                        when (imageState) {
                            0 -> {
                                top.linkTo(parent.top, margin = 16.dp)
                                start.linkTo(icBack.end, margin = 8.dp)
                                bottom.linkTo(parent.bottom, margin = 8.dp)
                            }

                            1 -> {
                                top.linkTo(icBack.bottom, margin = 8.dp)
                                start.linkTo(parent.start, margin = 16.dp)
                                bottom.linkTo(parent.bottom, margin = 16.dp)
                            }

                            else -> {
                                top.linkTo(parent.top)
                                start.linkTo(parent.start)
                                end.linkTo(parent.end)
                                bottom.linkTo(parent.bottom)
                            }
                        }
                    },
                imageState = imageState,
                animatedImageSize = animatedImageSize,
                animatedCornerRadius = animatedCornerRadius,
                profileFileItem = x,
                name = "Something",
                maxImageSize = maxImageSize
            )

            Column(modifier = Modifier.constrainAs(textColumnContent) {
                when (imageState) {
                    0, 1 -> {
                        start.linkTo(profileContainer.end, margin = 4.dp)
                        top.linkTo(profileContainer.top)
                        bottom.linkTo(profileContainer.bottom)
                    }

                    else -> {
                        start.linkTo(parent.start, margin = 16.dp)
                        bottom.linkTo(parent.bottom, margin = 16.dp)
                    }
                }
            })
            {
                Text(
                    text = chat.chatName,
                    color = Color.White,
                    modifier = Modifier
                        /* .sharedElement(rememberSharedContentState(key = chat.chatName) ,
                             animatedVisibilityScope)*/
                        .padding(start = 8.dp)
                )
                if (chat.type != ChatEntity.Type.PEER) {
                    Text(
                        text = when (chat.type) {
                            ChatEntity.Type.CHAN -> chat.participantUUIDs.size.toString()
                            ChatEntity.Type.GP -> chat.participantUUIDs.size.toString()
                            ChatEntity.Type.BOT -> "Bot Status"
                            else -> {
                                generateRandomString(10)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.lesserAlpha(0.5f),
                        modifier = Modifier
                            /*.sharedElement(rememberSharedContentState(key = chat.chatName) ,
                                animatedVisibilityScope)*/
                            .padding(start = 8.dp)
                    )
                } else {
                    Text(
                        text = "User status",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.lesserAlpha(0.5f),
                        modifier = Modifier
                            /*.sharedElement(rememberSharedContentState(key = chat.chatName) ,
                                animatedVisibilityScope)*/
                            .padding(start = 8.dp)
                    )
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth()
            .height(50.dp)
            .constrainAs(info) {
                top.linkTo(topBar.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            }.background(if (LocalLightMode.current.value) Color.White else DarkModeColor)) {
        }

        MediaList(
            modifier = Modifier
                .constrainAs(list) {
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    bottom.linkTo(parent.bottom)
                    when (imageState) {
                        0 -> {
                            top.linkTo(topBar.bottom, margin = 4.dp)
                        }
                        1, 2 -> {
                            top.linkTo(info.bottom, margin = 2.dp)
                        }
                    }
                }
                .fillMaxWidth()
                .offset{IntOffset(0 , when(imageState) {
                    0 -> defaultSize.roundToPx()
                    1 -> (defaultSize + minImageSize).roundToPx()
                    else  -> currentImageSize.value.roundToPx()
                })},
            listState = listState
        )
    }
}

@Composable
fun MediaList(modifier: Modifier, listState: LazyListState) {
    val items = mutableListOf<Int>()
    for (i in 0..100)
        items.add(i)
    LazyColumn(
        modifier = Modifier
            .then(modifier),
        state = listState
    ) {
        items(items.size) { value ->
            Text(
                text = "${items[value]}",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth() ,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


@Composable
private fun ProfileImage(
    modifier: Modifier = Modifier,
    imageState: Int,
    animatedImageSize: Animatable<Float, AnimationVector1D>,
    animatedCornerRadius: Animatable<Float, AnimationVector1D>,
    profileFileItem: ProfileModel,
    name: String,
    maxImageSize: Dp
) {
    val context = LocalContext.current
    val imageSrc by remember(profileFileItem) {
        mutableStateOf(
            when (profileFileItem.file) {
                null -> {
                    if (profileFileItem.bitSpecs != null)
                        BitMapSpecsEntity.extractBitmapSpecs(profileFileItem.bitSpecs!!)
                    else
                        generateColoredBitmap(width = 240, height = 240)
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
                .animateContentSize()
                .then(
                    if (animatedImageSize.value == maxImageSize.value) Modifier.fillMaxWidth() else Modifier.width(
                        animatedImageSize.value.dp
                    )
                )
                .height(animatedImageSize.value.dp)
                .clip(RoundedCornerShape(animatedCornerRadius.value))  // Smoothly decrease roundness
                .background(Color.Gray), // Background color for smooth transition
            model = imageSrc,
            contentDescription = stringResource(R.string.chatProfileImage),
            contentScale = ContentScale.FillBounds
        )
        if (profileFileItem.file == null) {
            Text(
                if (name.isNotEmpty()) name.slice(0..1)
                    .uppercase() else "CH"
            )
        }
    }
}


@OptIn(ExperimentalMotionApi::class)
@Composable
fun ProfileHeader1(progress: Float) {
    val context = LocalContext.current
    val motionScene = remember {
        context.resources
            .openRawResource(R.raw.motion_scene)
            .readBytes()
            .decodeToString()
    }
    MotionLayout(
        motionScene = MotionScene(content = motionScene),
        progress = progress,
        modifier = Modifier.fillMaxWidth()
    ) {
        val properties = motionProperties(id = "profile_pic")
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.DarkGray)
                .layoutId("box")
        )
        Image(
            painter = painterResource(id = R.drawable.light_background),
            contentDescription = null,
            modifier = Modifier
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = properties.value.color("background"),
                    shape = CircleShape
                )
                .layoutId("profile_pic")
        )
        Text(
            text = "Philipp Lackner",
            fontSize = 24.sp,
            modifier = Modifier.layoutId("username"),
            color = properties.value.color("background")
        )
    }
}


@Preview
@Composable
private fun ProfilePrev() {

    ScmTheme {
        Column {
            var progress by remember {
                mutableStateOf(0f)
            }
//            ProfileHeader(progress = progress)
            Spacer(modifier = Modifier.height(32.dp))
            Slider(
                value = progress,
                onValueChange = {
                    progress = it
                },
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }

}


@Preview
@Composable
private fun ProfileScreen2Prev() {
    LocalLightMode.current.value = false
    ScmTheme(!LocalLightMode.current.value) {
        ProfileScreen2()
    }
}