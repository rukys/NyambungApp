package com.disinidev.nyambung.feature.onboarding.permission

import androidx.lifecycle.ViewModel
import com.disinidev.nyambung.core.permission.PermissionGroup
import com.disinidev.nyambung.core.permission.PermissionStatusReader
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel
    @Inject
    constructor(
        private val permissionStatusReader: PermissionStatusReader,
    ) : ViewModel() {
        private var requestedGroup: PermissionGroup? = null
        private var deniedGroup: PermissionGroup? = null
        private val mutableUiState = MutableStateFlow(currentState())

        val uiState: StateFlow<PermissionUiState> = mutableUiState.asStateFlow()

        fun onScreenResumed() {
            mutableUiState.value = currentState()
        }

        fun onRequestStarted() {
            requestedGroup = pendingGroup()
        }

        fun onRequestFinished() {
            val finishedGroup = requestedGroup ?: return
            requestedGroup = null
            if (!permissionStatusReader.isGranted(finishedGroup)) deniedGroup = finishedGroup
            mutableUiState.value = currentState()
        }

        private fun pendingGroup(): PermissionGroup? =
            permissionStatusReader.onboardingGroups.firstOrNull { group ->
                !permissionStatusReader.isGranted(group)
            }

        private fun currentState(): PermissionUiState {
            val group = pendingGroup() ?: return PermissionUiState.Granted
            val requestedPermissions = permissionStatusReader.runtimePermissions(group)
            if (group == deniedGroup) return PermissionUiState.Denied(group, requestedPermissions)
            return PermissionUiState.Explaining(group, requestedPermissions)
        }
    }
