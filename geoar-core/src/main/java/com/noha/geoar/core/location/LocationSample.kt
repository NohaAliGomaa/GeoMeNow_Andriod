package com.noha.geoar.core.location

import com.noha.geoar.core.model.GeoPoint

data class LocationSample(
    val point: GeoPoint,
    val horizontalAccuracyMeters: Double,
    val capturedAtMillis: Long
) {
    init {
        require(horizontalAccuracyMeters >= 0.0) {
            "Horizontal accuracy cannot be negative."
        }
    }
}
