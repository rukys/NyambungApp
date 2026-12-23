package com.disinidev.nyambung.core.session

import com.disinidev.nyambung.core.transport.FakeNearbyNetwork
import com.disinidev.nyambung.core.transport.FakePeerTransport
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class RoomTestHarness(
    private val testScope: TestScope,
    private val config: RoomConfig = RoomConfig(),
) {
    val network = FakeNearbyNetwork(testScope.backgroundScope)

    fun createPhone(name: String): RoomTestPhone {
        val transport = network.createTransport(name)
        val roomStateMachine =
            RoomStateMachine(
                transport = transport,
                scope = testScope.backgroundScope,
                clock = MonotonicClock { testScope.testScheduler.currentTime },
                random = Random(name.hashCode()),
                config = config,
            )
        return RoomTestPhone(transport, roomStateMachine)
    }

    fun settle() {
        testScope.runCurrent()
    }

    fun advanceTimeBy(delayMillis: Long) {
        testScope.advanceTimeBy(delayMillis)
        testScope.runCurrent()
    }

    fun startHostedRoom(
        hostName: String = HOST_NAME,
        roomName: String = ROOM_NAME,
    ): RoomTestPhone {
        val host = createPhone(hostName)
        host.roomStateMachine.startHosting(hostName, roomName)
        settle()
        return host
    }

    fun startDiscovery(name: String): RoomTestPhone {
        val member = createPhone(name)
        member.roomStateMachine.startDiscovery()
        settle()
        return member
    }

    fun requestToJoin(
        host: RoomTestPhone,
        memberName: String,
    ): RoomTestPhone {
        val member = startDiscovery(memberName)
        member.roomStateMachine.requestToJoin(host.endpointId, memberName)
        settle()
        return member
    }

    fun joinRoom(
        host: RoomTestPhone,
        memberName: String,
    ): RoomTestPhone {
        val member = requestToJoin(host, memberName)
        host.roomStateMachine.acceptJoinRequest(member.endpointId)
        settle()
        return member
    }

    companion object {
        const val HOST_NAME = "Rina"
        const val ROOM_NAME = "Touring Puncak"
    }
}
