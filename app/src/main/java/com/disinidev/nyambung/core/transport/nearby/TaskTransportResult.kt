package com.disinidev.nyambung.core.transport.nearby

import com.disinidev.nyambung.core.transport.TransportFailureReason
import com.disinidev.nyambung.core.transport.TransportResult
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

internal suspend fun Task<Void>.awaitTransportResult(): TransportResult =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { continuation.resume(TransportResult.Success) }
        addOnFailureListener { exception -> continuation.resume(failureResult(exception)) }
        addOnCanceledListener {
            continuation.resume(TransportResult.Failure(TransportFailureReason.OPERATION_FAILED))
        }
    }

private fun failureResult(exception: Exception): TransportResult.Failure {
    val statusCode = (exception as? ApiException)?.statusCode
    return TransportResult.Failure(failureReasonFor(statusCode))
}

private fun failureReasonFor(statusCode: Int?): TransportFailureReason =
    when (statusCode) {
        ConnectionsStatusCodes.STATUS_ALREADY_ADVERTISING,
        ConnectionsStatusCodes.STATUS_ALREADY_DISCOVERING,
        ConnectionsStatusCodes.STATUS_ALREADY_CONNECTED_TO_ENDPOINT,
        -> TransportFailureReason.ALREADY_ACTIVE

        ConnectionsStatusCodes.STATUS_ENDPOINT_UNKNOWN -> TransportFailureReason.ENDPOINT_UNKNOWN

        ConnectionsStatusCodes.STATUS_BLUETOOTH_ERROR,
        ConnectionsStatusCodes.STATUS_RADIO_ERROR,
        -> TransportFailureReason.RADIO_UNAVAILABLE

        else -> TransportFailureReason.OPERATION_FAILED
    }
