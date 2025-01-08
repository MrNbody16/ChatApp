package com.scm.scm.presentation.screens.vlan

import android.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scm.scm.LocalLightMode
import com.scm.scm.LocalNavController
import com.scm.scm.data.model.VLanEntity
import com.scm.scm.presentation.components.CountUpTimer
import com.scm.scm.presentation.theme.Chambray
import com.scm.scm.presentation.theme.DarkModeColor
import com.scm.scm.presentation.theme.DarkModeColorTopBars
import com.scm.scm.presentation.viewmodel.VLanViewModel
import com.scm.scm.presentation.viewmodel.factories.VLanVmFactory
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.lesserAlpha
import com.scm.scm.utils.ext.safeClickable
import java.nio.file.WatchEvent
import java.text.SimpleDateFormat
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VLanScreen(viewModel: VLanViewModel) {
    val vLans by viewModel.vlans.collectAsStateWithLifecycle()
    val activeVLan by viewModel.activeVLan.collectAsStateWithLifecycle()
    var selectedVlan by remember {
        mutableStateOf<VLanEntity?>(null)
    }
    val navController = LocalNavController.current
    var showDetails by remember {
        mutableStateOf(false)
    }

    var titleValue by remember {
        mutableStateOf("VLans")
    }

    /*BackHandler(onBack = {
        if (showDetails) {
            showDetails = false
            selectedVlan = null
        } else {
            navController.popBackStack()
        }
    }, enabled = true)*/

    Scaffold(
        containerColor = if (LocalLightMode.current.value) Color.White else DarkModeColor,
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (LocalLightMode.current.value) Chambray.lesserAlpha(0.9f) else DarkModeColorTopBars
                ),
                title = {
                    Text(
                        titleValue,
                        color = Color.White,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(com.scm.scm.R.string.icBack),
                            tint = Color.White
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(modifier = Modifier.padding(paddingValues)) {
            itemsIndexed(vLans) { index, vlan ->
                VLanItemModel(vlan.name, vlan) {
                    viewModel.activateVLan(vlan)
                }
            }
        }
    }
}


@Composable
fun ItemTemp(
    modifier: Modifier = Modifier,
    vlan: VLanEntity,
    title: String,
    value: String,
    showStatus: Boolean = false
) {
    val gradient = Brush.radialGradient(
        colors = listOf(
            Color(0xFF388E3C), // Dark green
            Color(0xFF81C784)  // Lighter green
        ),
        center = Offset(0.5f, 0.5f),
        radius = 300f
    )
    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.width(16.dp))
        }

        // Draw the circle with gradient background
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                value,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(24.dp) // Circle size
            ) {
                if (vlan.status && showStatus)
                    Box(
                        modifier = Modifier
                            .background(gradient, shape = CircleShape)
                            .size(24.dp)
                    )
            }
            Spacer(modifier = Modifier.width(16.dp))
        }
    }
}

@Composable
fun LastConn(modifier: Modifier = Modifier, vlan: VLanEntity) {
    val gradient = Brush.radialGradient(
        colors = listOf(
            Color(0xFF388E3C), // Dark green
            Color(0xFF81C784)  // Lighter green
        ),
        center = Offset(0.5f, 0.5f),
        radius = 300f
    )
    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.CenterStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                "Last Connection",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.width(16.dp))
        }

        // Draw the circle with gradient background
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (vlan.status) {
                CountUpTimer(vlan.lastConnection)
            } else {
                val format = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.getDefault())
                // Format the date
                val formattedDate = format.format(vlan.lastConnection)
                Text(
                    formattedDate,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp) // Circle size
            ) {
                if (vlan.status && false)
                    Box(
                        modifier = Modifier
                            .background(gradient, shape = CircleShape)
                            .size(24.dp)
                    )
            }
            Spacer(modifier = Modifier.width(16.dp))
        }

    }
}


@Preview(showSystemUi = true)
@Composable
private fun VLanScreenPrev() {
//    VLanScreen(viewModel(factory = VLanVmFactory(LocalContext.current)))
    val vLan = data.vLands.first().also { it.status = true }
    LazyColumn(modifier = Modifier.systemBarsPadding()) {
        item {
            ItemTemp(vlan = vLan, title = "VLan Id", value = vLan.vlanId, showStatus = false)
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            ItemTemp(vlan = vLan, title = "Name", value = vLan.name, showStatus = false)
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            ItemTemp(
                vlan = vLan,
                title = "Status",
                value = if (vLan.status) "Active" else "Deactivate",
                showStatus = true
            )
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            LastConn(vlan = vLan)
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            ItemTemp(vlan = vLan, title = "Ip Address", value = vLan.ipAddress, showStatus = false)
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            ItemTemp(vlan = vLan, title = "Net Mask", value = vLan.netmask, showStatus = false)
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            ItemTemp(vlan = vLan, title = "Gateway", value = vLan.gateway, showStatus = false)
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            ItemTemp(vlan = vLan, title = "DNS", value = vLan.dns, showStatus = false)
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
        item {
            ItemTemp(
                vlan = vLan,
                title = "Active Peers",
                value = "${vLan.activePeers}",
                showStatus = false
            )
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        }
    }

}