package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChildBusInfo
import com.example.data.model.ChildNotificationPrefs
import com.example.data.model.NotificationPrefKey
import com.example.data.model.SafeRideSampleData
import com.example.ui.components.ChildSelectorChips
import com.example.ui.components.SafeRideBackTopBar
import com.example.ui.theme.SafeRideTheme
import kotlinx.coroutines.launch

@Immutable
private data class NotificationToggleItemSpec(
    val key: NotificationPrefKey,
    val icon: ImageVector
)

private val NotificationToggleItemSpecs = listOf(
    NotificationToggleItemSpec(NotificationPrefKey.BUS_STARTED, Icons.Default.DirectionsBus),
    NotificationToggleItemSpec(NotificationPrefKey.BUS_NEAR_STOP, Icons.Default.NearMe),
    NotificationToggleItemSpec(NotificationPrefKey.PICKED, Icons.Default.CheckCircle),
    NotificationToggleItemSpec(NotificationPrefKey.DROPPED, Icons.Default.Home),
    NotificationToggleItemSpec(NotificationPrefKey.ABSENT, Icons.Default.Cancel)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    children: List<ChildBusInfo>,
    childPrefsMap: Map<String, ChildNotificationPrefs>,
    onTogglePref: (String, NotificationPrefKey) -> Unit,
    onIntervalChange: (String, Int) -> Unit,
    onNavigate: (String) -> Unit
) {
    BackHandler { onNavigate("settings") }

    var activeChildId by remember(children) {
        mutableStateOf(children.firstOrNull()?.id ?: "rahul")
    }
    var intervalExpanded by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val extended = SafeRideTheme.extendedColors
    val listState = rememberLazyListState()

    val currentChildPrefs = childPrefsMap[activeChildId] ?: ChildNotificationPrefs()
    val nearStopEnabled = currentChildPrefs.busNearStop
    val intervalSectionAlpha by animateFloatAsState(
        targetValue = if (nearStopEnabled) 1f else 0.45f,
        label = "notif_settings_interval_alpha"
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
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
                title = stringResource(R.string.notification_settings),
                subtitle = stringResource(R.string.notification_settings_desc),
                backContentDescription = stringResource(R.string.cd_back_settings),
                backTestTag = "notif_settings_back_button",
                onBack = { onNavigate("settings") }
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (children.isNotEmpty()) {
                    item(key = "notif_child_selector") {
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
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.select_child),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.mutedText
                                )
                                ChildSelectorChips(
                                    children = children,
                                    selectedChildId = activeChildId,
                                    onSelectChild = { id ->
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activeChildId = id
                                    },
                                    chipTagPrefix = "notif_settings_child_chip"
                                )
                            }
                        }
                    }
                }

                item(key = "notif_toggles_card") {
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
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            NotificationToggleItemSpecs.forEach { spec ->
                                val checked = currentChildPrefs.isEnabled(spec.key)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(36.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surface
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = spec.icon,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = spec.key.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Switch(
                                        checked = checked,
                                        onCheckedChange = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTogglePref(activeChildId, spec.key)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                            checkedTrackColor = MaterialTheme.colorScheme.secondary
                                        ),
                                        modifier = Modifier.testTag("switch_${spec.key.label}")
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .alpha(intervalSectionAlpha),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(MaterialTheme.colorScheme.outline)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.bus_near_stop_interval),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                ExposedDropdownMenuBox(
                                    expanded = intervalExpanded && nearStopEnabled,
                                    onExpandedChange = {
                                        if (nearStopEnabled) {
                                            intervalExpanded = !intervalExpanded
                                        }
                                    }
                                ) {
                                    OutlinedTextField(
                                        value = stringResource(R.string.minutes_fmt, currentChildPrefs.nearStopIntervalMinutes),
                                        onValueChange = {},
                                        readOnly = true,
                                        enabled = nearStopEnabled,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = intervalExpanded && nearStopEnabled
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                            .testTag("interval_dropdown"),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    ExposedDropdownMenu(
                                        expanded = intervalExpanded && nearStopEnabled,
                                        onDismissRequest = { intervalExpanded = false }
                                    ) {
                                        SafeRideSampleData.intervalOptions.forEach { minutes ->
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.minutes_fmt, minutes)) },
                                                onClick = {
                                                    intervalExpanded = false
                                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onIntervalChange(activeChildId, minutes)
                                                    coroutineScope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            context.getString(R.string.interval_snackbar_fmt, minutes)
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                if (!nearStopEnabled) {
                                    Text(
                                        text = stringResource(R.string.near_stop_disabled_hint),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extended.mutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
