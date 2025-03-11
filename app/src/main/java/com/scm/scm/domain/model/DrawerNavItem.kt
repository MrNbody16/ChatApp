package com.scm.scm.domain.model

import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import com.scm.scm.LocalNavController
import com.scm.scm.presentation.navigation.NavigationItem

data class DrawerNavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unSelectedIcon: ImageVector,
    val badgeCount: Int? = null,
    val onItemClick: (NavController) -> Unit
) {
    companion object {
        fun mainScreenDrawerItems() = listOf<DrawerNavItem>(
            /*DrawerNavItem(
                title = "My Profile",
                selectedIcon = Icons.Outlined.AccountCircle,
                unSelectedIcon = Icons.Outlined.AccountCircle,
                onItemClick = {}
            ),*/
            DrawerNavItem(
                title = "New Group",
                selectedIcon = Icons.Outlined.Group,
                unSelectedIcon = Icons.Outlined.Group,
                onItemClick = { Toast.makeText(it.context, "To be implemented", Toast.LENGTH_LONG).show() }
            ),
            DrawerNavItem(
                title = "VLan",
                selectedIcon = Icons.Outlined.Lan,
                unSelectedIcon = Icons.Outlined.Lan,
                onItemClick = {
                    it.navigate(NavigationItem.VLan.route)
                }
            ),
            DrawerNavItem(
                title = "Contacts",
                selectedIcon = Icons.Outlined.PersonOutline,
                unSelectedIcon = Icons.Outlined.PersonOutline,
                onItemClick = {
                    it.navigate(NavigationItem.Contacts.route)
                }
            ),
            DrawerNavItem(
                title = "Settings",
                selectedIcon = Icons.Outlined.Settings,
                unSelectedIcon = Icons.Outlined.Settings,
                onItemClick = {
                    it.navigate(NavigationItem.SETTINGS.route)
                }
            )
        )
    }
}
