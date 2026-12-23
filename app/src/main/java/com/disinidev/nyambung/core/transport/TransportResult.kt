package com.disinidev.nyambung.core.transport

sealed interface TransportResult {
    data object Success : TransportResult

    data class Failure(
        val reason: TransportFailureReason,
    ) : TransportResult
}
