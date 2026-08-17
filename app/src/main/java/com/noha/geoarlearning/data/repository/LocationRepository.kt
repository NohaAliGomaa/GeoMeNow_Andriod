package com.noha.geoarlearning.data.repository

import android.content.Context
import com.noha.geoar.core.location.LocationProvider
import com.noha.geoar.core.location.LocationSample
import com.noha.geoarlearning.data.filter.LocationFilterPipeline
import com.noha.geoarlearning.data.location.AndroidLocationProvider
import com.noha.geoarlearning.domain.model.FilteredLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapNotNull

/**
 * Wraps the existing [AndroidLocationProvider] with filtering and sensor fusion.
 * Reuses the project's GPS tracking without replacing it.
 */
class LocationRepository(
    context: Context,
    private val locationProvider: LocationProvider = AndroidLocationProvider(context),
    private val sensorRepository: SensorRepository = SensorRepository(context),
    private val filterPipeline: LocationFilterPipeline = LocationFilterPipeline()
) {
    /**
     * Raw location updates from FusedLocationProvider (unchanged behavior).
     */
    fun observeRawLocation(): Flow<LocationSample> =
        locationProvider.observeLocationUpdates()

    /**
     * Filtered location fused with sensor heading.
     *
     * Kalman / jump rejection run only when a new GPS sample arrives.
     * Heading-only updates refresh [FilteredLocation.fusedHeadingDegrees]
     * without re-filtering the same coordinates (avoids over-smoothing).
     */
    fun observeFilteredLocation(): Flow<FilteredLocation> {
        var lastSampleTimestamp = 0L
        var lastFiltered: FilteredLocation? = null

        return combine(
            locationProvider.observeLocationUpdates(),
            sensorRepository.observeFusedHeading()
        ) { sample, heading ->
            val safeHeading = com.noha.geoar.core.model.AngleMath.sanitizeDegrees(
                heading,
                fallback = lastFiltered?.fusedHeadingDegrees ?: 0.0
            )
            if (sample.capturedAtMillis != lastSampleTimestamp) {
                lastSampleTimestamp = sample.capturedAtMillis
                lastFiltered = filterPipeline.process(sample, safeHeading)
                lastFiltered
            } else {
                lastFiltered?.copy(fusedHeadingDegrees = safeHeading)
            }
        }.mapNotNull { it }
    }

    suspend fun getCurrentLocation(): Result<LocationSample> =
        locationProvider.getCurrentLocation()

    fun resetFilters() {
        filterPipeline.reset()
    }
}
