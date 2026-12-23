package com.disinidev.nyambung.feature.onboarding.permission

import com.disinidev.nyambung.MainDispatcherRule
import com.disinidev.nyambung.core.permission.FakePermissionStatusReader
import com.disinidev.nyambung.core.permission.PermissionGroup
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PermissionViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val permissionStatusReader =
        FakePermissionStatusReader(
            onboardingGroups = listOf(PermissionGroup.MICROPHONE, PermissionGroup.NEARBY_DEVICES),
        )

    @Test
    fun `first missing group is explained`() {
        val viewModel = PermissionViewModel(permissionStatusReader)

        assertEquals(
            PermissionUiState.Explaining(PermissionGroup.MICROPHONE, listOf("permission.MICROPHONE")),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `all groups granted gives granted state`() {
        permissionStatusReader.grantedGroups += listOf(PermissionGroup.MICROPHONE, PermissionGroup.NEARBY_DEVICES)

        val viewModel = PermissionViewModel(permissionStatusReader)

        assertEquals(PermissionUiState.Granted, viewModel.uiState.value)
    }

    @Test
    fun `granting a group moves to the next group without marking it denied`() {
        val viewModel = PermissionViewModel(permissionStatusReader)

        viewModel.onRequestStarted()
        permissionStatusReader.grantedGroups += PermissionGroup.MICROPHONE
        viewModel.onRequestFinished()

        assertEquals(
            PermissionUiState.Explaining(PermissionGroup.NEARBY_DEVICES, listOf("permission.NEARBY_DEVICES")),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `refusing a group shows the denied state`() {
        val viewModel = PermissionViewModel(permissionStatusReader)

        viewModel.onRequestStarted()
        viewModel.onRequestFinished()

        assertEquals(
            PermissionUiState.Denied(PermissionGroup.MICROPHONE, listOf("permission.MICROPHONE")),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `granting in system settings continues after the screen resumes`() {
        val viewModel = PermissionViewModel(permissionStatusReader)
        viewModel.onRequestStarted()
        viewModel.onRequestFinished()

        permissionStatusReader.grantedGroups += PermissionGroup.MICROPHONE
        viewModel.onScreenResumed()

        assertEquals(
            PermissionUiState.Explaining(PermissionGroup.NEARBY_DEVICES, listOf("permission.NEARBY_DEVICES")),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `request result without a started request changes nothing`() {
        val viewModel = PermissionViewModel(permissionStatusReader)

        viewModel.onRequestFinished()

        assertEquals(
            PermissionUiState.Explaining(PermissionGroup.MICROPHONE, listOf("permission.MICROPHONE")),
            viewModel.uiState.value,
        )
    }

    @Test
    fun `last group granted gives granted state`() {
        permissionStatusReader.grantedGroups += PermissionGroup.MICROPHONE
        val viewModel = PermissionViewModel(permissionStatusReader)

        viewModel.onRequestStarted()
        permissionStatusReader.grantedGroups += PermissionGroup.NEARBY_DEVICES
        viewModel.onRequestFinished()

        assertEquals(PermissionUiState.Granted, viewModel.uiState.value)
    }
}
