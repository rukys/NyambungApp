package com.disinidev.nyambung.core.permission

class FakePermissionStatusReader(
    override val onboardingGroups: List<PermissionGroup>,
) : PermissionStatusReader {
    val grantedGroups = mutableSetOf<PermissionGroup>()

    override fun runtimePermissions(group: PermissionGroup): List<String> = listOf("permission.${group.name}")

    override fun isGranted(group: PermissionGroup): Boolean = group in grantedGroups
}
