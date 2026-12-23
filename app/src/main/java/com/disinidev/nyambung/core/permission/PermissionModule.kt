package com.disinidev.nyambung.core.permission

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PermissionModule {
    @Binds
    @Singleton
    abstract fun bindPermissionStatusReader(reader: AndroidPermissionStatusReader): PermissionStatusReader

    @Binds
    @Singleton
    abstract fun bindRadioStatusReader(reader: AndroidRadioStatusReader): RadioStatusReader
}
