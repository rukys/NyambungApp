package com.disinidev.nyambung.core.transport.nearby

import android.content.Context
import com.disinidev.nyambung.core.transport.PeerTransport
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.ConnectionsClient
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NearbyModule {
    @Binds
    @Singleton
    abstract fun bindPeerTransport(transport: NearbyPeerTransport): PeerTransport

    companion object {
        @Provides
        @Singleton
        fun provideConnectionsClient(
            @ApplicationContext context: Context,
        ): ConnectionsClient = Nearby.getConnectionsClient(context)
    }
}
