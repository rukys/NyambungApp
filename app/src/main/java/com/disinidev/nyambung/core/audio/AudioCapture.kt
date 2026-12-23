package com.disinidev.nyambung.core.audio

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.AudioEffect
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import androidx.annotation.RequiresPermission
import com.disinidev.nyambung.core.codec.VoiceFormat

class AudioCapture private constructor(
    private val audioRecord: AudioRecord,
    private val voiceEffects: List<AudioEffect>,
) : AutoCloseable {
    val enabledEffects: Set<VoiceEffect>
        get() = voiceEffects.mapNotNull(::voiceEffectOf).toSet()

    fun start(): Boolean {
        audioRecord.startRecording()
        return audioRecord.recordingState == AudioRecord.RECORDSTATE_RECORDING
    }

    fun stop() {
        if (audioRecord.recordingState == AudioRecord.RECORDSTATE_RECORDING) audioRecord.stop()
    }

    fun readFrameInto(pcmFrame: ShortArray): Int =
        audioRecord.read(pcmFrame, 0, VoiceFormat.FRAME_SAMPLE_COUNT, AudioRecord.READ_BLOCKING)

    override fun close() {
        stop()
        voiceEffects.forEach(AudioEffect::release)
        audioRecord.release()
    }

    private fun voiceEffectOf(audioEffect: AudioEffect): VoiceEffect? =
        when (audioEffect) {
            is AcousticEchoCanceler -> VoiceEffect.ECHO_CANCELER
            is NoiseSuppressor -> VoiceEffect.NOISE_SUPPRESSOR
            is AutomaticGainControl -> VoiceEffect.AUTOMATIC_GAIN_CONTROL
            else -> null
        }

    enum class VoiceEffect {
        ECHO_CANCELER,
        NOISE_SUPPRESSOR,
        AUTOMATIC_GAIN_CONTROL,
    }

    companion object {
        private const val BUFFERED_FRAME_COUNT = 4

        @RequiresPermission(Manifest.permission.RECORD_AUDIO)
        fun createOrNull(): AudioCapture? {
            val audioRecord = buildAudioRecordOrNull() ?: return null
            if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                audioRecord.release()
                return null
            }
            return AudioCapture(audioRecord, attachVoiceEffects(audioRecord.audioSessionId))
        }

        @RequiresPermission(Manifest.permission.RECORD_AUDIO)
        private fun buildAudioRecordOrNull(): AudioRecord? {
            val minimumBufferSizeBytes =
                AudioRecord.getMinBufferSize(
                    VoiceFormat.SAMPLE_RATE_HZ,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                )
            if (minimumBufferSizeBytes <= 0) return null
            val audioFormat =
                AudioFormat
                    .Builder()
                    .setSampleRate(VoiceFormat.SAMPLE_RATE_HZ)
                    .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            return try {
                AudioRecord
                    .Builder()
                    .setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
                    .setAudioFormat(audioFormat)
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

        private fun attachVoiceEffects(audioSessionId: Int): List<AudioEffect> {
            val createdEffects =
                listOfNotNull(
                    if (AcousticEchoCanceler.isAvailable()) AcousticEchoCanceler.create(audioSessionId) else null,
                    if (NoiseSuppressor.isAvailable()) NoiseSuppressor.create(audioSessionId) else null,
                    if (AutomaticGainControl.isAvailable()) AutomaticGainControl.create(audioSessionId) else null,
                )
            val (enabledEffects, failedEffects) =
                createdEffects.partition { audioEffect -> audioEffect.setEnabled(true) == AudioEffect.SUCCESS }
            failedEffects.forEach(AudioEffect::release)
            return enabledEffects
        }
    }
}
