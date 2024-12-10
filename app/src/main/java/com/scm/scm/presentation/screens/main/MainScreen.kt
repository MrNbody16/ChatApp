package com.scm.scm.presentation.screens.main

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.scm.scm.presentation.viewmodel.MainScreenViewModel
import com.scm.scm.R
import com.scm.scm.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.random.Random


@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainScreenViewModel,
    updateTitle: (String) -> Unit,
) {
    updateTitle(stringResource(R.string.chatsTitle))
    val items by viewModel.uiChatList.collectAsState()
    LazyColumn(modifier = modifier) {
        itemsIndexed(items) { index, model ->
            ChatItemModel(uiChatModel = model)
        }
    }
}