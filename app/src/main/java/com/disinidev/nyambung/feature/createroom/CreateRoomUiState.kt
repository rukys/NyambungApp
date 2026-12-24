package com.disinidev.nyambung.feature.createroom

import com.disinidev.nyambung.core.session.NameValidation

data class CreateRoomUiState(
    val roomName: String,
    val validation: NameValidation,
    val showsValidation: Boolean,
    val isOpened: Boolean,
)
