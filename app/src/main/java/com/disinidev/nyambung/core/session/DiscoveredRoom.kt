package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.protocol.RoomInfo
import com.disinidev.nyambung.core.transport.EndpointId

data class DiscoveredRoom(
    val endpointId: EndpointId,
    val roomInfo: RoomInfo,
)
