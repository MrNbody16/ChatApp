package com.scm.scm.presentation.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavAnimatedVisibilityScope
import com.scm.scm.LocalNavController
import com.scm.scm.LocalSharedTransitionScope
import com.scm.scm.R
import com.scm.scm.data.model.BitMapSpecsEntity
import com.scm.scm.data.model.FileItemEntity
import com.scm.scm.domain.model.ProfileModel
import com.scm.scm.presentation.components.ProfileImage
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.ScmTheme
import com.scm.scm.utils.Consts
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import kotlinx.coroutines.launch
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    maxImageSize: Dp = 400.dp,
    minImageSize: Dp = 100.dp
) {
    var currentImageSize by remember { mutableStateOf(maxImageSize) }
    var imageScale by remember { mutableFloatStateOf(1f) }
    val listState = rememberLazyListState()
    var imageState = remember { mutableStateOf(false) }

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
    val color = BitMapSpecsEntity.extractBitmapSpecs(relatedId = "dfj")
    val x = ProfileModel(file = null, bitSpecs = color)

    // Snap to max/min on scroll release
    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            val midPoint = (maxImageSize - minImageSize) / 2 + minImageSize
            val target = if (currentImageSize > midPoint) maxImageSize else minImageSize
            if (target != currentImageSize) {
                Animatable(currentImageSize, Dp.VectorConverter).run {
                    animateTo(
                        target,
                        animationSpec = tween(300)
                    )
                    currentImageSize = value
                    imageScale = currentImageSize / maxImageSize
                    if (currentImageSize == minImageSize)
                        imageState.value = false
                    else if (currentImageSize == maxImageSize)
                        imageState.value = true
                }
            }
        }
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                // Expand image if at the top, even if still scrolling
                if (delta > 0 && listState.firstVisibleItemIndex == 0) {
                    val newImageSize =
                        (currentImageSize + delta.dp).coerceIn(minImageSize, maxImageSize)
                    val consumed = newImageSize - currentImageSize
                    currentImageSize = newImageSize
                    imageScale = currentImageSize / maxImageSize
                    return Offset(0f, consumed.value)  // Consume scroll immediately
                }

                // Shrink image when scrolling down (until min size is reached)
                if (delta < 0 && currentImageSize > minImageSize) {
                    val newImageSize =
                        (currentImageSize + delta.dp).coerceIn(minImageSize, maxImageSize)
                    val consumed = newImageSize - currentImageSize
                    currentImageSize = newImageSize
                    imageScale = currentImageSize / maxImageSize
                    return Offset(0f, consumed.value)
                }
                return Offset.Zero
            }
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .nestedScroll(nestedScrollConnection)
    ) {



        Scaffold(
            containerColor = if (LocalLightMode.current.value) Color.White else DarkModeColor,
            modifier = modifier.imePadding(),
            snackbarHost = { SnackbarHost(SnackbarHostState()) },
            topBar = {
                Box {
                    TopAppBar(
                        modifier = Modifier.fillMaxWidth() ,
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(
                                0.9f
                            ) else DarkModeColorTopBars
                        ),
                        navigationIcon = {
                            Spacer(modifier = Modifier.width(16.dp))
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(Consts.IconSize)
                                        .clip(CircleShape)
                                        .padding(4.dp)
                                )
                            }
                        },
                        title = { /* Empty title */ },
                        actions = {
                            // Add any actions here
                        },
                    )
//                    DynamicConstraintLayoutExample(imageState)
                    /*ConstraintLayout {
                        // User Name and Status
                        Column(
                            modifier = Modifier.padding(
                                start = 8.dp,
                                bottom = if (imageScale == 1f) 16.dp else 0.dp
                            )
                        ) {
                            Text(
                                text = "SomethingBig",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "online",
                                color = Color.White.copy(alpha = 0.7f),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }*/
                }
            },
        ) { paddingValues ->
            MediaList(
                modifier = Modifier.offset { IntOffset(0, currentImageSize.roundToPx()) },
                listState = listState
            )
        }

        // Profile Image and Text
        /*Row(
            verticalAlignment = if (imageScale == 1f) Alignment.Bottom else Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(currentImageSize)
        ) {
            // Profile Image
            if (currentImageSize == maxImageSize) {
                Image(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(maxImageSize)
                        .graphicsLayer {
                            scaleX = imageScale
                            scaleY = imageScale
                            translationY = -(maxImageSize.toPx() - currentImageSize.toPx()) / 2f
                        },
                    painter = ColorPainter(Color.Red),
                    contentDescription = null
                )
            } else {
                ProfileImage(
                    modifier = Modifier
                        .size(maxImageSize)
                        .graphicsLayer {
                            scaleX = imageScale
                            scaleY = imageScale
                        },
                    imageSize = currentImageSize,
                    profileFileItem = x,
                    name = "SomethingBig"
                )
            }

            // User Name and Status
            Column(
                modifier = Modifier.padding(
                    start = 8.dp,
                    bottom = if (imageScale == 1f) 16.dp else 0.dp
                )
            ) {
                Text(
                    text = "SomethingBig",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "online",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }*/
    }
}


@Composable
fun DynamicConstraintLayoutExample(imageState: MutableState<Boolean>) {
    // State to control the constraints
    var isColumnOnLeft by remember { imageState }

    // Animation state for the column's start margin
    val columnStartMargin = remember { Animatable(if (isColumnOnLeft) 16f else 200f) }
    val imageStartMargin = remember { Animatable(if (isColumnOnLeft) 200f else 16f) }

    // Coroutine scope for launching animations
    val coroutineScope = rememberCoroutineScope()

    // Function to toggle the layout
    /*fun toggleLayout() {
        coroutineScope.launch {
            if (isColumnOnLeft) {
                // Move column to the right and image to the left
                columnStartMargin.animateTo(200f, animationSpec = tween(300))
                imageStartMargin.animateTo(16f, animationSpec = tween(300))
            } else {
                // Move column to the left and image to the right
                columnStartMargin.animateTo(16f, animationSpec = tween(300))
                imageStartMargin.animateTo(200f, animationSpec = tween(300))
            }
            isColumnOnLeft = !isColumnOnLeft
        }
    }*/

    LaunchedEffect(imageState) {
        coroutineScope.launch {
            if (isColumnOnLeft) {
                // Move column to the right and image to the left
                columnStartMargin.animateTo(200f, animationSpec = tween(300))
                imageStartMargin.animateTo(16f, animationSpec = tween(300))
            } else {
                // Move column to the left and image to the right
                columnStartMargin.animateTo(16f, animationSpec = tween(300))
                imageStartMargin.animateTo(200f, animationSpec = tween(300))
            }
        }
    }

    // Define the ConstraintSet
    val constraintSet = ConstraintSet {
        val column = createRefFor("column")
        val image = createRefFor("image")

        constrain(column) {
            start.linkTo(parent.start, margin = columnStartMargin.value.dp)
            top.linkTo(parent.top, margin = 16.dp)
            bottom.linkTo(parent.bottom, margin = 16.dp)
            width = Dimension.fillToConstraints
            height = Dimension.wrapContent
        }
        constrain(image) {
            start.linkTo(parent.start, margin = imageStartMargin.value.dp)
            top.linkTo(parent.top, margin = 16.dp)
            bottom.linkTo(parent.bottom, margin = 16.dp)
            width = Dimension.value(100.dp)
            height = Dimension.value(100.dp)
        }
    }
    // UI Layout
    ConstraintLayout(
        constraintSet = constraintSet,
        modifier = Modifier
            .background(Color.White)
    ) {
        // Column with some text
        Column(
            modifier = Modifier
                .layoutId("column")
                .background(Color.LightGray)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("This is a Column", style = MaterialTheme.typography.bodyLarge)
            Text("With some text", style = MaterialTheme.typography.bodyMedium)
        }

        // Image
        Image(
            painter = painterResource(id = R.drawable.light_background), // Replace with your image resource
            contentDescription = "Sample Image",
            modifier = Modifier
                .layoutId("image")
                .size(100.dp)
                .clip(CircleShape)
        )
    }

    // Button to toggle the constraints
    /*Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Button(
            onClick = { toggleLayout() }
        ) {
            Text("Toggle Layout")
        }
    }*/
}


@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun TopProfilePart(
    modifier: Modifier = Modifier,
    chatName: String,
    profileModel: ProfileModel
) {
    val navigation = LocalNavController.current
    val sharedTransitionScope = LocalSharedTransitionScope.current
        ?: throw IllegalStateException("No Scope found")
    val animatedVisibilityScope = LocalNavAnimatedVisibilityScope.current
        ?: throw IllegalStateException("No Scope found")

    Column() {
        with(sharedTransitionScope) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = stringResource(R.string.icBack),
                        tint = Color.White,
                        modifier = Modifier
                            .size(Consts.IconSize)
                            .clip(CircleShape)
                            .safeClickable {
                                navigation.popBackStack()
                            }
                    )
                }
                Box() {
                    ProfileImage(
                        modifier = Modifier
                            /*  .sharedElement(
                                  rememberSharedContentState(
                                      key = "ProfileImage"
                                  ),
                                  animatedVisibilityScope
                              )*/
                            .align(Alignment.Center),
                        profileFileItem = profileModel,
                        imageSize = Consts.BiggerProfileImageSize,
                        name = chatName,
                    )
                }
            }
        }
    }
}


@Composable
private fun MediaList(modifier: Modifier, listState: LazyListState) {
    val items = mutableListOf<Int>()
    for (i in 0..100)
        items.add(i)
    LazyColumn(
        modifier = Modifier
            .then(modifier)
            .fillMaxWidth(),
        state = listState
    ) {
        items(items.size) { value ->
            Text(
                text = "${items[value]}",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview
@Composable
private fun TopProfilePrev() {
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
    val color = BitMapSpecsEntity.extractBitmapSpecs(relatedId = "dfj")
    val x = ProfileModel(file = null, bitSpecs = color)
    Column(modifier = Modifier.fillMaxSize()) {
        TopProfilePart(
            chatName = "somethinghello",
            profileModel = x
        )
    }
}


@OptIn(ExperimentalSharedTransitionApi::class)
@Preview(showSystemUi = true)
@Composable
private fun Something() {
    ScmTheme {
        SharedTransitionLayout {
            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                AnimatedVisibility(
                    true
                ) {
                    CompositionLocalProvider(LocalNavAnimatedVisibilityScope provides this) {
                        ProfileScreen()

                    }
                }
            }
        }
    }
}