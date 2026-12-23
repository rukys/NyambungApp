package com.disinidev.nyambung.feature.home

import com.disinidev.nyambung.core.permission.RadioRequirement

data class HomeUiState(
    val displayName: String,
    val isPermissionMissing: Boolean,
    val disabledRadios: List<RadioRequirement>,
)
