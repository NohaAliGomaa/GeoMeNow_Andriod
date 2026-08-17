package com.noha.geoar.core.proximity

import com.noha.geoar.core.model.GeoPoint

class ProximityGate(
    private val enterRadiusMeters: Double,
    private val exitRadiusMeters: Double
) {
    private var isInside = false

    init {
        require(enterRadiusMeters >= 0.0) { "Enter radius cannot be negative." }
        require(exitRadiusMeters > enterRadiusMeters) {
            "Exit radius must be greater than enter radius."
        }
    }

    fun update(userLocation: GeoPoint, targetLocation: GeoPoint): ProximityResult {
        return update(ProximityCalculator.horizontalDistanceMeters(userLocation, targetLocation))
    }

    fun update(distanceMeters: Double): ProximityResult {
        require(distanceMeters >= 0.0) { "Distance cannot be negative." }
        val wasInside = isInside
        isInside = when {
            !isInside && distanceMeters <= enterRadiusMeters -> true
            isInside && distanceMeters >= exitRadiusMeters -> false
            else -> isInside
        }
        val transition = when {
            !wasInside && isInside -> ProximityTransition.ENTERED
            wasInside && !isInside -> ProximityTransition.EXITED
            else -> ProximityTransition.NONE
        }
        return ProximityResult(distanceMeters, isInside, transition)
    }

    fun reset() {
        isInside = false
    }
}
