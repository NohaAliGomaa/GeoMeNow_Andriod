package com.noha.geoarlearning.arisolation

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds the isolated AR bridge. Swap [ArIsolation.NoOpArBridge] later when
 * GeoMeNow property AR is wired — without touching geoar-core GPS/ARCore code.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ArIsolationModule {

    @Binds
    @Singleton
    abstract fun bindArBridge(impl: ArIsolation.NoOpArBridge): ArIsolation.ArBridge
}
