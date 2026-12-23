package com.disinidev.nyambung.core.settings

import kotlinx.coroutines.flow.MutableStateFlow

class FakeSettingsRepository : SettingsRepository {
    override val themePreference = MutableStateFlow(ThemePreference.SYSTEM)

    override val displayName = MutableStateFlow<String?>(null)

    override suspend fun setThemePreference(themePreference: ThemePreference) {
        this.themePreference.value = themePreference
    }

    override suspend fun setDisplayName(displayName: String) {
        this.displayName.value = displayName.trim()
    }
}
