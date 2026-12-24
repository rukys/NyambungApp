package com.disinidev.nyambung.core.settings

import com.disinidev.nyambung.core.session.NameValidation
import org.junit.Assert.assertEquals
import org.junit.Test

class DisplayNameRulesTest {
    @Test
    fun `input within the limit is kept`() {
        assertEquals("Budi", DisplayNameRules.limitedInput("Budi"))
    }

    @Test
    fun `input longer than twenty characters is cut`() {
        val limitedInput = DisplayNameRules.limitedInput("A".repeat(25))

        assertEquals("A".repeat(DisplayNameRules.MAX_LENGTH), limitedInput)
    }

    @Test
    fun `characters outside the basic plane count as one`() {
        val rawInput = "\uD835\uDD38".repeat(25)

        val limitedInput = DisplayNameRules.limitedInput(rawInput)

        assertEquals(DisplayNameRules.MAX_LENGTH, DisplayNameRules.length(limitedInput))
        assertEquals("\uD835\uDD38".repeat(DisplayNameRules.MAX_LENGTH), limitedInput)
    }

    @Test
    fun `empty and blank names are invalid`() {
        assertEquals(NameValidation.EMPTY, DisplayNameRules.validate(""))
        assertEquals(NameValidation.EMPTY, DisplayNameRules.validate("   "))
    }

    @Test
    fun `names of one to twenty characters are valid`() {
        assertEquals(NameValidation.VALID, DisplayNameRules.validate("B"))
        assertEquals(NameValidation.VALID, DisplayNameRules.validate("B".repeat(20)))
        assertEquals(NameValidation.VALID, DisplayNameRules.validate("  Budi  "))
    }

    @Test
    fun `names longer than twenty characters are too long`() {
        assertEquals(NameValidation.TOO_LONG, DisplayNameRules.validate("B".repeat(21)))
    }

    @Test
    fun `default name comes from the device model`() {
        assertEquals("2201117TY", DisplayNameRules.defaultFromDeviceModel("2201117TY"))
    }

    @Test
    fun `long device model is cut to twenty characters without trailing spaces`() {
        val defaultName = DisplayNameRules.defaultFromDeviceModel("Galaxy Tab Active 4 Pro 5G")

        assertEquals("Galaxy Tab Active 4", defaultName)
    }

    @Test
    fun `empty device model gives an empty default name`() {
        assertEquals("", DisplayNameRules.defaultFromDeviceModel(""))
    }
}
