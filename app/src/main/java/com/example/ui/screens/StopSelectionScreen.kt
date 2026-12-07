package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BusStopMarker
import com.example.data.model.SafeRideSampleData
import com.example.ui.components.MapZoomControls
import com.example.ui.components.SafeRideBackTopBar
import com.example.ui.theme.SafeRideTheme
import kotlin.math.roundToInt

@Composable
fun StopSelectionScreen(
    currentSelectedStop: String?,
    onSaveStop: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    BackHandler { onNavigate("bus_details") }

    var selectedStop by remember(currentSelectedStop) { mutableStateOf(currentSelectedStop.orEmpty()) }
    val canSave = selectedStop.isNotEmpty() && selectedStop != currentSelectedStop.orEmpty()
    var isListMode by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val haptics = LocalHapticFeedback.current
    val extended = SafeRideTheme.extendedColors
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val roadOutline = MaterialTheme.colorScheme.outline
    val mapBg = extended.mapBackground

    val selectedStopMarker = remember(selectedStop) {
        SafeRideSampleData.busStops.find { it.name == selectedStop }
    }
    val filteredStops = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) SafeRideSampleData.busStops
        else SafeRideSampleData.busStops.filter { it.name.contains(q, ignoreCase = true) }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                SafeRideBackTopBar(
                    title = stringResource(R.string.select_bus_stop),
                    subtitle = stringResource(R.string.select_bus_stop_hint),
                    backContentDescription = stringResource(R.string.cd_back_bus_details),
                    backTestTag = "stop_back_button",
                    onBack = { onNavigate("bus_details") },
                    trailingContent = {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extended.headerText.copy(alpha = 0.16f)
                        ) {
                            Row(modifier = Modifier.padding(2.dp)) {
                                ViewModePill(
                                    label = stringResource(R.string.map_view),
                                    icon = Icons.Default.Map,
                                    selected = !isListMode,
                                    onClick = { isListMode = false },
                                    testTag = "stop_mode_map"
                                )
                                ViewModePill(
                                    label = stringResource(R.string.list_view),
                                    icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                                    selected = isListMode,
                                    onClick = { isListMode = true },
                                    testTag = "stop_mode_list"
                                )
                            }
                        }
                    }
                )

                if (isListMode) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(R.string.search_stops_hint)) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = null)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("stop_search_input")
                        )

                        if (filteredStops.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.no_matching_stops),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.mutedText
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(bottom = 180.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filteredStops, key = { it.name }) { stop ->
                                    StopListCard(
                                        stop = stop,
                                        isSelected = selectedStop == stop.name,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedStop = stop.name
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .background(mapBg)
                            .clipToBounds()
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    zoomScale = (zoomScale * zoom).coerceIn(0.75f, 2.2f)
                                    panOffset = Offset(
                                        (panOffset.x + pan.x).coerceIn(-160f, 160f),
                                        (panOffset.y + pan.y).coerceIn(-160f, 160f)
                                    )
                                }
                            }
                    ) {
                        val density = LocalDensity.current
                        val mapWidthPx = with(density) { maxWidth.toPx() }
                        val mapHeightPx = with(density) { maxHeight.toPx() }
                        val pivotX = mapWidthPx / 2f
                        val pivotY = mapHeightPx / 2f

                        fun selectAndCenterStop(stop: BusStopMarker) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedStop = stop.name
                            val targetX = ((0.5f - stop.mapX) * mapWidthPx * zoomScale).coerceIn(-140f, 140f)
                            val targetY = ((0.4f - stop.mapY) * mapHeightPx * zoomScale).coerceIn(-140f, 140f)
                            panOffset = Offset(targetX, targetY)
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            drawRect(color = mapBg, size = size)

                            withTransform({
                                translate(left = panOffset.x, top = panOffset.y)
                                scale(scaleX = zoomScale, scaleY = zoomScale, pivot = center)
                            }) {
                                drawLine(roadOutline, Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 8.dp.toPx())
                                drawLine(roadOutline, Offset(0f, h * 0.54f), Offset(w, h * 0.54f), strokeWidth = 8.dp.toPx())
                                drawLine(roadOutline, Offset(0f, h * 0.8f), Offset(w, h * 0.8f), strokeWidth = 8.dp.toPx())
                                drawLine(roadOutline, Offset(w * 0.48f, 0f), Offset(w * 0.48f, h), strokeWidth = 8.dp.toPx())

                                SafeRideSampleData.busStops.forEach { stop ->
                                    val isChosen = stop.name == selectedStop
                                    val centerOffset = Offset(stop.mapX * w, stop.mapY * h)

                                    drawCircle(
                                        color = primaryColor.copy(alpha = 0.14f),
                                        radius = if (isChosen) 22.dp.toPx() else 18.dp.toPx(),
                                        center = centerOffset
                                    )
                                    drawCircle(
                                        color = if (isChosen) secondaryColor else Color.White,
                                        radius = 9.dp.toPx(),
                                        center = centerOffset
                                    )
                                    drawCircle(
                                        color = primaryColor,
                                        radius = 9.dp.toPx(),
                                        center = centerOffset,
                                        style = Stroke(width = 3.dp.toPx())
                                    )
                                }
                            }
                        }

                        val pinTouchHalfPx = with(density) { 24.dp.toPx() }
                        val chipOffsetY = with(density) { 14.dp.toPx() }
                        val approxHalfWidth = with(density) { 54.dp.toPx() }

                        SafeRideSampleData.busStops.forEach { stop ->
                            val baseX = stop.mapX * mapWidthPx
                            val baseY = stop.mapY * mapHeightPx
                            val transformedX = pivotX + (baseX - pivotX) * zoomScale + panOffset.x
                            val transformedY = pivotY + (baseY - pivotY) * zoomScale + panOffset.y
                            val pinContentDesc = stringResource(R.string.cd_select_stop_pin, stop.name)

                            Box(
                                modifier = Modifier
                                    .offset {
                                        IntOffset(
                                            x = (transformedX - pinTouchHalfPx).roundToInt(),
                                            y = (transformedY - pinTouchHalfPx).roundToInt()
                                        )
                                    }
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .semantics { contentDescription = pinContentDesc }
                                    .clickable(
                                        interactionSource = remember(stop.name) { MutableInteractionSource() },
                                        indication = null,
                                        role = Role.Button,
                                        onClick = { selectAndCenterStop(stop) }
                                    )
                                    .testTag("stop_pin_${stop.name}")
                            )

                            StopButton(
                                name = stop.name,
                                isSelected = selectedStop == stop.name,
                                onClick = { selectAndCenterStop(stop) },
                                modifier = Modifier.offset {
                                    IntOffset(
                                        x = (transformedX - approxHalfWidth).roundToInt(),
                                        y = (transformedY + chipOffsetY).roundToInt()
                                    )
                                }
                            )
                        }

                        MapZoomControls(
                            onZoomIn = { zoomScale = (zoomScale + 0.2f).coerceAtMost(2.2f) },
                            onZoomOut = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.75f) },
                            onReset = {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.align(Alignment.BottomCenter),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 4.dp)
                            .background(extended.outlineStrong, RoundedCornerShape(99.dp))
                            .align(Alignment.CenterHorizontally)
                    )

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
                                text = stringResource(R.string.selected_stop),
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.mutedText
                            )
                            Text(
                                text = if (selectedStop.isNotEmpty()) selectedStop else stringResource(R.string.no_stop_selected_yet),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selectedStop.isNotEmpty()) MaterialTheme.colorScheme.onSurface else extended.mutedText
                            )
                            val marker = selectedStopMarker
                            if (marker != null && marker.scheduledTime.isNotEmpty()) {
                                Text(
                                    text = "${stringResource(R.string.scheduled_stop_time_fmt, marker.scheduledTime)} • ${stringResource(R.string.eta_label)}: ${stringResource(R.string.eta_minutes_fmt, marker.baseEtaMinutes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (selectedStop.isNotEmpty() && !canSave) {
                                Text(
                                    text = stringResource(R.string.select_new_stop_hint),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extended.mutedText
                                )
                            }
                        }

                        if (selectedStop.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = extended.blueBg
                            ) {
                                Text(
                                    text = stringResource(R.string.one_selected),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (canSave) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSaveStop(selectedStop)
                            }
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_stop_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surface,
                            disabledContentColor = extended.mutedText
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.save_stop),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val extended = SafeRideTheme.extendedColors
    Surface(
        modifier = Modifier
            .height(36.dp)
            .testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = if (selected) extended.surfaceCard else Color.Transparent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else extended.headerText,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else extended.headerText
            )
        }
    }
}

@Composable
private fun StopListCard(
    stop: BusStopMarker,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("stop_list_item_${stop.name}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = if (isSelected) extended.blueBg else MaterialTheme.colorScheme.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.secondary else extended.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stop.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (stop.scheduledTime.isNotEmpty()) {
                        Text(
                            text = "${stringResource(R.string.scheduled_stop_time_fmt, stop.scheduledTime)} • ${stringResource(R.string.eta_label)}: ${stringResource(R.string.eta_minutes_fmt, stop.baseEtaMinutes)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.mutedText
                        )
                    }
                }
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun StopButton(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("stop_chip_$name"),
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 2.dp,
        onClick = onClick
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
