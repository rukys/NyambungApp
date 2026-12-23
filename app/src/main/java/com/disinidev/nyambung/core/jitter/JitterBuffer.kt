package com.disinidev.nyambung.core.jitter

import com.disinidev.nyambung.core.protocol.AudioPacket

class JitterBuffer(
    private val config: JitterBufferConfig = JitterBufferConfig(),
) {
    private val slots = Array(config.capacityFrameCount) { AudioPacket() }
    private val isSlotFilled = BooleanArray(config.capacityFrameCount)
    private var playbackState = PlaybackState.IDLE
    private var nextPlayoutSequenceNumber = 0
    private var newestSequenceNumber = 0
    private var filledSlotCount = 0
    private var bufferingTickCount = 0
    private var consecutiveEmptyTickCount = 0
    private var stableTickCount = 0
    private var minimumBufferedFrameCountInWindow = Int.MAX_VALUE

    var targetDelayFrameCount: Int = config.initialTargetDelayFrameCount
        private set
    var latePacketCount: Long = 0L
        private set
    var duplicatePacketCount: Long = 0L
        private set
    var concealedFrameCount: Long = 0L
        private set
    var skippedFrameCount: Long = 0L
        private set

    val isPlaying: Boolean
        get() = playbackState == PlaybackState.PLAYING

    val bufferedFrameCount: Int
        get() = filledSlotCount

    fun offer(audioPacket: AudioPacket) {
        when (playbackState) {
            PlaybackState.IDLE -> startBuffering(audioPacket)
            PlaybackState.BUFFERING -> offerWhileBuffering(audioPacket)
            PlaybackState.PLAYING -> offerWhilePlaying(audioPacket)
        }
    }

    fun poll(output: AudioPacket): JitterPollResult =
        when (playbackState) {
            PlaybackState.IDLE -> JitterPollResult.NOT_READY
            PlaybackState.BUFFERING -> pollWhileBuffering(output)
            PlaybackState.PLAYING -> pollWhilePlaying(output)
        }

    fun reset() {
        clearSlots()
        playbackState = PlaybackState.IDLE
        targetDelayFrameCount = config.initialTargetDelayFrameCount
        resetStableWindow()
    }

    private fun startBuffering(audioPacket: AudioPacket) {
        clearSlots()
        nextPlayoutSequenceNumber = audioPacket.sequenceNumber
        newestSequenceNumber = audioPacket.sequenceNumber
        bufferingTickCount = 0
        consecutiveEmptyTickCount = 0
        playbackState = PlaybackState.BUFFERING
        storePacket(audioPacket)
    }

    private fun offerWhileBuffering(audioPacket: AudioPacket) {
        val distanceFromNext = SequenceNumbers.distance(nextPlayoutSequenceNumber, audioPacket.sequenceNumber)
        if (distanceFromNext < 0 && fitsBeforeNewest(audioPacket.sequenceNumber)) {
            nextPlayoutSequenceNumber = audioPacket.sequenceNumber
        }
        storeOrResync(audioPacket)
    }

    private fun offerWhilePlaying(audioPacket: AudioPacket) {
        val distanceFromNext = SequenceNumbers.distance(nextPlayoutSequenceNumber, audioPacket.sequenceNumber)
        if (distanceFromNext < 0) {
            recordLatePacket()
            return
        }
        storeOrResync(audioPacket)
    }

    private fun storeOrResync(audioPacket: AudioPacket) {
        val distanceFromNext = SequenceNumbers.distance(nextPlayoutSequenceNumber, audioPacket.sequenceNumber)
        if (distanceFromNext !in 0 until config.capacityFrameCount) {
            startBuffering(audioPacket)
            return
        }
        storePacket(audioPacket)
    }

    private fun fitsBeforeNewest(sequenceNumber: Int): Boolean =
        SequenceNumbers.distance(sequenceNumber, newestSequenceNumber) < config.capacityFrameCount

    private fun storePacket(audioPacket: AudioPacket) {
        val slotIndex = slotIndexOf(audioPacket.sequenceNumber)
        if (isSlotFilled[slotIndex] && slots[slotIndex].sequenceNumber == audioPacket.sequenceNumber) {
            duplicatePacketCount++
            return
        }
        if (!isSlotFilled[slotIndex]) filledSlotCount++
        slots[slotIndex].copyFrom(audioPacket)
        isSlotFilled[slotIndex] = true
        if (SequenceNumbers.distance(newestSequenceNumber, audioPacket.sequenceNumber) > 0) {
            newestSequenceNumber = audioPacket.sequenceNumber
        }
    }

    private fun pollWhileBuffering(output: AudioPacket): JitterPollResult {
        bufferingTickCount++
        if (bufferingTickCount < targetDelayFrameCount) return JitterPollResult.NOT_READY
        playbackState = PlaybackState.PLAYING
        return pollWhilePlaying(output)
    }

    private fun pollWhilePlaying(output: AudioPacket): JitterPollResult {
        val hasPlayedFrame = takeFrameAt(nextPlayoutSequenceNumber, output)
        nextPlayoutSequenceNumber = SequenceNumbers.next(nextPlayoutSequenceNumber)
        trackStableWindow()
        if (!hasPlayedFrame) return onFrameMissing()
        consecutiveEmptyTickCount = 0
        return JitterPollResult.FRAME
    }

    private fun onFrameMissing(): JitterPollResult {
        if (filledSlotCount == 0) consecutiveEmptyTickCount++
        if (consecutiveEmptyTickCount < config.idleAfterEmptyFrameCount) {
            concealedFrameCount++
            return JitterPollResult.MISSING
        }
        playbackState = PlaybackState.IDLE
        return JitterPollResult.NOT_READY
    }

    private fun takeFrameAt(
        sequenceNumber: Int,
        output: AudioPacket,
    ): Boolean {
        val slotIndex = slotIndexOf(sequenceNumber)
        if (!isSlotFilled[slotIndex] || slots[slotIndex].sequenceNumber != sequenceNumber) return false
        output.copyFrom(slots[slotIndex])
        clearSlot(slotIndex)
        return true
    }

    private fun recordLatePacket() {
        latePacketCount++
        targetDelayFrameCount = minOf(targetDelayFrameCount + 1, config.maximumTargetDelayFrameCount)
        resetStableWindow()
    }

    private fun trackStableWindow() {
        stableTickCount++
        minimumBufferedFrameCountInWindow = minOf(minimumBufferedFrameCountInWindow, filledSlotCount)
        if (stableTickCount < config.stableWindowFrameCount) return
        val hasSpareFrames = minimumBufferedFrameCountInWindow > 0
        if (hasSpareFrames && targetDelayFrameCount > config.minimumTargetDelayFrameCount) {
            targetDelayFrameCount--
            skipNextFrame()
        }
        resetStableWindow()
    }

    private fun skipNextFrame() {
        val slotIndex = slotIndexOf(nextPlayoutSequenceNumber)
        if (isSlotFilled[slotIndex]) clearSlot(slotIndex)
        nextPlayoutSequenceNumber = SequenceNumbers.next(nextPlayoutSequenceNumber)
        skippedFrameCount++
    }

    private fun resetStableWindow() {
        stableTickCount = 0
        minimumBufferedFrameCountInWindow = Int.MAX_VALUE
    }

    private fun clearSlot(slotIndex: Int) {
        isSlotFilled[slotIndex] = false
        filledSlotCount--
    }

    private fun clearSlots() {
        isSlotFilled.fill(false)
        filledSlotCount = 0
    }

    private fun slotIndexOf(sequenceNumber: Int): Int = sequenceNumber and (config.capacityFrameCount - 1)

    private enum class PlaybackState {
        IDLE,
        BUFFERING,
        PLAYING,
    }
}
