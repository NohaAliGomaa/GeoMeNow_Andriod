package com.noha.geoar.core.navigation

import com.noha.geoar.core.model.GeoPoint

/**
 * Data displayed on an AR restaurant card (ViewRenderable content).
 */
data class NavigationCardData(
    val id: String = "",
    val title: String,
    val description: String = "",
    val rating: Float,
    /** Local file path, content/file URI, or android.resource URI. */
    val imageUrl: String? = null,
    /** Drawable res used only if [imageUrl] cannot be decoded. */
    val imageResId: Int? = null,
    val distanceMeters: Double? = null
)

/**
 * A restaurant POI rendered as a geospatial AR card.
 */
data class NearbyRestaurantCard(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double? = null,
    val cardData: NavigationCardData,
    val distanceMeters: Double
) {
    fun toGeoPoint(fallbackAltitude: Double? = null) = GeoPoint(
        latitude = latitude,
        longitude = longitude,
        altitudeMeters = altitudeMeters ?: fallbackAltitude
    )
}

enum class ArExperienceMode {
    /** Show all nearby restaurant cards within the visible radius. */
    DISCOVERY,
    /** Hide other cards; show navigation arrow to the selected destination. */
    NAVIGATING,
    /** Hide arrow; keep only the selected restaurant card anchored. */
    ARRIVED
}

/**
 * Runtime navigation commands passed to the AR renderer each frame.
 *
 * [bearingToWaypointDegrees] is the absolute geographic bearing (0 = north)
 * from the user toward [nextWaypoint] — not a camera-relative turn delta.
 *
 * [deviceHeadingDegrees] is the phone's compass / rotation-vector heading
 * (0 = north, clockwise). Used to rotate the camera-space arrow when
 * Geospatial camera heading is not yet available. Must never be set to the
 * waypoint bearing — that forces a false "go straight" cue.
 */
data class NavigationCommand(
    val destination: GeoPoint? = null,
    val nextWaypoint: GeoPoint? = null,
    val bearingToWaypointDegrees: Double = 0.0,
    /** Phone sensor / fused heading (0 = north). Optional. */
    val deviceHeadingDegrees: Double? = null,
    val distanceToWaypointMeters: Double = Double.MAX_VALUE,
    val distanceRemainingMeters: Double = Double.MAX_VALUE,
    val showArrow: Boolean = false,
    val hasArrived: Boolean = false,
    val cardData: NavigationCardData? = null,
    val nearbyCards: List<NearbyRestaurantCard> = emptyList(),
    val selectedRestaurantId: String? = null,
    val mode: ArExperienceMode = ArExperienceMode.DISCOVERY
)
