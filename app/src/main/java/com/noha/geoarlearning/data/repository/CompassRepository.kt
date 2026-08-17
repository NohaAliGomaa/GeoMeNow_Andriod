package com.noha.geoarlearning.data.repository

import com.noha.geoar.core.model.AngleMath
import com.noha.geoar.core.model.GeoMath
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoarlearning.domain.model.CompassGuidance
import com.noha.geoarlearning.domain.model.Restaurant

/**
 * Shared heading + destination-bearing math for AR compass overlays.
 *
 * Prefers device / fused heading when valid; otherwise falls back to GPS
 * bearing from user → destination (never NaN).
 */
class CompassRepository {

    /**
     * Builds guidance for the compass HUD.
     *
     * @param deviceHeadingDegrees Camera or sensor heading (may be NaN / invalid).
     * @param userLat User latitude.
     * @param userLng User longitude.
     * @param destination Selected restaurant.
     */
    fun guidance(
        deviceHeadingDegrees: Double?,
        userLat: Double,
        userLng: Double,
        destination: Restaurant
    ): CompassGuidance {
        val gpsBearing = GeoMath.bearingDegrees(
            GeoPoint(userLat, userLng),
            destination.toGeoPoint()
        )
        val heading = deviceHeadingDegrees
            ?.takeIf { AngleMath.isValidDegrees(it) }
            ?: gpsBearing
        val relative = AngleMath.shortestDeltaDegrees(heading, gpsBearing)
        return CompassGuidance(
            headingDegrees = AngleMath.sanitizeDegrees(heading, fallback = gpsBearing),
            destinationBearingDegrees = gpsBearing,
            relativeBearingDegrees = relative,
            turnInstruction = CompassGuidance.instructionFor(relative),
            usedGpsFallback = deviceHeadingDegrees == null ||
                !AngleMath.isValidDegrees(deviceHeadingDegrees)
        )
    }
}
