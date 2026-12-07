package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.SafeRideSampleData
import com.example.ui.theme.SafeRideTheme

@Composable
fun StopSelectionScreen(
    childName: String,
    currentSelectedStop: String,
    onSaveStop: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    var selectedStop by remember { mutableStateOf(currentSelectedStop) }
    var zoomScale by remember { mutableStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onNavigate("bus_details") },
                            modifier = Modifier
                                .size(48.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                .testTag("stop_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_bus_details),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.select_bus_stop),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = stringResource(R.string.select_bus_stop_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = SafeRideTheme.extendedColors.primaryTint
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(SafeRideTheme.extendedColors.primaryTint)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                zoomScale = (zoomScale * zoom).coerceIn(0.75f, 2.2f)
                                panOffset = Offset(
                                    (panOffset.x + pan.x).coerceIn(-140f, 140f),
                                    (panOffset.y + pan.y).coerceIn(-140f, 140f)
                                )
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        drawRect(color = Color(0xFFE8F2FF), size = size)

                        drawLine(Color(0xFFDFE3EA), Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 8.dp.toPx())
                        drawLine(Color(0xFFDFE3EA), Offset(0f, h * 0.54f), Offset(w, h * 0.54f), strokeWidth = 8.dp.toPx())
                        drawLine(Color(0xFFDFE3EA), Offset(0f, h * 0.8f), Offset(w, h * 0.8f), strokeWidth = 8.dp.toPx())
                        drawLine(Color(0xFFDFE3EA), Offset(w * 0.48f, 0f), Offset(w * 0.48f, h), strokeWidth = 8.dp.toPx())

                        SafeRideSampleData.busStops.forEach { stop ->
                            val isChosen = stop.name == selectedStop
                            val cx = stop.mapX * w + panOffset.x
                            val cy = stop.mapY * h + panOffset.y

                            drawCircle(
                                color = primaryColor.copy(alpha = 0.14f),
                                radius = 18.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = if (isChosen) secondaryColor else Color.White,
                                radius = 9.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = primaryColor,
                                radius = 9.dp.toPx(),
                                center = Offset(cx, cy),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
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
                            onClick = { zoomScale = (zoomScale - 0.2f).coerceAtLeast(0.75f) },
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

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StopButton("City Garden", selectedStop == "City Garden") { selectedStop = "City Garden" }
                            StopButton("Central Park", selectedStop == "Central Park") { selectedStop = "Central Park" }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            StopButton("Green Avenue", selectedStop == "Green Avenue") { selectedStop = "Green Avenue" }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StopButton("Oakwood Circle", selectedStop == "Oakwood Circle") { selectedStop = "Oakwood Circle" }
                            StopButton("Sunrise Plaza", selectedStop == "Sunrise Plaza") { selectedStop = "Sunrise Plaza" }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            StopButton("Maple Gate", selectedStop == "Maple Gate") { selectedStop = "Maple Gate" }
                        }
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
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 4.dp)
                            .background(SafeRideTheme.extendedColors.outlineStrong, RoundedCornerShape(99.dp))
                            .align(Alignment.CenterHorizontally)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.selected_stop),
                                style = MaterialTheme.typography.labelMedium,
                                color = SafeRideTheme.extendedColors.mutedText
                            )
                            Text(
                                text = if (selectedStop.isNotEmpty()) selectedStop else stringResource(R.string.no_stop_selected_yet),
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selectedStop.isNotEmpty()) MaterialTheme.colorScheme.onSurface else SafeRideTheme.extendedColors.mutedText
                            )
                        }

                        if (selectedStop.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = SafeRideTheme.extendedColors.blueBg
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
                        onClick = { if (selectedStop.isNotEmpty()) onSaveStop(selectedStop) },
                        enabled = selectedStop.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_stop_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.surface,
                            disabledContentColor = SafeRideTheme.extendedColors.mutedText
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
fun StopButton(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .testTag("stop_chip_$name"),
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
