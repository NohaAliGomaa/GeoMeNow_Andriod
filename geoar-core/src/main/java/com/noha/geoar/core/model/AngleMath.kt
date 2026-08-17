package com.noha.geoar.core.model

/**
 * Finite-angle helpers shared by GPS bearing and sensor heading pipelines.
 */
object AngleMath {
    fun isValidDegrees(value: Double): Boolean =
        value.isFinite() && !value.isNaN()

    fun isValidDegrees(value: Float): Boolean =
        value.isFinite() && !value.isNaN()

    /** Normalize to [0, 360). Returns null if input is not finite. */
    fun normalizeDegrees(degrees: Double): Double? {
        if (!isValidDegrees(degrees)) return null
        var value = degrees % 360.0
        if (value < 0) value += 360.0
        return value
    }

    fun sanitizeDegrees(degrees: Double, fallback: Double = 0.0): Double =
        normalizeDegrees(degrees) ?: normalizeDegrees(fallback) ?: 0.0

    /** Shortest signed delta from → to in (-180, 180]. */
    fun shortestDeltaDegrees(from: Double, to: Double): Double {
        val a = sanitizeDegrees(from)
        val b = sanitizeDegrees(to)
        var delta = b - a
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        return delta
    }

    fun isWithinFieldOfView(
        cameraHeadingDegrees: Double,
        targetBearingDegrees: Double,
        halfFovDegrees: Double
    ): Boolean {
        val delta = kotlin.math.abs(
            shortestDeltaDegrees(cameraHeadingDegrees, targetBearingDegrees)
        )
        return delta <= halfFovDegrees.coerceAtLeast(0.0)
    }

    fun isValidPosition(x: Float, y: Float, z: Float): Boolean =
        x.isFinite() && y.isFinite() && z.isFinite()
}
