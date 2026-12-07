package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.BusDetailsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StopSelectionScreen
import com.example.ui.theme.SafeRideParentTheme
import com.example.ui.viewmodel.SafeRideViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SafeRideViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeRideParentTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                var currentRoute by remember { mutableStateOf("home") }

                if (uiState.isSignedOut) {
                    SignedOutScreen(onSignIn = { viewModel.signInDemo() })
                } else {
                    val selectedChild = uiState.getChild(uiState.selectedChildId)
                    val attendanceRecords = uiState.attendanceByChild[uiState.attendanceChildId] ?: emptyList()

                    when (currentRoute) {
                        "home" -> HomeScreen(
                            unreadCount = uiState.unreadNotificationCount,
                            activeBusCount = uiState.activeBusCount,
                            nextArrivalMinutes = uiState.nextArrivalMinutes,
                            children = uiState.children,
                            onSelectChild = { childId -> viewModel.selectChild(childId) },
                            onNavigate = { route -> currentRoute = route }
                        )
                        "bus_details" -> BusDetailsScreen(
                            child = selectedChild,
                            unreadCount = uiState.unreadNotificationCount,
                            isRefreshingEta = uiState.isRefreshingEta,
                            onRefreshEta = { viewModel.refreshEta(selectedChild.id) },
                            onNavigate = { route -> currentRoute = route }
                        )
                        "stop_selection" -> StopSelectionScreen(
                            childName = selectedChild.name,
                            currentSelectedStop = selectedChild.selectedStop,
                            onSaveStop = { stopName ->
                                viewModel.saveStopForChild(selectedChild.id, stopName)
                                currentRoute = "bus_details"
                            },
                            onNavigate = { route -> currentRoute = route }
                        )
                        "attendance" -> AttendanceScreen(
                            currentAttendanceChildId = uiState.attendanceChildId,
                            attendanceRecords = attendanceRecords,
                            isAttendanceLoading = uiState.isAttendanceLoading,
                            unreadCount = uiState.unreadNotificationCount,
                            onSelectChild = { childId -> viewModel.selectAttendanceChild(childId) },
                            onNavigate = { route -> currentRoute = route }
                        )
                        "notifications" -> NotificationsScreen(
                            notifications = uiState.notifications,
                            unreadCount = uiState.unreadNotificationCount,
                            onMarkAllRead = { viewModel.markAllNotificationsRead() },
                            onClearAll = { viewModel.clearAllNotifications() },
                            onRestoreSample = { viewModel.restoreSampleNotifications() },
                            onOpenNotification = { notifId, childId ->
                                viewModel.markNotificationRead(notifId)
                                viewModel.selectChild(childId)
                                currentRoute = "bus_details"
                            },
                            onNavigate = { route -> currentRoute = route }
                        )
                        "settings" -> SettingsScreen(
                            childPrefsMap = uiState.prefsByChild,
                            unreadCount = uiState.unreadNotificationCount,
                            onTogglePref = { childId, prefKey -> viewModel.toggleNotificationPref(childId, prefKey) },
                            onIntervalChange = { childId, mins -> viewModel.setNearStopInterval(childId, mins) },
                            onLogOut = { viewModel.logOut() },
                            onNavigate = { route -> currentRoute = route }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SignedOutScreen(onSignIn: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.DirectionsBus,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.signed_out_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = stringResource(R.string.sign_in_demo),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
