package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.JoinAcceptedMessage
import com.disinidev.nyambung.core.protocol.JoinRequestInfo
import com.disinidev.nyambung.core.protocol.MemberId
import com.disinidev.nyambung.core.protocol.MemberListEntry
import com.disinidev.nyambung.core.protocol.MemberListMessage
import com.disinidev.nyambung.core.protocol.ReconnectToken
import com.disinidev.nyambung.core.protocol.RoomInfo

internal class MemberMembership {
    private var displayName = ""
    private var roomInfo: RoomInfo? = null
    private var reconnectToken: ReconnectToken? = null
    private var memberEntries: List<MemberListEntry> = emptyList()

    var selfMemberId: MemberId? = null
        private set

    var isMicrophoneMuted = false

    fun beginJoining(
        roomInfo: RoomInfo,
        displayName: String,
    ) {
        clear()
        this.roomInfo = roomInfo
        this.displayName = displayName
    }

    fun isSameRoom(candidateRoomInfo: RoomInfo): Boolean = roomInfo?.roomId == candidateRoomInfo.roomId

    fun reconnectRequestInfo(): JoinRequestInfo = JoinRequestInfo(displayName, reconnectToken)

    fun onJoinAccepted(message: JoinAcceptedMessage) {
        selfMemberId = message.memberId
        reconnectToken = message.reconnectToken
    }

    fun onMemberList(message: MemberListMessage) {
        memberEntries = message.members
    }

    fun activeRoomOrNull(): ActiveRoom? {
        val joinedRoomInfo = roomInfo ?: return null
        val memberId = selfMemberId ?: return null
        return ActiveRoom(
            roomId = joinedRoomInfo.roomId,
            roomName = joinedRoomInfo.roomName,
            selfMemberId = memberId,
            members = members(memberId),
            roomCapacity = joinedRoomInfo.roomCapacity,
        )
    }

    fun clear() {
        displayName = ""
        roomInfo = null
        reconnectToken = null
        memberEntries = emptyList()
        selfMemberId = null
        isMicrophoneMuted = false
    }

    private fun members(memberId: MemberId): List<Member> {
        val otherMembers = memberEntries.filter { it.memberId != memberId }.map(::toMember)
        val selfMember =
            Member(
                id = memberId,
                displayName = displayName,
                isMicrophoneMuted = isMicrophoneMuted,
                isReconnecting = false,
            )
        val selfIndex = memberEntries.indexOfFirst { it.memberId == memberId }.takeIf { it >= 0 } ?: memberEntries.size
        return otherMembers.toMutableList().apply { add(minOf(selfIndex, size), selfMember) }
    }

    private fun toMember(entry: MemberListEntry): Member =
        Member(
            id = entry.memberId,
            displayName = entry.displayName,
            isMicrophoneMuted = entry.isMicrophoneMuted,
            isReconnecting = entry.isReconnecting,
        )
}
