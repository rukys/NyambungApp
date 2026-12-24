package com.disinidev.nyambung.core.transport

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

class FakePeerTransport internal constructor(
    val endpointId: EndpointId,
    private val network: FakeNearbyNetwork,
) : PeerTransport {
    private val eventChannel = Channel<TransportEvent>(Channel.UNLIMITED)
    private var payloadListener: PayloadListener? = null

    var advertisedEndpointInfo: ByteArray? = null
        private set

    var isDiscovering = false
        private set

    var isInRange = true
        internal set

    var sentPayloadCount = 0
        private set

    override val events: Flow<TransportEvent> = eventChannel.receiveAsFlow()

    override fun setPayloadListener(listener: PayloadListener?) {
        payloadListener = listener
    }

    override suspend fun startAdvertising(endpointInfo: ByteArray): TransportResult {
        if (advertisedEndpointInfo != null) return TransportResult.Failure(TransportFailureReason.ALREADY_ACTIVE)
        advertisedEndpointInfo = endpointInfo.copyOf()
        network.onAdvertisingStarted(this)
        return TransportResult.Success
    }

    override suspend fun stopAdvertising() {
        if (advertisedEndpointInfo == null) return
        advertisedEndpointInfo = null
        network.onAdvertisingStopped(this)
    }

    override suspend fun startDiscovery(): TransportResult {
        if (isDiscovering) return TransportResult.Failure(TransportFailureReason.ALREADY_ACTIVE)
        isDiscovering = true
        network.onDiscoveryStarted(this)
        return TransportResult.Success
    }

    override suspend fun stopDiscovery() {
        isDiscovering = false
    }

    override suspend fun requestConnection(
        endpointId: EndpointId,
        endpointInfo: ByteArray,
    ): TransportResult = network.requestConnection(this, endpointId, endpointInfo)

    override suspend fun acceptConnection(endpointId: EndpointId): TransportResult =
        network.acceptConnection(this, endpointId)

    override suspend fun rejectConnection(endpointId: EndpointId): TransportResult =
        network.rejectConnection(this, endpointId)

    override fun sendPayload(
        endpointId: EndpointId,
        payload: ByteArray,
    ) {
        sentPayloadCount++
        network.sendPayload(this, endpointId, payload)
    }

    override fun sendPayload(
        endpointIds: List<EndpointId>,
        payload: ByteArray,
    ) {
        endpointIds.forEach { sendPayload(it, payload) }
    }

    override fun disconnect(endpointId: EndpointId) {
        network.disconnect(this, endpointId)
    }

    override fun stopAllEndpoints() {
        if (advertisedEndpointInfo != null) {
            advertisedEndpointInfo = null
            network.onAdvertisingStopped(this)
        }
        isDiscovering = false
        network.disconnectAll(this)
    }

    internal fun emit(event: TransportEvent) {
        eventChannel.trySend(event)
    }

    internal fun deliver(
        senderEndpointId: EndpointId,
        payload: ByteArray,
    ) {
        payloadListener?.onPayloadReceived(senderEndpointId, payload)
    }
}
