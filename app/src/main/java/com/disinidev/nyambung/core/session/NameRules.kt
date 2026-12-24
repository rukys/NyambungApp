package com.disinidev.nyambung.core.session

class NameRules(
    val maxLength: Int,
) {
    fun limitedInput(rawInput: String): String {
        if (length(rawInput) <= maxLength) return rawInput
        return rawInput.substring(0, rawInput.offsetByCodePoints(0, maxLength))
    }

    fun validate(input: String): NameValidation {
        val trimmedName = input.trim()
        return when {
            trimmedName.isEmpty() -> NameValidation.EMPTY
            length(trimmedName) > maxLength -> NameValidation.TOO_LONG
            else -> NameValidation.VALID
        }
    }

    fun length(input: String): Int = input.codePointCount(0, input.length)

    companion object {
        const val DISPLAY_NAME_MAX_LENGTH = 20
        const val ROOM_NAME_MAX_LENGTH = 30

        val displayName = NameRules(DISPLAY_NAME_MAX_LENGTH)
        val roomName = NameRules(ROOM_NAME_MAX_LENGTH)
    }
}
