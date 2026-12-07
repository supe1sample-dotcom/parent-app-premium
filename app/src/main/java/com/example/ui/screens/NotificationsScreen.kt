package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChildBusInfo
import com.example.data.model.NotificationPrefKey
import com.example.data.model.SafeRideNotification
import com.example.ui.components.SafeRideBackTopBar
import com.example.ui.theme.SafeRideTheme
import kotlinx.coroutines.launch

@Immutable
private data class NotificationToneStyle(
    val background: Color,
    val foreground: Color,
    val icon: ImageVector
)

private const val FILTER_ALL = "all"
private const val FILTER_UNREAD = "unread"

@Composable
fun NotificationsScreen(
    children: List<ChildBusInfo>,
    notifications: List<SafeRideNotification>,
    unreadCount: Int,
    onMarkAllRead: () -> Unit,
    onMarkRead: (String) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAll: () -> Unit,
    onUndoClear: () -> Unit,
    onRestoreSample: () -> Unit,
    onOpenNotification: (String, String) -> Unit,
    onNavigate: (String) -> Unit
) {
    BackHandler { onNavigate("home") }

    var selectedFilter by remember { mutableStateOf(FILTER_ALL) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val extended = SafeRideTheme.extendedColors

    val filteredNotifications = remember(notifications, selectedFilter) {
        when (selectedFilter) {
            FILTER_ALL -> notifications
            FILTER_UNREAD -> notifications.filter { !it.isRead }
            else -> notifications.filter { it.childId == selectedFilter }
        }
    }
    val (todayItems, earlierItems) = remember(filteredNotifications) {
        filteredNotifications.partition { it.time.startsWith("Today") }
    }

    val summaryText = when {
        notifications.isEmpty() -> stringResource(R.string.no_notifications_title)
        unreadCount == 0 -> stringResource(R.string.all_caught_up)
        unreadCount == 1 -> stringResource(R.string.unread_alerts_fmt, unreadCount)
        else -> stringResource(R.string.unread_alerts_plural_fmt, unreadCount)
    }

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
                title = stringResource(R.string.notifications_title),
                subtitle = summaryText,
                backContentDescription = stringResource(R.string.cd_back_home),
                backTestTag = "notif_back_button",
                onBack = { onNavigate("home") },
                trailingContent = {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onMarkAllRead()
                        },
                        enabled = unreadCount > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.headerText.copy(alpha = 0.16f),
                            contentColor = extended.headerText,
                            disabledContainerColor = extended.headerText.copy(alpha = 0.08f),
                            disabledContentColor = extended.headerText.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.mark_all_read),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Button(
                        onClick = {
                            if (notifications.isNotEmpty()) {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onClearAll()
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = context.getString(R.string.notifications_cleared_snackbar),
                                        actionLabel = context.getString(R.string.undo_action),
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        onUndoClear()
                                    }
                                }
                            }
                        },
                        enabled = notifications.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extended.headerText.copy(alpha = 0.16f),
                            contentColor = extended.headerText,
                            disabledContainerColor = extended.headerText.copy(alpha = 0.08f),
                            disabledContentColor = extended.headerText.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("clear_notifications_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.clear_action),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            )

            if (notifications.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = FILTER_ALL) {
                        NotificationFilterChip(
                            label = stringResource(R.string.filter_all),
                            selected = selectedFilter == FILTER_ALL,
                            onClick = { selectedFilter = FILTER_ALL },
                            testTag = "notif_filter_all"
                        )
                    }
                    item(key = FILTER_UNREAD) {
                        NotificationFilterChip(
                            label = stringResource(R.string.filter_unread),
                            selected = selectedFilter == FILTER_UNREAD,
                            onClick = { selectedFilter = FILTER_UNREAD },
                            testTag = "notif_filter_unread"
                        )
                    }
                    items(children, key = { it.id }) { child ->
                        val firstName = remember(child.name) { child.name.substringBefore(" ") }
                        NotificationFilterChip(
                            label = firstName,
                            selected = selectedFilter == child.id,
                            onClick = { selectedFilter = child.id },
                            testTag = "notif_filter_${child.id}"
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (notifications.isNotEmpty()) 4.dp else 16.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (filteredNotifications.isEmpty()) {
                    item(key = "notifications_empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(48.dp),
                                    shape = CircleShape,
                                    color = extended.primaryTint
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsOff,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(R.string.no_notifications_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = stringResource(R.string.no_notifications_tip),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extended.mutedText,
                                    textAlign = TextAlign.Center
                                )
                                if (notifications.isEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Button(
                                        onClick = onRestoreSample,
                                        modifier = Modifier.height(48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = extended.blueBg,
                                            contentColor = MaterialTheme.colorScheme.secondary
                                        )
                                    ) {
                                        Text(
                                            text = stringResource(R.string.load_sample_alerts),
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (todayItems.isNotEmpty()) {
                        item(key = "today_header") {
                            Text(
                                text = stringResource(R.string.today_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = extended.mutedText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        items(todayItems, key = { it.id }) { notif ->
                            SwipeableNotificationCard(
                                notif = notif,
                                onOpen = { onOpenNotification(notif.id, notif.childId) },
                                onMarkRead = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onMarkRead(notif.id)
                                },
                                onDismiss = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDismissNotification(notif.id)
                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val result = snackbarHostState.showSnackbar(
                                            message = context.getString(R.string.notification_dismissed_snackbar),
                                            actionLabel = context.getString(R.string.undo_action),
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            onUndoClear()
                                        }
                                    }
                                }
                            )
                        }
                    }

                    if (earlierItems.isNotEmpty()) {
                        item(key = "earlier_header") {
                            Column {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.earlier_label),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extended.mutedText,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                        items(earlierItems, key = { it.id }) { notif ->
                            SwipeableNotificationCard(
                                notif = notif,
                                onOpen = { onOpenNotification(notif.id, notif.childId) },
                                onMarkRead = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onMarkRead(notif.id)
                                },
                                onDismiss = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDismissNotification(notif.id)
                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        val result = snackbarHostState.showSnackbar(
                                            message = context.getString(R.string.notification_dismissed_snackbar),
                                            actionLabel = context.getString(R.string.undo_action),
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            onUndoClear()
                                        }
                                    }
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
private fun NotificationFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier.testTag(testTag)
    )
}

@Composable
private fun SwipeableNotificationCard(
    notif: SafeRideNotification,
    onOpen: () -> Unit,
    onMarkRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    onMarkRead()
                    false // Keep item visible, just mark read
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    onDismiss()
                    true
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val isMarkRead = dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd ||
                dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd
            val bgColor = if (isMarkRead) extended.successBg else extended.errorBg
            val fgColor = if (isMarkRead) extended.success else MaterialTheme.colorScheme.error
            val icon = if (isMarkRead) Icons.Default.Done else Icons.Default.DeleteOutline
            val label = if (isMarkRead) stringResource(R.string.swipe_mark_read) else stringResource(R.string.swipe_dismiss)

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(16.dp),
                color = bgColor
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = if (isMarkRead) Arrangement.Start else Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = fgColor)
                        Text(text = label, style = MaterialTheme.typography.labelLarge, color = fgColor)
                    }
                }
            }
        }
    ) {
        NotificationCard(notif = notif, onClick = onOpen)
    }
}

@Composable
fun NotificationCard(
    notif: SafeRideNotification,
    onClick: () -> Unit
) {
    val extended = SafeRideTheme.extendedColors
    val toneStyle = when (notif.prefKey) {
        NotificationPrefKey.PICKED -> NotificationToneStyle(extended.successBg, extended.success, Icons.Default.CheckCircle)
        NotificationPrefKey.BUS_NEAR_STOP -> NotificationToneStyle(extended.blueBg, MaterialTheme.colorScheme.secondary, Icons.Default.NearMe)
        NotificationPrefKey.ABSENT -> NotificationToneStyle(extended.errorBg, MaterialTheme.colorScheme.error, Icons.Default.Cancel)
        NotificationPrefKey.BUS_STARTED -> NotificationToneStyle(extended.primaryTint, MaterialTheme.colorScheme.primary, Icons.Default.DirectionsBus)
        NotificationPrefKey.DROPPED -> NotificationToneStyle(extended.warningBg, extended.warning, Icons.Default.Home)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("notification_item_${notif.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(
            width = if (notif.isRead) 1.dp else 1.5.dp,
            color = if (notif.isRead) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.secondary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = toneStyle.background
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = toneStyle.icon,
                        contentDescription = null,
                        tint = toneStyle.foreground,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = extended.primaryTint
                    ) {
                        Text(
                            text = notif.childName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!notif.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(MaterialTheme.colorScheme.secondary, CircleShape)
                            )
                        }
                        Text(
                            text = notif.time,
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.mutedText
                        )
                    }
                }

                Text(
                    text = notif.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = notif.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.mutedText
                )
            }
        }
    }
}
