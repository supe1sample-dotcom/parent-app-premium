package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SafeRideTheme

@Immutable
sealed class SafeRideScreen(
    val route: String,
    val titleRes: Int,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector
) {
    data object Home : SafeRideScreen("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home)
    data object BusDetails : SafeRideScreen("bus_details", R.string.nav_bus_details, Icons.Filled.DirectionsBus, Icons.Outlined.DirectionsBus)
    data object Attendance : SafeRideScreen("attendance", R.string.nav_attendance, Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable)
    data object Settings : SafeRideScreen("settings", R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
    data object StopSelection : SafeRideScreen("stop_selection", R.string.select_bus_stop, Icons.Filled.DirectionsBus, Icons.Outlined.DirectionsBus)
    data object Notifications : SafeRideScreen("notifications", R.string.notifications_title, Icons.Filled.Home, Icons.Outlined.Home)
}

private val BottomNavItems = listOf(
    SafeRideScreen.Home,
    SafeRideScreen.BusDetails,
    SafeRideScreen.Attendance,
    SafeRideScreen.Settings
)

private val PillShape = RoundedCornerShape(9999.dp)

@Composable
fun SafeRideBottomNav(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .shadow(
                    elevation = 12.dp,
                    shape = PillShape,
                    ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                )
                .clip(PillShape),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.96f),
            tonalElevation = 3.dp,
            shape = PillShape
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    val backgroundColor = if (selected) SafeRideTheme.extendedColors.primaryTint else Color.Transparent
                    val contentColor = if (selected) MaterialTheme.colorScheme.primary else SafeRideTheme.extendedColors.mutedText

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(PillShape)
                            .testTag("nav_${screen.route}"),
                        color = backgroundColor,
                        onClick = { if (!selected) onNavigate(screen.route) }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) screen.filledIcon else screen.outlinedIcon,
                                contentDescription = stringResource(screen.titleRes),
                                tint = contentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
