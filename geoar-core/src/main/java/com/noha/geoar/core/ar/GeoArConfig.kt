package com.noha.geoar.core.ar

data class GeoArConfig(
    val enterRadiusMeters: Double = 15.0,
    val exitRadiusMeters: Double = 20.0,
    val maxHorizontalAccuracyMeters: Double = 10.0,
    val maxVerticalAccuracyMeters: Double = 15.0,
    val maxYawAccuracyDegrees: Double = 25.0,
    val nearClipMeters: Float = 0.1f,
    val farClipMeters: Float = 100.0f,
    val objectScaleMeters: Float = 1.0f
) {
    init {
        require(enterRadiusMeters >= 0.0)
        require(exitRadiusMeters > enterRadiusMeters)
        require(maxHorizontalAccuracyMeters > 0.0)
        require(maxVerticalAccuracyMeters > 0.0)
        require(maxYawAccuracyDegrees > 0.0)
        require(nearClipMeters > 0f)
        require(farClipMeters > nearClipMeters)
        require(objectScaleMeters > 0f)
    }
}
