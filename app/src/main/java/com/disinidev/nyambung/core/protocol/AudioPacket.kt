package com.disinidev.nyambung.core.protocol

class AudioPacket {
    var senderId: MemberId = MemberId.HOST
    var sequenceNumber: Int = 0
    var timestampSamples: Long = 0L
    val opusBytes: ByteArray = ByteArray(PacketLayout.MAX_OPUS_PACKET_SIZE_BYTES)
    var opusSizeBytes: Int = 0

    fun copyFrom(source: AudioPacket) {
        senderId = source.senderId
        sequenceNumber = source.sequenceNumber
        timestampSamples = source.timestampSamples
        opusSizeBytes = source.opusSizeBytes
        System.arraycopy(source.opusBytes, 0, opusBytes, 0, source.opusSizeBytes)
    }
}
