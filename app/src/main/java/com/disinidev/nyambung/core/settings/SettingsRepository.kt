package com.disinidev.nyambung.core.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themePreference: Flow<ThemePreference>

    val displayName: Flow<String?>

    suspend fun setThemePreference(themePreference: ThemePreference)

    suspend fun setDisplayName(displayName: String)
}
