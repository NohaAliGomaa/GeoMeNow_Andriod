package com.noha.geoarlearning.data.remote

import com.noha.geoar.core.model.GeoPoint
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Decodes encoded route polylines (OpenRouteService / OSRM Google-format encoding)
 * into [GeoPoint] lists.
 *
 * Algorithm: https://developers.google.com/maps/documentation/utilities/polylinealgorithm
 *
 * Path: `app/src/main/java/com/noha/geoarlearning/data/remote/PolylineDecoder.kt`
 */
object PolylineDecoder {

    /**
     * Decodes an encoded polyline string into ordered WGS84 points.
     */
    fun decode(encoded: String): List<GeoPoint> {
        if (encoded.isBlank()) return emptyList()

        val points = mutableListOf<GeoPoint>()
        var index = 0
        var lat = 0
        var lng = 0

        while (index < encoded.length) {
            var shift = 0
            var result = 0
            var byte: Int
            do {
                byte = encoded[index++].code - 63
                result = result or ((byte and 0x1f) shl shift)
                shift += 5
            } while (byte >= 0x20)
            val deltaLat = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lat += deltaLat

            shift = 0
            result = 0
            do {
                byte = encoded[index++].code - 63
                result = result or ((byte and 0x1f) shl shift)
                shift += 5
            } while (byte >= 0x20)
            val deltaLng = if (result and 1 != 0) (result shr 1).inv() else result shr 1
            lng += deltaLng

            points += GeoPoint(
                latitude = lat / 1E5,
                longitude = lng / 1E5
            )
        }
        return points
    }

    /**
     * Thins a dense path for AR waypoint following while preserving endpoints.
     * Do **not** use this for map drawing — draw the full decoded path instead.
     */
    fun simplify(
        points: List<GeoPoint>,
        minSpacingMeters: Double = 8.0
    ): List<GeoPoint> {
        if (points.size <= 2) return points
        val result = mutableListOf(points.first())
        var last = points.first()
        points.drop(1).forEach { point ->
            if (horizontalDistanceMeters(last, point) >= minSpacingMeters) {
                result += point
                last = point
            }
        }
        if (result.last() != points.last()) {
            result += points.last()
        }
        return result
    }

    private fun horizontalDistanceMeters(from: GeoPoint, to: GeoPoint): Double {
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)
        val dLat = lat2 - lat1
        val dLng = Math.toRadians(to.longitude - from.longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
        return 2 * EARTH_RADIUS * asin(sqrt(a.coerceIn(0.0, 1.0)))
    }

    private const val EARTH_RADIUS = 6_371_000.0
}
