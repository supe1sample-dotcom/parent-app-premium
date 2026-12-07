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
import com.example.data.model.ChildNotificationPrefs
import com.example.data.model.NotificationPrefKey
import com.example.data.model.SafeRideSampleData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.safeRideDataStore: DataStore<Preferences> by preferencesDataStore(name = "saferide_prefs")

data class PersistedSafeRideState(
    val selectedChildId: String = "rahul",
    val attendanceChildId: String = "rahul",
    val stopsByChild: Map<String, String> = emptyMap(),
    val readNotificationIds: Set<String> = setOf("n4", "n5"),
    val clearedNotifications: Boolean = false,
    val restoredNotificationIds: Set<String>? = null,
    val prefsByChild: Map<String, ChildNotificationPrefs> = SafeRideSampleData.defaultNotificationPrefs
)

class SafeRideRepository(private val context: Context) {

    private object Keys {
        val SELECTED_CHILD = stringPreferencesKey("selected_child_id")
        val ATTENDANCE_CHILD = stringPreferencesKey("attendance_child_id")
        val READ_NOTIFS = stringSetPreferencesKey("read_notif_ids")
        val CLEARED_NOTIFS = booleanPreferencesKey("cleared_notifs")
        val ACTIVE_NOTIFS = stringSetPreferencesKey("active_notif_ids")
        val HAS_CUSTOM_ACTIVE_NOTIFS = booleanPreferencesKey("has_custom_active_notifs")

        fun stopKey(childId: String) = stringPreferencesKey("stop_$childId")
        fun prefBoolKey(childId: String, prefKey: NotificationPrefKey) =
            booleanPreferencesKey("pref_${childId}_${prefKey.key}")
        fun prefIntervalKey(childId: String) = intPreferencesKey("pref_${childId}_interval")
    }

    val persistedState: Flow<PersistedSafeRideState> = context.safeRideDataStore.data.map { prefs ->
        val selectedChild = prefs[Keys.SELECTED_CHILD] ?: "rahul"
        val attendanceChild = prefs[Keys.ATTENDANCE_CHILD] ?: "rahul"

        val stops = SafeRideSampleData.defaultChildren.associate { child ->
            child.id to (prefs[Keys.stopKey(child.id)] ?: child.selectedStop)
        }

        val readIds = prefs[Keys.READ_NOTIFS] ?: setOf("n4", "n5")
        val cleared = prefs[Keys.CLEARED_NOTIFS] ?: false
        val activeIds = if (prefs[Keys.HAS_CUSTOM_ACTIVE_NOTIFS] == true) {
            prefs[Keys.ACTIVE_NOTIFS] ?: emptySet()
        } else {
            null
        }

        val childPrefsMap = SafeRideSampleData.defaultChildren.associate { child ->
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
            selectedChildId = selectedChild,
            attendanceChildId = attendanceChild,
            stopsByChild = stops,
            readNotificationIds = readIds,
            clearedNotifications = cleared,
            restoredNotificationIds = activeIds,
            prefsByChild = childPrefsMap
        )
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
            prefs.remove(Keys.SELECTED_CHILD)
            prefs.remove(Keys.ATTENDANCE_CHILD)
        }
    }
}
