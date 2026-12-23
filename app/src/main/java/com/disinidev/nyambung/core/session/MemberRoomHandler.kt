package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.ControlMessageCodec
import com.disinidev.nyambung.core.protocol.DecodeResult
import com.disinidev.nyambung.core.protocol.JoinAcceptedMessage
import com.disinidev.nyambung.core.protocol.JoinRequestInfo
import com.disinidev.nyambung.core.protocol.JoinRequestInfoCodec
import com.disinidev.nyambung.core.protocol.LeaveMessage
import com.disinidev.nyambung.core.protocol.MemberListMessage
import com.disinidev.nyambung.core.protocol.MuteStateMessage
import com.disinidev.nyambung.core.protocol.PingMessage
import com.disinidev.nyambung.core.protocol.PongMessage
import com.disinidev.nyambung.core.protocol.RoomClosedMessage
import com.disinidev.nyambung.core.protocol.RoomFullMessage
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.TransportEvent
import com.disinidev.nyambung.core.transport.TransportResult
import kotlinx.coroutines.Job

internal class MemberRoomHandler(
    private val context: RoomContext,
) {
    private val discovery = MemberDiscovery()
    private val membership = MemberMembership()
    private var hostEndpointId: EndpointId? = null
    private var discoveryHintJob: Job? = null
    private var reconnectTimeoutJob: Job? = null
    private var hasRediscoveredRoom = false

    suspend fun startDiscovery() {
        clear()
        context.transport.stopDiscovery()
        context.state = RoomState.Discovering(rooms = emptyList(), shouldShowNoRoomsHint = false)
        val discoveryResult = context.transport.startDiscovery()
        if (discoveryResult is TransportResult.Failure) {
            end(RoomEndReason.ERROR)
            return
        }
        discoveryHintJob = context.schedule(context.config.discoveryHintDelayMillis, RoomCommand.DiscoveryHintDue)
    }

    suspend fun stopDiscovery() {
        if (context.state !is RoomState.Discovering) return
        context.transport.stopDiscovery()
        clear()
        context.state = RoomState.Idle
    }

    fun showNoRoomsHintIfStillEmpty() {
        val discoveringState = context.state as? RoomState.Discovering ?: return
        if (discoveringState.rooms.isEmpty()) context.state = discoveringState.copy(shouldShowNoRoomsHint = true)
    }

    suspend fun requestToJoin(
        endpointId: EndpointId,
        displayName: String,
    ) {
        if (context.state !is RoomState.Discovering) return
        val discoveredRoom = discovery.roomAt(endpointId) ?: return
        discoveryHintJob?.cancel()
        context.transport.stopDiscovery()
        membership.beginJoining(discoveredRoom.roomInfo, displayName)
        hostEndpointId = endpointId
        context.state = RoomState.AwaitingApproval(discoveredRoom, verificationCode = null)
        val joinRequestInfo = JoinRequestInfo(displayName, reconnectToken = null)
        val requestResult =
            context.transport.requestConnection(
                endpointId,
                JoinRequestInfoCodec.encode(joinRequestInfo),
            )
        if (requestResult is TransportResult.Failure) end(RoomEndReason.ERROR)
    }

    fun cancelJoinRequest() {
        if (context.state !is RoomState.AwaitingApproval) return
        hostEndpointId?.let(context.transport::disconnect)
        clear()
        context.state = RoomState.Idle
    }

    suspend fun leaveRoom() {
        val connectedHostEndpointId = hostEndpointId
        val selfMemberId = membership.selfMemberId
        if (context.state is RoomState.InRoom && connectedHostEndpointId != null && selfMemberId != null) {
            context.send(connectedHostEndpointId, LeaveMessage(selfMemberId))
            context.disconnectAfterGrace(connectedHostEndpointId)
        } else {
            context.transport.stopDiscovery()
            connectedHostEndpointId?.let(context.transport::disconnect)
        }
        clear()
        context.state = RoomState.Idle
    }

    fun setMicrophoneMuted(isMicrophoneMuted: Boolean) {
        membership.isMicrophoneMuted = isMicrophoneMuted
        sendMuteStateIfInRoom()
        publishRoomState()
    }

    suspend fun onTransportEvent(event: TransportEvent) {
        when (event) {
            is TransportEvent.EndpointFound -> onEndpointFound(event)
            is TransportEvent.EndpointLost -> onEndpointLost(event.endpointId)
            is TransportEvent.ConnectionInitiated -> onConnectionInitiated(event)
            is TransportEvent.Connected -> Unit
            is TransportEvent.ConnectionRejected -> onConnectionRefused(event.endpointId, RoomEndReason.JOIN_REJECTED)
            is TransportEvent.ConnectionFailed -> onConnectionRefused(event.endpointId, RoomEndReason.ERROR)
            is TransportEvent.Disconnected -> onDisconnected(event.endpointId)
        }
    }

    fun onPayloadReceived(
        endpointId: EndpointId,
        payload: ByteArray,
    ) {
        if (endpointId != hostEndpointId) return
        val message = (ControlMessageCodec.decode(payload) as? DecodeResult.Decoded)?.value ?: return
        when (message) {
            is JoinAcceptedMessage -> onJoinAccepted(message)

            is MemberListMessage -> onMemberList(message)

            RoomClosedMessage -> end(RoomEndReason.CLOSED_BY_HOST)

            RoomFullMessage -> end(RoomEndReason.ROOM_FULL)

            is PingMessage -> replyToPing(message)

            is PongMessage,
            is MuteStateMessage,
            is LeaveMessage,
            -> Unit
        }
    }

    suspend fun retryReconnect() {
        if (context.state !is RoomState.Reconnecting) return
        context.transport.stopDiscovery()
        context.transport.startDiscovery()
    }

    fun onReconnectTimedOut() {
        if (context.state !is RoomState.Reconnecting) return
        end(if (hasRediscoveredRoom) RoomEndReason.RECONNECT_FAILED else RoomEndReason.HOST_LOST)
    }

    private suspend fun onEndpointFound(event: TransportEvent.EndpointFound) {
        val discoveredRoom = discovery.onEndpointFound(event) ?: return
        when (val currentState = context.state) {
            is RoomState.Discovering -> {
                context.state = currentState.copy(rooms = discovery.joinableRooms, shouldShowNoRoomsHint = false)
            }

            is RoomState.Reconnecting -> {
                reconnectIfSameRoom(discoveredRoom)
            }

            RoomState.Idle,
            is RoomState.Hosting,
            is RoomState.AwaitingApproval,
            is RoomState.InRoom,
            is RoomState.Ended,
            -> {
                Unit
            }
        }
    }

    private fun onEndpointLost(endpointId: EndpointId) {
        discovery.onEndpointLost(endpointId)
        val discoveringState = context.state as? RoomState.Discovering ?: return
        context.state = discoveringState.copy(rooms = discovery.joinableRooms)
    }

    private suspend fun reconnectIfSameRoom(discoveredRoom: DiscoveredRoom) {
        if (hostEndpointId != null || !membership.isSameRoom(discoveredRoom.roomInfo)) return
        hasRediscoveredRoom = true
        hostEndpointId = discoveredRoom.endpointId
        context.transport.stopDiscovery()
        val requestResult =
            context.transport.requestConnection(
                discoveredRoom.endpointId,
                JoinRequestInfoCodec.encode(membership.reconnectRequestInfo()),
            )
        if (requestResult is TransportResult.Failure) scheduleReconnectRetry()
    }

    private suspend fun onConnectionInitiated(event: TransportEvent.ConnectionInitiated) {
        if (event.isIncomingConnection || event.endpointId != hostEndpointId) {
            context.transport.rejectConnection(event.endpointId)
            return
        }
        val awaitingState = context.state as? RoomState.AwaitingApproval
        if (awaitingState != null) context.state = awaitingState.copy(verificationCode = event.verificationCode)
        val acceptResult = context.transport.acceptConnection(event.endpointId)
        if (acceptResult is TransportResult.Failure) onConnectionRefused(event.endpointId, RoomEndReason.ERROR)
    }

    private fun onConnectionRefused(
        endpointId: EndpointId,
        reasonWhileAwaitingApproval: RoomEndReason,
    ) {
        if (endpointId != hostEndpointId) return
        when (context.state) {
            is RoomState.AwaitingApproval -> end(reasonWhileAwaitingApproval)

            is RoomState.Reconnecting -> scheduleReconnectRetry()

            RoomState.Idle,
            is RoomState.Hosting,
            is RoomState.Discovering,
            is RoomState.InRoom,
            is RoomState.Ended,
            -> Unit
        }
    }

    private suspend fun onDisconnected(endpointId: EndpointId) {
        if (endpointId != hostEndpointId) return
        when (context.state) {
            is RoomState.AwaitingApproval -> end(RoomEndReason.ERROR)

            is RoomState.InRoom -> beginReconnecting()

            is RoomState.Reconnecting -> scheduleReconnectRetry()

            RoomState.Idle,
            is RoomState.Hosting,
            is RoomState.Discovering,
            is RoomState.Ended,
            -> Unit
        }
    }

    private suspend fun beginReconnecting() {
        val activeRoom = membership.activeRoomOrNull() ?: return
        hostEndpointId = null
        hasRediscoveredRoom = false
        context.state =
            RoomState.Reconnecting(activeRoom, context.clock.nowMillis() + context.config.reconnectTimeoutMillis)
        reconnectTimeoutJob = context.schedule(context.config.reconnectTimeoutMillis, RoomCommand.ReconnectTimedOut)
        discovery.clear()
        val discoveryResult = context.transport.startDiscovery()
        if (discoveryResult is TransportResult.Failure) scheduleReconnectRetry()
    }

    private fun scheduleReconnectRetry() {
        hostEndpointId = null
        context.schedule(context.config.reconnectRetryDelayMillis, RoomCommand.RetryReconnect)
    }

    private fun onJoinAccepted(message: JoinAcceptedMessage) {
        membership.onJoinAccepted(message)
        reconnectTimeoutJob?.cancel()
        val activeRoom = membership.activeRoomOrNull() ?: return
        context.state = RoomState.InRoom(activeRoom)
        sendMuteStateIfInRoom()
    }

    private fun onMemberList(message: MemberListMessage) {
        membership.onMemberList(message)
        publishRoomState()
    }

    private fun replyToPing(message: PingMessage) {
        val connectedHostEndpointId = hostEndpointId ?: return
        val selfMemberId = membership.selfMemberId ?: return
        context.send(connectedHostEndpointId, PongMessage(selfMemberId, message.pingSequenceNumber))
    }

    private fun sendMuteStateIfInRoom() {
        if (context.state !is RoomState.InRoom) return
        val connectedHostEndpointId = hostEndpointId ?: return
        val selfMemberId = membership.selfMemberId ?: return
        context.send(connectedHostEndpointId, MuteStateMessage(selfMemberId, membership.isMicrophoneMuted))
    }

    private fun publishRoomState() {
        val activeRoom = membership.activeRoomOrNull() ?: return
        when (val currentState = context.state) {
            is RoomState.InRoom -> context.state = RoomState.InRoom(activeRoom)

            is RoomState.Reconnecting -> context.state = currentState.copy(room = activeRoom)

            RoomState.Idle,
            is RoomState.Hosting,
            is RoomState.Discovering,
            is RoomState.AwaitingApproval,
            is RoomState.Ended,
            -> Unit
        }
    }

    private fun end(reason: RoomEndReason) {
        context.transport.stopAllEndpoints()
        clear()
        context.state = RoomState.Ended(reason)
    }

    private fun clear() {
        discoveryHintJob?.cancel()
        reconnectTimeoutJob?.cancel()
        discovery.clear()
        membership.clear()
        hostEndpointId = null
        hasRediscoveredRoom = false
    }
}
