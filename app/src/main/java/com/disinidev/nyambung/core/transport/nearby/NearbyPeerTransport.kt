package com.disinidev.nyambung.core.transport.nearby

import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.PayloadListener
import com.disinidev.nyambung.core.transport.PeerTransport
import com.disinidev.nyambung.core.transport.TransportEvent
import com.disinidev.nyambung.core.transport.TransportResult
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject

class NearbyPeerTransport
    @Inject
    constructor(
        private val connectionsClient: ConnectionsClient,
    ) : PeerTransport {
        private val eventChannel = Channel<TransportEvent>(Channel.UNLIMITED)

        @Volatile
        private var payloadListener: PayloadListener? = null

        override val events: Flow<TransportEvent> = eventChannel.receiveAsFlow()

        private val payloadCallback =
            object : PayloadCallback() {
                override fun onPayloadReceived(
                    endpointId: String,
                    payload: Payload,
                ) {
                    val bytes = payload.asBytes() ?: return
                    payloadListener?.onPayloadReceived(EndpointId(endpointId), bytes)
                }

                override fun onPayloadTransferUpdate(
                    endpointId: String,
                    update: PayloadTransferUpdate,
                ) {
                    Unit
                }
            }

        private val connectionLifecycleCallback =
            object : ConnectionLifecycleCallback() {
                override fun onConnectionInitiated(
                    endpointId: String,
                    connectionInfo: ConnectionInfo,
                ) {
                    emit(
                        TransportEvent.ConnectionInitiated(
                            endpointId = EndpointId(endpointId),
                            endpointInfo = connectionInfo.endpointInfo,
                            verificationCode = connectionInfo.authenticationDigits,
                            isIncomingConnection = connectionInfo.isIncomingConnection,
                        ),
                    )
                }

                override fun onConnectionResult(
                    endpointId: String,
                    resolution: ConnectionResolution,
                ) {
                    emit(connectionResultEvent(EndpointId(endpointId), resolution.status.statusCode))
                }

                override fun onDisconnected(endpointId: String) {
                    emit(TransportEvent.Disconnected(EndpointId(endpointId)))
                }
            }

        private val endpointDiscoveryCallback =
            object : EndpointDiscoveryCallback() {
                override fun onEndpointFound(
                    endpointId: String,
                    discoveredEndpointInfo: DiscoveredEndpointInfo,
                ) {
                    if (discoveredEndpointInfo.serviceId != SERVICE_ID) return
                    emit(TransportEvent.EndpointFound(EndpointId(endpointId), discoveredEndpointInfo.endpointInfo))
                }

                override fun onEndpointLost(endpointId: String) {
                    emit(TransportEvent.EndpointLost(EndpointId(endpointId)))
                }
            }

        override fun setPayloadListener(listener: PayloadListener?) {
            payloadListener = listener
        }

        override suspend fun startAdvertising(endpointInfo: ByteArray): TransportResult =
            connectionsClient
                .startAdvertising(endpointInfo, SERVICE_ID, connectionLifecycleCallback, advertisingOptions)
                .awaitTransportResult()

        override suspend fun stopAdvertising() {
            connectionsClient.stopAdvertising()
        }

        override suspend fun startDiscovery(): TransportResult =
            connectionsClient
                .startDiscovery(SERVICE_ID, endpointDiscoveryCallback, discoveryOptions)
                .awaitTransportResult()

        override suspend fun stopDiscovery() {
            connectionsClient.stopDiscovery()
        }

        override suspend fun requestConnection(
            endpointId: EndpointId,
            endpointInfo: ByteArray,
        ): TransportResult =
            connectionsClient
                .requestConnection(endpointInfo, endpointId.value, connectionLifecycleCallback)
                .awaitTransportResult()

        override suspend fun acceptConnection(endpointId: EndpointId): TransportResult =
            connectionsClient.acceptConnection(endpointId.value, payloadCallback).awaitTransportResult()

        override suspend fun rejectConnection(endpointId: EndpointId): TransportResult =
            connectionsClient.rejectConnection(endpointId.value).awaitTransportResult()

        override fun sendPayload(
            endpointId: EndpointId,
            payload: ByteArray,
        ) {
            connectionsClient.sendPayload(endpointId.value, Payload.fromBytes(payload))
        }

        override fun sendPayload(
            endpointIds: List<EndpointId>,
            payload: ByteArray,
        ) {
            if (endpointIds.isEmpty()) return
            connectionsClient.sendPayload(endpointIds.map { it.value }, Payload.fromBytes(payload))
        }

        override fun disconnect(endpointId: EndpointId) {
            connectionsClient.disconnectFromEndpoint(endpointId.value)
        }

        override fun stopAllEndpoints() {
            connectionsClient.stopAllEndpoints()
        }

        private fun emit(event: TransportEvent) {
            eventChannel.trySend(event)
        }

        private fun connectionResultEvent(
            endpointId: EndpointId,
            statusCode: Int,
        ): TransportEvent =
            when (statusCode) {
                ConnectionsStatusCodes.STATUS_OK -> TransportEvent.Connected(endpointId)
                ConnectionsStatusCodes.STATUS_CONNECTION_REJECTED -> TransportEvent.ConnectionRejected(endpointId)
                else -> TransportEvent.ConnectionFailed(endpointId)
            }

        private companion object {
            const val SERVICE_ID = "com.disinidev.nyambung"
            val advertisingOptions: AdvertisingOptions =
                AdvertisingOptions.Builder().setStrategy(Strategy.P2P_STAR).build()
            val discoveryOptions: DiscoveryOptions =
                DiscoveryOptions.Builder().setStrategy(Strategy.P2P_STAR).build()
        }
    }
