package com.disinidev.nyambung.debugtools.loopback

import android.Manifest
import android.os.Process
import androidx.annotation.RequiresPermission
import com.disinidev.nyambung.core.audio.AudioCapture
import com.disinidev.nyambung.core.audio.AudioPlayback
import com.disinidev.nyambung.core.codec.OpusDecoder
import com.disinidev.nyambung.core.codec.OpusEncodeResult
import com.disinidev.nyambung.core.codec.OpusEncoder
import com.disinidev.nyambung.core.codec.OpusEncoderConfig
import com.disinidev.nyambung.core.codec.VoiceFormat
import com.disinidev.nyambung.core.protocol.PacketLayout
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference

class LoopbackEngine {
    private val isRunning = AtomicBoolean(false)
    private val processedFrameCount = AtomicLong()
    private val dtxFrameCount = AtomicLong()
    private val failedFrameCount = AtomicLong()
    private val encodedByteCount = AtomicLong()
    private val lastFailure = AtomicReference<LoopbackFailure?>(null)
    private val activeEffects = AtomicReference<Set<AudioCapture.VoiceEffect>>(emptySet())
    private var loopbackThread: Thread? = null

    val isActive: Boolean
        get() = isRunning.get()

    val failure: LoopbackFailure?
        get() = lastFailure.get()

    val enabledEffects: Set<AudioCapture.VoiceEffect>
        get() = activeEffects.get()

    val stats: LoopbackStats
        get() =
            LoopbackStats(
                processedFrameCount = processedFrameCount.get(),
                dtxFrameCount = dtxFrameCount.get(),
                failedFrameCount = failedFrameCount.get(),
                encodedByteCount = encodedByteCount.get(),
            )

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun start(encoderConfig: OpusEncoderConfig) {
        if (!isRunning.compareAndSet(false, true)) return
        resetCounters()
        val resources = openResourcesOrNull(encoderConfig)
        if (resources == null) {
            isRunning.set(false)
            return
        }
        activeEffects.set(resources.audioCapture.enabledEffects)
        loopbackThread = Thread({ runLoopback(resources) }, THREAD_NAME).also(Thread::start)
    }

    fun stop() {
        isRunning.set(false)
        loopbackThread?.join(THREAD_JOIN_TIMEOUT_MILLIS)
        loopbackThread = null
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    private fun openResourcesOrNull(encoderConfig: OpusEncoderConfig): LoopbackResources? {
        val encoder = OpusEncoder.create(encoderConfig).codecOrNull()
        val decoder = OpusDecoder.create().codecOrNull()
        val audioCapture = AudioCapture.createOrNull()
        val audioPlayback = AudioPlayback.createOrNull()
        val failure =
            when {
                encoder == null || decoder == null -> LoopbackFailure.CODEC_UNAVAILABLE
                audioCapture == null -> LoopbackFailure.MICROPHONE_UNAVAILABLE
                audioPlayback == null -> LoopbackFailure.SPEAKER_UNAVAILABLE
                else -> return LoopbackResources(encoder, decoder, audioCapture, audioPlayback)
            }
        listOfNotNull(encoder, decoder, audioCapture, audioPlayback).forEach(AutoCloseable::close)
        lastFailure.set(failure)
        return null
    }

    private fun runLoopback(resources: LoopbackResources) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
        resources.use {
            if (resources.audioCapture.start() && resources.audioPlayback.start()) {
                LoopbackFrameProcessor(resources).runUntilStopped()
            } else {
                lastFailure.set(LoopbackFailure.AUDIO_START_FAILED)
            }
        }
        isRunning.set(false)
    }

    private fun resetCounters() {
        processedFrameCount.set(0L)
        dtxFrameCount.set(0L)
        failedFrameCount.set(0L)
        encodedByteCount.set(0L)
        lastFailure.set(null)
        activeEffects.set(emptySet())
    }

    private inner class LoopbackFrameProcessor(
        private val resources: LoopbackResources,
    ) {
        private val capturedFrame = ShortArray(VoiceFormat.FRAME_SAMPLE_COUNT)
        private val decodedFrame = ShortArray(VoiceFormat.FRAME_SAMPLE_COUNT)
        private val silentFrame = ShortArray(VoiceFormat.FRAME_SAMPLE_COUNT)
        private val packetBuffer = ByteArray(PacketLayout.MAX_OPUS_PACKET_SIZE_BYTES)

        fun runUntilStopped() {
            while (isRunning.get()) {
                val capturedSampleCount = resources.audioCapture.readFrameInto(capturedFrame)
                if (capturedSampleCount < 0) {
                    lastFailure.set(LoopbackFailure.MICROPHONE_READ_FAILED)
                    return
                }
                if (capturedSampleCount == VoiceFormat.FRAME_SAMPLE_COUNT) {
                    resources.audioPlayback.writeFrame(roundTripCapturedFrame())
                } else {
                    failedFrameCount.incrementAndGet()
                }
            }
        }

        private fun roundTripCapturedFrame(): ShortArray {
            val encodeResult = resources.encoder.encodeInto(capturedFrame, packetBuffer)
            val roundTrippedFrame = if (encodeResult.isSuccess) frameAfterEncoding(encodeResult) else null
            if (roundTrippedFrame == null) failedFrameCount.incrementAndGet()
            return roundTrippedFrame ?: silentFrame
        }

        private fun frameAfterEncoding(encodeResult: OpusEncodeResult): ShortArray? {
            processedFrameCount.incrementAndGet()
            if (encodeResult.isDtxFrame) {
                dtxFrameCount.incrementAndGet()
                return silentFrame
            }
            encodedByteCount.addAndGet(encodeResult.encodedSizeBytes.toLong())
            val decodeResult = resources.decoder.decodeInto(packetBuffer, encodeResult.encodedSizeBytes, decodedFrame)
            return if (decodeResult.isSuccess) decodedFrame else null
        }
    }

    private companion object {
        const val THREAD_NAME = "nyambung-audio-loopback"
        const val THREAD_JOIN_TIMEOUT_MILLIS = 500L
    }
}
