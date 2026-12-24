package com.disinidev.nyambung.feature.onboarding.displayname

import com.disinidev.nyambung.core.session.NameValidation

data class DisplayNameUiState(
    val name: String,
    val validation: NameValidation,
    val showsValidation: Boolean,
    val isSaving: Boolean,
    val isSaved: Boolean,
)
