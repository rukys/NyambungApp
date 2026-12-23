package com.disinidev.nyambung.core.settings

object DisplayNameRules {
    const val MAX_LENGTH = 20

    fun limitedInput(rawInput: String): String {
        val codePointCount = rawInput.codePointCount(0, rawInput.length)
        if (codePointCount <= MAX_LENGTH) return rawInput
        return rawInput.substring(0, rawInput.offsetByCodePoints(0, MAX_LENGTH))
    }

    fun validate(input: String): DisplayNameValidation {
        val trimmedName = input.trim()
        return when {
            trimmedName.isEmpty() -> DisplayNameValidation.EMPTY
            length(trimmedName) > MAX_LENGTH -> DisplayNameValidation.TOO_LONG
            else -> DisplayNameValidation.VALID
        }
    }

    fun defaultFromDeviceModel(deviceModel: String): String = limitedInput(deviceModel.trim()).trim()

    fun length(input: String): Int = input.codePointCount(0, input.length)
}
