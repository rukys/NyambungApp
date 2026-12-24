package com.disinidev.nyambung.core.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.disinidev.nyambung.core.session.NameValidation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class DefaultSettingsRepository
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) : SettingsRepository {
        override val themePreference: Flow<ThemePreference> =
            storedPreferences()
                .map { preferences -> themePreferenceFrom(preferences[themePreferenceKey]) }
                .distinctUntilChanged()

        override val displayName: Flow<String?> =
            storedPreferences()
                .map { preferences -> preferences[displayNameKey] }
                .distinctUntilChanged()

        override suspend fun setThemePreference(themePreference: ThemePreference) {
            dataStore.edit { preferences -> preferences[themePreferenceKey] = themePreference.name }
        }

        override suspend fun setDisplayName(displayName: String) {
            val trimmedName = displayName.trim()
            require(DisplayNameRules.validate(trimmedName) == NameValidation.VALID) {
                "Display name must be 1 to ${DisplayNameRules.MAX_LENGTH} characters"
            }
            dataStore.edit { preferences -> preferences[displayNameKey] = trimmedName }
        }

        private fun storedPreferences(): Flow<Preferences> =
            dataStore.data.catch { exception ->
                if (exception !is IOException) throw exception
                emit(emptyPreferences())
            }

        private fun themePreferenceFrom(storedName: String?): ThemePreference =
            ThemePreference.entries.firstOrNull { it.name == storedName } ?: ThemePreference.SYSTEM

        private companion object {
            val themePreferenceKey = stringPreferencesKey("theme_preference")
            val displayNameKey = stringPreferencesKey("display_name")
        }
    }
