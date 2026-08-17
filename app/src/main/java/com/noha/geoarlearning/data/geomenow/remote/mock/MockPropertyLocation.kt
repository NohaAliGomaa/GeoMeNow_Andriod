package com.noha.geoarlearning.data.geomenow.remote.mock

import kotlin.math.cos
import kotlin.math.sin

/**
 * Runtime location rebasing for the local mock catalog.
 *
 * The JSON keeps stable demo coordinates, while the mock "backend" projects
 * those listings around the device location. This lets the same fixtures work
 * in Cairo, New York, or any other test location without changing the UI/data
 * architecture.
 */
internal object MockPropertyLocation {
    private const val EARTH_RADIUS_M = 6_371_000.0

    private val fixed = mapOf(
        "p_riverside_apartment" to (210.0 to 20.0),
        "p_maple_street_condo" to (320.0 to 110.0),
        "p_garden_loft" to (450.0 to 235.0),
        "p_harbour_suites" to (390.0 to 310.0),
        "p_urban_loft" to (280.0 to 55.0),
        "p_modern_townhouse" to (480.0 to 160.0),
        "p_marina_tower" to (360.0 to 285.0),
        "p_lumina_tower" to (430.0 to 345.0),
        "p_penthouse_1" to (380.0 to 75.0),
        "p_beds_95" to (95.0 to 200.0)
    )

    fun coordinateFor(propertyId: String, userLat: Double, userLng: Double): Pair<Double, Double> {
        val config = fixed[propertyId] ?: run {
            val hash = propertyId.hashCode().toLong().let { if (it < 0) -it else it }
            ((180L + hash % 280L).toDouble()) to ((hash * 37L) % 360L).toDouble()
        }
        return offset(userLat, userLng, config.first, config.second)
    }

    fun distanceMeters(lat: Double, lng: Double, userLat: Double, userLng: Double): Double {
        val p1 = Math.toRadians(userLat)
        val p2 = Math.toRadians(lat)
        val dp = Math.toRadians(lat - userLat)
        val dl = Math.toRadians(lng - userLng)
        val h = sin(dp / 2) * sin(dp / 2) +
            cos(p1) * cos(p2) * sin(dl / 2) * sin(dl / 2)
        return 2 * EARTH_RADIUS_M * kotlin.math.atan2(kotlin.math.sqrt(h), kotlin.math.sqrt(1 - h))
    }

    private fun offset(
        latitude: Double,
        longitude: Double,
        distanceMeters: Double,
        bearingDegrees: Double
    ): Pair<Double, Double> {
        val angular = distanceMeters / EARTH_RADIUS_M
        val bearing = Math.toRadians(bearingDegrees)
        val lat1 = Math.toRadians(latitude)
        val lon1 = Math.toRadians(longitude)

        val lat2 = kotlin.math.asin(
            sin(lat1) * kotlin.math.cos(angular) +
                cos(lat1) * kotlin.math.sin(angular) * cos(bearing)
        )
        val lon2 = lon1 + kotlin.math.atan2(
            sin(bearing) * kotlin.math.sin(angular) * cos(lat1),
            kotlin.math.cos(angular) - sin(lat1) * sin(lat2)
        )

        return Math.toDegrees(lat2) to Math.toDegrees(lon2)
    }
}
