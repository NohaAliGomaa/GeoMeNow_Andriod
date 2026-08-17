package com.noha.geoar.core.model

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Small geospatial helpers for world-space AR navigation placement.
 */
object GeoMath {
    private const val EARTH_RADIUS_METERS = 6_371_000.0

    fun horizontalDistanceMeters(from: GeoPoint, to: GeoPoint): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val dLat = lat2 - lat1
        val dLng = Math.toRadians(to.longitude - from.longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        val distance = 2 * EARTH_RADIUS_METERS * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return if (distance.isFinite()) distance else 0.0
    }

    /** Initial bearing in degrees (0 = north, clockwise). Always finite. */
    fun bearingDegrees(from: GeoPoint, to: GeoPoint): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val dLng = Math.toRadians(to.longitude - from.longitude)
        val y = sin(dLng) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
        val degrees = Math.toDegrees(atan2(y, x))
        return AngleMath.sanitizeDegrees(degrees, fallback = 0.0)
    }

    /** Destination point traveling [distanceMeters] along [bearingDegrees]. */
    fun offsetPoint(
        from: GeoPoint,
        bearingDegrees: Double,
        distanceMeters: Double
    ): GeoPoint {
        if (distanceMeters <= 0.0 || !distanceMeters.isFinite()) {
            return from
        }
        val safeBearing = AngleMath.sanitizeDegrees(bearingDegrees, fallback = 0.0)
        val angular = distanceMeters / EARTH_RADIUS_METERS
        val bearing = Math.toRadians(safeBearing)
        val lat1 = Math.toRadians(from.latitude)
        val lng1 = Math.toRadians(from.longitude)
        val lat2 = asin(
            sin(lat1) * cos(angular) +
                cos(lat1) * sin(angular) * cos(bearing)
        )
        val lng2 = lng1 + atan2(
            sin(bearing) * sin(angular) * cos(lat1),
            cos(angular) - sin(lat1) * sin(lat2)
        )
        if (!lat2.isFinite() || !lng2.isFinite()) {
            return from
        }
        var lngDeg = Math.toDegrees(lng2)
        lngDeg = ((lngDeg + 540.0) % 360.0) - 180.0
        return GeoPoint(
            latitude = Math.toDegrees(lat2),
            longitude = lngDeg,
            altitudeMeters = from.altitudeMeters
        )
    }

    fun lerpAngleDegrees(from: Double, to: Double, factor: Double): Double {
        val safeFrom = AngleMath.sanitizeDegrees(from, fallback = 0.0)
        val safeTo = AngleMath.sanitizeDegrees(to, fallback = safeFrom)
        val safeFactor = factor.coerceIn(0.0, 1.0).takeIf { it.isFinite() } ?: 0.0
        var delta = safeTo - safeFrom
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        return AngleMath.sanitizeDegrees(safeFrom + delta * safeFactor, fallback = safeTo)
    }

    fun lerp(from: Double, to: Double, factor: Double): Double {
        if (!from.isFinite()) return to
        if (!to.isFinite()) return from
        val safeFactor = factor.coerceIn(0.0, 1.0).takeIf { it.isFinite() } ?: 0.0
        return from + (to - from) * safeFactor
    }
}
