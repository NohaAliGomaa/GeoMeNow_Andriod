package com.noha.geoarlearning.domain.geomenow.model.routing

import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation

enum class TravelMode {
    WALK,
    DRIVE,
    TRANSIT
}

data class TravelLegEstimate(
    val durationSeconds: Long,
    val distanceMeters: Double,
    val via: String? = null
)

data class TravelEstimate(
    val distanceMeters: Double,
    val walking: TravelLegEstimate? = null,
    val driving: TravelLegEstimate? = null,
    val transit: TravelLegEstimate? = null
)

data class RouteStep(
    val instruction: String,
    val distanceMeters: Double,
    val maneuver: String? = null
)

data class RouteProgress(
    val percentComplete: Int
)

data class NavigationRoute(
    val distanceMeters: Double,
    val durationSeconds: Long,
    val polyline: String,
    val mode: TravelMode,
    val progress: RouteProgress? = null,
    val steps: List<RouteStep> = emptyList(),
    val gpsAccuracyMeters: Double? = null
)

data class DirectionsRequest(
    val origin: GeoLocation,
    val destinationPropertyId: String? = null,
    val destination: GeoLocation? = null,
    val mode: TravelMode = TravelMode.WALK
)
