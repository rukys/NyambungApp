package com.disinidev.nyambung

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.settings.SettingsRepository
import com.disinidev.nyambung.navigation.NyambungDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        private val startDestination = MutableStateFlow<NyambungDestination?>(null)

        val uiState: StateFlow<MainUiState> =
            combine(
                settingsRepository.themePreference,
                startDestination.filterNotNull(),
            ) { themePreference, destination ->
                MainUiState.Ready(themePreference = themePreference, startDestination = destination)
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = MainUiState.Loading,
            )

        init {
            viewModelScope.launch {
                val storedDisplayName = settingsRepository.displayName.first()
                startDestination.value =
                    if (storedDisplayName == null) NyambungDestination.Welcome else NyambungDestination.Home
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
