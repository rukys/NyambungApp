package com.disinidev.nyambung.core.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.disinidev.nyambung.core.codec.VoiceFormat

class AudioPlayback private constructor(
    private val audioTrack: AudioTrack,
) : AutoCloseable {
    fun start(): Boolean {
        audioTrack.play()
        return audioTrack.playState == AudioTrack.PLAYSTATE_PLAYING
    }

    fun stop() {
        if (audioTrack.playState == AudioTrack.PLAYSTATE_STOPPED) return
        audioTrack.pause()
        audioTrack.flush()
        audioTrack.stop()
    }

    fun writeFrame(pcmFrame: ShortArray): Int =
        audioTrack.write(pcmFrame, 0, VoiceFormat.FRAME_SAMPLE_COUNT, AudioTrack.WRITE_BLOCKING)

    override fun close() {
        stop()
        audioTrack.release()
    }

    companion object {
        private const val BUFFERED_FRAME_COUNT = 4

        fun createOrNull(): AudioPlayback? {
            val audioTrack = buildAudioTrackOrNull() ?: return null
            if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
                audioTrack.release()
                return null
            }
            return AudioPlayback(audioTrack)
        }

        private fun buildAudioTrackOrNull(): AudioTrack? {
            val minimumBufferSizeBytes =
                AudioTrack.getMinBufferSize(
                    VoiceFormat.SAMPLE_RATE_HZ,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
            if (minimumBufferSizeBytes <= 0) return null
            val audioAttributes =
                AudioAttributes
                    .Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            val audioFormat =
                AudioFormat
                    .Builder()
                    .setSampleRate(VoiceFormat.SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            return try {
                AudioTrack
                    .Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(audioFormat)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                    .setBufferSizeInBytes(
                        maxOf(
                            minimumBufferSizeBytes,
                            VoiceFormat.FRAME_SIZE_BYTES * BUFFERED_FRAME_COUNT,
                        ),
                    ).build()
            } catch (exception: UnsupportedOperationException) {
                null
            }
        }
    }
}
