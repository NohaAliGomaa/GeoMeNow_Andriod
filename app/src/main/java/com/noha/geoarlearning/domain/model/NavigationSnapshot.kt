package com.noha.geoarlearning.domain.model

import com.noha.geoar.core.model.GeoPoint

/**
 * Real-time navigation metrics consumed by the AR HUD and arrow logic.
 */
data class NavigationSnapshot(
    val destination: Restaurant,
    val currentWaypoint: GeoPoint?,
    val currentWaypointIndex: Int,
    val totalWaypoints: Int,
    val distanceRemainingMeters: Double,
    val distanceToWaypointMeters: Double,
    val bearingToWaypointDegrees: Double,
    val fusedHeadingDegrees: Double,
    val requiredRotationDegrees: Double,
    val horizontalAccuracyMeters: Double,
    val speedMetersPerSecond: Double,
    val hasArrived: Boolean,
    val isNavigating: Boolean
)
