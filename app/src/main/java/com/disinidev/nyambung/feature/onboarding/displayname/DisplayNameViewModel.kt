package com.disinidev.nyambung.feature.onboarding.displayname

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.settings.DeviceModel
import com.disinidev.nyambung.core.settings.DisplayNameRules
import com.disinidev.nyambung.core.settings.DisplayNameValidation
import com.disinidev.nyambung.core.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DisplayNameViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        @param:DeviceModel deviceModel: String,
    ) : ViewModel() {
        private val mutableUiState = MutableStateFlow(initialState(deviceModel))

        val uiState: StateFlow<DisplayNameUiState> = mutableUiState.asStateFlow()

        fun onAction(action: DisplayNameAction) {
            when (action) {
                is DisplayNameAction.NameChanged -> changeName(action.name)
                DisplayNameAction.SaveClicked -> save()
            }
        }

        private fun changeName(rawName: String) {
            val limitedName = DisplayNameRules.limitedInput(rawName)
            mutableUiState.update { state ->
                state.copy(
                    name = limitedName,
                    validation = DisplayNameRules.validate(limitedName),
                    showsValidation = true,
                )
            }
        }

        private fun save() {
            val state = mutableUiState.value
            if (state.isSaving || state.isSaved) return
            if (state.validation != DisplayNameValidation.VALID) {
                mutableUiState.update { it.copy(showsValidation = true) }
                return
            }
            mutableUiState.update { it.copy(isSaving = true) }
            viewModelScope.launch {
                settingsRepository.setDisplayName(state.name)
                mutableUiState.update { it.copy(isSaving = false, isSaved = true) }
            }
        }

        private fun initialState(deviceModel: String): DisplayNameUiState {
            val defaultName = DisplayNameRules.defaultFromDeviceModel(deviceModel)
            return DisplayNameUiState(
                name = defaultName,
                validation = DisplayNameRules.validate(defaultName),
                showsValidation = false,
                isSaving = false,
                isSaved = false,
            )
        }
    }
