package com.disinidev.nyambung.feature.onboarding.displayname

import com.disinidev.nyambung.core.settings.DisplayNameValidation

data class DisplayNameUiState(
    val name: String,
    val validation: DisplayNameValidation,
    val showsValidation: Boolean,
    val isSaving: Boolean,
    val isSaved: Boolean,
)
