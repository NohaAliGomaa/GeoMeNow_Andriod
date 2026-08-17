package com.noha.geoarlearning.data.repository

import com.noha.geoar.core.model.GeoMath
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoarlearning.config.ARConfig
import com.noha.geoarlearning.domain.model.FilteredLocation
import com.noha.geoarlearning.domain.model.NavigationRoute
import com.noha.geoarlearning.domain.model.NavigationSnapshot
import com.noha.geoarlearning.domain.model.Restaurant
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Map walking-navigation orchestrator.
 *
 * Reuses [NavigationRepository] for turn-by-turn snapshots and adds
 * off-route detection against the active polyline.
 */
class MapNavigationRepository(
    private val navigationRepository: NavigationRepository = NavigationRepository(),
    private val offRouteThresholdMeters: Double = ARConfig.OFF_ROUTE_THRESHOLD_METERS
) {
    val snapshot: StateFlow<NavigationSnapshot?> = navigationRepository.snapshot
    val isNavigating: StateFlow<Boolean> = navigationRepository.isNavigating

    private var activeRoute: NavigationRoute? = null
    private var activeDestination: Restaurant? = null

    fun startNavigation(destination: Restaurant, route: NavigationRoute) {
        activeDestination = destination
        activeRoute = route
        navigationRepository.startNavigation(destination, route)
    }

    fun updateLocation(filteredLocation: FilteredLocation): NavigationSnapshot? {
        navigationRepository.updateLocation(filteredLocation)
        return navigationRepository.snapshot.value
    }

    fun stopNavigation() {
        activeRoute = null
        activeDestination = null
        navigationRepository.stopNavigation()
    }

    fun currentDestination(): Restaurant? = activeDestination

    fun currentRoute(): NavigationRoute? = activeRoute

    /**
     * True when the user has drifted farther than [offRouteThresholdMeters]
     * from the nearest point on the active polyline.
     */
    fun isOffRoute(userPoint: GeoPoint): Boolean {
        val route = activeRoute ?: return false
        val distance = distanceToPolylineMeters(userPoint, route.mapPolyline)
        return distance > offRouteThresholdMeters
    }

    fun distanceToRouteMeters(userPoint: GeoPoint): Double {
        val route = activeRoute ?: return Double.MAX_VALUE
        return distanceToPolylineMeters(userPoint, route.mapPolyline)
    }

    private fun distanceToPolylineMeters(
        user: GeoPoint,
        polyline: List<GeoPoint>
    ): Double {
        if (polyline.isEmpty()) return Double.MAX_VALUE
        if (polyline.size == 1) {
            return GeoMath.horizontalDistanceMeters(user, polyline.first())
        }
        var min = Double.MAX_VALUE
        for (i in 0 until polyline.lastIndex) {
            val d = distanceToSegmentMeters(user, polyline[i], polyline[i + 1])
            if (d < min) min = d
        }
        return min
    }

    /**
     * Approximate distance to a geodesic segment using local ENU projection.
     */
    private fun distanceToSegmentMeters(p: GeoPoint, a: GeoPoint, b: GeoPoint): Double {
        val latRad = Math.toRadians(p.latitude)
        fun toEnu(point: GeoPoint): Pair<Double, Double> {
            val dLat = Math.toRadians(point.latitude - p.latitude)
            val dLng = Math.toRadians(point.longitude - p.longitude)
            return (dLng * cos(latRad) * EARTH_RADIUS) to (dLat * EARTH_RADIUS)
        }
        val (px, py) = 0.0 to 0.0
        val (ax, ay) = toEnu(a)
        val (bx, by) = toEnu(b)
        val abx = bx - ax
        val aby = by - ay
        val apx = px - ax
        val apy = py - ay
        val abLenSq = abx * abx + aby * aby
        if (abLenSq <= 1e-6) {
            return GeoMath.horizontalDistanceMeters(p, a)
        }
        val t = ((apx * abx + apy * aby) / abLenSq).coerceIn(0.0, 1.0)
        val cx = ax + t * abx
        val cy = ay + t * aby
        return sqrt((px - cx) * (px - cx) + (py - cy) * (py - cy))
    }

    private companion object {
        const val EARTH_RADIUS = 6_371_000.0
    }
}
