package com.disinidev.nyambung.core.settings

import com.disinidev.nyambung.core.session.NameRules
import com.disinidev.nyambung.core.session.NameValidation

object DisplayNameRules {
    const val MAX_LENGTH = NameRules.DISPLAY_NAME_MAX_LENGTH

    private val nameRules = NameRules.displayName

    fun limitedInput(rawInput: String): String = nameRules.limitedInput(rawInput)

    fun validate(input: String): NameValidation = nameRules.validate(input)

    fun defaultFromDeviceModel(deviceModel: String): String = limitedInput(deviceModel.trim()).trim()

    fun length(input: String): Int = nameRules.length(input)
}
