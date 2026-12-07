package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttendanceRecord
import com.example.data.model.ChildBusInfo
import com.example.ui.components.AttendanceSkeletonList
import com.example.ui.components.ChildSelectorChips
import com.example.ui.components.SafeRideBottomNav
import com.example.ui.components.SafeRideBrandHeader
import com.example.ui.theme.SafeRideTheme

private enum class AttendanceFilter(val labelRes: Int) {
    ALL(R.string.filter_all),
    PRESENT(R.string.filter_present),
    ABSENT(R.string.filter_absent)
}

@Composable
fun AttendanceScreen(
    children: List<ChildBusInfo>,
    currentAttendanceChildId: String,
    attendanceRecords: List<AttendanceRecord>,
    isAttendanceLoading: Boolean,
    unreadCount: Int,
    onSelectChild: (String) -> Unit,
    onNavigate: (String) -> Unit
) {
    BackHandler { onNavigate("home") }

    var selectedFilter by remember { mutableStateOf(AttendanceFilter.ALL) }
    val haptics = LocalHapticFeedback.current
    val extended = SafeRideTheme.extendedColors
    val listState = rememberLazyListState()

    val filteredRecords = remember(attendanceRecords, selectedFilter) {
        when (selectedFilter) {
            AttendanceFilter.ALL -> attendanceRecords
            AttendanceFilter.PRESENT -> attendanceRecords.filter { !it.isAbsent }
            AttendanceFilter.ABSENT -> attendanceRecords.filter { it.isAbsent }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            SafeRideBottomNav(
                currentRoute = "attendance",
                onNavigate = onNavigate
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "attendance_header") {
                SafeRideBrandHeader(
                    title = stringResource(R.string.attendance_history),
                    subtitle = stringResource(R.string.attendance_subtitle),
                    unreadCount = unreadCount,
                    onOpenNotifications = { onNavigate("notifications") }
                )
            }

            item(key = "attendance_child_selector") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.select_child),
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.mutedText
                            )

                            ChildSelectorChips(
                                children = children,
                                selectedChildId = currentAttendanceChildId,
                                onSelectChild = { id ->
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectChild(id)
                                },
                                chipTagPrefix = "attendance_child_chip"
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.recent_records),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AttendanceFilter.entries.forEach { filter ->
                            val selected = selectedFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedFilter = filter
                                },
                                label = {
                                    Text(
                                        text = stringResource(filter.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("attendance_filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (isAttendanceLoading) {
                item(key = "attendance_loading") {
                    AttendanceSkeletonList()
                }
            } else if (filteredRecords.isEmpty()) {
                item(key = "attendance_empty") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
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
                                imageVector = Icons.Default.EventBusy,
                                contentDescription = null,
                                tint = extended.mutedText,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = stringResource(R.string.no_attendance_records),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.no_attendance_tip),
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.mutedText
                            )
                        }
                    }
                }
            } else {
                items(filteredRecords, key = { it.date }) { record ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        AttendanceRecordCard(record = record)
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceRecordCard(record: AttendanceRecord) {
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
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = record.date,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = record.day,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.mutedText
                )
            }

            if (record.isAbsent) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = extended.errorBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.absent_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = extended.successBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = extended.success,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = record.pickedTime ?: "--",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(32.dp)
                            .background(MaterialTheme.colorScheme.outline)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = extended.warningBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Home,
                                    contentDescription = null,
                                    tint = extended.warning,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = record.droppedTime ?: "--",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
