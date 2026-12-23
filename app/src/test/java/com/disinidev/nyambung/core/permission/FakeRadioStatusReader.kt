package com.disinidev.nyambung.core.permission

import kotlinx.coroutines.flow.MutableStateFlow

class FakeRadioStatusReader : RadioStatusReader {
    override val disabledRadios = MutableStateFlow<List<RadioRequirement>>(emptyList())
}
