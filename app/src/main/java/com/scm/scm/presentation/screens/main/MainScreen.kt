package com.scm.scm.presentation.screens.main

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.Application
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.repository.MainVmRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.DrawerNavItem
import com.scm.scm.network.ScmRepository
import com.scm.scm.presentation.activities.MainActivity
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import com.scm.scm.utils.Initialize
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlpha
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel,
    updateTitle: (String) -> Unit,
) {


    val context = LocalContext.current


    LaunchedEffect(Unit) {
        viewModel.fetchAllData {
            ((context as MainActivity).application as Application).initiateWebSocket()
        }
    }

    val navController = LocalNavController.current
    val lazyState = rememberLazyListState()
    val chats by viewModel.uiState.collectAsStateWithLifecycle(emptyList())
    val mainUserProfile by viewModel.mainUserProfile.collectAsStateWithLifecycle()
    val me by (context as MainActivity).me.collectAsStateWithLifecycle()

    // -------- search mode ----------
    val allUsers by viewModel.searchUsersState.collectAsStateWithLifecycle()

    var isSearchState by remember { mutableStateOf(false) }
    var querySearch by remember { mutableStateOf("") }
    // FocusRequester to focus on the text field
    val focusRequester = remember { FocusRequester() }
    // Get the KeyboardController to show/hide the keyboard
    val keyboardController = LocalSoftwareKeyboardController.current
    // Focus manager to manage focus changes
    val focusManager = LocalFocusManager.current

    val filteredChats = if (querySearch.isNotEmpty()) {
        remember(chats, querySearch) {
            chats.filter { chat ->
                chat.chat.chatName.contains(querySearch, ignoreCase = true)
            }
        }
    } else {
        emptyList()
    }
    val filteredAllUsers = if (querySearch.isNotEmpty()) {
        remember(allUsers, querySearch) {
            allUsers?.filter { user ->
                user.user.name.contains(querySearch, ignoreCase = true)
            }
        }
    } else {
        emptyList()
    }

    LaunchedEffect(isSearchState) {
        if (isSearchState) {
            // Delay focus request to ensure that the TextField is composed and ready
            focusRequester.requestFocus()
            keyboardController?.show()  // Show the keyboard after requesting focus
            viewModel.startUserSearchMode()
        } else {
            viewModel.closeSearchJob()
        }
    }



    // -------- search mode ----------


    var selectedItemIndex by rememberSaveable {
        mutableIntStateOf(-1)
    }

    LaunchedEffect(Unit) {
        viewModel.fetchMe()
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(
                    0.9f
                ) else DarkModeColorTopBars,
                drawerTonalElevation = 16.dp,
                modifier = Modifier
                    .padding(end = 100.dp)
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = /* Calculate the height of DrawerProfilePreview + Spacer */ 180.dp)
                            .background(if (LocalLightMode.current.value) Color.White else DarkModeColor)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        DrawerProfilePreview(
                            mainUserProfile = mainUserProfile,
                            username = me.username,
                            userFullName = me.name,
                            scmNum = me.number,
                            onProfileClick = {
                                navController.navigate(NavigationItem.SETTINGS.route)
                            }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        DrawerNavItem.mainScreenDrawerItems().forEachIndexed { navIndex, navItem ->
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = navItem.title,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                selected = navIndex == selectedItemIndex,
                                onClick = {
                                    selectedItemIndex = navIndex
                                    drawerScope.launch {
                                        // nav to page
                                        drawerState.close()
                                        selectedItemIndex = -1
                                    }
                                    navItem.onItemClick(navController)
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (navIndex == selectedItemIndex)
                                            navItem.selectedIcon else navItem.unSelectedIcon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                badge = {
                                    navItem.badgeCount?.let { badge ->
                                        Text(text = badge.toString())
                                    }
                                },
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        },
        gesturesEnabled = true,

        ) {
        Scaffold(
            containerColor = if (LocalLightMode.current.value) Color.White else DarkModeColor,
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = SnackBarLauncher.snackbarHostState) },
            //topBar
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(
                            0.9f
                        ) else DarkModeColorTopBars
                    ),
                    title = {
                        if (!isSearchState)
                            Text(
                                stringResource(R.string.Scm),
                                color = Color.White,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        else {
                            //  add the component
                            BasicTextField(
                                value = querySearch,
                                onValueChange = { newText ->
                                    querySearch = newText
                                },
                                modifier = Modifier
                                    .focusRequester(focusRequester)
                                    .padding(16.dp),
                                textStyle = TextStyle(color = Color.White, fontSize = 18.sp),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        keyboardController?.hide()
                                        focusManager.clearFocus()
                                    }),
                                cursorBrush = SolidColor(IconsColor),
                                decorationBox = { innerTextField ->
                                    if (querySearch.isEmpty()) {
                                        Text(
                                            text = "Search",
                                            style = TextStyle(
                                                color = Color.White,
                                                fontSize = 18.sp
                                            ),
                                        )
                                    }
                                    innerTextField()
                                })
                        }
                    },
                    navigationIcon = {
                        if (!isSearchState)
                            IconButton(onClick = {
                                drawerScope.launch {
                                    drawerState.open()
                                }
                            }) {
                                Icon(
                                    Icons.Default.Menu,
                                    tint = Color.White,
                                    contentDescription = null
                                )
                            }
                        else {
                            IconButton(
                                onClick = {
                                    isSearchState = false
                                    querySearch = ""
                                }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    tint = Color.White,
                                    contentDescription = null
                                )
                            }
                        }
                    },
                    actions = {
                        if (!isSearchState)
                            IconButton(onClick = {
                                // trigger search action
                                isSearchState = true
                                keyboardController?.show()
                            }) {
                                Icon(
                                    Icons.Default.Search,
                                    tint = Color.White,
                                    contentDescription = stringResource(R.string.searchInChats)
                                )
                            }
                        else {
                            if (querySearch != "") {
                                IconButton(onClick = {
                                    querySearch = ""
                                }) {
                                    Icon(
                                        Icons.Default.Close,
                                        tint = Color.White,
                                        contentDescription = stringResource(R.string.searchInChats)
                                    )
                                }
                            }
                        }
                    },
                )
            },
            floatingActionButtonPosition = FabPosition.End,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        navController.navigate(NavigationItem.Contacts.route)
                    },
                    shape = CircleShape,
                    containerColor = IconsColor,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.newChat),
                        tint = Color.White
                    )
                }
            }
        )
        { paddingValues ->
            if (!isSearchState)
                LazyColumn(modifier = Modifier.padding(paddingValues)) {
                    if (chats.isEmpty()) {
                        item {
                            Spacer(Modifier.height(125.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = IconsColor,
                                    strokeWidth = 4.dp
                                )
                            }
                        }
                    } else
                        itemsIndexed(chats) { index, chat ->
                            ChatItemModel(uiChatModel = chat) { chatId ->
                                navController.navigate(route = NavigationItem.CHAT.route + "/$chatId")
                            }
                        }
                }
            else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding())
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.4f) // Take up 50% of the screen height
                            .padding(8.dp)
                    ) {
                        if (querySearch != "") {
                            Text(
                                "Chats",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                            itemsIndexed(filteredChats) { index, chat ->
                                ChatItemModel(uiChatModel = chat) { chatId ->
                                    navController.navigate(route = NavigationItem.CHAT.route + "/$chatId")
                                }
                            }
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.4f) // Take up 50% of the screen height
                            .padding(8.dp)
                            .navigationBarsPadding()
                    ) {
                        if (querySearch != "") {
                            Text(
                                "Contacts",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
//                        LazyColumn(modifier = Modifier.padding(8.dp)) {
//                            itemsIndexed(filteredAllUsers ?: emptyList()) { index, contact ->
//                                ContactItemModel(uiUserModel = contact) { userUuid ->
//                                    // Navigate to chat screen with userUuid
//                                    navController.navigate(route = NavigationItem.CHAT.route + "/$userUuid")
//
//                                }
//                            }
//                        }
                    }
                }
            }
        }
    }
}


@Preview(showSystemUi = true)
@Composable
private fun MainScreenPrev() {
    val viewModel = viewModel<MainScreenViewModel>(
        factory =
            MainScreenVwFactory(
                LocalContext.current,
                MainVmRepo(LocalContext.current),
                ScmRepository(Initialize.apiService)
            )
    )
    MainScreen(viewModel = viewModel) {
    }
}