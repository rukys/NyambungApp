package com.disinidev.nyambung.core.service

import android.os.SystemClock
import com.disinidev.nyambung.core.session.MonotonicClock
import com.disinidev.nyambung.core.session.RoomStateMachine
import com.disinidev.nyambung.core.transport.PeerTransport
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.security.SecureRandom
import javax.inject.Singleton
import kotlin.random.asKotlinRandom

@Module
@InstallIn(SingletonComponent::class)
object RoomSessionModule {
    @Provides
    @Singleton
    @SessionDispatcher
    fun provideSessionDispatcher(): CoroutineDispatcher = Dispatchers.Default.limitedParallelism(1)

    @Provides
    @Singleton
    fun provideRoomStateMachine(
        transport: PeerTransport,
        @SessionDispatcher sessionDispatcher: CoroutineDispatcher,
    ): RoomStateMachine =
        RoomStateMachine(
            transport = transport,
            scope = CoroutineScope(SupervisorJob() + sessionDispatcher),
            clock = MonotonicClock { SystemClock.elapsedRealtime() },
            random = SecureRandom().asKotlinRandom(),
        )
}
