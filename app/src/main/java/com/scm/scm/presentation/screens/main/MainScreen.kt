package com.scm.scm.presentation.screens.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.R
import com.scm.scm.data.datasource.local.db.AppDatabase
import com.scm.scm.data.repository.DatabaseRepo
import com.scm.scm.data.repository.RemoteRepo
import com.scm.scm.domain.model.DrawerNavItem
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.presentation.theme.NileBlue
import com.scm.scm.presentation.viewmodel.factories.MainScreenVwFactory
import com.scm.scm.utils.Logger
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlpha
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel,
    updateTitle: (String) -> Unit,
) {
    data.addMockData(context = LocalContext.current)
    val navController = LocalNavController.current
    val lazyState = rememberLazyListState()
    val chats by viewModel.uiState.collectAsStateWithLifecycle(emptyList())
    val mainUserProfile by viewModel.mainUserProfile.collectAsStateWithLifecycle()


    var selectedItemIndex by rememberSaveable {
        mutableIntStateOf(-1)
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState ,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(
                    0.9f
                ) else DarkModeColorTopBars,
                drawerTonalElevation = 16.dp,
                modifier = Modifier.padding(end = 100.dp)
                    .navigationBarsPadding()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = /* Calculate the height of DrawerProfilePreview + Spacer */ 180.dp)
                            .background(if (LocalLightMode.current.value) Color.White else DarkModeColor)
                    )
                    Column(modifier = Modifier.fillMaxHeight()
                        .verticalScroll(rememberScrollState())) {
                        DrawerProfilePreview(
                            mainUserProfile =  mainUserProfile,
                            username = data.mainUser.username,
                            userFullName = data.mainUser.name,
                            scmNum = data.mainUser.scmNumber,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        DrawerNavItem.mainScreenDrawerItems().forEachIndexed { navIndex , navItem  ->
                            NavigationDrawerItem(
                                label = { Text(text = navItem.title , color = MaterialTheme.colorScheme.onSurface) } ,
                                selected = navIndex == selectedItemIndex ,
                                onClick = {
                                    selectedItemIndex = navIndex
                                    drawerScope.launch{
                                        // nav to page
                                        drawerState.close()
                                        selectedItemIndex = -1
                                    }
                                } ,
                                icon= {
                                    Icon(
                                        imageVector = if (navIndex == selectedItemIndex)
                                            navItem.selectedIcon else navItem.unSelectedIcon  ,
                                        contentDescription = null ,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                } ,
                                badge = {
                                    navItem.badgeCount?.let { badge->
                                        Text(text = badge.toString())
                                    }
                                } ,
                                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        } ,
        gesturesEnabled = true ,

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
                        Text(
                            stringResource(R.string.Scm),
                            color = Color.White,
                            modifier = Modifier.padding(start = 8.dp)
                        )

                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            drawerScope.launch{
                                drawerState.open()
                            }
                        }) {
                            Icon(Icons.Default.Menu, tint = Color.White, contentDescription = null)
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            // trigger search action
                        }) {
                            Icon(
                                Icons.Default.Search,
                                tint = Color.White,
                                contentDescription = stringResource(R.string.searchInChats)
                            )
                        }
                    },
                )
            } ,
            floatingActionButtonPosition = FabPosition.End ,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {

                    } ,
                    shape = CircleShape,
                    containerColor = IconsColor ,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Edit ,
                        contentDescription = stringResource(R.string.newChat),
                        tint = Color.White)
                }
            }
        )
        { paddingValues ->
            LazyColumn(modifier = Modifier.padding(paddingValues)) {
                itemsIndexed(chats) { index, chat ->
                    ChatItemModel(uiChatModel = chat) { chatId ->
                        Logger.i("id111111", chatId)
                        navController.navigate(route = NavigationItem.CHAT.route + "/$chatId")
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
            DatabaseRepo(AppDatabase.getInstance(LocalContext.current)),
            RemoteRepo()))
    MainScreen(viewModel = viewModel) {

    }
}