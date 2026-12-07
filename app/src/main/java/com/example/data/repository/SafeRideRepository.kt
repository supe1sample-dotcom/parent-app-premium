package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ChildBusInfo
import com.example.data.model.ChildNotificationPrefs
import com.example.data.model.NotificationPrefKey
import com.example.data.model.SafeRideSampleData
import com.example.data.model.StudentStatus
import com.example.data.model.ThemeMode
import com.example.data.model.TripDirection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.safeRideDataStore: DataStore<Preferences> by preferencesDataStore(name = "saferide_prefs")

data class PersistedSafeRideState(
    val isLoggedIn: Boolean = false,
    val parentPhone: String = "",
    val schoolCode: String = "",
    val admissionNumber: String = "",
    val addedStudents: List<ChildBusInfo> = emptyList(),
    val selectedChildId: String = "rahul",
    val attendanceChildId: String = "rahul",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val stopsByChild: Map<String, String> = emptyMap(),
    val readNotificationIds: Set<String> = setOf("n4", "n5"),
    val clearedNotifications: Boolean = false,
    val restoredNotificationIds: Set<String>? = null,
    val prefsByChild: Map<String, ChildNotificationPrefs> = SafeRideSampleData.defaultNotificationPrefs
)

class SafeRideRepository(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val PARENT_PHONE = stringPreferencesKey("parent_phone")
        val SCHOOL_CODE = stringPreferencesKey("school_code")
        val ADMISSION_NUMBER = stringPreferencesKey("admission_number")
        val ADDED_STUDENTS_JSON = stringPreferencesKey("added_students_json")
        val SELECTED_CHILD = stringPreferencesKey("selected_child_id")
        val ATTENDANCE_CHILD = stringPreferencesKey("attendance_child_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val READ_NOTIFS = stringSetPreferencesKey("read_notif_ids")
        val CLEARED_NOTIFS = booleanPreferencesKey("cleared_notifs")
        val ACTIVE_NOTIFS = stringSetPreferencesKey("active_notif_ids")
        val HAS_CUSTOM_ACTIVE_NOTIFS = booleanPreferencesKey("has_custom_active_notifs")

        private val stopKeys = SafeRideSampleData.defaultChildren.associate {
            it.id to stringPreferencesKey("stop_${it.id}")
        }
        private val prefBoolKeys = SafeRideSampleData.defaultChildren.associate { child ->
            child.id to NotificationPrefKey.entries.associateWith { prefKey ->
                booleanPreferencesKey("pref_${child.id}_${prefKey.key}")
            }
        }
        private val prefIntervalKeys = SafeRideSampleData.defaultChildren.associate {
            it.id to intPreferencesKey("pref_${it.id}_interval")
        }

        fun stopKey(childId: String) =
            stopKeys[childId] ?: stringPreferencesKey("stop_$childId")

        fun prefBoolKey(childId: String, prefKey: NotificationPrefKey) =
            prefBoolKeys[childId]?.get(prefKey) ?: booleanPreferencesKey("pref_${childId}_${prefKey.key}")

        fun prefIntervalKey(childId: String) =
            prefIntervalKeys[childId] ?: intPreferencesKey("pref_${childId}_interval")
    }

    val persistedState: Flow<PersistedSafeRideState> = context.safeRideDataStore.data.map { prefs ->
        val isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false
        val parentPhone = prefs[Keys.PARENT_PHONE] ?: ""
        val schoolCode = prefs[Keys.SCHOOL_CODE] ?: ""
        val admissionNumber = prefs[Keys.ADMISSION_NUMBER] ?: ""
        val addedStudents = decodeAddedStudents(prefs[Keys.ADDED_STUDENTS_JSON])
        val allChildren = SafeRideSampleData.defaultChildren + addedStudents

        val selectedChild = prefs[Keys.SELECTED_CHILD] ?: "rahul"
        val attendanceChild = prefs[Keys.ATTENDANCE_CHILD] ?: "rahul"
        val themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE])

        val stops = allChildren.associate { child ->
            val stored = prefs[Keys.stopKey(child.id)]
            child.id to (stored ?: child.selectedStop.orEmpty())
        }

        val readIds = prefs[Keys.READ_NOTIFS] ?: setOf("n4", "n5")
        val cleared = prefs[Keys.CLEARED_NOTIFS] ?: false
        val activeIds = if (prefs[Keys.HAS_CUSTOM_ACTIVE_NOTIFS] == true) {
            prefs[Keys.ACTIVE_NOTIFS] ?: emptySet()
        } else {
            null
        }

        val childPrefsMap = allChildren.associate { child ->
            val defaults = SafeRideSampleData.defaultNotificationPrefs[child.id] ?: ChildNotificationPrefs()
            child.id to ChildNotificationPrefs(
                busStarted = prefs[Keys.prefBoolKey(child.id, NotificationPrefKey.BUS_STARTED)] ?: defaults.busStarted,
                busNearStop = prefs[Keys.prefBoolKey(child.id, NotificationPrefKey.BUS_NEAR_STOP)] ?: defaults.busNearStop,
                picked = prefs[Keys.prefBoolKey(child.id, NotificationPrefKey.PICKED)] ?: defaults.picked,
                dropped = prefs[Keys.prefBoolKey(child.id, NotificationPrefKey.DROPPED)] ?: defaults.dropped,
                absent = prefs[Keys.prefBoolKey(child.id, NotificationPrefKey.ABSENT)] ?: defaults.absent,
                nearStopIntervalMinutes = prefs[Keys.prefIntervalKey(child.id)] ?: defaults.nearStopIntervalMinutes
            )
        }

        PersistedSafeRideState(
            isLoggedIn = isLoggedIn,
            parentPhone = parentPhone,
            schoolCode = schoolCode,
            admissionNumber = admissionNumber,
            addedStudents = addedStudents,
            selectedChildId = selectedChild,
            attendanceChildId = attendanceChild,
            themeMode = themeMode,
            stopsByChild = stops,
            readNotificationIds = readIds,
            clearedNotifications = cleared,
            restoredNotificationIds = activeIds,
            prefsByChild = childPrefsMap
        )
    }.distinctUntilChanged()

    suspend fun saveLoginSession(schoolCode: String, admissionNumber: String) {
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.SCHOOL_CODE] = schoolCode
            prefs[Keys.ADMISSION_NUMBER] = admissionNumber
            if (prefs[Keys.PARENT_PHONE].isNullOrBlank()) {
                prefs[Keys.PARENT_PHONE] = "+91 98765 43210"
            }
        }
    }

    suspend fun addStudent(student: ChildBusInfo) {
        context.safeRideDataStore.edit { prefs ->
            val current = decodeAddedStudents(prefs[Keys.ADDED_STUDENTS_JSON])
            val updated = current + student
            prefs[Keys.ADDED_STUDENTS_JSON] = encodeAddedStudents(updated)
            if (!student.selectedStop.isNullOrBlank()) {
                prefs[Keys.stopKey(student.id)] = student.selectedStop
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.safeRideDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setSelectedChild(childId: String) {
        context.safeRideDataStore.edit { it[Keys.SELECTED_CHILD] = childId }
    }

    suspend fun setAttendanceChild(childId: String) {
        context.safeRideDataStore.edit { it[Keys.ATTENDANCE_CHILD] = childId }
    }

    suspend fun setStopForChild(childId: String, stopName: String) {
        context.safeRideDataStore.edit { it[Keys.stopKey(childId)] = stopName }
    }

    suspend fun markNotificationRead(id: String) {
        context.safeRideDataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFS] ?: setOf("n4", "n5")
            prefs[Keys.READ_NOTIFS] = current + id
        }
    }

    suspend fun markAllNotificationsRead(ids: Set<String>) {
        context.safeRideDataStore.edit { prefs ->
            val current = prefs[Keys.READ_NOTIFS] ?: emptySet()
            prefs[Keys.READ_NOTIFS] = current + ids
        }
    }

    suspend fun clearAllNotifications() {
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.CLEARED_NOTIFS] = true
            prefs[Keys.HAS_CUSTOM_ACTIVE_NOTIFS] = true
            prefs[Keys.ACTIVE_NOTIFS] = emptySet()
        }
    }

    suspend fun restoreNotifications(ids: Set<String>) {
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.CLEARED_NOTIFS] = false
            prefs[Keys.HAS_CUSTOM_ACTIVE_NOTIFS] = true
            prefs[Keys.ACTIVE_NOTIFS] = ids
            prefs[Keys.READ_NOTIFS] = setOf("n4", "n5")
        }
    }

    suspend fun restoreNotificationSnapshot(activeIds: Set<String>, readIds: Set<String>) {
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.CLEARED_NOTIFS] = false
            prefs[Keys.HAS_CUSTOM_ACTIVE_NOTIFS] = true
            prefs[Keys.ACTIVE_NOTIFS] = activeIds
            prefs[Keys.READ_NOTIFS] = readIds
        }
    }

    suspend fun dismissNotification(id: String, currentActiveIds: Set<String>) {
        val remaining = currentActiveIds - id
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.HAS_CUSTOM_ACTIVE_NOTIFS] = true
            prefs[Keys.ACTIVE_NOTIFS] = remaining
            prefs[Keys.CLEARED_NOTIFS] = remaining.isEmpty()
        }
    }

    suspend fun setNotificationToggle(childId: String, prefKey: NotificationPrefKey, enabled: Boolean) {
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.prefBoolKey(childId, prefKey)] = enabled
        }
    }

    suspend fun setNearStopInterval(childId: String, minutes: Int) {
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.prefIntervalKey(childId)] = minutes
        }
    }

    suspend fun clearSessionSelection() {
        context.safeRideDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
            prefs.remove(Keys.SELECTED_CHILD)
            prefs.remove(Keys.ATTENDANCE_CHILD)
        }
    }

    private fun encodeAddedStudents(students: List<ChildBusInfo>): String {
        val array = JSONArray()
        students.forEach { child ->
            val obj = JSONObject().apply {
                put("id", child.id)
                put("name", child.name)
                put("initials", child.initials)
                put("busCode", child.busCode)
                put("plateNumber", child.plateNumber)
                put("direction", child.direction.name)
                put("conductorName", child.conductorName)
                put("selectedStop", child.selectedStop.orEmpty())
                put("admissionNumber", child.admissionNumber)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeAddedStudents(json: String?): List<ChildBusInfo> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val name = obj.optString("name")
                    if (id.isBlank() || name.isBlank()) continue
                    val direction = runCatching {
                        TripDirection.valueOf(obj.optString("direction"))
                    }.getOrDefault(TripDirection.PICKUP)
                    val stop = obj.optString("selectedStop").ifBlank { null }
                    val eta = if (stop != null) SafeRideSampleData.etaForStop(stop) else null
                    add(
                        ChildBusInfo(
                            id = id,
                            name = name,
                            initials = obj.optString("initials").ifBlank {
                                name.split(" ").filter { it.isNotBlank() }.take(2)
                                    .joinToString("") { it.first().uppercaseChar().toString() }
                                    .ifBlank { "ST" }
                            },
                            busCode = obj.optString("busCode").ifBlank { "BUS-04" },
                            plateNumber = obj.optString("plateNumber").ifBlank { "KA-01-F-4821" },
                            direction = direction,
                            isRunning = true,
                            conductorName = obj.optString("conductorName").ifBlank { "Ramesh Kumar" },
                            routeTime = if (direction == TripDirection.PICKUP) "Morning Pickup • 07:35 AM" else "Afternoon Drop • 03:20 PM",
                            selectedStop = stop,
                            etaMinutes = eta,
                            secondaryEtaMinutes = eta?.plus(12),
                            studentStatus = StudentStatus.NOT_PICKED_YET,
                            statusTime = if (direction == TripDirection.PICKUP) "Awaiting morning pickup" else "Awaiting pickup at school",
                            statusClockTime = null,
                            lastUpdatedLabel = "Just added",
                            routeProgress = 0.30f,
                            headingDegrees = -90f,
                            admissionNumber = obj.optString("admissionNumber")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
