package com.noha.geoarlearning.data.filter

import android.util.Log
import com.noha.geoar.core.model.AngleMath

/**
 * Circular moving average for bearing values (0–360°) with wrap-around handling.
 * Rejects NaN/Infinite samples so one bad reading cannot poison the window.
 */
class BearingSmoother(
    private val windowSize: Int = 5
) {
    private val samples = ArrayDeque<Double>()

    fun smooth(bearingDegrees: Double): Double {
        val normalized = AngleMath.normalizeDegrees(bearingDegrees)
        if (normalized == null) {
            Log.w(TAG, "Ignoring non-finite bearing=$bearingDegrees")
            return samples.lastOrNull()?.let { AngleMath.normalizeDegrees(it) } ?: 0.0
        }
        if (samples.isEmpty()) {
            samples.addLast(normalized)
            return normalized
        }
        val reference = samples.last()
        if (!AngleMath.isValidDegrees(reference)) {
            samples.clear()
            samples.addLast(normalized)
            return normalized
        }
        val adjusted = reference + shortestDelta(reference, normalized)
        samples.addLast(adjusted)
        while (samples.size > windowSize) {
            samples.removeFirst()
        }
        val average = samples.average()
        return AngleMath.normalizeDegrees(average) ?: normalized
    }

    fun reset() {
        samples.clear()
    }

    private fun shortestDelta(from: Double, to: Double): Double {
        var delta = to - from
        if (delta > 180.0) delta -= 360.0
        if (delta < -180.0) delta += 360.0
        return delta
    }

    private companion object {
        const val TAG = "HeadingPipeline"
    }
}
