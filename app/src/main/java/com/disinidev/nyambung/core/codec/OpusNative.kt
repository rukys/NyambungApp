package com.disinidev.nyambung.core.codec

@Suppress("LongParameterList")
internal object OpusNative {
    private const val NATIVE_LIBRARY_NAME = "nyambung_codec"

    init {
        System.loadLibrary(NATIVE_LIBRARY_NAME)
    }

    @JvmStatic
    external fun versionName(): String

    @JvmStatic
    external fun encoderCreate(
        sampleRateHz: Int,
        channelCount: Int,
        bitrateBitsPerSecond: Int,
        complexity: Int,
        isDtxEnabled: Boolean,
        errorCodeHolder: IntArray,
    ): Long

    @JvmStatic
    external fun encoderEncode(
        encoderHandle: Long,
        pcmFrame: ShortArray,
        frameSampleCount: Int,
        packetBuffer: ByteArray,
        packetBufferSizeBytes: Int,
    ): Int

    @JvmStatic
    external fun encoderDestroy(encoderHandle: Long)

    @JvmStatic
    external fun decoderCreate(
        sampleRateHz: Int,
        channelCount: Int,
        errorCodeHolder: IntArray,
    ): Long

    @JvmStatic
    external fun decoderDecode(
        decoderHandle: Long,
        packet: ByteArray,
        packetSizeBytes: Int,
        pcmOutput: ShortArray,
        frameSampleCapacity: Int,
    ): Int

    @JvmStatic
    external fun decoderConceal(
        decoderHandle: Long,
        pcmOutput: ShortArray,
        frameSampleCount: Int,
    ): Int

    @JvmStatic
    external fun decoderDestroy(decoderHandle: Long)
}
