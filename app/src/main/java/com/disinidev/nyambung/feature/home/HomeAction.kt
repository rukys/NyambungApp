package com.disinidev.nyambung.feature.home

import com.disinidev.nyambung.core.permission.RadioRequirement

sealed interface HomeAction {
    data object CreateRoomClicked : HomeAction

    data object FindRoomClicked : HomeAction

    data object SettingsClicked : HomeAction

    data object GrantPermissionClicked : HomeAction

    data class EnableRadioClicked(
        val requirement: RadioRequirement,
    ) : HomeAction
}
