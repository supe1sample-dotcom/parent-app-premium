package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceRecord
import com.example.data.model.BusSimulationState
import com.example.data.model.ChildBusInfo
import com.example.data.model.ChildNotificationPrefs
import com.example.data.model.NotificationPrefKey
import com.example.data.model.SafeRideNotification
import com.example.data.model.SafeRideSampleData
import com.example.data.model.StudentStatus
import com.example.data.model.ThemeMode
import com.example.data.model.TripDirection
import com.example.data.repository.SafeRideRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Immutable
data class SafeRideUiState(
    val selectedChildId: String = "rahul",
    val attendanceChildId: String = "rahul",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val parentPhone: String = "",
    val children: List<ChildBusInfo> = SafeRideSampleData.defaultChildren,
    val notifications: List<SafeRideNotification> = SafeRideSampleData.defaultNotifications,
    val prefsByChild: Map<String, ChildNotificationPrefs> = SafeRideSampleData.defaultNotificationPrefs,
    val attendanceByChild: Map<String, List<AttendanceRecord>> = SafeRideSampleData.attendanceByChild,
    val isRefreshingEta: Boolean = false,
    val isRefreshingHome: Boolean = false,
    val isAttendanceLoading: Boolean = false,
    val isSimulationPaused: Boolean = false,
    val isSignedOut: Boolean = true,
    val lastSavedStopName: String? = null,
    val lastAddedStudentName: String? = null,
    val activeBusCount: Int = SafeRideSampleData.defaultChildren.count { it.isRunning },
    val nextArrivalMinutes: Int? = SafeRideSampleData.defaultChildren
        .asSequence()
        .filter { it.isRunning && !it.selectedStop.isNullOrBlank() }
        .mapNotNull { it.etaMinutes }
        .minOrNull(),
    val unreadNotificationCount: Int = SafeRideSampleData.defaultNotifications.count { !it.isRead }
) {
    fun getChild(childId: String): ChildBusInfo? =
        children.find { it.id == childId } ?: children.firstOrNull()
}

private data class EtaOverride(
    val primaryEta: Int?,
    val secondaryEta: Int?,
    val lastUpdatedLabel: String
)

private data class SessionTransientFlags(
    val isRefreshingEta: Boolean = false,
    val isRefreshingHome: Boolean = false,
    val isAttendanceLoading: Boolean = false,
    val isSimulationPaused: Boolean = false,
    val pendingAttendanceChildId: String? = null,
    val lastSavedStopName: String? = null,
    val lastAddedStudentName: String? = null
)

private data class ClearedNotificationSnapshot(
    val activeIds: Set<String>,
    val readIds: Set<String>
)

class SafeRideViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = SafeRideRepository(application.applicationContext)

    private val etaOverrides = MutableStateFlow<Map<String, EtaOverride>>(emptyMap())
    private val _busSimulationPositions = MutableStateFlow(
        SafeRideSampleData.defaultChildren.associate {
            it.id to BusSimulationState(it.routeProgress, it.headingDegrees)
        }
    )
    val busSimulationPositions: StateFlow<Map<String, BusSimulationState>> = _busSimulationPositions.asStateFlow()

    private val sessionFlags = MutableStateFlow(SessionTransientFlags())
    private var lastClearedSnapshot: ClearedNotificationSnapshot? = null

    val uiState: StateFlow<SafeRideUiState> = combine(
        repository.persistedState,
        etaOverrides,
        sessionFlags
    ) { persisted, overrides, flags ->
        val allBaseChildren = SafeRideSampleData.defaultChildren + persisted.addedStudents
        val updatedChildren = allBaseChildren.map { base ->
            val rawStop = persisted.stopsByChild[base.id]
            val stop = when {
                rawStop == null -> base.selectedStop
                rawStop.isBlank() -> null
                else -> rawStop
            }
            val override = overrides[base.id]

            val effectivePrimaryEta = when {
                !base.isRunning || stop.isNullOrBlank() -> null
                override != null -> override.primaryEta
                stop != base.selectedStop -> SafeRideSampleData.etaForStop(stop)
                else -> base.etaMinutes
            }
            val effectiveSecondaryEta = when {
                !base.isRunning || stop.isNullOrBlank() -> null
                override != null -> override.secondaryEta
                effectivePrimaryEta != null -> effectivePrimaryEta + 12
                else -> base.secondaryEtaMinutes
            }

            base.copy(
                selectedStop = stop,
                etaMinutes = effectivePrimaryEta,
                secondaryEtaMinutes = effectiveSecondaryEta,
                lastUpdatedLabel = override?.lastUpdatedLabel ?: base.lastUpdatedLabel
            )
        }

        val updatedNotifications = if (persisted.clearedNotifications) {
            emptyList()
        } else {
            val allowedIds = persisted.restoredNotificationIds
            SafeRideSampleData.defaultNotifications
                .filter { allowedIds == null || it.id in allowedIds }
                .map { notif ->
                    val read = notif.id in persisted.readNotificationIds
                    if (read == notif.isRead) notif else notif.copy(isRead = read)
                }
        }

        val activeBusCount = updatedChildren.count { it.isRunning }
        val nextArrivalMinutes = updatedChildren
            .asSequence()
            .filter { it.isRunning && !it.selectedStop.isNullOrBlank() }
            .mapNotNull { it.etaMinutes }
            .minOrNull()
        val unreadCount = updatedNotifications.count { !it.isRead }

        SafeRideUiState(
            selectedChildId = persisted.selectedChildId,
            attendanceChildId = flags.pendingAttendanceChildId ?: persisted.attendanceChildId,
            themeMode = persisted.themeMode,
            parentPhone = persisted.parentPhone,
            children = updatedChildren,
            notifications = updatedNotifications,
            prefsByChild = persisted.prefsByChild,
            attendanceByChild = SafeRideSampleData.attendanceByChild,
            isRefreshingEta = flags.isRefreshingEta,
            isRefreshingHome = flags.isRefreshingHome,
            isAttendanceLoading = flags.isAttendanceLoading,
            isSimulationPaused = flags.isSimulationPaused,
            isSignedOut = !persisted.isLoggedIn,
            lastSavedStopName = flags.lastSavedStopName,
            lastAddedStudentName = flags.lastAddedStudentName,
            activeBusCount = activeBusCount,
            nextArrivalMinutes = nextArrivalMinutes,
            unreadNotificationCount = unreadCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SafeRideUiState()
    )

    init {
        startRouteAndEtaSimulation()
    }

    private fun startRouteAndEtaSimulation() {
        // Smooth coordinate progression kept in its own StateFlow so scrolling screens never recompose on ticks
        viewModelScope.launch {
            while (isActive) {
                delay(120)
                if (!sessionFlags.value.isSimulationPaused && !uiState.value.isSignedOut) {
                    val currentChildren = uiState.value.children
                    _busSimulationPositions.update { current ->
                        currentChildren.associate { child ->
                            val prev = current[child.id] ?: BusSimulationState(child.routeProgress, child.headingDegrees)
                            if (child.isRunning) {
                                val nextProgress = (prev.progress + 0.008f).let { if (it > 1f) 0.05f else it }
                                val heading = headingForProgress(nextProgress)
                                child.id to BusSimulationState(nextProgress, heading)
                            } else {
                                child.id to prev
                            }
                        }
                    }
                }
            }
        }

        // Periodic simulated ETA updates while buses are running
        viewModelScope.launch {
            while (isActive) {
                delay(12_000)
                if (!sessionFlags.value.isSimulationPaused && !uiState.value.isSignedOut) {
                    val updates = uiState.value.children
                        .filter { it.isRunning && !it.selectedStop.isNullOrBlank() }
                        .associate { child ->
                            val baseEta = child.etaMinutes ?: SafeRideSampleData.etaForStop(child.selectedStop) ?: 8
                            val nextEta = if (baseEta <= 2) SafeRideSampleData.etaForStop(child.selectedStop) ?: 10 else baseEta - 1
                            val nextSecondary = nextEta + 12
                            child.id to EtaOverride(nextEta, nextSecondary, "Auto-updated just now")
                        }
                    if (updates.isNotEmpty()) {
                        etaOverrides.update { it + updates }
                    }
                }
            }
        }
    }

    private fun headingForProgress(progress: Float): Float = when {
        progress < 0.14f -> 0f
        progress < 0.45f -> -90f
        else -> 0f
    }

    fun toggleSimulationPaused() {
        sessionFlags.update { it.copy(isSimulationPaused = !it.isSimulationPaused) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun selectChild(childId: String) {
        viewModelScope.launch {
            repository.setSelectedChild(childId)
        }
    }

    fun selectAttendanceChild(childId: String) {
        if (uiState.value.attendanceChildId == childId && !sessionFlags.value.isAttendanceLoading) return
        viewModelScope.launch {
            sessionFlags.update { it.copy(isAttendanceLoading = true, pendingAttendanceChildId = childId) }
            repository.setAttendanceChild(childId)
            delay(360)
            sessionFlags.update { it.copy(isAttendanceLoading = false, pendingAttendanceChildId = null) }
        }
    }

    fun saveStopForChild(childId: String, stopName: String) {
        viewModelScope.launch {
            repository.setStopForChild(childId, stopName)
            val child = uiState.value.getChild(childId)
            val updatedEta = if (child?.isRunning == true) SafeRideSampleData.etaForStop(stopName) else null
            val updatedSecondary = updatedEta?.plus(12)
            etaOverrides.update {
                it + (childId to EtaOverride(
                    primaryEta = updatedEta,
                    secondaryEta = updatedSecondary,
                    lastUpdatedLabel = if (child?.isRunning == true) "Updated for stop" else "Trip inactive"
                ))
            }
            sessionFlags.update { it.copy(lastSavedStopName = stopName) }
        }
    }

    fun clearSavedStopFeedback() {
        sessionFlags.update { it.copy(lastSavedStopName = null) }
    }

    fun refreshAllEtas() {
        if (sessionFlags.value.isRefreshingHome) return
        viewModelScope.launch {
            sessionFlags.update { it.copy(isRefreshingHome = true) }
            delay(600)
            val updates = uiState.value.children.associate { child ->
                if (child.isRunning && !child.selectedStop.isNullOrBlank() && child.etaMinutes != null) {
                    val nextEta = maxOf(2, child.etaMinutes - 1)
                    child.id to EtaOverride(nextEta, nextEta + 12, "Just now")
                } else {
                    child.id to EtaOverride(
                        primaryEta = null,
                        secondaryEta = null,
                        lastUpdatedLabel = if (child.isRunning) "Select stop for ETA" else "Bus is not running"
                    )
                }
            }
            etaOverrides.update { it + updates }
            sessionFlags.update { it.copy(isRefreshingHome = false) }
        }
    }

    fun refreshEta(childId: String) {
        if (sessionFlags.value.isRefreshingEta) return
        viewModelScope.launch {
            sessionFlags.update { it.copy(isRefreshingEta = true) }
            delay(650)
            val currentChild = uiState.value.getChild(childId)
            if (currentChild != null) {
                val override = if (currentChild.isRunning && !currentChild.selectedStop.isNullOrBlank() && currentChild.etaMinutes != null) {
                    val nextEta = maxOf(2, currentChild.etaMinutes - 1)
                    EtaOverride(nextEta, nextEta + 12, "Just now")
                } else {
                    EtaOverride(
                        primaryEta = null,
                        secondaryEta = null,
                        lastUpdatedLabel = if (currentChild.isRunning) "Select stop for ETA" else "Bus is not running"
                    )
                }
                etaOverrides.update { it + (childId to override) }
            }
            sessionFlags.update { it.copy(isRefreshingEta = false) }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun dismissNotification(notificationId: String) {
        val current = uiState.value.notifications
        lastClearedSnapshot = ClearedNotificationSnapshot(
            activeIds = current.map { it.id }.toSet(),
            readIds = current.filter { it.isRead }.map { it.id }.toSet()
        )
        viewModelScope.launch {
            repository.dismissNotification(notificationId, current.map { it.id }.toSet())
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            val allIds = uiState.value.notifications.map { it.id }.toSet()
            repository.markAllNotificationsRead(allIds)
        }
    }

    fun clearAllNotifications() {
        val current = uiState.value.notifications
        if (current.isEmpty()) return
        lastClearedSnapshot = ClearedNotificationSnapshot(
            activeIds = current.map { it.id }.toSet(),
            readIds = current.filter { it.isRead }.map { it.id }.toSet()
        )
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    fun undoClearNotifications() {
        val snapshot = lastClearedSnapshot ?: return
        lastClearedSnapshot = null
        viewModelScope.launch {
            repository.restoreNotificationSnapshot(snapshot.activeIds, snapshot.readIds)
        }
    }

    fun restoreSampleNotifications() {
        viewModelScope.launch {
            val prefs = uiState.value.prefsByChild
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
            val currentPrefs = uiState.value.prefsByChild[childId] ?: ChildNotificationPrefs()
            repository.setNotificationToggle(childId, prefKey, !currentPrefs.isEnabled(prefKey))
        }
    }

    fun setNearStopInterval(childId: String, minutes: Int) {
        viewModelScope.launch {
            repository.setNearStopInterval(childId, minutes)
        }
    }

    fun login(schoolCode: String, admissionNumber: String) {
        viewModelScope.launch {
            repository.saveLoginSession(
                schoolCode = schoolCode.trim(),
                admissionNumber = admissionNumber.trim()
            )
        }
    }

    fun addStudentByVerification(schoolCode: String, admissionNumber: String): Boolean {
        val cleanAdmission = admissionNumber.trim().uppercase()
        if (schoolCode.isBlank() || cleanAdmission.isBlank()) return false
        val alreadyExists = uiState.value.children.any {
            it.admissionNumber.equals(cleanAdmission, ignoreCase = true)
        }
        if (alreadyExists) return false

        val newStudent = SafeRideSampleData.createStudentFromAdmission(cleanAdmission)
        viewModelScope.launch {
            repository.addStudent(newStudent)
            _busSimulationPositions.update {
                it + (newStudent.id to BusSimulationState(newStudent.routeProgress, newStudent.headingDegrees))
            }
            sessionFlags.update { it.copy(lastAddedStudentName = newStudent.name) }
        }
        return true
    }

    fun clearAddedStudentFeedback() {
        sessionFlags.update { it.copy(lastAddedStudentName = null) }
    }

    fun logOut() {
        viewModelScope.launch {
            repository.clearSessionSelection()
        }
    }
}
