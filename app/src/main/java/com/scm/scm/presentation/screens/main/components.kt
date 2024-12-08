package com.scm.scm.presentation.screens.main

import android.util.TypedValue
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.scm.scm.domain.model.UiChatModel


@Composable
fun ChatItemModel(modifier: Modifier = Modifier) {
    Row(modifier = Modifier.fillMaxWidth()
        .height()) {  }
}


@Preview(showBackground = true)
@Composable
private fun ChatItemModelPrev() {
    ChatItemModel()
}