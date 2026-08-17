package com.noha.geoar.core.ar

import com.noha.geoar.core.model.GeoPoint

data class GeoArPose(
    val point: GeoPoint,
    val horizontalAccuracyMeters: Double,
    val verticalAccuracyMeters: Double,
    val yawAccuracyDegrees: Double,
    /** Camera heading relative to true north (degrees), when available. */
    val headingDegrees: Double? = null
)

