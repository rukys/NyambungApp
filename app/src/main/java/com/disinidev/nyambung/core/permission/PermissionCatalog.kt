package com.disinidev.nyambung.core.permission

object PermissionCatalog {
    private const val ANDROID_10 = 29
    private const val ANDROID_12 = 31
    private const val ANDROID_12L = 32
    private const val ANDROID_13 = 33

    private const val RECORD_AUDIO = "android.permission.RECORD_AUDIO"
    private const val BLUETOOTH_SCAN = "android.permission.BLUETOOTH_SCAN"
    private const val BLUETOOTH_ADVERTISE = "android.permission.BLUETOOTH_ADVERTISE"
    private const val BLUETOOTH_CONNECT = "android.permission.BLUETOOTH_CONNECT"
    private const val NEARBY_WIFI_DEVICES = "android.permission.NEARBY_WIFI_DEVICES"
    private const val ACCESS_COARSE_LOCATION = "android.permission.ACCESS_COARSE_LOCATION"
    private const val ACCESS_FINE_LOCATION = "android.permission.ACCESS_FINE_LOCATION"
    private const val POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS"

    private val onboardingCandidates =
        listOf(
            PermissionGroup.MICROPHONE,
            PermissionGroup.NEARBY_DEVICES,
            PermissionGroup.LOCATION,
        )

    fun runtimePermissions(
        group: PermissionGroup,
        sdkInt: Int,
    ): List<String> =
        when (group) {
            PermissionGroup.MICROPHONE -> listOf(RECORD_AUDIO)
            PermissionGroup.NEARBY_DEVICES -> nearbyDevicePermissions(sdkInt)
            PermissionGroup.LOCATION -> locationPermissions(sdkInt)
            PermissionGroup.NOTIFICATIONS -> notificationPermissions(sdkInt)
        }

    fun onboardingGroups(sdkInt: Int): List<PermissionGroup> =
        onboardingCandidates.filter { group -> runtimePermissions(group, sdkInt).isNotEmpty() }

    fun requiresLocationService(sdkInt: Int): Boolean = sdkInt <= ANDROID_12L

    private fun nearbyDevicePermissions(sdkInt: Int): List<String> =
        buildList {
            if (sdkInt >= ANDROID_12) addAll(listOf(BLUETOOTH_SCAN, BLUETOOTH_ADVERTISE, BLUETOOTH_CONNECT))
            if (sdkInt >= ANDROID_13) add(NEARBY_WIFI_DEVICES)
        }

    private fun locationPermissions(sdkInt: Int): List<String> =
        when {
            sdkInt > ANDROID_12L -> emptyList()
            sdkInt >= ANDROID_10 -> listOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION)
            else -> listOf(ACCESS_COARSE_LOCATION)
        }

    private fun notificationPermissions(sdkInt: Int): List<String> =
        if (sdkInt >= ANDROID_13) listOf(POST_NOTIFICATIONS) else emptyList()
}
