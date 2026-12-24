package com.disinidev.nyambung.feature.createroom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.session.NameRules
import com.disinidev.nyambung.core.session.NameValidation
import com.disinidev.nyambung.core.session.RoomStateMachine
import com.disinidev.nyambung.core.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateRoomViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
        private val roomStateMachine: RoomStateMachine,
    ) : ViewModel() {
        private val roomNameRules = NameRules.roomName
        private var hasEditedRoomName = false
        private val mutableUiState =
            MutableStateFlow(
                CreateRoomUiState(
                    roomName = "",
                    validation = NameValidation.EMPTY,
                    showsValidation = false,
                    isOpened = false,
                ),
            )

        val uiState: StateFlow<CreateRoomUiState> = mutableUiState.asStateFlow()

        init {
            viewModelScope.launch {
                val displayName = settingsRepository.displayName.first().orEmpty()
                if (!hasEditedRoomName) setRoomName(displayName, showsValidation = false)
            }
        }

        fun onAction(action: CreateRoomAction) {
            when (action) {
                is CreateRoomAction.RoomNameChanged -> {
                    hasEditedRoomName = true
                    setRoomName(action.roomName, showsValidation = true)
                }

                CreateRoomAction.OpenRoomClicked -> {
                    openRoom()
                }

                CreateRoomAction.BackClicked -> {
                    Unit
                }
            }
        }

        private fun setRoomName(
            rawRoomName: String,
            showsValidation: Boolean,
        ) {
            val limitedRoomName = roomNameRules.limitedInput(rawRoomName)
            mutableUiState.update { state ->
                state.copy(
                    roomName = limitedRoomName,
                    validation = roomNameRules.validate(limitedRoomName),
                    showsValidation = showsValidation,
                )
            }
        }

        private fun openRoom() {
            val state = mutableUiState.value
            if (state.isOpened) return
            if (state.validation != NameValidation.VALID) {
                mutableUiState.update { it.copy(showsValidation = true) }
                return
            }
            mutableUiState.update { it.copy(isOpened = true) }
            viewModelScope.launch {
                val displayName = settingsRepository.displayName.first().orEmpty()
                roomStateMachine.startHosting(displayName = displayName, roomName = state.roomName.trim())
            }
        }
    }
