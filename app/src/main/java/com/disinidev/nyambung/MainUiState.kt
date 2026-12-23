package com.disinidev.nyambung

import com.disinidev.nyambung.core.settings.ThemePreference

sealed interface MainUiState {
    data object Loading : MainUiState

    data class Ready(
        val themePreference: ThemePreference,
    ) : MainUiState
}
