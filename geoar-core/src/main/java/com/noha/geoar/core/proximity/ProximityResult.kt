package com.noha.geoar.core.proximity

enum class ProximityTransition {
    NONE,
    ENTERED,
    EXITED
}

data class ProximityResult(
    val distanceMeters: Double,
    val isInside: Boolean,
    val transition: ProximityTransition
)
