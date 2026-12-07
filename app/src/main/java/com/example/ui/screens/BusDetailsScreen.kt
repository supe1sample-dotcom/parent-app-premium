package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChildBusInfo
import com.example.data.model.StudentStatus
import com.example.ui.components.SafeRideBottomNav
import com.example.ui.theme.SafeRideTheme

@Composable
fun BusDetailsScreen(
    child: ChildBusInfo,
    unreadCount: Int,
    isRefreshingEta: Boolean,
    onRefreshEta: () -> Unit,
    onNavigate: (String) -> Unit
) {
    var zoomScale by remember { mutableStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val secondaryColor = MaterialTheme.colorScheme.secondary
    val primaryColor = MaterialTheme.colorScheme.primary

    Scaffold(
        bottomBar = {
            SafeRideBottomNav(
                currentRoute = "bus_details",
                unreadNotificationsCount = unreadCount,
                onNavigate = onNavigate
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onNavigate("home") },
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_home),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = child.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "${child.busCode} • ${child.plateNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SafeRideTheme.extendedColors.primaryTint
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = SafeRideTheme.extendedColors.blueBg
                    ) {
                        Text(
                            text = child.direction.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = if (child.isRunning) SafeRideTheme.extendedColors.successBg else SafeRideTheme.extendedColors.errorBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DirectionsBus,
                                            contentDescription = null,
                                            tint = if (child.isRunning) SafeRideTheme.extendedColors.success else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (child.isRunning) stringResource(R.string.bus_running) else stringResource(R.string.bus_not_running),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (child.isRunning) SafeRideTheme.extendedColors.success else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Text(
                                    text = child.routeTime,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SafeRideTheme.extendedColors.mutedText
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = child.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Conductor: ${child.conductorName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SafeRideTheme.extendedColors.mutedText
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate("stop_selection") }
                            .testTag("stop_selector_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SafeRideTheme.extendedColors.blueBg
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(R.string.selected_stop),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SafeRideTheme.extendedColors.mutedText
                                    )
                                    Text(
                                        text = child.selectedStop,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.change_action),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Map,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.live_route_map),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.map_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SafeRideTheme.extendedColors.mutedText
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(288.dp)
                                    .background(SafeRideTheme.extendedColors.primaryTint)
                                    .pointerInput(Unit) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            zoomScale = (zoomScale * zoom).coerceIn(0.7f, 2.2f)
                                            panOffset = Offset(
                                                (panOffset.x + pan.x).coerceIn(-140f, 140f),
                                                (panOffset.y + pan.y).coerceIn(-100f, 100f)
                                            )
                                        }
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height

                                    drawRect(color = Color(0xFFE8F2FF), size = size)

                                    drawLine(Color.White, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = 10.dp.toPx())
                                    drawLine(Color(0xFFDFE3EA), Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = 6.dp.toPx())

                                    drawLine(Color.White, Offset(0f, h * 0.7f), Offset(w, h * 0.7f), strokeWidth = 10.dp.toPx())
                                    drawLine(Color(0xFFDFE3EA), Offset(0f, h * 0.7f), Offset(w, h * 0.7f), strokeWidth = 6.dp.toPx())

                                    drawLine(Color.White, Offset(w * 0.3f, 0f), Offset(w * 0.3f, h), strokeWidth = 10.dp.toPx())
                                    drawLine(Color(0xFFDFE3EA), Offset(w * 0.3f, 0f), Offset(w * 0.3f, h), strokeWidth = 6.dp.toPx())

                                    val path = Path().apply {
                                        moveTo(w * 0.2f, h * 0.7f)
                                        lineTo(w * 0.3f, h * 0.7f)
                                        lineTo(w * 0.3f, h * 0.35f)
                                        lineTo(w * 0.65f, h * 0.35f)
                                        lineTo(w * 0.8f, h * 0.35f)
                                    }
                                    drawPath(path, color = secondaryColor.copy(alpha = 0.25f), style = Stroke(width = 8.dp.toPx()))
                                    drawPath(path, color = secondaryColor, style = Stroke(width = 3.5.dp.toPx()))

                                    val stopX = w * 0.8f
                                    val stopY = h * 0.35f
                                    drawCircle(primaryColor.copy(alpha = 0.18f), radius = 16.dp.toPx(), center = Offset(stopX, stopY))
                                    drawCircle(primaryColor, radius = 7.dp.toPx(), center = Offset(stopX, stopY))
                                    drawCircle(Color.White, radius = 3.dp.toPx(), center = Offset(stopX, stopY))

                                    val busX = w * 0.48f + panOffset.x
                                    val busY = h * 0.35f + panOffset.y
                                    drawCircle(secondaryColor.copy(alpha = 0.25f), radius = 20.dp.toPx(), center = Offset(busX, busY))
                                    drawCircle(secondaryColor, radius = 13.dp.toPx(), center = Offset(busX, busY))
                                    drawCircle(Color.White, radius = 5.dp.toPx(), center = Offset(busX, busY))
                                }

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                    shape = RoundedCornerShape(99.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(MaterialTheme.colorScheme.secondary, CircleShape)
                                        )
                                        Text(
                                            text = if (child.isRunning) stringResource(R.string.simulated_route) else stringResource(R.string.bus_not_running),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IconButton(
                                        onClick = { zoomScale = (zoomScale + 0.2f).coerceAtMost(2.2f) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Zoom in", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(
                                        onClick = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.7f) },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Zoom out", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(
                                        onClick = { zoomScale = 1f; panOffset = Offset.Zero },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                    ) {
                                        Icon(Icons.Default.MyLocation, contentDescription = "Reset map", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(R.string.estimated_arrival),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SafeRideTheme.extendedColors.mutedText
                                    )
                                    val etaText = if (child.isRunning && child.etaMinutes != null) {
                                        stringResource(R.string.eta_minutes_fmt, child.etaMinutes)
                                    } else {
                                        stringResource(R.string.not_available)
                                    }
                                    Text(
                                        text = etaText,
                                        style = MaterialTheme.typography.displayMedium,
                                        color = if (child.isRunning) MaterialTheme.colorScheme.primary else SafeRideTheme.extendedColors.mutedText
                                    )
                                }

                                Button(
                                    onClick = onRefreshEta,
                                    enabled = !isRefreshingEta,
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SafeRideTheme.extendedColors.blueBg,
                                        contentColor = MaterialTheme.colorScheme.secondary
                                    )
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (isRefreshingEta) stringResource(R.string.refreshing) else stringResource(R.string.refresh_eta),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Color(0xFFDFE3EA))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.to_stop_fmt, child.selectedStop),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SafeRideTheme.extendedColors.mutedText
                                )
                                Text(
                                    text = stringResource(R.string.last_updated_fmt, child.lastUpdatedLabel),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SafeRideTheme.extendedColors.mutedText
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(R.string.student_status),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SafeRideTheme.extendedColors.mutedText
                                )
                                Text(
                                    text = child.statusTime,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            val (statusBg, statusFg, statusIcon, statusLabel) = when (child.studentStatus) {
                                StudentStatus.PICKED -> listOf(
                                    SafeRideTheme.extendedColors.successBg,
                                    SafeRideTheme.extendedColors.success,
                                    Icons.Default.CheckCircle,
                                    "Picked"
                                )
                                StudentStatus.DROPPED -> listOf(
                                    SafeRideTheme.extendedColors.warningBg,
                                    SafeRideTheme.extendedColors.warning,
                                    Icons.Default.Home,
                                    "Dropped"
                                )
                                StudentStatus.ABSENT -> listOf(
                                    SafeRideTheme.extendedColors.errorBg,
                                    MaterialTheme.colorScheme.error,
                                    Icons.Default.Warning,
                                    "Absent"
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = statusBg as Color
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = statusIcon as androidx.compose.ui.graphics.vector.ImageVector,
                                        contentDescription = null,
                                        tint = statusFg as Color,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = statusLabel as String,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = statusFg
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}
