package com.scm.scm.presentation.screens.contacts

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.scm.scm.utils.data


@Composable
fun ContactsScreen(modifier: Modifier = Modifier) {

}


@Preview(showSystemUi = true)
@Composable
private fun ContactsScreenPrev() {
    val users = data.users
    val contacts = users.filter { it.isContacted }
    ContactsScreen()
}