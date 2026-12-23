package com.disinidev.nyambung.feature.onboarding.displayname

import com.disinidev.nyambung.MainDispatcherRule
import com.disinidev.nyambung.core.settings.DisplayNameValidation
import com.disinidev.nyambung.core.settings.FakeSettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DisplayNameViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settingsRepository = FakeSettingsRepository()

    private fun createViewModel(deviceModel: String = "2201117TY") =
        DisplayNameViewModel(settingsRepository, deviceModel)

    @Test
    fun `name starts with the device model without showing validation`() {
        val uiState = createViewModel().uiState.value

        assertEquals("2201117TY", uiState.name)
        assertEquals(DisplayNameValidation.VALID, uiState.validation)
        assertFalse(uiState.showsValidation)
    }

    @Test
    fun `typed name is limited to twenty characters`() {
        val viewModel = createViewModel()

        viewModel.onAction(DisplayNameAction.NameChanged("B".repeat(30)))

        assertEquals("B".repeat(20), viewModel.uiState.value.name)
    }

    @Test
    fun `clearing the name shows the empty error`() {
        val viewModel = createViewModel()

        viewModel.onAction(DisplayNameAction.NameChanged(""))

        assertEquals(DisplayNameValidation.EMPTY, viewModel.uiState.value.validation)
        assertTrue(viewModel.uiState.value.showsValidation)
    }

    @Test
    fun `saving an empty name does not store it`() {
        val viewModel = createViewModel(deviceModel = "")

        viewModel.onAction(DisplayNameAction.SaveClicked)

        assertTrue(viewModel.uiState.value.showsValidation)
        assertFalse(viewModel.uiState.value.isSaved)
        assertNull(settingsRepository.displayName.value)
    }

    @Test
    fun `saving a valid name stores it trimmed`() {
        val viewModel = createViewModel()

        viewModel.onAction(DisplayNameAction.NameChanged("  Budi "))
        viewModel.onAction(DisplayNameAction.SaveClicked)

        assertTrue(viewModel.uiState.value.isSaved)
        assertEquals("Budi", settingsRepository.displayName.value)
    }
}
