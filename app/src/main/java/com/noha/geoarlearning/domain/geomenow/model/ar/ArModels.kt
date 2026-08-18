package com.noha.geoarlearning.domain.geomenow.model.ar

import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary

enum class ArSessionMode {
    DISCOVERY,
    PROPERTY
}

enum class ArEligibilityReason {
    ELIGIBLE,
    OUTSIDE_RANGE,
    NOT_AR_READY,
    GPS_WEAK,
    SESSION_EXPIRED,
    UNKNOWN
}

data class ArSubsystemStatus(
    val ok: Boolean,
    val detail: String? = null
)

data class ArReadiness(
    val camera: ArSubsystemStatus,
    val gps: ArSubsystemStatus,
    val vps: ArSubsystemStatus,
    val arEngine: ArSubsystemStatus,
    val streetView: ArSubsystemStatus,
    val allSystemsGo: Boolean,
    val precisionCm: Int? = null
)

data class ArSession(
    val sessionId: String,
    val expiresAt: String? = null,
    val mode: ArSessionMode = ArSessionMode.DISCOVERY,
    val propertyId: String? = null,
    val startedAt: String? = null,
    val endedAt: String? = null,
    val durationSeconds: Int? = null,
    val arrived: Boolean? = null,
    val detectedCount: Int? = null
)

data class CreateArSessionRequest(
    val propertyId: String,
    val mode: String = "ar",
    val detectedCount: Int = 0,
    /** Optional GPS context kept for callers that already track location. */
    val location: GeoLocation? = null
)

data class EndArSessionRequest(
    val endedAt: String? = null,
    val durationSeconds: Int? = null,
    val arrived: Boolean = false
)

/**
 * Floating AR overlay pinned to a real-world building / property.
 */
data class ArMarker(
    val propertyId: String,
    val priceLabel: String,
    val subtitle: String? = null,
    val location: GeoLocation,
    val distanceMeters: Double,
    val anchor: ArAnchor
)

data class ArAnchor(
    val type: String = "geospatial",
    val location: GeoLocation
)

data class ArOverlaysResult(
    val detectedCount: Int,
    val radiusMeters: Int,
    val overlays: List<ArMarker>
)

data class ArEligibility(
    val eligible: Boolean,
    val reason: ArEligibilityReason = ArEligibilityReason.UNKNOWN,
    val distanceMeters: Double? = null,
    val activationRadiusMeters: Int = 50,
    val propertyId: String? = null,
    val propertyTitle: String? = null,
    val location: GeoLocation? = null,
    val templateId: String? = null,
    val arType: String? = null,
    val modelUrl: String? = null,
    val thumbnailUrl: String? = null,
    val scale: Double? = null,
    val rotation: Double? = null,
    val source: String? = null
)

enum class VpsScanStatus {
    SCANNING,
    COMPLETE,
    FAILED
}

data class VpsScanProgress(
    val status: VpsScanStatus,
    val progressPercent: Int
)

data class VpsScanRequest(
    val sessionId: String,
    val clientProgressPercent: Int
)

data class ArHistoryItem(
    val sessionId: String,
    val property: PropertySummary? = null,
    val startedAt: String,
    val durationSeconds: Int? = null
)
