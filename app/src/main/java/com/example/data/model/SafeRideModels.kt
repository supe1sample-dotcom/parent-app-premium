package com.example.data.model

import androidx.compose.runtime.Immutable

enum class TripDirection(val label: String) {
    PICKUP("Pickup"),
    DROP("Drop")
}

enum class StudentStatus(val label: String) {
    NOT_PICKED_YET("Not Picked Yet"),
    PICKED("Picked"),
    DROPPED("Dropped"),
    ABSENT("Absent")
}

enum class NotificationPrefKey(val key: String, val label: String) {
    BUS_STARTED("busStarted", "Bus Started"),
    BUS_NEAR_STOP("busNearStop", "Bus Near Stop"),
    PICKED("picked", "Picked"),
    DROPPED("dropped", "Dropped"),
    ABSENT("absent", "Absent")
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.find { it.key == key } ?: SYSTEM
    }
}

@Immutable
data class BusSimulationState(
    val progress: Float = 0.42f,
    val headingDegrees: Float = 0f
)

@Immutable
data class ChildBusInfo(
    val id: String,
    val name: String,
    val initials: String,
    val busCode: String,
    val plateNumber: String,
    val direction: TripDirection,
    val isRunning: Boolean,
    val conductorName: String,
    val conductorPhone: String? = null,
    val routeTime: String,
    val selectedStop: String?,
    val etaMinutes: Int?,
    val secondaryEtaMinutes: Int? = null,
    val studentStatus: StudentStatus,
    val statusTime: String,
    val statusClockTime: String? = null,
    val lastUpdatedLabel: String,
    val routeProgress: Float = 0.5f,
    val headingDegrees: Float = 0f,
    val admissionNumber: String = ""
)

@Immutable
data class BusStopMarker(
    val name: String,
    val mapX: Float,
    val mapY: Float,
    val scheduledTime: String = "",
    val baseEtaMinutes: Int = 8
)

@Immutable
data class AttendanceRecord(
    val date: String,
    val day: String,
    val pickedTime: String?,
    val droppedTime: String?,
    val isAbsent: Boolean
)

@Immutable
data class SafeRideNotification(
    val id: String,
    val prefKey: NotificationPrefKey,
    val type: String,
    val childName: String,
    val title: String,
    val message: String,
    val time: String,
    val childId: String,
    val isRead: Boolean
)

@Immutable
data class ChildNotificationPrefs(
    val busStarted: Boolean = true,
    val busNearStop: Boolean = true,
    val picked: Boolean = true,
    val dropped: Boolean = true,
    val absent: Boolean = true,
    val nearStopIntervalMinutes: Int = 10
) {
    fun isEnabled(key: NotificationPrefKey): Boolean = when (key) {
        NotificationPrefKey.BUS_STARTED -> busStarted
        NotificationPrefKey.BUS_NEAR_STOP -> busNearStop
        NotificationPrefKey.PICKED -> picked
        NotificationPrefKey.DROPPED -> dropped
        NotificationPrefKey.ABSENT -> absent
    }

    fun toggled(key: NotificationPrefKey): ChildNotificationPrefs = when (key) {
        NotificationPrefKey.BUS_STARTED -> copy(busStarted = !busStarted)
        NotificationPrefKey.BUS_NEAR_STOP -> copy(busNearStop = !busNearStop)
        NotificationPrefKey.PICKED -> copy(picked = !picked)
        NotificationPrefKey.DROPPED -> copy(dropped = !dropped)
        NotificationPrefKey.ABSENT -> copy(absent = !absent)
    }
}

object SafeRideSampleData {
    val busFleetInfo: Map<String, Pair<String, String>> = mapOf(
        "BUS-04" to ("KA-01-F-4821" to "Ramesh Kumar"),
        "BUS-02" to ("KA-01-F-3109" to "Suresh Nair"),
        "BUS-07" to ("KA-01-F-7742" to "Mahesh Verma"),
        "BUS-09" to ("KA-01-F-9015" to "Vikram Singh")
    )

    private val demoAddableStudents: Map<String, ChildBusInfo> = mapOf(
        "ADM-2026-119" to ChildBusInfo(
            id = "diya",
            name = "Diya Sharma",
            initials = "DS",
            busCode = "BUS-09",
            plateNumber = "KA-01-F-9015",
            direction = TripDirection.PICKUP,
            isRunning = true,
            conductorName = "Vikram Singh",
            routeTime = "Morning Pickup • 07:35 AM",
            selectedStop = "Oakwood Circle",
            etaMinutes = 14,
            secondaryEtaMinutes = 26,
            studentStatus = StudentStatus.NOT_PICKED_YET,
            statusTime = "Awaiting morning pickup",
            statusClockTime = null,
            lastUpdatedLabel = "Just added",
            routeProgress = 0.30f,
            headingDegrees = -90f,
            admissionNumber = "ADM-2026-119"
        ),
        "ADM-2026-125" to ChildBusInfo(
            id = "aarav",
            name = "Aarav Verma",
            initials = "AV",
            busCode = "BUS-04",
            plateNumber = "KA-01-F-4821",
            direction = TripDirection.DROP,
            isRunning = true,
            conductorName = "Ramesh Kumar",
            routeTime = "Afternoon Drop • 03:20 PM",
            selectedStop = "Sunrise Plaza",
            etaMinutes = 17,
            secondaryEtaMinutes = 29,
            studentStatus = StudentStatus.NOT_PICKED_YET,
            statusTime = "Awaiting pickup at school",
            statusClockTime = null,
            lastUpdatedLabel = "Just added",
            routeProgress = 0.28f,
            headingDegrees = -90f,
            admissionNumber = "ADM-2026-125"
        )
    )

    fun createStudentFromAdmission(admissionNumber: String): ChildBusInfo {
        val normalized = admissionNumber.trim().uppercase()
        val preset = demoAddableStudents[normalized]
        if (preset != null) {
            return preset.copy(id = "student_${normalized.lowercase()}_${System.currentTimeMillis()}")
        }
        val busCodes = busFleetInfo.keys.toList()
        val busCode = busCodes[(normalized.hashCode().let { if (it < 0) -it else it }) % busCodes.size]
        val fleet = busFleetInfo[busCode] ?: ("KA-01-F-9015" to "Vikram Singh")
        val stop = busStops[(normalized.length) % busStops.size]
        return ChildBusInfo(
            id = "student_${System.currentTimeMillis()}",
            name = "Student $normalized",
            initials = normalized.takeLast(2).ifBlank { "ST" },
            busCode = busCode,
            plateNumber = fleet.first,
            direction = TripDirection.PICKUP,
            isRunning = true,
            conductorName = fleet.second,
            routeTime = "Morning Pickup • 07:35 AM",
            selectedStop = stop.name,
            etaMinutes = stop.baseEtaMinutes,
            secondaryEtaMinutes = stop.baseEtaMinutes + 12,
            studentStatus = StudentStatus.NOT_PICKED_YET,
            statusTime = "Awaiting morning pickup",
            statusClockTime = null,
            lastUpdatedLabel = "Just added",
            routeProgress = 0.30f,
            headingDegrees = -90f,
            admissionNumber = normalized
        )
    }

    val defaultChildren = listOf(
        ChildBusInfo(
            id = "rahul",
            name = "Rahul Sharma",
            initials = "RS",
            busCode = "BUS-04",
            plateNumber = "KA-01-F-4821",
            direction = TripDirection.PICKUP,
            isRunning = true,
            conductorName = "Ramesh Kumar",
            routeTime = "Morning Pickup • 07:35 AM",
            selectedStop = "City Garden",
            etaMinutes = 8,
            secondaryEtaMinutes = 22,
            studentStatus = StudentStatus.PICKED,
            statusTime = "Picked up at",
            statusClockTime = "07:38 AM",
            lastUpdatedLabel = "1 min ago",
            routeProgress = 0.42f,
            headingDegrees = 0f,
            admissionNumber = "ADM-2026-104"
        ),
        ChildBusInfo(
            id = "ananya",
            name = "Ananya Sharma",
            initials = "AS",
            busCode = "BUS-02",
            plateNumber = "KA-01-F-3109",
            direction = TripDirection.DROP,
            isRunning = true,
            conductorName = "Suresh Nair",
            routeTime = "Afternoon Drop • 03:20 PM",
            selectedStop = "Central Park",
            etaMinutes = 12,
            secondaryEtaMinutes = 26,
            studentStatus = StudentStatus.NOT_PICKED_YET,
            statusTime = "Awaiting pickup at school",
            statusClockTime = null,
            lastUpdatedLabel = "1 min ago",
            routeProgress = 0.25f,
            headingDegrees = -90f,
            admissionNumber = "ADM-2026-108"
        ),
        ChildBusInfo(
            id = "kabir",
            name = "Kabir Sharma",
            initials = "KS",
            busCode = "BUS-07",
            plateNumber = "KA-01-F-7742",
            direction = TripDirection.PICKUP,
            isRunning = false,
            conductorName = "Mahesh Verma",
            routeTime = "Morning Pickup • 07:45 AM",
            selectedStop = "Green Avenue",
            etaMinutes = null,
            secondaryEtaMinutes = null,
            studentStatus = StudentStatus.ABSENT,
            statusTime = "Marked absent today",
            statusClockTime = null,
            lastUpdatedLabel = "Trip inactive",
            routeProgress = 0.18f,
            headingDegrees = 0f,
            admissionNumber = "ADM-2026-112"
        )
    )

    // Coordinates normalized to 390 x 640 viewport matching Stop_Selection.html
    val busStops = listOf(
        BusStopMarker("City Garden", 95f / 390f, 165f / 640f, "07:25 AM", baseEtaMinutes = 6),
        BusStopMarker("Central Park", 285f / 390f, 165f / 640f, "07:32 AM", baseEtaMinutes = 9),
        BusStopMarker("Green Avenue", 190f / 390f, 260f / 640f, "07:38 AM", baseEtaMinutes = 11),
        BusStopMarker("Oakwood Circle", 88f / 390f, 345f / 640f, "07:44 AM", baseEtaMinutes = 14),
        BusStopMarker("Sunrise Plaza", 292f / 390f, 345f / 640f, "07:50 AM", baseEtaMinutes = 17),
        BusStopMarker("Maple Gate", 190f / 390f, 460f / 640f, "07:56 AM", baseEtaMinutes = 20)
    )

    fun etaForStop(stopName: String?): Int? {
        if (stopName.isNullOrBlank()) return null
        return busStops.find { it.name == stopName }?.baseEtaMinutes ?: 10
    }

    val attendanceByChild: Map<String, List<AttendanceRecord>> = mapOf(
        "rahul" to listOf(
            AttendanceRecord("Dec 06, 2026", "Today", "07:38 AM", "03:42 PM", false),
            AttendanceRecord("Dec 05, 2026", "Saturday", "07:40 AM", "03:45 PM", false),
            AttendanceRecord("Dec 04, 2026", "Friday", "07:36 AM", "03:40 PM", false),
            AttendanceRecord("Dec 03, 2026", "Thursday", null, null, true),
            AttendanceRecord("Dec 02, 2026", "Wednesday", "07:39 AM", "03:44 PM", false),
            AttendanceRecord("Dec 01, 2026", "Tuesday", "07:37 AM", "03:41 PM", false),
            AttendanceRecord("Nov 30, 2026", "Monday", "07:41 AM", "03:46 PM", false),
            AttendanceRecord("Nov 28, 2026", "Saturday", "07:35 AM", "03:39 PM", false)
        ),
        "ananya" to listOf(
            AttendanceRecord("Dec 06, 2026", "Today", "07:28 AM", "03:45 PM", false),
            AttendanceRecord("Dec 05, 2026", "Saturday", "07:30 AM", "03:48 PM", false),
            AttendanceRecord("Dec 04, 2026", "Friday", null, null, true),
            AttendanceRecord("Dec 03, 2026", "Thursday", "07:29 AM", "03:46 PM", false),
            AttendanceRecord("Dec 02, 2026", "Wednesday", "07:31 AM", "03:44 PM", false),
            AttendanceRecord("Dec 01, 2026", "Tuesday", "07:27 AM", "03:43 PM", false),
            AttendanceRecord("Nov 30, 2026", "Monday", "07:32 AM", "03:47 PM", false),
            AttendanceRecord("Nov 28, 2026", "Saturday", "07:28 AM", "03:45 PM", false)
        ),
        "kabir" to listOf(
            AttendanceRecord("Dec 06, 2026", "Today", null, null, true),
            AttendanceRecord("Dec 05, 2026", "Saturday", "07:48 AM", "03:52 PM", false),
            AttendanceRecord("Dec 04, 2026", "Friday", "07:46 AM", "03:50 PM", false),
            AttendanceRecord("Dec 03, 2026", "Thursday", "07:49 AM", "03:54 PM", false),
            AttendanceRecord("Dec 02, 2026", "Wednesday", null, null, true),
            AttendanceRecord("Dec 01, 2026", "Tuesday", "07:47 AM", "03:51 PM", false),
            AttendanceRecord("Nov 30, 2026", "Monday", "07:45 AM", "03:49 PM", false),
            AttendanceRecord("Nov 28, 2026", "Saturday", "07:50 AM", "03:53 PM", false)
        )
    )

    val defaultNotifications = listOf(
        SafeRideNotification(
            id = "n1",
            prefKey = NotificationPrefKey.PICKED,
            type = "Student Picked",
            childName = "Rahul Sharma",
            title = "Rahul Picked Up",
            message = "Rahul Sharma boarded BUS-04 at City Garden at 07:38 AM.",
            time = "Today, 07:38 AM",
            childId = "rahul",
            isRead = false
        ),
        SafeRideNotification(
            id = "n2",
            prefKey = NotificationPrefKey.BUS_NEAR_STOP,
            type = "Bus Near Stop",
            childName = "Ananya Sharma",
            title = "Bus Near Stop",
            message = "BUS-02 is 10 minutes away from Central Park stop for Ananya Sharma.",
            time = "Today, 07:25 AM",
            childId = "ananya",
            isRead = false
        ),
        SafeRideNotification(
            id = "n3",
            prefKey = NotificationPrefKey.ABSENT,
            type = "Student Absent",
            childName = "Kabir Sharma",
            title = "Student Marked Absent",
            message = "Kabir Sharma was marked absent for today’s morning pickup on BUS-07.",
            time = "Today, 07:15 AM",
            childId = "kabir",
            isRead = false
        ),
        SafeRideNotification(
            id = "n4",
            prefKey = NotificationPrefKey.BUS_STARTED,
            type = "Bus Started",
            childName = "Rahul Sharma",
            title = "Bus Started Trip",
            message = "BUS-04 has departed from the school depot for morning pickup.",
            time = "Today, 07:05 AM",
            childId = "rahul",
            isRead = true
        ),
        SafeRideNotification(
            id = "n5",
            prefKey = NotificationPrefKey.DROPPED,
            type = "Student Dropped",
            childName = "Ananya Sharma",
            title = "Ananya Dropped Off",
            message = "Ananya Sharma was safely dropped off at Central Park yesterday at 03:45 PM.",
            time = "Dec 05, 03:45 PM",
            childId = "ananya",
            isRead = true
        )
    )

    val defaultNotificationPrefs: Map<String, ChildNotificationPrefs> = mapOf(
        "rahul" to ChildNotificationPrefs(
            busStarted = true,
            busNearStop = true,
            picked = true,
            dropped = true,
            absent = true,
            nearStopIntervalMinutes = 10
        ),
        "ananya" to ChildNotificationPrefs(
            busStarted = true,
            busNearStop = true,
            picked = false,
            dropped = true,
            absent = true,
            nearStopIntervalMinutes = 15
        ),
        "kabir" to ChildNotificationPrefs(
            busStarted = false,
            busNearStop = false,
            picked = true,
            dropped = true,
            absent = true,
            nearStopIntervalMinutes = 5
        )
    )

    val intervalOptions = listOf(5, 10, 15, 20, 30)
}
