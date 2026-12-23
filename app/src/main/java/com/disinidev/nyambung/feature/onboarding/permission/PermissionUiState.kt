package com.disinidev.nyambung.feature.onboarding.permission

import com.disinidev.nyambung.core.permission.PermissionGroup

sealed interface PermissionUiState {
    data class Explaining(
        val group: PermissionGroup,
        val requestedPermissions: List<String>,
    ) : PermissionUiState

    data class Denied(
        val group: PermissionGroup,
        val requestedPermissions: List<String>,
    ) : PermissionUiState

    data object Granted : PermissionUiState
}
