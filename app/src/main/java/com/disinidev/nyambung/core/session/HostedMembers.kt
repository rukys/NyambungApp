package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.protocol.MemberListEntry
import com.disinidev.nyambung.core.protocol.ReconnectToken
import com.disinidev.nyambung.core.transport.EndpointId
import kotlinx.coroutines.Job

internal class HostedMembers(
    private val roomCapacity: Int,
) {
    private val membersById = linkedMapOf<MemberId, HostedMember>()

    val members: List<Member>
        get() = membersById.values.map { it.member }

    val count: Int
        get() = membersById.size

    val isRoomFull: Boolean
        get() = membersById.size >= roomCapacity

    val connectedEndpointIds: List<EndpointId>
        get() = membersById.values.mapNotNull { it.endpointId }

    val hasReconnectingMembers: Boolean
        get() = membersById.values.any { it.member.isReconnecting }

    fun addHost(displayName: String) {
        membersById[MemberId.HOST] = HostedMember(newMember(MemberId.HOST, displayName), null, null, null)
    }

    fun admit(
        joinRequest: JoinRequest,
        reconnectToken: ReconnectToken,
    ): MemberId {
        val memberId = nextFreeMemberId()
        membersById[memberId] =
            HostedMember(newMember(memberId, joinRequest.displayName), joinRequest.endpointId, reconnectToken, null)
        return memberId
    }

    fun memberIdAt(endpointId: EndpointId): MemberId? =
        membersById.values
            .firstOrNull { it.endpointId == endpointId }
            ?.member
            ?.id

    fun memberIdFor(reconnectToken: ReconnectToken): MemberId? =
        membersById.values
            .firstOrNull { it.reconnectToken == reconnectToken }
            ?.member
            ?.id

    fun reconnectTokenOf(memberId: MemberId): ReconnectToken? = membersById[memberId]?.reconnectToken

    fun isReconnecting(memberId: MemberId): Boolean = membersById[memberId]?.member?.isReconnecting == true

    fun markReconnecting(
        memberId: MemberId,
        reconnectSlotJob: Job,
    ) {
        val hostedMember = membersById[memberId] ?: return
        membersById[memberId] =
            hostedMember.copy(
                member = hostedMember.member.copy(isReconnecting = true, roundTripMillis = null),
                endpointId = null,
                reconnectSlotJob = reconnectSlotJob,
            )
    }

    fun reattach(
        memberId: MemberId,
        endpointId: EndpointId,
    ): EndpointId? {
        val hostedMember = membersById[memberId] ?: return null
        hostedMember.reconnectSlotJob?.cancel()
        membersById[memberId] =
            hostedMember.copy(
                member = hostedMember.member.copy(isReconnecting = false),
                endpointId = endpointId,
                reconnectSlotJob = null,
            )
        return hostedMember.endpointId?.takeIf { it != endpointId }
    }

    fun setRoundTripMillis(
        memberId: MemberId,
        roundTripMillis: Long,
    ) {
        val hostedMember = membersById[memberId] ?: return
        membersById[memberId] = hostedMember.copy(member = hostedMember.member.copy(roundTripMillis = roundTripMillis))
    }

    fun setMicrophoneMuted(
        memberId: MemberId,
        isMicrophoneMuted: Boolean,
    ) {
        val hostedMember = membersById[memberId] ?: return
        membersById[memberId] =
            hostedMember.copy(member = hostedMember.member.copy(isMicrophoneMuted = isMicrophoneMuted))
    }

    fun remove(memberId: MemberId): EndpointId? {
        val hostedMember = membersById.remove(memberId) ?: return null
        hostedMember.reconnectSlotJob?.cancel()
        return hostedMember.endpointId
    }

    fun memberListEntries(): List<MemberListEntry> =
        membersById.values.map { hostedMember ->
            MemberListEntry(
                memberId = hostedMember.member.id,
                displayName = hostedMember.member.displayName,
                isMicrophoneMuted = hostedMember.member.isMicrophoneMuted,
                isReconnecting = hostedMember.member.isReconnecting,
            )
        }

    fun clear() {
        membersById.values.forEach { it.reconnectSlotJob?.cancel() }
        membersById.clear()
    }

    private fun nextFreeMemberId(): MemberId =
        (1..MemberId.MAX_VALUE).asSequence().map(::MemberId).first { it !in membersById }

    private fun newMember(
        memberId: MemberId,
        displayName: String,
    ): Member = Member(id = memberId, displayName = displayName, isMicrophoneMuted = false, isReconnecting = false)

    private data class HostedMember(
        val member: Member,
        val endpointId: EndpointId?,
        val reconnectToken: ReconnectToken?,
        val reconnectSlotJob: Job?,
    )
}
