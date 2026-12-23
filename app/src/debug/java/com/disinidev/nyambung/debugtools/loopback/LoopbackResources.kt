package com.disinidev.nyambung.debugtools.loopback

import com.disinidev.nyambung.core.audio.AudioCapture
import com.disinidev.nyambung.core.audio.AudioPlayback
import com.disinidev.nyambung.core.codec.OpusDecoder
import com.disinidev.nyambung.core.codec.OpusEncoder

class LoopbackResources(
    val encoder: OpusEncoder,
    val decoder: OpusDecoder,
    val audioCapture: AudioCapture,
    val audioPlayback: AudioPlayback,
) : AutoCloseable {
    override fun close() {
        audioCapture.close()
        audioPlayback.close()
        encoder.close()
        decoder.close()
    }
}
