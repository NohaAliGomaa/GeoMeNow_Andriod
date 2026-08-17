package com.noha.geoarlearning.data.filter

/**
 * Exponential low-pass filter for scalar signals such as speed and accuracy.
 */
class LowPassFilter(
    private val alpha: Double = 0.25
) {
    private var filtered: Double? = null

    fun filter(value: Double): Double {
        filtered = if (filtered == null) {
            value
        } else {
            alpha * value + (1 - alpha) * filtered!!
        }
        return filtered!!
    }

    fun reset() {
        filtered = null
    }
}
