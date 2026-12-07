package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BusAlert
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ChildBusInfo
import com.example.data.model.StudentStatus
import com.example.ui.theme.SafeRideTheme

@Composable
fun NotificationBellButton(
    unreadCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "notification_button"
) {
    val extended = SafeRideTheme.extendedColors
    Box(modifier = modifier) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .background(extended.surfaceCard, CircleShape)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = stringResource(R.string.cd_open_notifications),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        }
        if (unreadCount > 0) {
            Badge(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Text(
                    text = unreadCount.toString(),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun SafeRideBrandHeader(
    title: String,
    subtitle: String,
    unreadCount: Int = 0,
    onOpenNotifications: (() -> Unit)? = null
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
                    text = stringResource(R.string.brand_header),
                    style = MaterialTheme.typography.labelSmall,
                    color = extended.headerTint,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = extended.headerText
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extended.headerTint
                )
            }

            if (onOpenNotifications != null) {
                NotificationBellButton(
                    unreadCount = unreadCount,
                    onClick = onOpenNotifications,
                    testTag = "header_notification_button"
                )
            }
        }
    }
}

@Composable
fun SafeRideBackTopBar(
    title: String,
    subtitle: String,
    backContentDescription: String,
    backTestTag: String,
    onBack: () -> Unit,
    trailingContent: @Composable RowScope.() -> Unit = {}
) {
    val extended = SafeRideTheme.extendedColors
    Surface(
        color = extended.headerBg,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .background(extended.surfaceCard, CircleShape)
                        .testTag(backTestTag)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = backContentDescription,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = extended.headerText
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.headerTint
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailingContent
            )
        }
    }
}

@Composable
fun ChildSelectorChips(
    children: List<ChildBusInfo>,
    selectedChildId: String,
    onSelectChild: (String) -> Unit,
    chipTagPrefix: String
) {
    val extended = SafeRideTheme.extendedColors
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(children, key = { it.id }) { child ->
            val isSelected = selectedChildId == child.id
            val firstName = remember(child.name) { child.name.substringBefore(" ") }
            Surface(
                modifier = Modifier
                    .widthIn(min = 96.dp)
                    .testTag("${chipTagPrefix}_${child.id}"),
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                onClick = { onSelectChild(child.id) }
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = firstName,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = child.busCode,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            if (extended.isDark) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else extended.headerTint
                        } else {
                            extended.mutedText
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TripStatusBadge(
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val extended = SafeRideTheme.extendedColors
    val bgColor = if (isRunning) extended.successBg else extended.errorBg
    val fgColor = if (isRunning) extended.success else MaterialTheme.colorScheme.error
    val icon = if (isRunning) Icons.Default.DirectionsBus else Icons.Default.BusAlert
    val label = stringResource(if (isRunning) R.string.bus_running else R.string.bus_not_running)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fgColor
            )
        }
    }
}

@Composable
fun StudentStatusBadge(
    status: StudentStatus,
    modifier: Modifier = Modifier,
    clockTime: String? = null
) {
    val extended = SafeRideTheme.extendedColors
    val (bgColor, fgColor, icon) = when (status) {
        StudentStatus.NOT_PICKED_YET -> Triple(
            extended.blueBg,
            MaterialTheme.colorScheme.secondary,
            Icons.Default.Schedule
        )
        StudentStatus.PICKED -> Triple(
            extended.successBg,
            extended.success,
            Icons.Default.CheckCircle
        )
        StudentStatus.DROPPED -> Triple(
            extended.warningBg,
            extended.warning,
            Icons.Default.Home
        )
        StudentStatus.ABSENT -> Triple(
            extended.errorBg,
            MaterialTheme.colorScheme.error,
            Icons.Default.Warning
        )
    }

    val hasTime = !clockTime.isNullOrBlank()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(99.dp),
        color = bgColor,
        border = if (hasTime) BorderStroke(1.dp, fgColor.copy(alpha = 0.28f)) else null
    ) {
        Row(
            modifier = Modifier.padding(
                start = 10.dp,
                end = if (hasTime) 5.dp else 10.dp,
                top = if (hasTime) 4.dp else 5.dp,
                bottom = if (hasTime) 4.dp else 5.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (hasTime) FontWeight.SemiBold else FontWeight.Medium,
                color = fgColor
            )
            if (hasTime) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = fgColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = clockTime.orEmpty(),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = fgColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    val base = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val highlight = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    return Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(translateAnim - 250f, 0f),
        end = Offset(translateAnim, 180f)
    )
}

@Composable
fun SkeletonPlaceholder(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp)
) {
    val brush = rememberShimmerBrush()
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

@Composable
fun EtaSkeletonBlock(modifier: Modifier = Modifier) {
    SkeletonPlaceholder(
        modifier = modifier
            .width(116.dp)
            .height(38.dp)
            .testTag("eta_skeleton"),
        shape = RoundedCornerShape(10.dp)
    )
}

@Composable
fun AttendanceSkeletonList(
    count: Int = 4,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("attendance_skeleton_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(count) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SkeletonPlaceholder(
                            modifier = Modifier
                                .width(112.dp)
                                .height(16.dp)
                        )
                        SkeletonPlaceholder(
                            modifier = Modifier
                                .width(72.dp)
                                .height(12.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        SkeletonPlaceholder(
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape
                        )
                        SkeletonPlaceholder(
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MapZoomControls(
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonShape = RoundedCornerShape(10.dp)
    val surfaceColor = MaterialTheme.colorScheme.surfaceVariant
    val tintColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        IconButton(
            onClick = onZoomIn,
            modifier = Modifier
                .size(48.dp)
                .background(surfaceColor, buttonShape)
                .testTag("map_zoom_in")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.cd_zoom_in),
                tint = tintColor,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onZoomOut,
            modifier = Modifier
                .size(48.dp)
                .background(surfaceColor, buttonShape)
                .testTag("map_zoom_out")
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = stringResource(R.string.cd_zoom_out),
                tint = tintColor,
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onReset,
            modifier = Modifier
                .size(48.dp)
                .background(surfaceColor, buttonShape)
                .testTag("map_reset")
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = stringResource(R.string.cd_reset_map),
                tint = tintColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
