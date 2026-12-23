package com.disinidev.nyambung.core.transport

import kotlinx.coroutines.flow.Flow

interface PeerTransport {
    val events: Flow<TransportEvent>

    fun setPayloadListener(listener: PayloadListener?)

    suspend fun startAdvertising(endpointInfo: ByteArray): TransportResult

    suspend fun stopAdvertising()

    suspend fun startDiscovery(): TransportResult

    suspend fun stopDiscovery()

    suspend fun requestConnection(
        endpointId: EndpointId,
        endpointInfo: ByteArray,
    ): TransportResult

    suspend fun acceptConnection(endpointId: EndpointId): TransportResult

    suspend fun rejectConnection(endpointId: EndpointId): TransportResult

    fun sendPayload(
        endpointId: EndpointId,
        payload: ByteArray,
    )

    fun sendPayload(
        endpointIds: List<EndpointId>,
        payload: ByteArray,
    )

    fun disconnect(endpointId: EndpointId)

    fun stopAllEndpoints()
}
