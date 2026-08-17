package com.noha.geoar.core.ar

import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.proximity.ProximityTransition

enum class GeoArStatus {
    IDLE,
    READY,
    RUNNING,
    LOCALIZING,
    TRACKING,
    TRACKING_LOST,
    PAUSED,
    ERROR
}

data class GeoArState(
    val status: GeoArStatus = GeoArStatus.IDLE,
    val message: String = "ARCore is not initialized",
    val pose: GeoArPose? = null,
    val target: GeoPoint? = null,
    val distanceToTargetMeters: Double? = null,
    val isInsideProximityZone: Boolean = false,
    val proximityTransition: ProximityTransition = ProximityTransition.NONE,
    val anchorPlaced: Boolean = false
) {
    val isSessionReady: Boolean
        get() = status != GeoArStatus.IDLE && status != GeoArStatus.ERROR

    val isLocalized: Boolean
        get() = status == GeoArStatus.TRACKING
}
