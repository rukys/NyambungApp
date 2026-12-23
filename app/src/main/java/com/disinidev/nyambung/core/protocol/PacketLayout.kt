package com.disinidev.nyambung.core.protocol

object PacketLayout {
    const val PROTOCOL_VERSION = 1
    const val VERSION_OFFSET = 0
    const val MESSAGE_TYPE_OFFSET = 1
    const val SENDER_ID_OFFSET = 2
    const val FLAGS_OFFSET = 3
    const val SEQUENCE_NUMBER_OFFSET = 4
    const val TIMESTAMP_OFFSET = 6
    const val HEADER_SIZE_BYTES = 10
    const val NO_FLAGS = 0
    const val SEQUENCE_NUMBER_MODULO = 65_536
    const val TIMESTAMP_MODULO = 4_294_967_296L
    const val MAX_OPUS_PACKET_SIZE_BYTES = 1_275
    const val MAX_PACKET_SIZE_BYTES = HEADER_SIZE_BYTES + MAX_OPUS_PACKET_SIZE_BYTES
    const val MAX_TEXT_SIZE_BYTES = 255
}
