package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceRecord
import com.example.data.model.ChildBusInfo
import com.example.data.model.ChildNotificationPrefs
import com.example.data.model.NotificationPrefKey
import com.example.data.model.SafeRideNotification
import com.example.data.model.SafeRideSampleData
import com.example.data.repository.SafeRideRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SafeRideUiState(
    val selectedChildId: String = "rahul",
    val attendanceChildId: String = "rahul",
    val children: List<ChildBusInfo> = SafeRideSampleData.defaultChildren,
    val notifications: List<SafeRideNotification> = SafeRideSampleData.defaultNotifications,
    val prefsByChild: Map<String, ChildNotificationPrefs> = SafeRideSampleData.defaultNotificationPrefs,
    val attendanceByChild: Map<String, List<AttendanceRecord>> = SafeRideSampleData.attendanceByChild,
    val isRefreshingEta: Boolean = false,
    val isAttendanceLoading: Boolean = false,
    val isSignedOut: Boolean = false
) {
    val activeBusCount: Int
        get() = children.count { it.isRunning }

    val nextArrivalMinutes: Int?
        get() = children.filter { it.isRunning }.mapNotNull { it.etaMinutes }.minOrNull()

    val unreadNotificationCount: Int
        get() = notifications.count { !it.isRead }

    fun getChild(childId: String): ChildBusInfo =
        children.find { it.id == childId } ?: children.first()
}

class SafeRideViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SafeRideRepository(application.applicationContext)

    private val etaOverrides = MutableStateFlow<Map<String, Pair<Int?, String>>>(emptyMap())
    private val _uiState = MutableStateFlow(SafeRideUiState())
    val uiState: StateFlow<SafeRideUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.persistedState.collect { persisted ->
                val overrides = etaOverrides.value
                val updatedChildren = SafeRideSampleData.defaultChildren.map { base ->
                    val stop = persisted.stopsByChild[base.id] ?: base.selectedStop
                    val override = overrides[base.id]
                    base.copy(
                        selectedStop = stop,
                        etaMinutes = override?.first ?: base.etaMinutes,
                        lastUpdatedLabel = override?.second ?: base.lastUpdatedLabel
                    )
                }

                val updatedNotifications = if (persisted.clearedNotifications) {
                    emptyList()
                } else {
                    val allowedIds = persisted.restoredNotificationIds
                    SafeRideSampleData.defaultNotifications
                        .filter { allowedIds == null || it.id in allowedIds }
                        .map { notif ->
                            notif.copy(isRead = notif.id in persisted.readNotificationIds)
                        }
                }

                _uiState.update { current ->
                    current.copy(
                        selectedChildId = persisted.selectedChildId,
                        attendanceChildId = persisted.attendanceChildId,
                        children = updatedChildren,
                        notifications = updatedNotifications,
                        prefsByChild = persisted.prefsByChild
                    )
                }
            }
        }
    }

    fun selectChild(childId: String) {
        viewModelScope.launch {
            repository.setSelectedChild(childId)
        }
    }

    fun selectAttendanceChild(childId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAttendanceLoading = true, attendanceChildId = childId) }
            repository.setAttendanceChild(childId)
            delay(220)
            _uiState.update { it.copy(isAttendanceLoading = false) }
        }
    }

    fun saveStopForChild(childId: String, stopName: String) {
        viewModelScope.launch {
            repository.setStopForChild(childId, stopName)
        }
    }

    fun refreshEta(childId: String) {
        if (_uiState.value.isRefreshingEta) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingEta = true) }
            delay(700)
            val currentChild = _uiState.value.getChild(childId)
            val newEta: Int?
            val newLabel: String
            if (currentChild.isRunning && currentChild.etaMinutes != null) {
                newEta = maxOf(2, currentChild.etaMinutes - 1)
                newLabel = "Just now"
            } else {
                newEta = currentChild.etaMinutes
                newLabel = "Bus is not running"
            }
            etaOverrides.update { it + (childId to (newEta to newLabel)) }
            _uiState.update { state ->
                state.copy(
                    isRefreshingEta = false,
                    children = state.children.map { child ->
                        if (child.id == childId) {
                            child.copy(etaMinutes = newEta, lastUpdatedLabel = newLabel)
                        } else {
                            child
                        }
                    }
                )
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            val allIds = _uiState.value.notifications.map { it.id }.toSet()
            repository.markAllNotificationsRead(allIds)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    fun restoreSampleNotifications() {
        viewModelScope.launch {
            val prefs = _uiState.value.prefsByChild
            val matchingIds = SafeRideSampleData.defaultNotifications
                .filter { notif ->
                    val childPrefs = prefs[notif.childId] ?: ChildNotificationPrefs()
                    childPrefs.isEnabled(notif.prefKey)
                }
                .map { it.id }
                .toSet()
            repository.restoreNotifications(matchingIds)
        }
    }

    fun toggleNotificationPref(childId: String, prefKey: NotificationPrefKey) {
        viewModelScope.launch {
            val currentPrefs = _uiState.value.prefsByChild[childId] ?: ChildNotificationPrefs()
            repository.setNotificationToggle(childId, prefKey, !currentPrefs.isEnabled(prefKey))
        }
    }

    fun setNearStopInterval(childId: String, minutes: Int) {
        viewModelScope.launch {
            repository.setNearStopInterval(childId, minutes)
        }
    }

    fun logOut() {
        viewModelScope.launch {
            repository.clearSessionSelection()
            _uiState.update { it.copy(isSignedOut = true) }
        }
    }

    fun signInDemo() {
        _uiState.update { it.copy(isSignedOut = false) }
    }
}
