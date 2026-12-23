package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.DecodeResult
import com.disinidev.nyambung.core.protocol.RoomInfoCodec
import com.disinidev.nyambung.core.transport.EndpointId
import com.disinidev.nyambung.core.transport.TransportEvent

internal class MemberDiscovery {
    private val roomsByEndpointId = linkedMapOf<EndpointId, DiscoveredRoom>()

    val joinableRooms: List<DiscoveredRoom>
        get() = roomsByEndpointId.values.filterNot { it.roomInfo.isRoomFull }

    fun onEndpointFound(event: TransportEvent.EndpointFound): DiscoveredRoom? {
        val roomInfo = (RoomInfoCodec.decode(event.endpointInfo) as? DecodeResult.Decoded)?.value ?: return null
        val discoveredRoom = DiscoveredRoom(event.endpointId, roomInfo)
        roomsByEndpointId[event.endpointId] = discoveredRoom
        return discoveredRoom
    }

    fun onEndpointLost(endpointId: EndpointId) {
        roomsByEndpointId.remove(endpointId)
    }

    fun roomAt(endpointId: EndpointId): DiscoveredRoom? = roomsByEndpointId[endpointId]

    fun clear() {
        roomsByEndpointId.clear()
    }
}
