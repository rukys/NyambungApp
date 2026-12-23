package com.disinidev.nyambung.core.transport

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FakeNearbyNetwork(
    private val scope: CoroutineScope,
) {
    private val transportsByEndpointId = linkedMapOf<EndpointId, FakePeerTransport>()
    private val connections = mutableListOf<FakeConnection>()
    private var nextVerificationCode = FIRST_VERIFICATION_CODE

    var payloadDelayMillis = 0L
    var shouldFailConnectionRequests = false
    var deliveredPayloadCount = 0
        private set

    fun createTransport(name: String): FakePeerTransport {
        val transport = FakePeerTransport(EndpointId(name), this)
        transportsByEndpointId[transport.endpointId] = transport
        return transport
    }

    fun breakConnection(
        first: FakePeerTransport,
        second: FakePeerTransport,
    ) {
        connectionBetween(first.endpointId, second.endpointId)?.let(::dropConnection)
    }

    fun moveOutOfRange(transport: FakePeerTransport) {
        transport.isInRange = false
        connections.filter { it.involves(transport.endpointId) }.forEach(::dropConnection)
        otherTransports(transport).forEach { other ->
            if (other.isDiscovering && transport.advertisedEndpointInfo != null) {
                other.emit(TransportEvent.EndpointLost(transport.endpointId))
            }
            if (transport.isDiscovering && other.advertisedEndpointInfo != null) {
                transport.emit(TransportEvent.EndpointLost(other.endpointId))
            }
        }
    }

    fun moveIntoRange(transport: FakePeerTransport) {
        transport.isInRange = true
        otherTransports(transport).forEach { other ->
            announce(advertiser = transport, discoverer = other)
            announce(advertiser = other, discoverer = transport)
        }
    }

    internal fun onAdvertisingStarted(advertiser: FakePeerTransport) {
        otherTransports(advertiser).forEach { announce(advertiser = advertiser, discoverer = it) }
    }

    internal fun onAdvertisingStopped(advertiser: FakePeerTransport) {
        otherTransports(advertiser)
            .filter { it.isDiscovering && it.isInRange && advertiser.isInRange }
            .forEach { it.emit(TransportEvent.EndpointLost(advertiser.endpointId)) }
    }

    internal fun onDiscoveryStarted(discoverer: FakePeerTransport) {
        otherTransports(discoverer).forEach { announce(advertiser = it, discoverer = discoverer) }
    }

    internal fun requestConnection(
        requester: FakePeerTransport,
        advertiserEndpointId: EndpointId,
        requesterEndpointInfo: ByteArray,
    ): TransportResult {
        connectionRequestFailureReason(requester, advertiserEndpointId)?.let { return TransportResult.Failure(it) }
        val advertiser = transportAt(advertiserEndpointId)
        val advertisedEndpointInfo = advertiser.advertisedEndpointInfo ?: ByteArray(0)
        val verificationCode = (nextVerificationCode++).toString()
        connections += FakeConnection(requester.endpointId, advertiserEndpointId)
        requester.emit(
            TransportEvent.ConnectionInitiated(
                endpointId = advertiserEndpointId,
                endpointInfo = advertisedEndpointInfo,
                verificationCode = verificationCode,
                isIncomingConnection = false,
            ),
        )
        advertiser.emit(
            TransportEvent.ConnectionInitiated(
                endpointId = requester.endpointId,
                endpointInfo = requesterEndpointInfo.copyOf(),
                verificationCode = verificationCode,
                isIncomingConnection = true,
            ),
        )
        return TransportResult.Success
    }

    private fun connectionRequestFailureReason(
        requester: FakePeerTransport,
        advertiserEndpointId: EndpointId,
    ): TransportFailureReason? {
        val advertiser = transportsByEndpointId[advertiserEndpointId]
        val isReachable =
            advertiser?.advertisedEndpointInfo != null && areInRange(requester, advertiser)
        return when {
            shouldFailConnectionRequests -> {
                TransportFailureReason.OPERATION_FAILED
            }

            !isReachable -> {
                TransportFailureReason.ENDPOINT_UNKNOWN
            }

            connectionBetween(requester.endpointId, advertiserEndpointId) != null -> {
                TransportFailureReason.ALREADY_ACTIVE
            }

            else -> {
                null
            }
        }
    }

    internal fun acceptConnection(
        local: FakePeerTransport,
        remoteEndpointId: EndpointId,
    ): TransportResult {
        val connection =
            connectionBetween(local.endpointId, remoteEndpointId)?.takeUnless { it.isConnected }
                ?: return TransportResult.Failure(TransportFailureReason.ENDPOINT_UNKNOWN)
        connection.acceptedEndpointIds += local.endpointId
        if (connection.acceptedEndpointIds.size == 2) {
            connection.isConnected = true
            transportAt(connection.firstEndpointId).emit(TransportEvent.Connected(connection.secondEndpointId))
            transportAt(connection.secondEndpointId).emit(TransportEvent.Connected(connection.firstEndpointId))
        }
        return TransportResult.Success
    }

    internal fun rejectConnection(
        local: FakePeerTransport,
        remoteEndpointId: EndpointId,
    ): TransportResult {
        val connection =
            connectionBetween(local.endpointId, remoteEndpointId)?.takeUnless { it.isConnected }
                ?: return TransportResult.Failure(TransportFailureReason.ENDPOINT_UNKNOWN)
        connections.remove(connection)
        transportAt(connection.firstEndpointId).emit(TransportEvent.ConnectionRejected(connection.secondEndpointId))
        transportAt(connection.secondEndpointId).emit(TransportEvent.ConnectionRejected(connection.firstEndpointId))
        return TransportResult.Success
    }

    internal fun sendPayload(
        sender: FakePeerTransport,
        receiverEndpointId: EndpointId,
        payload: ByteArray,
    ) {
        val connection = connectionBetween(sender.endpointId, receiverEndpointId)?.takeIf { it.isConnected } ?: return
        val receiver = transportAt(receiverEndpointId)
        val payloadCopy = payload.copyOf()
        scope.launch {
            delay(payloadDelayMillis)
            if (connection in connections) {
                deliveredPayloadCount++
                receiver.deliver(sender.endpointId, payloadCopy)
            }
        }
    }

    internal fun disconnect(
        local: FakePeerTransport,
        remoteEndpointId: EndpointId,
    ) {
        val connection = connectionBetween(local.endpointId, remoteEndpointId) ?: return
        connections.remove(connection)
        transportAt(remoteEndpointId).emit(lostConnectionEvent(connection, local.endpointId))
    }

    internal fun disconnectAll(local: FakePeerTransport) {
        connections
            .filter { it.involves(local.endpointId) }
            .forEach { disconnect(local, it.otherThan(local.endpointId)) }
    }

    private fun dropConnection(connection: FakeConnection) {
        connections.remove(connection)
        transportAt(connection.firstEndpointId).emit(lostConnectionEvent(connection, connection.secondEndpointId))
        transportAt(connection.secondEndpointId).emit(lostConnectionEvent(connection, connection.firstEndpointId))
    }

    private fun lostConnectionEvent(
        connection: FakeConnection,
        remoteEndpointId: EndpointId,
    ): TransportEvent =
        if (connection.isConnected) {
            TransportEvent.Disconnected(remoteEndpointId)
        } else {
            TransportEvent.ConnectionFailed(remoteEndpointId)
        }

    private fun announce(
        advertiser: FakePeerTransport,
        discoverer: FakePeerTransport,
    ) {
        val advertisedEndpointInfo = advertiser.advertisedEndpointInfo ?: return
        if (!discoverer.isDiscovering || !areInRange(advertiser, discoverer)) return
        discoverer.emit(TransportEvent.EndpointFound(advertiser.endpointId, advertisedEndpointInfo.copyOf()))
    }

    private fun areInRange(
        first: FakePeerTransport,
        second: FakePeerTransport,
    ): Boolean = first.isInRange && second.isInRange

    private fun otherTransports(transport: FakePeerTransport): List<FakePeerTransport> =
        transportsByEndpointId.values.filter { it !== transport }

    private fun transportAt(endpointId: EndpointId): FakePeerTransport = transportsByEndpointId.getValue(endpointId)

    private fun connectionBetween(
        first: EndpointId,
        second: EndpointId,
    ): FakeConnection? = connections.firstOrNull { it.involves(first) && it.involves(second) }

    private class FakeConnection(
        val firstEndpointId: EndpointId,
        val secondEndpointId: EndpointId,
    ) {
        val acceptedEndpointIds = mutableSetOf<EndpointId>()
        var isConnected = false

        fun involves(endpointId: EndpointId): Boolean = endpointId == firstEndpointId || endpointId == secondEndpointId

        fun otherThan(endpointId: EndpointId): EndpointId =
            if (endpointId == firstEndpointId) secondEndpointId else firstEndpointId
    }

    private companion object {
        const val FIRST_VERIFICATION_CODE = 1000
    }
}
