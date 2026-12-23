package com.disinidev.nyambung.core.mixer

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioMixerTest {
    private val output = ShortArray(FRAME_SAMPLE_COUNT)

    private fun frameOf(sample: Int): ShortArray = ShortArray(FRAME_SAMPLE_COUNT) { sample.toShort() }

    @Test
    fun `quiet sources are added without change`() {
        val mixer = AudioMixer(FRAME_SAMPLE_COUNT)

        mixer.add(frameOf(1_000))
        mixer.add(frameOf(-3_000))
        mixer.mixInto(output)

        assertArrayEquals(frameOf(-2_000), output)
    }

    @Test
    fun `loud sum stays inside sixteen bits`() {
        val mixer = AudioMixer(FRAME_SAMPLE_COUNT)
        repeat(5) { mixer.add(frameOf(Short.MAX_VALUE.toInt())) }

        mixer.mixInto(output)

        assertTrue(output.all { it > AudioMixer.LIMITER_THRESHOLD && it <= Short.MAX_VALUE })
    }

    @Test
    fun `loud negative sum stays inside sixteen bits`() {
        val mixer = AudioMixer(FRAME_SAMPLE_COUNT)
        repeat(5) { mixer.add(frameOf(Short.MIN_VALUE.toInt())) }

        mixer.mixInto(output)

        assertTrue(output.all { it < -AudioMixer.LIMITER_THRESHOLD && it >= Short.MIN_VALUE })
    }

    @Test
    fun `limiter is symmetric`() {
        val positiveMixer = AudioMixer(FRAME_SAMPLE_COUNT)
        val negativeMixer = AudioMixer(FRAME_SAMPLE_COUNT)
        val negativeOutput = ShortArray(FRAME_SAMPLE_COUNT)
        repeat(2) {
            positiveMixer.add(frameOf(20_000))
            negativeMixer.add(frameOf(-20_000))
        }

        positiveMixer.mixInto(output)
        negativeMixer.mixInto(negativeOutput)

        assertEquals(output.first().toInt(), -negativeOutput.first().toInt())
    }

    @Test
    fun `louder input never comes out quieter`() {
        val quieterMixer = AudioMixer(FRAME_SAMPLE_COUNT)
        val louderMixer = AudioMixer(FRAME_SAMPLE_COUNT)
        val louderOutput = ShortArray(FRAME_SAMPLE_COUNT)
        quieterMixer.add(frameOf(30_000))
        louderMixer.add(frameOf(30_000))
        louderMixer.add(frameOf(10_000))

        quieterMixer.mixInto(output)
        louderMixer.mixInto(louderOutput)

        assertTrue(louderOutput.first() > output.first())
    }

    @Test
    fun `reset removes all sources`() {
        val mixer = AudioMixer(FRAME_SAMPLE_COUNT)
        mixer.add(frameOf(5_000))

        mixer.reset()
        mixer.mixInto(output)

        assertFalse(mixer.hasSources)
        assertArrayEquals(frameOf(0), output)
    }

    @Test
    fun `added source is tracked`() {
        val mixer = AudioMixer(FRAME_SAMPLE_COUNT)

        mixer.add(frameOf(1))

        assertTrue(mixer.hasSources)
    }

    private companion object {
        const val FRAME_SAMPLE_COUNT = 320
    }
}
