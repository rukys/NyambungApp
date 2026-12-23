package com.disinidev.nyambung.debugtools.loopback

import com.disinidev.nyambung.core.audio.AudioCapture
import com.disinidev.nyambung.core.codec.OpusEncoderConfig

data class LoopbackUiState(
    val selectedBitrateBitsPerSecond: Int = OpusEncoderConfig.DEFAULT_BITRATE_BITS_PER_SECOND,
    val isRunning: Boolean = false,
    val stats: LoopbackStats = LoopbackStats(),
    val enabledEffects: Set<AudioCapture.VoiceEffect> = emptySet(),
    val failure: LoopbackFailure? = null,
    val isMicrophonePermissionDenied: Boolean = false,
) {
    val bitrateOptions: List<Int>
        get() =
            listOf(
                OpusEncoderConfig.DEFAULT_BITRATE_BITS_PER_SECOND,
                OpusEncoderConfig.WEAK_SIGNAL_BITRATE_BITS_PER_SECOND,
            )
}
