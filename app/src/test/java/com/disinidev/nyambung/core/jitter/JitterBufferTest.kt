package com.disinidev.nyambung.core.jitter

import com.disinidev.nyambung.core.protocol.AudioPacket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JitterBufferTest {
    private val output = AudioPacket()

    private fun JitterBuffer.offer(sequenceNumber: Int) {
        offer(
            AudioPacket().apply {
                this.sequenceNumber = sequenceNumber
                opusBytes[0] = sequenceNumber.toByte()
                opusSizeBytes = 1
            },
        )
    }

    private fun JitterBuffer.pollDescribed(): String =
        when (poll(output)) {
            JitterPollResult.FRAME -> "frame ${output.sequenceNumber}"
            JitterPollResult.MISSING -> "missing"
            JitterPollResult.NOT_READY -> "not ready"
        }

    private fun JitterBuffer.startPlaying(vararg sequenceNumbers: Int): List<String> {
        sequenceNumbers.forEach { offer(it) }
        return List(INITIAL_TARGET_DELAY_FRAMES) { pollDescribed() }
    }

    @Test
    fun `buffers for the target delay before playing`() {
        val jitterBuffer = JitterBuffer()

        val results = jitterBuffer.startPlaying(0, 1, 2)

        assertEquals(listOf("not ready", "not ready", "frame 0"), results)
        assertTrue(jitterBuffer.isPlaying)
    }

    @Test
    fun `plays packets in sequence order`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0, 1, 2)

        val results =
            (3..6).map { sequenceNumber ->
                jitterBuffer.offer(sequenceNumber)
                jitterBuffer.pollDescribed()
            }

        assertEquals(listOf("frame 1", "frame 2", "frame 3", "frame 4"), results)
    }

    @Test
    fun `reorders packets that arrive out of order`() {
        val jitterBuffer = JitterBuffer()

        val startResults = jitterBuffer.startPlaying(0, 2, 1)
        val results = List(2) { jitterBuffer.pollDescribed() }

        assertEquals("frame 0", startResults.last())
        assertEquals(listOf("frame 1", "frame 2"), results)
    }

    @Test
    fun `earlier packet arriving while buffering becomes the first frame`() {
        val jitterBuffer = JitterBuffer()

        val results = jitterBuffer.startPlaying(1, 0, 2)

        assertEquals("frame 0", results.last())
    }

    @Test
    fun `missing packet asks for concealment`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0, 1, 2, 4)

        val results = List(4) { jitterBuffer.pollDescribed() }

        assertEquals(listOf("frame 1", "frame 2", "missing", "frame 4"), results)
        assertEquals(1L, jitterBuffer.concealedFrameCount)
    }

    @Test
    fun `late packet is dropped and the target delay grows`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0, 1, 2)

        jitterBuffer.offer(0)

        assertEquals(1L, jitterBuffer.latePacketCount)
        assertEquals(INITIAL_TARGET_DELAY_FRAMES + 1, jitterBuffer.targetDelayFrameCount)
        assertEquals("frame 1", jitterBuffer.pollDescribed())
    }

    @Test
    fun `target delay never grows past the maximum`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0, 1, 2)

        repeat(10) { jitterBuffer.offer(0) }

        assertEquals(6, jitterBuffer.targetDelayFrameCount)
    }

    @Test
    fun `duplicate packet is counted and played once`() {
        val jitterBuffer = JitterBuffer()

        jitterBuffer.startPlaying(0, 1, 1, 2)
        val results = List(3) { jitterBuffer.pollDescribed() }

        assertEquals(1L, jitterBuffer.duplicatePacketCount)
        assertEquals(listOf("frame 1", "frame 2", "missing"), results)
    }

    @Test
    fun `sequence numbers keep their order across the wrap at 65535`() {
        val jitterBuffer = JitterBuffer()

        val startResults = jitterBuffer.startPlaying(65_534, 65_535, 0, 1)
        val results = List(3) { jitterBuffer.pollDescribed() }

        assertEquals("frame 65534", startResults.last())
        assertEquals(listOf("frame 65535", "frame 0", "frame 1"), results)
    }

    @Test
    fun `buffer goes idle after five empty ticks`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0, 1, 2)
        List(2) { jitterBuffer.pollDescribed() }

        val results = List(5) { jitterBuffer.pollDescribed() }

        assertEquals(listOf("missing", "missing", "missing", "missing", "not ready"), results)
        assertFalse(jitterBuffer.isPlaying)
    }

    @Test
    fun `buffer starts buffering again after going idle`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0)
        repeat(5) { jitterBuffer.pollDescribed() }

        val results = jitterBuffer.startPlaying(40, 41, 42)

        assertEquals(listOf("not ready", "not ready", "frame 40"), results)
    }

    @Test
    fun `steady stream with spare frames shrinks the target delay by one frame`() {
        val jitterBuffer = JitterBuffer(JitterBufferConfig(stableWindowFrameCount = 10))
        jitterBuffer.startPlaying(0, 1, 2)

        (3..30).forEach { sequenceNumber ->
            jitterBuffer.offer(sequenceNumber)
            jitterBuffer.pollDescribed()
        }

        assertEquals(2, jitterBuffer.targetDelayFrameCount)
        assertEquals(1L, jitterBuffer.skippedFrameCount)
    }

    @Test
    fun `packet far outside the window restarts buffering`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0, 1, 2)

        jitterBuffer.offer(1_000)

        assertFalse(jitterBuffer.isPlaying)
        assertEquals(1, jitterBuffer.bufferedFrameCount)
    }

    @Test
    fun `reset clears frames and target delay`() {
        val jitterBuffer = JitterBuffer()
        jitterBuffer.startPlaying(0, 1, 2)
        jitterBuffer.offer(0)

        jitterBuffer.reset()

        assertEquals(0, jitterBuffer.bufferedFrameCount)
        assertEquals(INITIAL_TARGET_DELAY_FRAMES, jitterBuffer.targetDelayFrameCount)
        assertEquals("not ready", jitterBuffer.pollDescribed())
    }

    private companion object {
        const val INITIAL_TARGET_DELAY_FRAMES = 3
    }
}
