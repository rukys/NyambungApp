package com.disinidev.nyambung.core.jitter

import org.junit.Assert.assertEquals
import org.junit.Test

class SequenceNumbersTest {
    @Test
    fun `distance is positive going forward across the wrap`() {
        assertEquals(1, SequenceNumbers.distance(65_535, 0))
        assertEquals(3, SequenceNumbers.distance(65_534, 1))
    }

    @Test
    fun `distance is negative going backward across the wrap`() {
        assertEquals(-1, SequenceNumbers.distance(0, 65_535))
    }

    @Test
    fun `next wraps to zero`() {
        assertEquals(0, SequenceNumbers.next(65_535))
        assertEquals(8, SequenceNumbers.next(7))
    }
}
