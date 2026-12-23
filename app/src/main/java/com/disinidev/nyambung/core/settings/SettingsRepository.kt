package com.disinidev.nyambung.core.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themePreference: Flow<ThemePreference>

    suspend fun setThemePreference(themePreference: ThemePreference)
}
