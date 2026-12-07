package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ThemeMode
import com.example.ui.screens.AddStudentScreen
import com.example.ui.screens.AttendanceScreen
import com.example.ui.screens.BusDetailsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationSettingsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StopSelectionScreen
import com.example.ui.theme.SafeRideParentTheme
import com.example.ui.viewmodel.SafeRideViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SafeRideViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(uiState.isSignedOut, isDarkTheme) {
                val statusStyle = if (uiState.isSignedOut && !isDarkTheme) {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                }
                val navStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = statusStyle, navigationBarStyle = navStyle)
            }

            SafeRideParentTheme(themeMode = uiState.themeMode) {
                var currentRoute by rememberSaveable { mutableStateOf("home") }

                val navigateTo = remember {
                    { route: String -> currentRoute = route }
                }

                val phoneLast4 = remember(uiState.parentPhone) {
                    uiState.parentPhone.filter { it.isDigit() }.takeLast(4).ifBlank { "3210" }
                }

                if (uiState.isSignedOut) {
                    LoginScreen(
                        maskedPhoneLast4 = phoneLast4,
                        onLogin = { schoolCode, admissionNumber ->
                            currentRoute = "home"
                            viewModel.login(schoolCode, admissionNumber)
                        }
                    )
                } else {
                    val selectedChild = remember(uiState.children, uiState.selectedChildId) {
                        uiState.getChild(uiState.selectedChildId)
                    }
                    val attendanceRecords = remember(uiState.attendanceByChild, uiState.attendanceChildId) {
                        uiState.attendanceByChild[uiState.attendanceChildId].orEmpty()
                    }

                    AnimatedContent(
                        targetState = currentRoute,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
                        },
                        label = "screen_transition"
                    ) { route ->
                        when (route) {
                            "home" -> HomeScreen(
                                unreadCount = uiState.unreadNotificationCount,
                                activeBusCount = uiState.activeBusCount,
                                nextArrivalMinutes = uiState.nextArrivalMinutes,
                                children = uiState.children,
                                isRefreshing = uiState.isRefreshingHome,
                                onRefreshAll = viewModel::refreshAllEtas,
                                onSelectChild = viewModel::selectChild,
                                onSelectStopClick = { childId ->
                                    viewModel.selectChild(childId)
                                    currentRoute = "stop_selection"
                                },
                                onNavigate = navigateTo
                            )
                            "bus_details" -> if (selectedChild != null) {
                                BusDetailsScreen(
                                    children = uiState.children,
                                    child = selectedChild,
                                    simulationPositions = viewModel.busSimulationPositions,
                                    unreadCount = uiState.unreadNotificationCount,
                                    isRefreshingEta = uiState.isRefreshingEta,
                                    isSimulationPaused = uiState.isSimulationPaused,
                                    lastSavedStopName = uiState.lastSavedStopName,
                                    onConsumeSavedStopFeedback = viewModel::clearSavedStopFeedback,
                                    onSelectChild = viewModel::selectChild,
                                    onRefreshEta = { viewModel.refreshEta(selectedChild.id) },
                                    onToggleSimulationPaused = viewModel::toggleSimulationPaused,
                                    onNavigate = navigateTo
                                )
                            } else {
                                HomeScreen(
                                    unreadCount = uiState.unreadNotificationCount,
                                    activeBusCount = uiState.activeBusCount,
                                    nextArrivalMinutes = uiState.nextArrivalMinutes,
                                    children = uiState.children,
                                    isRefreshing = uiState.isRefreshingHome,
                                    onRefreshAll = viewModel::refreshAllEtas,
                                    onSelectChild = viewModel::selectChild,
                                    onSelectStopClick = { childId ->
                                        viewModel.selectChild(childId)
                                        currentRoute = "stop_selection"
                                    },
                                    onNavigate = navigateTo
                                )
                            }
                            "stop_selection" -> if (selectedChild != null) {
                                StopSelectionScreen(
                                    currentSelectedStop = selectedChild.selectedStop,
                                    onSaveStop = { stopName ->
                                        viewModel.saveStopForChild(selectedChild.id, stopName)
                                        currentRoute = "bus_details"
                                    },
                                    onNavigate = navigateTo
                                )
                            } else {
                                HomeScreen(
                                    unreadCount = uiState.unreadNotificationCount,
                                    activeBusCount = uiState.activeBusCount,
                                    nextArrivalMinutes = uiState.nextArrivalMinutes,
                                    children = uiState.children,
                                    isRefreshing = uiState.isRefreshingHome,
                                    onRefreshAll = viewModel::refreshAllEtas,
                                    onSelectChild = viewModel::selectChild,
                                    onSelectStopClick = { childId ->
                                        viewModel.selectChild(childId)
                                        currentRoute = "stop_selection"
                                    },
                                    onNavigate = navigateTo
                                )
                            }
                            "attendance" -> AttendanceScreen(
                                children = uiState.children,
                                currentAttendanceChildId = uiState.attendanceChildId,
                                attendanceRecords = attendanceRecords,
                                isAttendanceLoading = uiState.isAttendanceLoading,
                                unreadCount = uiState.unreadNotificationCount,
                                onSelectChild = viewModel::selectAttendanceChild,
                                onNavigate = navigateTo
                            )
                            "notifications" -> NotificationsScreen(
                                children = uiState.children,
                                notifications = uiState.notifications,
                                unreadCount = uiState.unreadNotificationCount,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onMarkRead = viewModel::markNotificationRead,
                                onDismissNotification = viewModel::dismissNotification,
                                onClearAll = viewModel::clearAllNotifications,
                                onUndoClear = viewModel::undoClearNotifications,
                                onRestoreSample = viewModel::restoreSampleNotifications,
                                onOpenNotification = { notifId, childId ->
                                    viewModel.markNotificationRead(notifId)
                                    viewModel.selectChild(childId)
                                    currentRoute = "bus_details"
                                },
                                onNavigate = navigateTo
                            )
                            "settings" -> SettingsScreen(
                                parentPhone = uiState.parentPhone,
                                themeMode = uiState.themeMode,
                                unreadCount = uiState.unreadNotificationCount,
                                lastAddedStudentName = uiState.lastAddedStudentName,
                                onConsumeAddedStudentFeedback = viewModel::clearAddedStudentFeedback,
                                onThemeModeChange = viewModel::setThemeMode,
                                onOpenNotificationSettings = { currentRoute = "notification_settings" },
                                onOpenAddStudent = { currentRoute = "add_student" },
                                onLogOut = viewModel::logOut,
                                onNavigate = navigateTo
                            )
                            "add_student" -> AddStudentScreen(
                                maskedPhoneLast4 = phoneLast4,
                                onAddStudent = viewModel::addStudentByVerification,
                                onNavigate = navigateTo
                            )
                            "notification_settings" -> NotificationSettingsScreen(
                                children = uiState.children,
                                childPrefsMap = uiState.prefsByChild,
                                onTogglePref = viewModel::toggleNotificationPref,
                                onIntervalChange = viewModel::setNearStopInterval,
                                onNavigate = navigateTo
                            )
                        }
                    }
                }
            }
        }
    }
}
