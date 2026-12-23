package com.disinidev.nyambung.core.codec

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OpusResultTest {
    @Test
    fun `positive encode result is the packet size`() {
        val encodeResult = OpusEncodeResult(57)

        assertTrue(encodeResult.isSuccess)
        assertEquals(57, encodeResult.encodedSizeBytes)
        assertFalse(encodeResult.isDtxFrame)
        assertNull(encodeResult.error)
    }

    @Test
    fun `encode result of two bytes or less is a dtx frame`() {
        assertTrue(OpusEncodeResult(1).isDtxFrame)
        assertTrue(OpusEncodeResult(2).isDtxFrame)
        assertFalse(OpusEncodeResult(3).isDtxFrame)
    }

    @Test
    fun `negative encode result maps to an opus error`() {
        val encodeResult = OpusEncodeResult(-2)

        assertFalse(encodeResult.isSuccess)
        assertFalse(encodeResult.isDtxFrame)
        assertEquals(OpusError.BUFFER_TOO_SMALL, encodeResult.error)
    }

    @Test(expected = IllegalStateException::class)
    fun `failed encode result has no size`() {
        OpusEncodeResult(-1).encodedSizeBytes
    }

    @Test
    fun `decode result reports samples or error`() {
        assertEquals(320, OpusDecodeResult(320).decodedSampleCount)
        assertEquals(OpusError.INVALID_PACKET, OpusDecodeResult(-4).error)
    }

    @Test
    fun `unknown error code maps to unknown`() {
        assertEquals(OpusError.UNKNOWN, OpusError.fromErrorCode(-99))
    }

    @Test
    fun `voice frame is twenty milliseconds at sixteen kilohertz`() {
        assertEquals(320, VoiceFormat.FRAME_SAMPLE_COUNT)
        assertEquals(640, VoiceFormat.FRAME_SIZE_BYTES)
    }
}
