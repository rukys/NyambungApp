package com.disinidev.nyambung.core.permission

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionCatalogTest {
    private val bluetoothPermissions =
        listOf(
            "android.permission.BLUETOOTH_SCAN",
            "android.permission.BLUETOOTH_ADVERTISE",
            "android.permission.BLUETOOTH_CONNECT",
        )
    private val coarseLocation = "android.permission.ACCESS_COARSE_LOCATION"
    private val fineLocation = "android.permission.ACCESS_FINE_LOCATION"

    @Test
    fun `microphone needs record audio on every version`() {
        listOf(ANDROID_8, ANDROID_12, ANDROID_16).forEach { sdkInt ->
            assertEquals(
                listOf("android.permission.RECORD_AUDIO"),
                PermissionCatalog.runtimePermissions(PermissionGroup.MICROPHONE, sdkInt),
            )
        }
    }

    @Test
    fun `nearby devices need no runtime permission before android 12`() {
        assertEquals(
            emptyList<String>(),
            PermissionCatalog.runtimePermissions(PermissionGroup.NEARBY_DEVICES, ANDROID_11),
        )
    }

    @Test
    fun `nearby devices need bluetooth permissions on android 12`() {
        assertEquals(
            bluetoothPermissions,
            PermissionCatalog.runtimePermissions(PermissionGroup.NEARBY_DEVICES, ANDROID_12),
        )
        assertEquals(
            bluetoothPermissions,
            PermissionCatalog.runtimePermissions(PermissionGroup.NEARBY_DEVICES, ANDROID_12L),
        )
    }

    @Test
    fun `nearby devices also need nearby wifi devices from android 13`() {
        val expected = bluetoothPermissions + "android.permission.NEARBY_WIFI_DEVICES"

        assertEquals(expected, PermissionCatalog.runtimePermissions(PermissionGroup.NEARBY_DEVICES, ANDROID_13))
        assertEquals(expected, PermissionCatalog.runtimePermissions(PermissionGroup.NEARBY_DEVICES, ANDROID_16))
    }

    @Test
    fun `location before android 10 needs coarse location only`() {
        assertEquals(listOf(coarseLocation), PermissionCatalog.runtimePermissions(PermissionGroup.LOCATION, ANDROID_8))
        assertEquals(listOf(coarseLocation), PermissionCatalog.runtimePermissions(PermissionGroup.LOCATION, ANDROID_9))
    }

    @Test
    fun `location from android 10 to 12L needs coarse and fine location`() {
        listOf(ANDROID_10, ANDROID_11, ANDROID_12, ANDROID_12L).forEach { sdkInt ->
            assertEquals(
                listOf(coarseLocation, fineLocation),
                PermissionCatalog.runtimePermissions(PermissionGroup.LOCATION, sdkInt),
            )
        }
    }

    @Test
    fun `location is not needed from android 13`() {
        assertEquals(emptyList<String>(), PermissionCatalog.runtimePermissions(PermissionGroup.LOCATION, ANDROID_13))
    }

    @Test
    fun `notifications need a runtime permission only from android 13`() {
        assertEquals(
            emptyList<String>(),
            PermissionCatalog.runtimePermissions(PermissionGroup.NOTIFICATIONS, ANDROID_12L),
        )
        assertEquals(
            listOf("android.permission.POST_NOTIFICATIONS"),
            PermissionCatalog.runtimePermissions(PermissionGroup.NOTIFICATIONS, ANDROID_13),
        )
    }

    @Test
    fun `onboarding asks microphone and location before android 12`() {
        assertEquals(
            listOf(PermissionGroup.MICROPHONE, PermissionGroup.LOCATION),
            PermissionCatalog.onboardingGroups(ANDROID_11),
        )
    }

    @Test
    fun `onboarding asks microphone, nearby devices, and location on android 12`() {
        assertEquals(
            listOf(PermissionGroup.MICROPHONE, PermissionGroup.NEARBY_DEVICES, PermissionGroup.LOCATION),
            PermissionCatalog.onboardingGroups(ANDROID_12),
        )
    }

    @Test
    fun `onboarding asks microphone and nearby devices from android 13`() {
        assertEquals(
            listOf(PermissionGroup.MICROPHONE, PermissionGroup.NEARBY_DEVICES),
            PermissionCatalog.onboardingGroups(ANDROID_13),
        )
    }

    @Test
    fun `location service is required up to android 12L`() {
        assertTrue(PermissionCatalog.requiresLocationService(ANDROID_8))
        assertTrue(PermissionCatalog.requiresLocationService(ANDROID_12L))
        assertFalse(PermissionCatalog.requiresLocationService(ANDROID_13))
    }

    private companion object {
        const val ANDROID_8 = 26
        const val ANDROID_9 = 28
        const val ANDROID_10 = 29
        const val ANDROID_11 = 30
        const val ANDROID_12 = 31
        const val ANDROID_12L = 32
        const val ANDROID_13 = 33
        const val ANDROID_16 = 36
    }
}
