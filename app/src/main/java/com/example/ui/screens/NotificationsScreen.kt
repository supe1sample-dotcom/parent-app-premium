package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BusAlert
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.NotificationsOff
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.NotificationPrefKey
import com.example.data.model.SafeRideNotification
import com.example.ui.theme.SafeRideTheme

@Composable
fun NotificationsScreen(
    notifications: List<SafeRideNotification>,
    unreadCount: Int,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onRestoreSample: () -> Unit,
    onOpenNotification: (String, String) -> Unit,
    onNavigate: (String) -> Unit
) {
    val todayItems = notifications.filter { it.time.startsWith("Today") }
    val earlierItems = notifications.filter { !it.time.startsWith("Today") }

    Scaffold(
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
                                .testTag("notif_back_button")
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
                                text = stringResource(R.string.notifications_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            val summaryText = if (notifications.isEmpty()) {
                                stringResource(R.string.no_notifications_title)
                            } else if (unreadCount == 0) {
                                stringResource(R.string.all_caught_up)
                            } else {
                                "$unreadCount unread alert${if (unreadCount > 1) "s" else ""}"
                            }
                            Text(
                                text = summaryText,
                                style = MaterialTheme.typography.bodySmall,
                                color = SafeRideTheme.extendedColors.primaryTint
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onMarkAllRead,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f), contentColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier.height(40.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = stringResource(R.string.mark_all_read), style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = onClearAll,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f), contentColor = MaterialTheme.colorScheme.onPrimary),
                            modifier = Modifier.height(40.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = stringResource(R.string.clear_action), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (notifications.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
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
                                    color = SafeRideTheme.extendedColors.primaryTint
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
                                    color = SafeRideTheme.extendedColors.mutedText,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = onRestoreSample,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SafeRideTheme.extendedColors.blueBg,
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
                } else {
                    if (todayItems.isNotEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.today_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = SafeRideTheme.extendedColors.mutedText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        items(todayItems, key = { it.id }) { notif ->
                            NotificationCard(notif = notif, onClick = { onOpenNotification(notif.id, notif.childId) })
                        }
                    }

                    if (earlierItems.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.earlier_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = SafeRideTheme.extendedColors.mutedText,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                        items(earlierItems, key = { it.id }) { notif ->
                            NotificationCard(notif = notif, onClick = { onOpenNotification(notif.id, notif.childId) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationCard(
    notif: SafeRideNotification,
    onClick: () -> Unit
) {
    val successBg = SafeRideTheme.extendedColors.successBg
    val success = SafeRideTheme.extendedColors.success
    val blueBg = SafeRideTheme.extendedColors.blueBg
    val secondary = MaterialTheme.colorScheme.secondary
    val errorBg = SafeRideTheme.extendedColors.errorBg
    val error = MaterialTheme.colorScheme.error
    val primaryTint = SafeRideTheme.extendedColors.primaryTint
    val primary = MaterialTheme.colorScheme.primary
    val warningBg = SafeRideTheme.extendedColors.warningBg
    val warning = SafeRideTheme.extendedColors.warning

    val (toneBg, toneFg, iconVector) = when (notif.prefKey) {
        NotificationPrefKey.PICKED -> listOf(successBg, success, Icons.Default.CheckCircle)
        NotificationPrefKey.BUS_NEAR_STOP -> listOf(blueBg, secondary, Icons.Default.NearMe)
        NotificationPrefKey.ABSENT -> listOf(errorBg, error, Icons.Default.Cancel)
        NotificationPrefKey.BUS_STARTED -> listOf(primaryTint, primary, Icons.Default.DirectionsBus)
        NotificationPrefKey.DROPPED -> listOf(warningBg, warning, Icons.Default.Home)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("notification_item_${notif.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(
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
                color = toneBg as androidx.compose.ui.graphics.Color
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconVector as androidx.compose.ui.graphics.vector.ImageVector,
                        contentDescription = null,
                        tint = toneFg as androidx.compose.ui.graphics.Color,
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
                        color = SafeRideTheme.extendedColors.primaryTint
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
                            color = SafeRideTheme.extendedColors.mutedText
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
                    color = SafeRideTheme.extendedColors.mutedText
                )
            }
        }
    }
}
