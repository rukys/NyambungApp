package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.ControlMessageCodec
import com.disinidev.nyambung.core.protocol.DecodeResult
import com.disinidev.nyambung.core.protocol.JoinAcceptedMessage
import com.disinidev.nyambung.core.protocol.JoinRequestInfo
import com.disinidev.nyambung.core.protocol.JoinRequestInfoCodec
import com.disinidev.nyambung.core.protocol.LeaveMessage
import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.protocol.MemberListMessage
import com.disinidev.nyambung.core.protocol.MuteStateMessage
import com.disinidev.nyambung.core.protocol.PingMessage
import com.disinidev.nyambung.core.protocol.PongMessage
import com.disinidev.nyambung.core.protocol.ReconnectToken
import com.disinidev.nyambung.core.protocol.RoomClosedMessage
import com.disinidev.nyambung.core.protocol.RoomFullMessage
import com.disinidev.nyambung.core.protocol.RoomId
import com.disinidev.nyambung.core.protocol.RoomInfo
import com.disinidev.nyambung.core.protocol.RoomInfoCodec
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.TransportEvent
import com.disinidev.nyambung.core.transport.TransportResult
import kotlinx.coroutines.Job

internal class HostRoomHandler(
    private val context: RoomContext,
) {
    private val hostedMembers = HostedMembers(context.config.roomCapacity)
    private val joinQueue = HostJoinQueue()
    private val pingTracker = HostPingTracker(context.clock)
    private var pingJob: Job? = null
    private var roomId = RoomId(0)
    private var roomName = ""
    private var isAdvertising = false

    suspend fun startHosting(
        displayName: String,
        roomName: String,
    ) {
        clear()
        roomId = RoomId(context.random.nextInt())
        this.roomName = roomName
        hostedMembers.addHost(displayName)
        publishState()
        val advertisingResult = context.transport.startAdvertising(RoomInfoCodec.encode(currentRoomInfo()))
        if (advertisingResult is TransportResult.Failure) {
            endWithError()
            return
        }
        isAdvertising = true
        schedulePing()
    }

    suspend fun acceptJoinRequest(endpointId: EndpointId) {
        val joinRequest = joinQueue.takePending(endpointId) ?: return
        if (hostedMembers.isRoomFull) joinQueue.markTurnedAway(endpointId) else joinQueue.markApproved(joinRequest)
        publishState()
        acceptConnectionOrForget(endpointId)
    }

    suspend fun rejectJoinRequest(endpointId: EndpointId) {
        joinQueue.takePending(endpointId) ?: return
        publishState()
        context.transport.rejectConnection(endpointId)
    }

    suspend fun closeRoom() {
        val connectedEndpointIds = hostedMembers.connectedEndpointIds
        context.send(connectedEndpointIds, RoomClosedMessage)
        connectedEndpointIds.forEach(context::disconnectAfterGrace)
        joinQueue.pendingEndpointIds.forEach { context.transport.rejectConnection(it) }
        joinQueue.acceptedEndpointIds.forEach(context.transport::disconnect)
        stopAdvertisingIfActive()
        clear()
        context.state = RoomState.Idle
    }

    fun setMicrophoneMuted(isMicrophoneMuted: Boolean) {
        hostedMembers.setMicrophoneMuted(MemberId.HOST, isMicrophoneMuted)
        broadcastMemberList()
        publishState()
    }

    suspend fun onTransportEvent(event: TransportEvent) {
        when (event) {
            is TransportEvent.EndpointFound, is TransportEvent.EndpointLost -> Unit
            is TransportEvent.ConnectionInitiated -> onConnectionInitiated(event)
            is TransportEvent.Connected -> onConnected(event.endpointId)
            is TransportEvent.ConnectionRejected, is TransportEvent.ConnectionFailed -> forgetEndpoint(event.endpointId)
            is TransportEvent.Disconnected -> onDisconnected(event.endpointId)
        }
    }

    suspend fun onPayloadReceived(
        endpointId: EndpointId,
        payload: ByteArray,
    ) {
        val memberId = hostedMembers.memberIdAt(endpointId) ?: return
        val message = (ControlMessageCodec.decode(payload) as? DecodeResult.Decoded)?.value ?: return
        if (message.senderId != memberId) return
        when (message) {
            is MuteStateMessage -> setMemberMicrophoneMuted(memberId, message.isMicrophoneMuted)

            is LeaveMessage -> removeLeavingMember(memberId)

            is PongMessage -> recordRoundTrip(memberId, message)

            is JoinAcceptedMessage,
            is MemberListMessage,
            is PingMessage,
            RoomClosedMessage,
            RoomFullMessage,
            -> Unit
        }
    }

    fun sendPing() {
        val connectedEndpointIds = hostedMembers.connectedEndpointIds
        if (connectedEndpointIds.isNotEmpty()) context.send(connectedEndpointIds, pingTracker.nextPing())
        schedulePing()
    }

    suspend fun onReconnectSlotExpired(memberId: MemberId) {
        if (!hostedMembers.isReconnecting(memberId)) return
        hostedMembers.remove(memberId)
        onMembershipChanged()
    }

    private suspend fun onConnectionInitiated(event: TransportEvent.ConnectionInitiated) {
        val joinRequestInfo = joinRequestInfoOrNull(event)
        if (joinRequestInfo == null) {
            context.transport.rejectConnection(event.endpointId)
            return
        }
        val reconnectingMemberId = joinRequestInfo.reconnectToken?.let(hostedMembers::memberIdFor)
        when {
            reconnectingMemberId != null -> {
                joinQueue.markReconnecting(event.endpointId, reconnectingMemberId)
                acceptConnectionOrForget(event.endpointId)
            }

            hostedMembers.isRoomFull -> {
                turnAwayOnConnect(event.endpointId)
            }

            else -> {
                joinQueue.addPending(JoinRequest(event.endpointId, joinRequestInfo.displayName, event.verificationCode))
                publishState()
            }
        }
    }

    private fun joinRequestInfoOrNull(event: TransportEvent.ConnectionInitiated): JoinRequestInfo? {
        if (!event.isIncomingConnection) return null
        return (JoinRequestInfoCodec.decode(event.endpointInfo) as? DecodeResult.Decoded)?.value
    }

    private suspend fun onConnected(endpointId: EndpointId) {
        when (val admission = joinQueue.takeAdmission(endpointId)) {
            is HostJoinQueue.Admission.NewMember -> admitMember(admission.joinRequest)
            is HostJoinQueue.Admission.ReturningMember -> completeReconnection(endpointId, admission.memberId)
            HostJoinQueue.Admission.TurnAway -> sendRoomFull(endpointId)
            HostJoinQueue.Admission.Unknown -> Unit
        }
    }

    private suspend fun admitMember(joinRequest: JoinRequest) {
        if (hostedMembers.isRoomFull) {
            sendRoomFull(joinRequest.endpointId)
            return
        }
        val reconnectToken = ReconnectToken.generate(context.random)
        val memberId = hostedMembers.admit(joinRequest, reconnectToken)
        context.send(joinRequest.endpointId, JoinAcceptedMessage(memberId, reconnectToken))
        onMembershipChanged()
        if (hostedMembers.isRoomFull) turnAwayPendingJoinRequests()
    }

    private suspend fun completeReconnection(
        endpointId: EndpointId,
        memberId: MemberId,
    ) {
        val reconnectToken = hostedMembers.reconnectTokenOf(memberId)
        if (reconnectToken == null) {
            context.transport.disconnect(endpointId)
            return
        }
        hostedMembers.reattach(memberId, endpointId)?.let(context.transport::disconnect)
        context.send(endpointId, JoinAcceptedMessage(memberId, reconnectToken))
        onMembershipChanged()
    }

    private suspend fun onDisconnected(endpointId: EndpointId) {
        if (forgetEndpoint(endpointId)) return
        val memberId = hostedMembers.memberIdAt(endpointId) ?: return
        val reconnectSlotJob =
            context.schedule(context.config.reconnectTimeoutMillis, RoomCommand.ReconnectSlotExpired(memberId))
        hostedMembers.markReconnecting(memberId, reconnectSlotJob)
        onMembershipChanged()
    }

    private fun forgetEndpoint(endpointId: EndpointId): Boolean {
        val wasQueued = joinQueue.forget(endpointId)
        if (wasQueued) publishState()
        return wasQueued
    }

    private suspend fun turnAwayPendingJoinRequests() {
        val pendingEndpointIds = joinQueue.pendingEndpointIds
        pendingEndpointIds.forEach { endpointId ->
            joinQueue.takePending(endpointId)
            turnAwayOnConnect(endpointId)
        }
        publishState()
    }

    private suspend fun turnAwayOnConnect(endpointId: EndpointId) {
        joinQueue.markTurnedAway(endpointId)
        acceptConnectionOrForget(endpointId)
    }

    private fun sendRoomFull(endpointId: EndpointId) {
        context.send(endpointId, RoomFullMessage)
        context.disconnectAfterGrace(endpointId)
    }

    private suspend fun acceptConnectionOrForget(endpointId: EndpointId) {
        val acceptResult = context.transport.acceptConnection(endpointId)
        if (acceptResult is TransportResult.Failure) forgetEndpoint(endpointId)
    }

    private fun setMemberMicrophoneMuted(
        memberId: MemberId,
        isMicrophoneMuted: Boolean,
    ) {
        hostedMembers.setMicrophoneMuted(memberId, isMicrophoneMuted)
        broadcastMemberList()
        publishState()
    }

    private fun recordRoundTrip(
        memberId: MemberId,
        pongMessage: PongMessage,
    ) {
        val roundTripMillis = pingTracker.roundTripMillisOrNull(pongMessage) ?: return
        hostedMembers.setRoundTripMillis(memberId, roundTripMillis)
        publishState()
    }

    private fun schedulePing() {
        pingJob?.cancel()
        pingJob = context.schedule(context.config.pingIntervalMillis, RoomCommand.PingDue)
    }

    private suspend fun removeLeavingMember(memberId: MemberId) {
        hostedMembers.remove(memberId)?.let(context.transport::disconnect)
        onMembershipChanged()
    }

    private suspend fun onMembershipChanged() {
        broadcastMemberList()
        publishState()
        refreshAdvertising()
    }

    private suspend fun refreshAdvertising() {
        stopAdvertisingIfActive()
        if (hostedMembers.isRoomFull && !hostedMembers.hasReconnectingMembers) return
        val advertisingResult = context.transport.startAdvertising(RoomInfoCodec.encode(currentRoomInfo()))
        isAdvertising = advertisingResult is TransportResult.Success
    }

    private suspend fun stopAdvertisingIfActive() {
        if (!isAdvertising) return
        context.transport.stopAdvertising()
        isAdvertising = false
    }

    private fun broadcastMemberList() {
        context.send(hostedMembers.connectedEndpointIds, MemberListMessage(hostedMembers.memberListEntries()))
    }

    private fun publishState() {
        context.state = RoomState.Hosting(activeRoom(), joinQueue.pendingJoinRequests)
    }

    private fun activeRoom(): ActiveRoom =
        ActiveRoom(
            roomId = roomId,
            roomName = roomName,
            selfMemberId = MemberId.HOST,
            members = hostedMembers.members,
            roomCapacity = context.config.roomCapacity,
        )

    private fun currentRoomInfo(): RoomInfo =
        RoomInfo(
            roomId = roomId,
            roomName = roomName,
            memberCount = hostedMembers.count,
            roomCapacity = context.config.roomCapacity,
        )

    private fun endWithError() {
        context.transport.stopAllEndpoints()
        clear()
        context.state = RoomState.Ended(RoomEndReason.ERROR)
    }

    private fun clear() {
        pingJob?.cancel()
        pingJob = null
        pingTracker.clear()
        hostedMembers.clear()
        joinQueue.clear()
        isAdvertising = false
    }
}
