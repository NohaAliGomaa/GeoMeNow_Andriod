package com.noha.geoar.core.location

import kotlinx.coroutines.flow.Flow

interface LocationProvider {
    suspend fun getCurrentLocation(): Result<LocationSample>
    fun observeLocationUpdates(): Flow<LocationSample>
}
