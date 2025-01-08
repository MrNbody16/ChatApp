package com.scm.scm.presentation.screens.vlan

import android.R.attr.strokeColor
import android.R.attr.strokeWidth
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle.Companion.Stroke
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.scm.scm.data.model.VLanEntity
import com.scm.scm.presentation.components.CountUpTimer
import com.scm.scm.presentation.theme.IconsColor
import com.scm.scm.utils.Consts
import com.scm.scm.utils.data
import com.scm.scm.utils.ext.safeClickable
import java.nio.file.WatchEvent
import java.text.SimpleDateFormat
import java.util.Locale


@Composable
fun VLanItemModel(title: String, vlan: VLanEntity, onItemActivated: () -> Unit) {

    var isExpanded by remember {
        mutableStateOf(false)
    }

    val gradient = Brush.radialGradient(
        colors = listOf(
            Color(0xFF388E3C), // Dark green
            Color(0xFF81C784)  // Lighter green
        ),
        center = Offset(0.5f, 0.5f),
        radius = 300f
    )
    Column(modifier = Modifier
        .safeClickable {
            isExpanded = !isExpanded
        }
        .wrapContentHeight()) {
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
                    if (vlan.status)
                        Box(
                            modifier = Modifier
                                .background(gradient, shape = CircleShape)
                                .size(24.dp)
                        )
                }
                Spacer(modifier = Modifier.width(16.dp))
            }

        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(expandFrom = Alignment.Top) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            val color = MaterialTheme.colorScheme.onSurface
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val strokePx = 1.dp.value
                    val corners = 24.dp.value
                    // Draw the bottom border
                    // Draw the bottom border with rounded corners
                    val path = Path().apply {
                        // Move to the top-left
                        moveTo(0f, 0f)

                        // Draw the left border
                        lineTo(0f, size.height - corners)

                        // Draw the bottom-left rounded corner
                        quadraticTo(
                            x1 = 0f, y1 = size.height,
                            x2 = corners, y2 = size.height
                        )

                        // Draw the bottom border
                        lineTo(size.width - corners, size.height)

                        // Draw the bottom-right rounded corner
                        quadraticTo(
                            x1 = size.width, y1 = size.height,
                            x2 = size.width, y2 = size.height - corners
                        )

                        // Draw the right border
                        lineTo(size.width, 0f)
                    }

                    // Stroke the path
                    drawPath(
                        path = path,
                        color = color,
                        style = Stroke(width = strokePx)
                    )
                }
                Column {

                    ItemTemp(
                        vlan = vlan!!,
                        title = "VLan Id",
                        value = vlan!!.vlanId,
                        showStatus = false
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)

                    ItemTemp(
                        vlan = vlan!!,
                        title = "Name",
                        value = vlan!!.name,
                        showStatus = false
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)
                    ItemTemp(
                        vlan = vlan!!,
                        title = "Status",
                        value = if (vlan!!.status) "Active" else "Deactivate",
                        showStatus = true
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)
                    LastConn(vlan = vlan!!)
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)
                    ItemTemp(
                        vlan = vlan!!,
                        title = "Ip Address",
                        value = vlan!!.ipAddress,
                        showStatus = false
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)

                    ItemTemp(
                        vlan = vlan!!,
                        title = "Net Mask",
                        value = vlan!!.netmask,
                        showStatus = false
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)

                    ItemTemp(
                        vlan = vlan!!,
                        title = "Gateway",
                        value = vlan!!.gateway,
                        showStatus = false
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)

                    ItemTemp(
                        vlan = vlan!!,
                        title = "DNS",
                        value = vlan!!.dns,
                        showStatus = false
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)

                    ItemTemp(
                        vlan = vlan!!,
                        title = "Active Peers",
                        value = "${vlan!!.activePeers}",
                        showStatus = false
                    )
                    if(!vlan.status) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface)
                        TextButton(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            onClick = {
                                isExpanded = false
                                onItemActivated()
                            },
                            colors = ButtonDefaults.elevatedButtonColors(containerColor = IconsColor)
                        ) {
                            Text("Activate", color = Color.White)
                        }

                    }
                    Spacer(Modifier.height(4.dp))
                }
            }

        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VLanItemModelPrev() {
    VLanItemModel(
        vlan = data.vLands.first().also { it.status = true },
        title = "dsfsdlkjfsdfasdfs"
    ) {
    }
}