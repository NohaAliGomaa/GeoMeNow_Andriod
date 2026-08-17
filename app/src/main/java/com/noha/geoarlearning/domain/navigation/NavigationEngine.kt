package com.noha.geoarlearning.domain.navigation

import android.location.Location
import android.util.Log
import com.noha.geoar.core.model.AngleMath
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.proximity.ProximityCalculator
import com.noha.geoarlearning.config.ARConfig
import com.noha.geoarlearning.domain.model.FilteredLocation
import com.noha.geoarlearning.domain.model.NavigationRoute
import com.noha.geoarlearning.domain.model.NavigationSnapshot
import com.noha.geoarlearning.domain.model.Restaurant

/**
 * Core navigation logic: waypoint switching, bearing, distance, and arrival detection.
 *
 * Restaurant direction always uses GPS bearing (Location.bearingTo), never compass alone.
 */
class NavigationEngine(
    private val waypointReachThresholdMeters: Double = 8.0,
    private val arrivalThresholdMeters: Double = ARConfig.NAVIGATION_RADIUS_METERS
) {
    private var route: NavigationRoute? = null
    private var destination: Restaurant? = null
    private var waypointIndex = 0
    private var isActive = false

    fun start(destination: Restaurant, route: NavigationRoute) {
        this.destination = destination
        this.route = route
        waypointIndex = 0
        isActive = true
    }

    fun stop() {
        isActive = false
        route = null
        destination = null
        waypointIndex = 0
    }

    fun update(filteredLocation: FilteredLocation): NavigationSnapshot? {
        val activeDestination = destination ?: return null
        val activeRoute = route ?: return null
        if (!isActive || activeRoute.waypoints.isEmpty()) return null

        val userPoint = filteredLocation.sample.point
        val waypoints = activeRoute.waypoints

        while (
            waypointIndex < waypoints.lastIndex &&
            ProximityCalculator.horizontalDistanceMeters(
                userPoint,
                waypoints[waypointIndex]
            ) <= waypointReachThresholdMeters
        ) {
            waypointIndex++
        }

        val currentWaypoint = waypoints[waypointIndex]
        val destPoint = activeDestination.toGeoPoint()
        val distanceRemaining = ProximityCalculator.horizontalDistanceMeters(
            userPoint,
            destPoint
        )
        val distanceToWaypoint = ProximityCalculator.horizontalDistanceMeters(
            userPoint,
            currentWaypoint
        )

        // GPS bearing is authoritative for navigation direction.
        val gpsBearing = gpsBearingDegrees(userPoint, currentWaypoint)
        val sensorHeading = AngleMath.sanitizeDegrees(
            filteredLocation.fusedHeadingDegrees,
            fallback = gpsBearing
        )
        val finalHeading = if (AngleMath.isValidDegrees(filteredLocation.fusedHeadingDegrees)) {
            sensorHeading
        } else {
            Log.w(
                TAG,
                "Sensor heading invalid — using GPS bearing=$gpsBearing for heading display"
            )
            gpsBearing
        }
        val requiredRotation = shortestAngleDelta(finalHeading, gpsBearing)
        val hasArrived = distanceRemaining <= arrivalThresholdMeters

        return NavigationSnapshot(
            destination = activeDestination,
            currentWaypoint = currentWaypoint,
            currentWaypointIndex = waypointIndex,
            totalWaypoints = waypoints.size,
            distanceRemainingMeters = distanceRemaining,
            distanceToWaypointMeters = distanceToWaypoint,
            bearingToWaypointDegrees = gpsBearing,
            fusedHeadingDegrees = finalHeading,
            requiredRotationDegrees = requiredRotation,
            horizontalAccuracyMeters = filteredLocation.sample.horizontalAccuracyMeters,
            speedMetersPerSecond = filteredLocation.speedMetersPerSecond,
            hasArrived = hasArrived,
            isNavigating = isActive && !hasArrived
        )
    }

    fun currentRoute(): NavigationRoute? = route

    private fun gpsBearingDegrees(from: GeoPoint, to: GeoPoint): Double {
        val user = Location("user").apply {
            latitude = from.latitude
            longitude = from.longitude
        }
        val target = Location("target").apply {
            latitude = to.latitude
            longitude = to.longitude
        }
        val bearing = user.bearingTo(target).toDouble()
        return AngleMath.sanitizeDegrees(bearing, fallback = 0.0)
    }

    private fun shortestAngleDelta(from: Double, to: Double): Double {
        if (!AngleMath.isValidDegrees(from) || !AngleMath.isValidDegrees(to)) return 0.0
        var delta = to - from
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        return delta
    }

    private companion object {
        const val TAG = "HeadingPipeline"
    }
}
