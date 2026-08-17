package com.noha.geoarlearning.data.filter

import com.noha.geoar.core.model.GeoPoint
import kotlin.math.cos
import kotlin.math.sin

/**
 * Simple 2D Kalman filter operating in local ENU (east-north) meters
 * to smooth latitude/longitude and reject GPS noise.
 */
class KalmanLocationFilter(
    private val processNoise: Double = 0.5,
    private val measurementNoise: Double = 4.0
) {
    private var originLat: Double? = null
    private var originLng: Double? = null
    private var east = 0.0
    private var north = 0.0
    private var variance = 10.0
    private var initialized = false

    fun reset() {
        originLat = null
        originLng = null
        initialized = false
        variance = 10.0
    }

    fun filter(point: GeoPoint): GeoPoint {
        val (e, n) = toEnu(point)
        if (!initialized) {
            east = e
            north = n
            initialized = true
            return point
        }
        variance += processNoise
        val kalmanGain = variance / (variance + measurementNoise)
        east += kalmanGain * (e - east)
        north += kalmanGain * (n - north)
        variance *= (1 - kalmanGain)
        return fromEnu(east, north, point.altitudeMeters)
    }

    private fun toEnu(point: GeoPoint): Pair<Double, Double> {
        if (originLat == null) {
            originLat = point.latitude
            originLng = point.longitude
        }
        val latRad = Math.toRadians(originLat!!)
        val dLat = Math.toRadians(point.latitude - originLat!!)
        val dLng = Math.toRadians(point.longitude - originLng!!)
        val eastMeters = dLng * cos(latRad) * EARTH_RADIUS
        val northMeters = dLat * EARTH_RADIUS
        return eastMeters to northMeters
    }

    private fun fromEnu(
        eastMeters: Double,
        northMeters: Double,
        altitudeMeters: Double?
    ): GeoPoint {
        val latRad = Math.toRadians(originLat!!)
        val dLat = northMeters / EARTH_RADIUS
        val dLng = eastMeters / (EARTH_RADIUS * cos(latRad))
        return GeoPoint(
            latitude = originLat!! + Math.toDegrees(dLat),
            longitude = originLng!! + Math.toDegrees(dLng),
            altitudeMeters = altitudeMeters
        )
    }

    private companion object {
        const val EARTH_RADIUS = 6_371_000.0
    }
}
