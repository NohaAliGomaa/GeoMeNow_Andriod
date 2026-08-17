package com.noha.geoarlearning.data.filter

import android.util.Log
import com.noha.geoar.core.location.LocationSample
import com.noha.geoar.core.model.AngleMath
import com.noha.geoar.core.model.GeoMath
import com.noha.geoarlearning.domain.model.FilteredLocation

/**
 * Combines Kalman filtering, jump rejection, moving average, and low-pass
 * filtering into a single pipeline for raw GPS samples.
 */
class LocationFilterPipeline(
    private val kalmanFilter: KalmanLocationFilter = KalmanLocationFilter(),
    private val bearingSmoother: BearingSmoother = BearingSmoother(),
    private val speedFilter: LowPassFilter = LowPassFilter(0.3),
    private val maxSpeedMetersPerSecond: Double = 12.0,
    private val maxJumpMeters: Double = 40.0
) {
    private var lastAccepted: FilteredLocation? = null
    private var lastTimestampMillis: Long = 0L

    fun reset() {
        kalmanFilter.reset()
        bearingSmoother.reset()
        speedFilter.reset()
        lastAccepted = null
        lastTimestampMillis = 0L
    }

    fun process(
        sample: LocationSample,
        fusedHeadingDegrees: Double
    ): FilteredLocation? {
        val safeHeading = AngleMath.sanitizeDegrees(
            fusedHeadingDegrees,
            fallback = lastAccepted?.fusedHeadingDegrees ?: 0.0
        )
        if (!AngleMath.isValidDegrees(fusedHeadingDegrees)) {
            Log.w(
                TAG,
                "Sensor heading invalid ($fusedHeadingDegrees) — using safeHeading=$safeHeading"
            )
        }

        if (sample.horizontalAccuracyMeters > 50.0) {
            return lastAccepted?.copy(fusedHeadingDegrees = safeHeading)
        }

        val previous = lastAccepted
        if (previous != null) {
            val jump = GeoMath.horizontalDistanceMeters(
                previous.sample.point,
                sample.point
            )
            val dtSeconds = ((sample.capturedAtMillis - lastTimestampMillis)
                .coerceAtLeast(1L)).toDouble() / 1000.0
            val impliedSpeed = jump / dtSeconds
            if (jump > maxJumpMeters || impliedSpeed > maxSpeedMetersPerSecond) {
                return previous.copy(fusedHeadingDegrees = safeHeading)
            }
        }

        val filteredPoint = kalmanFilter.filter(sample.point)
        val filteredSample = sample.copy(point = filteredPoint)

        val speed = computeSpeed(previous, filteredSample)
        val smoothedSpeed = speedFilter.filter(speed)
        val gpsBearing = computeGpsBearing(previous, filteredSample)
        val bearingForSmooth = gpsBearing ?: safeHeading
        val smoothedBearing = bearingSmoother.smooth(bearingForSmooth)

        val result = FilteredLocation(
            sample = filteredSample,
            bearingDegrees = AngleMath.sanitizeDegrees(smoothedBearing, safeHeading),
            speedMetersPerSecond = if (smoothedSpeed.isFinite()) smoothedSpeed else 0.0,
            fusedHeadingDegrees = safeHeading
        )
        lastAccepted = result
        lastTimestampMillis = sample.capturedAtMillis
        return result
    }

    private fun computeSpeed(
        previous: FilteredLocation?,
        current: LocationSample
    ): Double {
        if (previous == null) return 0.0
        val dtMillis = (current.capturedAtMillis - previous.sample.capturedAtMillis)
            .coerceAtLeast(1L)
        val distance = GeoMath.horizontalDistanceMeters(
            previous.sample.point,
            current.point
        )
        return distance / (dtMillis / 1000.0)
    }

    /**
     * GPS-derived course over ground when the user has moved enough.
     * Independent of compass — used as bearing fallback.
     */
    private fun computeGpsBearing(
        previous: FilteredLocation?,
        current: LocationSample
    ): Double? {
        if (previous == null) return null
        val distance = GeoMath.horizontalDistanceMeters(previous.sample.point, current.point)
        if (distance < 1.0) return null
        val bearing = GeoMath.bearingDegrees(previous.sample.point, current.point)
        return AngleMath.normalizeDegrees(bearing)
    }

    private companion object {
        const val TAG = "HeadingPipeline"
    }
}
