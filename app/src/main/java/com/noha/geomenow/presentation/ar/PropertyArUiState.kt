package com.noha.geomenow.presentation.ar

import com.noha.geoarlearning.config.ARConfig
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.model.CompassGuidance
import com.noha.geoarlearning.domain.model.NavigationSnapshot
import com.noha.geoarlearning.presentation.navigation.radar.RadarMarker

enum class PropertyArMode {
    AR_IDLE,
    AR_DISCOVERY,
    AR_PROPERTY_SELECTED,
    AR_LOADING_ROUTE,
    AR_NAVIGATING,
    AR_ARRIVED,
    AR_ERROR
}

/**
 * UI state for the property AR experience (discovery and navigation modes).
 */
data class PropertyArUiState(
    val mode: PropertyArMode = PropertyArMode.AR_IDLE,
    val destination: PropertySummary? = null,
    val nearbyProperties: List<PropertySummary> = emptyList(),
    val radarMarkers: List<RadarMarker> = emptyList(),
    val selectedProperty: PropertySummary? = null,
    val showDetailsOverlay: Boolean = false,
    val showEndNavigationConfirm: Boolean = false,
    val horizontalAccuracyMeters: Double? = null,
    val headingDegrees: Double = 0.0,
    val cameraHeadingDegrees: Double? = null,
    val speedMetersPerSecond: Double = 0.0,
    val isActive: Boolean = false,
    val isNavigating: Boolean = false,
    val hasArrived: Boolean = false,
    val distanceRemainingMeters: Double? = null,
    val snapshot: NavigationSnapshot? = null,
    val isCalculatingRoute: Boolean = false,
    val loadError: String? = null,
    val routeError: String? = null,
    val arMessage: String? = null,
    val visibleRadiusMeters: Double = ARConfig.RADAR_RADIUS_METERS,
    val arCardRadiusMeters: Double = ARConfig.AR_CARD_RADIUS_METERS,
    val halfFovDegrees: Double = ARConfig.HALF_FOV_DEGREES,
    val visibleCardIds: Set<String> = emptySet(),
    val showFovDebug: Boolean = false,
    val showDeveloperMode: Boolean = false,
    val compassGuidance: CompassGuidance? = null,
    /** When set, auto-start AR navigation to this property after discovery has GPS. */
    val pendingNavigationPropertyId: String? = null
)
