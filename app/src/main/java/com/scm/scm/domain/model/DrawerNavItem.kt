package com.scm.scm.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

data class DrawerNavItem(
    val title : String ,
    val selectedIcon : ImageVector ,
    val unSelectedIcon : ImageVector ,
    val badgeCount : Int? = null
) {
    companion object {
        fun mainScreenDrawerItems() = listOf<DrawerNavItem>(
            DrawerNavItem(
                title = "My Profile",
                selectedIcon = Icons.Outlined.AccountCircle ,
                unSelectedIcon = Icons.Outlined.AccountCircle,
            ) ,
            DrawerNavItem(
                title = "New Group",
                selectedIcon = Icons.Outlined.Group ,
                unSelectedIcon = Icons.Outlined.Group,
            ),
            DrawerNavItem(
                title = "VLan" ,
                selectedIcon = Icons.Outlined.Lan ,
                unSelectedIcon = Icons.Outlined.Lan
            ),
            DrawerNavItem(
                title = "Contacts",
                selectedIcon = Icons.Outlined.PersonOutline ,
                unSelectedIcon = Icons.Outlined.PersonOutline,
            ),
            DrawerNavItem(
                title = "Settings",
                selectedIcon = Icons.Outlined.Settings ,
                unSelectedIcon = Icons.Outlined.Settings,
            )
        )
    }
}
