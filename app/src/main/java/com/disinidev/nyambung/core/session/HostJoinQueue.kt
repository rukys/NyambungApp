package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.transport.EndpointId

internal class HostJoinQueue {
    private val pendingByEndpointId = linkedMapOf<EndpointId, JoinRequest>()
    private val approvedByEndpointId = mutableMapOf<EndpointId, JoinRequest>()
    private val reconnectingMemberIdsByEndpointId = mutableMapOf<EndpointId, MemberId>()
    private val turnedAwayEndpointIds = mutableSetOf<EndpointId>()

    val pendingJoinRequests: List<JoinRequest>
        get() = pendingByEndpointId.values.toList()

    val pendingEndpointIds: List<EndpointId>
        get() = pendingByEndpointId.keys.toList()

    val acceptedEndpointIds: List<EndpointId>
        get() = (approvedByEndpointId.keys + reconnectingMemberIdsByEndpointId.keys + turnedAwayEndpointIds).toList()

    fun addPending(joinRequest: JoinRequest) {
        pendingByEndpointId[joinRequest.endpointId] = joinRequest
    }

    fun takePending(endpointId: EndpointId): JoinRequest? = pendingByEndpointId.remove(endpointId)

    fun markApproved(joinRequest: JoinRequest) {
        approvedByEndpointId[joinRequest.endpointId] = joinRequest
    }

    fun markReconnecting(
        endpointId: EndpointId,
        memberId: MemberId,
    ) {
        reconnectingMemberIdsByEndpointId[endpointId] = memberId
    }

    fun markTurnedAway(endpointId: EndpointId) {
        turnedAwayEndpointIds += endpointId
    }

    fun takeAdmission(endpointId: EndpointId): Admission {
        val approvedJoinRequest = approvedByEndpointId.remove(endpointId)
        val reconnectingMemberId = reconnectingMemberIdsByEndpointId.remove(endpointId)
        return when {
            turnedAwayEndpointIds.remove(endpointId) -> Admission.TurnAway
            reconnectingMemberId != null -> Admission.ReturningMember(reconnectingMemberId)
            approvedJoinRequest != null -> Admission.NewMember(approvedJoinRequest)
            else -> Admission.Unknown
        }
    }

    fun forget(endpointId: EndpointId): Boolean {
        val removals =
            listOf(
                pendingByEndpointId.remove(endpointId) != null,
                approvedByEndpointId.remove(endpointId) != null,
                reconnectingMemberIdsByEndpointId.remove(endpointId) != null,
                turnedAwayEndpointIds.remove(endpointId),
            )
        return removals.any { it }
    }

    fun clear() {
        pendingByEndpointId.clear()
        approvedByEndpointId.clear()
        reconnectingMemberIdsByEndpointId.clear()
        turnedAwayEndpointIds.clear()
    }

    sealed interface Admission {
        data class NewMember(
            val joinRequest: JoinRequest,
        ) : Admission

        data class ReturningMember(
            val memberId: MemberId,
        ) : Admission

        data object TurnAway : Admission

        data object Unknown : Admission
    }
}
