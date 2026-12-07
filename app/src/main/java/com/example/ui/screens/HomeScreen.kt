package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChildBusInfo
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.SafeRideBottomNav
import com.example.ui.components.StudentStatusBadge
import com.example.ui.components.TripStatusBadge
import com.example.ui.theme.SafeRideTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    unreadCount: Int,
    activeBusCount: Int,
    nextArrivalMinutes: Int?,
    children: List<ChildBusInfo>,
    isRefreshing: Boolean,
    onRefreshAll: () -> Unit,
    onSelectChild: (String) -> Unit,
    onSelectStopClick: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val extended = SafeRideTheme.extendedColors
    val listState = rememberLazyListState()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            SafeRideBottomNav(
                currentRoute = "home",
                onNavigate = onNavigate
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onRefreshAll()
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item(key = "home_header") {
                    HomeHeaderBanner(
                        unreadCount = unreadCount,
                        activeBusCount = activeBusCount,
                        nextArrivalMinutes = nextArrivalMinutes,
                        onOpenNotifications = { onNavigate("notifications") }
                    )
                }

                item(key = "children_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.your_children),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.enrolled_count, children.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.mutedText
                        )
                    }
                }

                if (children.isEmpty()) {
                    item(key = "empty_children") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("home_empty_children"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsBus,
                                    contentDescription = null,
                                    tint = extended.mutedText,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = stringResource(R.string.no_children_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.no_children_tip),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extended.mutedText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(children, key = { it.id }) { child ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ChildCard(
                                child = child,
                                onSelectStopClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectStopClick(child.id)
                                },
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectChild(child.id)
                                    onNavigate("bus_details")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderBanner(
    unreadCount: Int,
    activeBusCount: Int,
    nextArrivalMinutes: Int?,
    onOpenNotifications: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = extended.headerBg,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
            .drawBehind {
                drawCircle(
                    color = extended.headerTint.copy(alpha = 0.18f),
                    radius = 80.dp.toPx(),
                    center = Offset(size.width + 30.dp.toPx(), -10.dp.toPx())
                )
            }
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = extended.headerText.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, extended.headerText.copy(alpha = 0.25f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.parent_initials),
                                style = MaterialTheme.typography.titleSmall,
                                color = extended.headerText
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.brand_header),
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.headerTint,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.parent_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = extended.headerText
                        )
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.headerTint
                        )
                    }
                }

                NotificationBellButton(
                    unreadCount = unreadCount,
                    onClick = onOpenNotifications
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(extended.success, CircleShape)
                    )
                    Text(
                        text = stringResource(R.string.buses_active_count, activeBusCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.headerText
                    )
                }
                val arrivalText = if (nextArrivalMinutes != null) {
                    stringResource(R.string.next_arrival_fmt, nextArrivalMinutes)
                } else {
                    stringResource(R.string.not_available)
                }
                Text(
                    text = arrivalText,
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.headerTint
                )
            }
        }
    }
}

@Composable
fun ChildCard(
    child: ChildBusInfo,
    onSelectStopClick: () -> Unit,
    onClick: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
    val hasStop = !child.selectedStop.isNullOrBlank()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("child_card_${child.id}"),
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
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(extended.primaryTint, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = child.initials,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(
                                    if (child.isRunning) extended.success else MaterialTheme.colorScheme.error,
                                    CircleShape
                                )
                                .align(Alignment.BottomEnd)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = child.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${child.busCode} • ${child.plateNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extended.mutedText
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = extended.blueBg
                ) {
                    Text(
                        text = child.direction.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                    TripStatusBadge(isRunning = child.isRunning)

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when {
                            !hasStop -> {
                                Surface(
                                    onClick = onSelectStopClick,
                                    modifier = Modifier.testTag("select_stop_cta_${child.id}"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = extended.warningBg
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = extended.warning,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.select_your_stop),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extended.warning
                                        )
                                    }
                                }
                            }
                            child.isRunning && child.etaMinutes != null -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        text = stringResource(R.string.eta_minutes_fmt, child.etaMinutes),
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontSize = 19.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = stringResource(R.string.not_available),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extended.mutedText
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = extended.mutedText
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StudentStatusBadge(
                        status = child.studentStatus,
                        clockTime = child.statusClockTime
                    )
                }
            }
        }
    }
}
