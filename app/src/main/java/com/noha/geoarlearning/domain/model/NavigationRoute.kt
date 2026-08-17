package com.noha.geoarlearning.domain.model

import com.noha.geoar.core.model.GeoPoint

/**
 * Walking route from Google Directions.
 *
 * - [mapPolyline]: full street-following geometry for Google Maps drawing
 * - [waypoints]: lightly spaced points for AR navigation waypoint following
 * - [isStreetRoute]: true only when returned by Directions API (never a straight line)
 */
data class NavigationRoute(
    val waypoints: List<GeoPoint>,
    val totalDistanceMeters: Double,
    val totalDurationSeconds: Int,
    val encodedPolyline: String? = null,
    val mapPolyline: List<GeoPoint> = waypoints,
    val isStreetRoute: Boolean = false
) {
    val isEmpty: Boolean get() = mapPolyline.size < 2 && waypoints.size < 2

    val walkMinutes: Int
        get() = (totalDurationSeconds / 60).coerceAtLeast(1)
}
