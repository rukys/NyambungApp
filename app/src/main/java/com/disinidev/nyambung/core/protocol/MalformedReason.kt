package com.disinidev.nyambung.core.protocol

enum class MalformedReason {
    TOO_SHORT,
    UNSUPPORTED_VERSION,
    UNKNOWN_MESSAGE_TYPE,
    UNEXPECTED_MESSAGE_TYPE,
    UNEXPECTED_SENDER,
    INVALID_FIELD,
}
