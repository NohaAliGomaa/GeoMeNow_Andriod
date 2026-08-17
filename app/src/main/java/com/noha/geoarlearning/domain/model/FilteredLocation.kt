package com.noha.geoarlearning.domain.model

import com.noha.geoar.core.location.LocationSample

/**
 * A GPS sample after Kalman filtering, jump rejection, and sensor fusion.
 */
data class FilteredLocation(
    val sample: LocationSample,
    val bearingDegrees: Double,
    val speedMetersPerSecond: Double,
    val fusedHeadingDegrees: Double
)
