package com.noha.geoarlearning.config

/**
 * Single source of truth for AR / radar / navigation distance thresholds.
 *
 * Change these values to tune discovery without hunting through ViewModels
 * or renderers.
 */
object ARConfig {
    /** Radar shows every property within this radius (meters). */
    const val RADAR_RADIUS_METERS = 500.0

    /**
     * AR cards are created and may be drawn within this radius (meters).
     * A card is shown only when also inside the camera FOV.
     */
    const val AR_CARD_RADIUS_METERS = 500.0

    /** Arrival / close-range navigation threshold (meters). */
    const val NAVIGATION_RADIUS_METERS = 10.0

    /**
     * Half of the horizontal FOV used for AR-card gating
     * (full FOV ≈ 2 × this value). Slightly wider than a typical
     * phone half-FOV to absorb GPS / heading noise.
     */
    const val HALF_FOV_DEGREES = 45.0

    /** World-space navigation arrow distance ahead of the camera (meters). */
    const val ARROW_DISTANCE_MIN_METERS = 3.0f
    const val ARROW_DISTANCE_MAX_METERS = 5.0f

    /**
     * Vertical offset applied to the arrow relative to camera altitude (meters).
     * Negative lowers the arrow toward chest / eye-forward level.
     */
    const val ARROW_ALTITUDE_OFFSET_METERS = -0.6

    /** Larger base scale so the cyan AR arrow stays readable outdoors. */
    const val ARROW_BASE_SCALE_METERS = 1.15f

    /** Leave the mapped route farther than this → auto-reroute (meters). */
    const val OFF_ROUTE_THRESHOLD_METERS = 25.0
}
