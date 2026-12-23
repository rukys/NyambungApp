package com.disinidev.nyambung

import com.disinidev.nyambung.core.settings.ThemePreference
import com.disinidev.nyambung.navigation.NyambungDestination

sealed interface MainUiState {
    data object Loading : MainUiState

    data class Ready(
        val themePreference: ThemePreference,
        val startDestination: NyambungDestination,
    ) : MainUiState
}
