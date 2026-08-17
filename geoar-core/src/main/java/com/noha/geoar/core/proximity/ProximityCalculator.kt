package com.noha.geoar.core.proximity

import com.noha.geoar.core.model.GeoPoint
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object ProximityCalculator {
    private const val EARTH_RADIUS_METERS = 6_371_000.0

    fun horizontalDistanceMeters(from: GeoPoint, to: GeoPoint): Double {
        val latitude1 = Math.toRadians(from.latitude)
        val latitude2 = Math.toRadians(to.latitude)
        val latitudeDifference = Math.toRadians(to.latitude - from.latitude)
        val longitudeDifference = Math.toRadians(to.longitude - from.longitude)

        val haversineValue =
            sin(latitudeDifference / 2).pow(2) +
                cos(latitude1) * cos(latitude2) *
                sin(longitudeDifference / 2).pow(2)

        val normalizedValue = haversineValue.coerceIn(0.0, 1.0)
        val angularDistance = 2 * atan2(
            sqrt(normalizedValue),
            sqrt(1 - normalizedValue)
        )
        return EARTH_RADIUS_METERS * angularDistance
    }

    fun isWithinRadius(
        userLocation: GeoPoint,
        targetLocation: GeoPoint,
        radiusMeters: Double
    ): Boolean {
        require(radiusMeters >= 0.0) { "Radius cannot be negative." }
        return horizontalDistanceMeters(userLocation, targetLocation) <= radiusMeters
    }
}
