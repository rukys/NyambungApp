package com.disinidev.nyambung.feature.onboarding.permission

sealed interface PermissionAction {
    data object GrantClicked : PermissionAction

    data object OpenSettingsClicked : PermissionAction
}
