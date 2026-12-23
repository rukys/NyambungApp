package com.disinidev.nyambung.feature.home

import app.cash.turbine.test
import com.disinidev.nyambung.MainDispatcherRule
import com.disinidev.nyambung.core.permission.FakePermissionStatusReader
import com.disinidev.nyambung.core.permission.FakeRadioStatusReader
import com.disinidev.nyambung.core.permission.PermissionGroup
import com.disinidev.nyambung.core.permission.RadioRequirement
import com.disinidev.nyambung.core.settings.FakeSettingsRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsRepository = FakeSettingsRepository().apply { displayName.value = "Budi" }
    private val radioStatusReader = FakeRadioStatusReader()
    private val permissionStatusReader = FakePermissionStatusReader(listOf(PermissionGroup.MICROPHONE))

    private fun createViewModel() = HomeViewModel(settingsRepository, radioStatusReader, permissionStatusReader)

    @Test
    fun `state shows the display name and disabled radios`() =
        runTest(mainDispatcherRule.testDispatcher) {
            permissionStatusReader.grantedGroups += PermissionGroup.MICROPHONE
            radioStatusReader.disabledRadios.value = listOf(RadioRequirement.BLUETOOTH)

            createViewModel().uiState.test {
                assertEquals(
                    HomeUiState(
                        displayName = "Budi",
                        isPermissionMissing = false,
                        disabledRadios = listOf(RadioRequirement.BLUETOOTH),
                    ),
                    awaitItem(),
                )
            }
        }

    @Test
    fun `missing permission is rechecked when the screen resumes`() =
        runTest(mainDispatcherRule.testDispatcher) {
            val viewModel = createViewModel()

            viewModel.uiState.test {
                assertEquals(true, awaitItem().isPermissionMissing)
                permissionStatusReader.grantedGroups += PermissionGroup.MICROPHONE
                viewModel.onScreenResumed()
                assertEquals(false, awaitItem().isPermissionMissing)
            }
        }
}
