package com.disinidev.nyambung.core.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultSettingsRepositoryTest {
    @get:Rule
    val temporaryFolder: TemporaryFolder = TemporaryFolder.builder().assureDeletion().build()

    private fun TestScope.createRepository(): DefaultSettingsRepository {
        val dataStore =
            PreferenceDataStoreFactory.create(
                scope = backgroundScope,
                produceFile = { temporaryFolder.newFile("settings.preferences_pb") },
            )
        return DefaultSettingsRepository(dataStore)
    }

    @Test
    fun `theme preference defaults to system`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = createRepository()

            repository.themePreference.test {
                assertEquals(ThemePreference.SYSTEM, awaitItem())
            }
        }

    @Test
    fun `stored theme preference is emitted`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = createRepository()

            repository.setThemePreference(ThemePreference.DARK)

            repository.themePreference.test {
                assertEquals(ThemePreference.DARK, awaitItem())
            }
        }

    @Test
    fun `changing theme preference emits the new value`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = createRepository()

            repository.themePreference.test {
                assertEquals(ThemePreference.SYSTEM, awaitItem())
                repository.setThemePreference(ThemePreference.LIGHT)
                assertEquals(ThemePreference.LIGHT, awaitItem())
            }
        }
}
