package com.example.data.model

enum class TripDirection(val label: String) {
    PICKUP("Pickup"),
    DROP("Drop")
}

enum class StudentStatus(val label: String) {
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

data class ChildBusInfo(
    val id: String,
    val name: String,
    val initials: String,
    val busCode: String,
    val plateNumber: String,
    val direction: TripDirection,
    val isRunning: Boolean,
    val conductorName: String,
    val routeTime: String,
    val selectedStop: String,
    val etaMinutes: Int?,
    val studentStatus: StudentStatus,
    val statusTime: String,
    val lastUpdatedLabel: String
)

data class BusStopMarker(
    val name: String,
    val mapX: Float,
    val mapY: Float
)

data class AttendanceRecord(
    val date: String,
    val day: String,
    val pickedTime: String?,
    val droppedTime: String?,
    val isAbsent: Boolean
)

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
            studentStatus = StudentStatus.PICKED,
            statusTime = "Picked up at 07:38 AM",
            lastUpdatedLabel = "1 min ago"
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
            studentStatus = StudentStatus.DROPPED,
            statusTime = "Dropped off at 03:45 PM",
            lastUpdatedLabel = "1 min ago"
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
            studentStatus = StudentStatus.ABSENT,
            statusTime = "Marked absent today",
            lastUpdatedLabel = "Trip inactive"
        )
    )

    // Coordinates normalized to 390 x 640 viewport matching Stop_Selection.html
    val busStops = listOf(
        BusStopMarker("City Garden", 95f / 390f, 165f / 640f),
        BusStopMarker("Central Park", 285f / 390f, 165f / 640f),
        BusStopMarker("Green Avenue", 190f / 390f, 260f / 640f),
        BusStopMarker("Oakwood Circle", 88f / 390f, 345f / 640f),
        BusStopMarker("Sunrise Plaza", 292f / 390f, 345f / 640f),
        BusStopMarker("Maple Gate", 190f / 390f, 460f / 640f)
    )

    val attendanceByChild: Map<String, List<AttendanceRecord>> = mapOf(
        "rahul" to listOf(
            AttendanceRecord("Dec 06, 2026", "Today", "07:38 AM", "03:42 PM", false),
            AttendanceRecord("Dec 05, 2026", "Saturday", "07:40 AM", "03:45 PM", false),
            AttendanceRecord("Dec 04, 2026", "Friday", "07:36 AM", "03:40 PM", false),
            AttendanceRecord("Dec 03, 2026", "Thursday", null, null, true),
            AttendanceRecord("Dec 02, 2026", "Wednesday", "07:39 AM", "03:44 PM", false)
        ),
        "ananya" to listOf(
            AttendanceRecord("Dec 06, 2026", "Today", "07:28 AM", "03:45 PM", false),
            AttendanceRecord("Dec 05, 2026", "Saturday", "07:30 AM", "03:48 PM", false),
            AttendanceRecord("Dec 04, 2026", "Friday", null, null, true),
            AttendanceRecord("Dec 03, 2026", "Thursday", "07:29 AM", "03:46 PM", false),
            AttendanceRecord("Dec 02, 2026", "Wednesday", "07:31 AM", "03:44 PM", false)
        ),
        "kabir" to listOf(
            AttendanceRecord("Dec 06, 2026", "Today", null, null, true),
            AttendanceRecord("Dec 05, 2026", "Saturday", "07:48 AM", "03:52 PM", false),
            AttendanceRecord("Dec 04, 2026", "Friday", "07:46 AM", "03:50 PM", false),
            AttendanceRecord("Dec 03, 2026", "Thursday", "07:49 AM", "03:54 PM", false),
            AttendanceRecord("Dec 02, 2026", "Wednesday", null, null, true)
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
