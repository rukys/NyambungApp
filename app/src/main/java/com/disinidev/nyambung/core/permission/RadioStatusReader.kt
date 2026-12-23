package com.disinidev.nyambung.core.permission

import kotlinx.coroutines.flow.Flow

interface RadioStatusReader {
    val disabledRadios: Flow<List<RadioRequirement>>
}
