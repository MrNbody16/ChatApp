package com.scm.scm.presentation.screens.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.R
import com.scm.scm.presentation.navigation.NavigationItem
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Logger
import com.scm.scm.utils.ext.SnackBarLauncher
import com.scm.scm.utils.ext.lesserAlphaText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.random.Random


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel,
    updateTitle: (String) -> Unit,
) {
    val navController = LocalNavController.current
    Scaffold(
        containerColor = if (LocalLightMode.current.value) Color.White else IconsColor,
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = SnackBarLauncher.snackbarHostState)},
        //topBar
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = if(LocalLightMode.current.value) Chambray.lesserAlphaText(0.9f) else MaterialTheme.colorScheme.surface.lesserAlphaText(0.8f)),
                title = {
                    Text(
                        stringResource(R.string.Scm) ,
                        color = Color.White,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Menu , tint = Color.White, contentDescription = null)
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
        }
    )
    { paddingValues ->
        val items by viewModel.uiChatList.collectAsState()
        LazyColumn(modifier = modifier.padding(paddingValues)) {
            itemsIndexed(items) { index, model ->
                ChatItemModel(uiChatModel = model){ chatId ->
                    navController.navigate(route = NavigationItem.CHAT.route + "/$chatId" )
                }
            }
        }
    }



}