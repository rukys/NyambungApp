package com.disinidev.nyambung.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.disinidev.nyambung.core.permission.PermissionStatusReader
import com.disinidev.nyambung.core.permission.RadioStatusReader
import com.disinidev.nyambung.core.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        settingsRepository: SettingsRepository,
        radioStatusReader: RadioStatusReader,
        private val permissionStatusReader: PermissionStatusReader,
    ) : ViewModel() {
        private val isPermissionMissing = MutableStateFlow(hasMissingPermission())

        val uiState: StateFlow<HomeUiState> =
            combine(
                settingsRepository.displayName,
                isPermissionMissing,
                radioStatusReader.disabledRadios,
            ) { displayName, permissionMissing, disabledRadios ->
                HomeUiState(
                    displayName = displayName.orEmpty(),
                    isPermissionMissing = permissionMissing,
                    disabledRadios = disabledRadios,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue =
                    HomeUiState(
                        displayName = "",
                        isPermissionMissing = isPermissionMissing.value,
                        disabledRadios = emptyList(),
                    ),
            )

        fun onScreenResumed() {
            isPermissionMissing.value = hasMissingPermission()
        }

        private fun hasMissingPermission(): Boolean =
            permissionStatusReader.onboardingGroups.any { group -> !permissionStatusReader.isGranted(group) }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
