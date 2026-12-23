package com.disinidev.nyambung.core.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun `display name is null before it is saved`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = createRepository()

            repository.displayName.test {
                assertNull(awaitItem())
            }
        }

    @Test
    fun `saved display name is trimmed`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = createRepository()

            repository.setDisplayName("  Budi  ")

            repository.displayName.test {
                assertEquals("Budi", awaitItem())
            }
        }

    @Test
    fun `blank display name is rejected`() =
        runTest(UnconfinedTestDispatcher()) {
            val repository = createRepository()

            val result = runCatching { repository.setDisplayName("   ") }

            assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        }
}
