package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.BusSimulationState
import com.example.data.model.ChildBusInfo
import com.example.ui.components.ChildSelectorChips
import com.example.ui.components.EtaSkeletonBlock
import com.example.ui.components.MapZoomControls
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.SafeRideBackTopBar
import com.example.ui.components.SafeRideBottomNav
import com.example.ui.components.StudentStatusBadge
import com.example.ui.components.TripStatusBadge
import com.example.ui.theme.SafeRideTheme
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@Composable
fun BusDetailsScreen(
    children: List<ChildBusInfo>,
    child: ChildBusInfo,
    simulationPositions: StateFlow<Map<String, BusSimulationState>>,
    unreadCount: Int,
    isRefreshingEta: Boolean,
    isSimulationPaused: Boolean,
    lastSavedStopName: String?,
    onConsumeSavedStopFeedback: () -> Unit,
    onSelectChild: (String) -> Unit,
    onRefreshEta: () -> Unit,
    onToggleSimulationPaused: () -> Unit,
    onNavigate: (String) -> Unit
) {
    BackHandler { onNavigate("home") }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    LaunchedEffect(lastSavedStopName) {
        if (lastSavedStopName != null) {
            snackbarHostState.showSnackbar(
                context.getString(R.string.stop_updated_snackbar, lastSavedStopName)
            )
            onConsumeSavedStopFeedback()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            SafeRideBottomNav(
                currentRoute = "bus_details",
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
            SafeRideBackTopBar(
                title = child.name,
                subtitle = "${child.busCode} • ${child.plateNumber}",
                backContentDescription = stringResource(R.string.cd_back_home),
                backTestTag = "back_button",
                onBack = { onNavigate("home") },
                trailingContent = {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = SafeRideTheme.extendedColors.blueBg
                    ) {
                        Text(
                            text = child.direction.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    NotificationBellButton(
                        unreadCount = unreadCount,
                        onClick = { onNavigate("notifications") },
                        testTag = "bus_details_notification_button"
                    )
                }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (children.size > 1) {
                    item(key = "quick_child_switcher") {
                        ChildSelectorChips(
                            children = children,
                            selectedChildId = child.id,
                            onSelectChild = { id ->
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectChild(id)
                            },
                            chipTagPrefix = "bus_details_child_chip"
                        )
                    }
                }

                item(key = "stop_selector_card") {
                    StopSelectorCard(
                        selectedStop = child.selectedStop,
                        onOpenStopSelection = { onNavigate("stop_selection") }
                    )
                }

                item(key = "route_map_card") {
                    LiveRouteMapCard(
                        child = child,
                        simulationPositions = simulationPositions,
                        isSimulationPaused = isSimulationPaused,
                        onToggleSimulationPaused = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggleSimulationPaused()
                        }
                    )
                }

                item(key = "eta_card") {
                    EstimatedArrivalCard(
                        child = child,
                        isRefreshingEta = isRefreshingEta,
                        onRefreshEta = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onRefreshEta()
                        }
                    )
                }

                item(key = "student_status_card") {
                    StudentStatusCard(child = child)
                }

                item(key = "bus_trip_card") {
                    BusTripSummaryCard(
                        child = child,
                        onCallConductor = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val phone = child.conductorPhone
                            if (phone.isNullOrBlank()) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        context.getString(R.string.call_conductor_missing_api)
                                    )
                                }
                            } else {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                                    )
                                } catch (_: ActivityNotFoundException) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(phone)
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BusTripSummaryCard(
    child: ChildBusInfo,
    onCallConductor: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.trip_status_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.mutedText
                    )
                    TripStatusBadge(isRunning = child.isRunning)
                }

                Text(
                    text = child.routeTime,
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.mutedText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = child.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.conductor_fmt, child.conductorName),
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.mutedText
                    )
                }

                FilledTonalButton(
                    onClick = onCallConductor,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("call_conductor_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = extended.blueBg,
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.call_action),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun StopSelectorCard(
    selectedStop: String?,
    onOpenStopSelection: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
    val hasStop = !selectedStop.isNullOrBlank()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenStopSelection)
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
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasStop) extended.blueBg else extended.warningBg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = if (hasStop) MaterialTheme.colorScheme.secondary else extended.warning,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.selected_stop),
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.mutedText
                    )
                    Text(
                        text = selectedStop ?: stringResource(R.string.select_your_stop),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (hasStop) MaterialTheme.colorScheme.onSurface else extended.warning
                    )
                    if (!hasStop) {
                        Text(
                            text = stringResource(R.string.select_stop_for_eta_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.mutedText
                        )
                    }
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
                        text = if (hasStop) stringResource(R.string.change_action) else stringResource(R.string.select_a_stop),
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

private fun routePosition(progress: Float, w: Float, h: Float): Offset {
    val p = progress.coerceIn(0f, 1f)
    return when {
        p < 0.14f -> {
            val t = p / 0.14f
            Offset(w * (0.2f + 0.1f * t), h * 0.7f)
        }
        p < 0.45f -> {
            val t = (p - 0.14f) / 0.31f
            Offset(w * 0.3f, h * (0.7f - 0.35f * t))
        }
        else -> {
            val t = (p - 0.45f) / 0.55f
            Offset(w * (0.3f + 0.5f * t), h * 0.35f)
        }
    }
}

@Composable
private fun LiveRouteMapCard(
    child: ChildBusInfo,
    simulationPositions: StateFlow<Map<String, BusSimulationState>>,
    isSimulationPaused: Boolean,
    onToggleSimulationPaused: () -> Unit
) {
    val allPositions by simulationPositions.collectAsStateWithLifecycle()
    val simState = allPositions[child.id] ?: BusSimulationState(child.routeProgress, child.headingDegrees)

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val extended = SafeRideTheme.extendedColors
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val roadOutline = MaterialTheme.colorScheme.outline
    val roadBase = if (extended.isDark) Color(0xFF223347) else Color.White
    val mapBg = extended.mapBackground
    val routePath = remember { Path() }
    val arrowPath = remember { Path() }

    val isLive = child.isRunning && !isSimulationPaused
    val pulseProgress = if (isLive) {
        val transition = rememberInfiniteTransition(label = "bus_pulse")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bus_pulse_progress"
        ).value
    } else {
        0f
    }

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
                        tint = secondaryColor,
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
                    color = extended.mutedText
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(288.dp)
                    .background(mapBg)
                    .clipToBounds()
                    .pointerInput(Unit) {
                        // Allow single-finger vertical scroll through to LazyColumn unless zoomed in or multi-touching
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val event = awaitPointerEvent()
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount >= 2 || zoomScale > 1.01f) {
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()
                                    if (zoomChange != 1f || panChange != Offset.Zero) {
                                        zoomScale = (zoomScale * zoomChange).coerceIn(0.7f, 2.2f)
                                        panOffset = Offset(
                                            (panOffset.x + panChange.x).coerceIn(-140f, 140f),
                                            (panOffset.y + panChange.y).coerceIn(-100f, 100f)
                                        )
                                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    drawRect(color = mapBg, size = size)

                    withTransform({
                        translate(left = panOffset.x, top = panOffset.y)
                        scale(scaleX = zoomScale, scaleY = zoomScale, pivot = center)
                    }) {
                        drawLine(roadBase, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = 10.dp.toPx())
                        drawLine(roadOutline, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), strokeWidth = 6.dp.toPx())

                        drawLine(roadBase, Offset(0f, h * 0.7f), Offset(w, h * 0.7f), strokeWidth = 10.dp.toPx())
                        drawLine(roadOutline, Offset(0f, h * 0.7f), Offset(w, h * 0.7f), strokeWidth = 6.dp.toPx())

                        drawLine(roadBase, Offset(w * 0.3f, 0f), Offset(w * 0.3f, h), strokeWidth = 10.dp.toPx())
                        drawLine(roadOutline, Offset(w * 0.3f, 0f), Offset(w * 0.3f, h), strokeWidth = 6.dp.toPx())

                        val routeTint = if (child.isRunning) secondaryColor else extended.mutedText
                        routePath.reset()
                        routePath.moveTo(w * 0.2f, h * 0.7f)
                        routePath.lineTo(w * 0.3f, h * 0.7f)
                        routePath.lineTo(w * 0.3f, h * 0.35f)
                        routePath.lineTo(w * 0.8f, h * 0.35f)
                        drawPath(routePath, color = routeTint.copy(alpha = 0.25f), style = Stroke(width = 8.dp.toPx()))
                        drawPath(routePath, color = routeTint, style = Stroke(width = 3.5.dp.toPx()))

                        if (!child.selectedStop.isNullOrBlank()) {
                            val stopCenter = Offset(w * 0.8f, h * 0.35f)
                            drawCircle(primaryColor.copy(alpha = 0.18f), radius = 16.dp.toPx(), center = stopCenter)
                            drawCircle(primaryColor, radius = 7.dp.toPx(), center = stopCenter)
                            drawCircle(Color.White, radius = 3.dp.toPx(), center = stopCenter)
                        }

                        val busCenter = routePosition(simState.progress, w, h)
                        val markerColor = if (child.isRunning) secondaryColor else extended.mutedText
                        if (isLive) {
                            val haloRadius = (16f + 18f * pulseProgress).dp.toPx()
                            val haloAlpha = (1f - pulseProgress) * 0.32f
                            drawCircle(secondaryColor.copy(alpha = haloAlpha), radius = haloRadius, center = busCenter)
                        }
                        drawCircle(markerColor.copy(alpha = 0.25f), radius = 20.dp.toPx(), center = busCenter)
                        drawCircle(markerColor, radius = 14.dp.toPx(), center = busCenter)

                        // Directional pointer rotated along the bus heading
                        val r = 6.5.dp.toPx()
                        withTransform({
                            rotate(degrees = simState.headingDegrees, pivot = busCenter)
                        }) {
                            arrowPath.reset()
                            arrowPath.moveTo(busCenter.x + r, busCenter.y)
                            arrowPath.lineTo(busCenter.x - r * 0.7f, busCenter.y - r * 0.7f)
                            arrowPath.lineTo(busCenter.x - r * 0.35f, busCenter.y)
                            arrowPath.lineTo(busCenter.x - r * 0.7f, busCenter.y + r * 0.7f)
                            arrowPath.close()
                            drawPath(arrowPath, color = Color.White)
                        }
                    }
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
                                .background(
                                    when {
                                        !child.isRunning -> MaterialTheme.colorScheme.error
                                        isSimulationPaused -> extended.warning
                                        else -> secondaryColor
                                    },
                                    CircleShape
                                )
                        )
                        Text(
                            text = when {
                                !child.isRunning -> stringResource(R.string.last_known_location)
                                isSimulationPaused -> stringResource(R.string.simulation_paused)
                                else -> stringResource(R.string.simulated_route)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (child.isRunning) {
                    Surface(
                        onClick = onToggleSimulationPaused,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .height(36.dp)
                            .testTag("simulation_toggle_button"),
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSimulationPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = stringResource(
                                    if (isSimulationPaused) R.string.resume_simulation else R.string.pause_simulation
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                MapZoomControls(
                    onZoomIn = { zoomScale = (zoomScale + 0.2f).coerceAtMost(2.2f) },
                    onZoomOut = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.7f) },
                    onReset = {
                        zoomScale = 1f
                        panOffset = Offset.Zero
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun EstimatedArrivalCard(
    child: ChildBusInfo,
    isRefreshingEta: Boolean,
    onRefreshEta: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
    val hasStop = !child.selectedStop.isNullOrBlank()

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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.estimated_arrival),
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.mutedText
                    )
                    when {
                        !hasStop -> {
                            Text(
                                text = stringResource(R.string.select_your_stop),
                                style = MaterialTheme.typography.titleLarge,
                                color = extended.warning
                            )
                            Text(
                                text = stringResource(R.string.select_stop_for_eta_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.mutedText
                            )
                        }
                        isRefreshingEta -> {
                            EtaSkeletonBlock()
                        }
                        child.isRunning && child.etaMinutes != null -> {
                            Text(
                                text = stringResource(R.string.eta_minutes_fmt, child.etaMinutes),
                                style = MaterialTheme.typography.displayMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (child.secondaryEtaMinutes != null) {
                                Text(
                                    text = stringResource(R.string.secondary_eta_fmt, child.secondaryEtaMinutes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = stringResource(R.string.not_available),
                                style = MaterialTheme.typography.displayMedium,
                                color = extended.mutedText
                            )
                        }
                    }
                }

                Button(
                    onClick = onRefreshEta,
                    enabled = !isRefreshingEta && hasStop,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("refresh_eta_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extended.blueBg,
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isRefreshingEta) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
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
                    .background(MaterialTheme.colorScheme.outline)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.to_stop_fmt,
                        child.selectedStop ?: stringResource(R.string.select_your_stop)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.mutedText
                )
                Text(
                    text = stringResource(R.string.last_updated_fmt, child.lastUpdatedLabel),
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.mutedText
                )
            }
        }
    }
}

@Composable
private fun StudentStatusCard(child: ChildBusInfo) {
    val extended = SafeRideTheme.extendedColors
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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.student_status),
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.mutedText
                )
                Text(
                    text = child.statusTime,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            StudentStatusBadge(
                status = child.studentStatus,
                clockTime = child.statusClockTime
            )
        }
    }
}
