package com.noha.geoar.core.navigation

import com.noha.geoar.core.ar.GeoArConfig
import com.noha.geoar.core.ar.GeoArPose
import com.noha.geoar.core.ar.GeoArStatus
import com.noha.geoar.core.model.GeoPoint

/**
 * Extended AR state for turn-by-turn geospatial navigation.
 */
data class NavigationState(
    val status: GeoArStatus = GeoArStatus.IDLE,
    val message: String = "ARCore is not initialized",
    val pose: GeoArPose? = null,
    val destination: GeoPoint? = null,
    val distanceRemainingMeters: Double? = null,
    val arrowVisible: Boolean = false,
    val cardVisible: Boolean = false,
    val arrowRotationDegrees: Double = 0.0,
    /**
     * Signed relative bearing (−180…180] used to rotate the on-screen 3D arrow.
     * HUD turn instructions must use this same value so text and arrow stay in sync.
     */
    val arrowRelativeBearingDegrees: Double? = null,
    val anchorPlaced: Boolean = false,
    val horizontalAccuracyMeters: Double? = null,
    val verticalAccuracyMeters: Double? = null,
    val headingAccuracyDegrees: Double? = null,
    /** Geospatial camera heading (preferred for radar / FOV). */
    val cameraHeadingDegrees: Double? = null,
    /** Restaurant ids currently showing an AR card (inside FOV). */
    val visibleCardIds: Set<String> = emptySet(),
    val earthStateName: String? = null,
    val trackingStateName: String? = null
) {
    val isSessionReady: Boolean
        get() = status != GeoArStatus.IDLE && status != GeoArStatus.ERROR

    val isLocalized: Boolean
        get() = status == GeoArStatus.TRACKING
}

/**
 * Navigation-specific accuracy thresholds for geospatial anchor creation.
 */
data class NavigationConfig(
    val geoArConfig: GeoArConfig = GeoArConfig(
        enterRadiusMeters = 5.0,
        exitRadiusMeters = 8.0,
        // Must exceed [arCardRadiusMeters] or distant cards are depth-clipped.
        farClipMeters = 300.0f,
        // Discovery cards should not wait for perfect VPS — Earth TRACKING is enough.
        maxHorizontalAccuracyMeters = 50.0,
        maxVerticalAccuracyMeters = 50.0,
        maxYawAccuracyDegrees = 60.0
    ),
    /** Minimum meters ahead of the user along the path for the world-space arrow. */
    val arrowDistanceMinMeters: Float = 8.0f,
    /** Maximum meters ahead of the user along the path for the world-space arrow. */
    val arrowDistanceMaxMeters: Float = 12.0f,
    /**
     * Vertical offset from camera altitude for the navigation arrow (meters).
     * Negative values lower the arrow toward chest level.
     */
    val arrowAltitudeOffsetMeters: Double = -1.2,
    /** Base world scale of the Live View–style arrow mesh at ~4 m. */
    val arrowBaseScaleMeters: Float = 1.35f,
    /** Card width in meters when the restaurant is ~[cardReferenceDistanceMeters] away. */
    val cardWidthMeters: Float = 1.2f,
    val cardHeightMeters: Float = 0.9f,
    /**
     * Distance at which [cardWidthMeters] looks correct.
     * Cards farther away are scaled up so they remain visible.
     */
    val cardReferenceDistanceMeters: Double = 10.0,
    /**
     * Max distance (meters) at which AR cards get anchors and may be drawn.
     * Drawing still requires the restaurant to be inside the camera FOV.
     */
    val arCardRadiusMeters: Double = 100.0,
    val arrivalThresholdMeters: Double = 10.0,
    /** Position / yaw interpolation factor (lower = smoother, less jitter). */
    val rotationSmoothingFactor: Float = 0.10f,
    val positionSmoothingFactor: Float = 0.12f,
    val waypointAccuracyThresholdMeters: Double = 12.0,
    /** Eye-level offset relative to camera geospatial altitude (meters). */
    val cardAltitudeOffsetMeters: Double = 0.0,
    /**
     * Half of the horizontal camera FOV used to decide which restaurants
     * get an AR card (full FOV ≈ 2 × this value).
     */
    val halfFovDegrees: Double = 45.0
) {
    @Deprecated("Use arrowDistanceMinMeters / arrowDistanceMaxMeters")
    val arrowDistanceMeters: Float
        get() = (arrowDistanceMinMeters + arrowDistanceMaxMeters) * 0.5f
}
