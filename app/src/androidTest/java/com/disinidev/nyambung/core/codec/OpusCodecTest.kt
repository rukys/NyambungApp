package com.disinidev.nyambung.core.codec

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.disinidev.nyambung.core.protocol.PacketLayout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

@RunWith(AndroidJUnit4::class)
class OpusCodecTest {
    private val encoder = createdOrFail(OpusEncoder.create())
    private val decoder = createdOrFail(OpusDecoder.create())
    private val pcmFrame = ShortArray(VoiceFormat.FRAME_SAMPLE_COUNT)
    private val decodedFrame = ShortArray(VoiceFormat.FRAME_SAMPLE_COUNT)
    private val packetBuffer = ByteArray(PacketLayout.MAX_OPUS_PACKET_SIZE_BYTES)

    @After
    fun closeCodecs() {
        encoder.close()
        decoder.close()
    }

    private fun <T> createdOrFail(result: OpusCreateResult<T>): T =
        when (result) {
            is OpusCreateResult.Created -> result.codec
            is OpusCreateResult.Failed -> throw AssertionError("Codec creation failed with ${result.error}")
        }

    private fun fillWithTone(frameIndex: Int) {
        for (sampleIndex in pcmFrame.indices) {
            val absoluteSampleIndex = frameIndex * VoiceFormat.FRAME_SAMPLE_COUNT + sampleIndex
            val phase = 2 * PI * TONE_FREQUENCY_HZ * absoluteSampleIndex / VoiceFormat.SAMPLE_RATE_HZ
            pcmFrame[sampleIndex] = (sin(phase) * TONE_AMPLITUDE).toInt().toShort()
        }
    }

    private fun rootMeanSquare(samples: ShortArray): Double {
        var sumOfSquares = 0.0
        for (sample in samples) {
            sumOfSquares += sample.toDouble() * sample
        }
        return sqrt(sumOfSquares / samples.size)
    }

    @Test
    fun toneFrameEncodesToAVoicePacket() {
        fillWithTone(frameIndex = 0)

        val encodeResult = encoder.encodeInto(pcmFrame, packetBuffer)

        assertTrue(encodeResult.isSuccess)
        assertFalse(encodeResult.isDtxFrame)
        assertTrue(encodeResult.encodedSizeBytes <= PacketLayout.MAX_OPUS_PACKET_SIZE_BYTES)
    }

    @Test
    fun encodedToneDecodesToAudibleFrames() {
        var lastDecodedEnergy = 0.0
        repeat(WARM_UP_FRAME_COUNT) { frameIndex ->
            fillWithTone(frameIndex)
            val encodeResult = encoder.encodeInto(pcmFrame, packetBuffer)

            val decodeResult = decoder.decodeInto(packetBuffer, encodeResult.encodedSizeBytes, decodedFrame)

            assertEquals(VoiceFormat.FRAME_SAMPLE_COUNT, decodeResult.decodedSampleCount)
            lastDecodedEnergy = rootMeanSquare(decodedFrame)
        }

        assertTrue(lastDecodedEnergy > rootMeanSquare(pcmFrame) * MINIMUM_ENERGY_RATIO)
    }

    @Test
    fun averageToneBitrateStaysNearTheTarget() {
        var totalEncodedBytes = 0
        repeat(ONE_SECOND_FRAME_COUNT) { frameIndex ->
            fillWithTone(frameIndex)
            totalEncodedBytes += encoder.encodeInto(pcmFrame, packetBuffer).encodedSizeBytes
        }

        val measuredBitsPerSecond = totalEncodedBytes * Byte.SIZE_BITS

        assertTrue(measuredBitsPerSecond <= OpusEncoderConfig.DEFAULT_BITRATE_BITS_PER_SECOND * MAXIMUM_BITRATE_RATIO)
    }

    @Test
    fun silenceBecomesDtxFrames() {
        pcmFrame.fill(0)
        var dtxFrameCount = 0
        repeat(ONE_SECOND_FRAME_COUNT) {
            if (encoder.encodeInto(pcmFrame, packetBuffer).isDtxFrame) dtxFrameCount++
        }

        assertTrue(dtxFrameCount > ONE_SECOND_FRAME_COUNT / 2)
    }

    @Test
    fun missingFrameIsConcealed() {
        fillWithTone(frameIndex = 0)
        val encodeResult = encoder.encodeInto(pcmFrame, packetBuffer)
        decoder.decodeInto(packetBuffer, encodeResult.encodedSizeBytes, decodedFrame)

        val concealResult = decoder.concealInto(decodedFrame)

        assertEquals(VoiceFormat.FRAME_SAMPLE_COUNT, concealResult.decodedSampleCount)
    }

    @Test
    fun corruptPacketReturnsInvalidPacket() {
        val corruptPacket = byteArrayOf(CODE_THREE_TOC_WITHOUT_FRAME_COUNT)

        val decodeResult = decoder.decodeInto(corruptPacket, corruptPacket.size, decodedFrame)

        assertFalse(decodeResult.isSuccess)
        assertEquals(OpusError.INVALID_PACKET, decodeResult.error)
    }

    @Test
    fun invalidComplexityFailsToCreateAnEncoder() {
        val createResult = OpusEncoder.create(OpusEncoderConfig(complexity = INVALID_COMPLEXITY))

        assertEquals(OpusCreateResult.Failed(OpusError.BAD_ARGUMENT), createResult)
    }

    @Test(expected = IllegalStateException::class)
    fun encodingAfterCloseFailsClearly() {
        encoder.close()

        encoder.encodeInto(pcmFrame, packetBuffer)
    }

    @Test(expected = IllegalStateException::class)
    fun decodingAfterCloseFailsClearly() {
        decoder.close()

        decoder.concealInto(decodedFrame)
    }

    @Test
    fun closingTwiceIsSafe() {
        encoder.close()
        encoder.close()
        decoder.close()
        decoder.close()

        assertTrue(encoder.isClosed)
        assertTrue(decoder.isClosed)
    }

    private companion object {
        const val TONE_FREQUENCY_HZ = 440.0
        const val TONE_AMPLITUDE = 8_000.0
        const val WARM_UP_FRAME_COUNT = 10
        const val ONE_SECOND_FRAME_COUNT = 50
        const val MINIMUM_ENERGY_RATIO = 0.5
        const val MAXIMUM_BITRATE_RATIO = 1.25
        const val INVALID_COMPLEXITY = 11
        const val CODE_THREE_TOC_WITHOUT_FRAME_COUNT: Byte = 0x03
    }
}
