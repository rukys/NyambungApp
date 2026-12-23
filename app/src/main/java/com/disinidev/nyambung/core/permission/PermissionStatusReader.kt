package com.disinidev.nyambung.core.permission

interface PermissionStatusReader {
    val onboardingGroups: List<PermissionGroup>

    fun runtimePermissions(group: PermissionGroup): List<String>

    fun isGranted(group: PermissionGroup): Boolean
}
