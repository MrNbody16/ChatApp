package com.scm.scm.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp


@Composable
fun ErrorText(modifier: Modifier = Modifier ,
              text : String) {
    Text(text , modifier = modifier.padding(horizontal = 24.dp) , style = MaterialTheme.typography.bodySmall)
}

@Composable
fun ErrorText(modifier: Modifier = Modifier ,
              text : AnnotatedString) {
    Text(text , modifier = modifier.padding(horizontal = 24.dp) , style = MaterialTheme.typography.bodySmall)
}
