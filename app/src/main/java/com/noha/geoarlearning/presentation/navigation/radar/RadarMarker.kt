package com.noha.geoarlearning.presentation.navigation.radar

import androidx.compose.ui.graphics.Color
import com.noha.geoarlearning.ui.theme.BrandAmber
import com.noha.geoarlearning.ui.theme.BrandTeal
import com.noha.geoarlearning.ui.theme.RadarCafe
import com.noha.geoarlearning.ui.theme.RadarFastFood
import com.noha.geoarlearning.ui.theme.RadarRestaurant
import com.noha.geoarlearning.ui.theme.RadarVisited
import com.noha.geoar.core.model.AngleMath
import com.noha.geoar.core.model.GeoMath
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoarlearning.domain.model.Restaurant

enum class RadarCategory {
    RESTAURANT,
    CAFE,
    FAST_FOOD,
    PROPERTY
}

/**
 * Radar / FOV presentation model derived from a domain [Restaurant]
 * using the same location + heading as AR (no duplicated GPS math).
 */
data class RadarMarker(
    val id: String,
    val name: String,
    val category: RadarCategory,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double,
    /** Absolute GPS bearing from user → restaurant (0 = north). */
    val gpsBearingDegrees: Double,
    /** Bearing relative to camera/heading: 0 = forward, +right, -left. */
    val relativeBearingDegrees: Double,
    val insideRadarRadius: Boolean,
    val insideArCardRadius: Boolean,
    val inCameraFov: Boolean,
    val arCardVisible: Boolean,
    val isSelected: Boolean,
    val isDestination: Boolean = false,
    val isVisited: Boolean = false
) {
    companion object {
        fun from(
            restaurant: Restaurant,
            userLat: Double,
            userLng: Double,
            headingDegrees: Double,
            halfFovDegrees: Double,
            radarRadiusMeters: Double,
            arCardRadiusMeters: Double,
            selectedId: String?,
            visibleCardIds: Set<String>,
            destinationId: String? = null,
            visitedIds: Set<String> = emptySet()
        ): RadarMarker {
            val gpsBearing = GeoMath.bearingDegrees(
                GeoPoint(userLat, userLng),
                restaurant.toGeoPoint()
            )
            val relative = AngleMath.shortestDeltaDegrees(headingDegrees, gpsBearing)
            val distance = restaurant.distanceFromUser
            val inFov = AngleMath.isWithinFieldOfView(
                cameraHeadingDegrees = headingDegrees,
                targetBearingDegrees = gpsBearing,
                halfFovDegrees = halfFovDegrees
            )
            return RadarMarker(
                id = restaurant.id,
                name = restaurant.name,
                category = categoryOf(restaurant.category),
                latitude = restaurant.latitude,
                longitude = restaurant.longitude,
                distanceMeters = distance,
                gpsBearingDegrees = gpsBearing,
                relativeBearingDegrees = relative,
                insideRadarRadius = distance <= radarRadiusMeters,
                insideArCardRadius = distance <= arCardRadiusMeters,
                inCameraFov = inFov,
                arCardVisible = restaurant.id in visibleCardIds,
                isSelected = restaurant.id == selectedId,
                isDestination = restaurant.id == destinationId,
                isVisited = restaurant.id in visitedIds
            )
        }

        fun categoryOf(category: String): RadarCategory {
            val c = category.lowercase()
            return when {
                "cafe" in c || "coffee" in c -> RadarCategory.CAFE
                "fast" in c || "burger" in c || "pizza" in c -> RadarCategory.FAST_FOOD
                else -> RadarCategory.RESTAURANT
            }
        }

        fun colorFor(marker: RadarMarker): Color = when {
            marker.isDestination -> BrandAmber // amber destination
            marker.isSelected -> BrandTeal // green selected
            marker.isVisited -> RadarVisited // muted visited
            marker.category == RadarCategory.CAFE -> RadarCafe
            marker.category == RadarCategory.FAST_FOOD -> RadarFastFood
            else -> RadarRestaurant // nearby restaurant
        }

        @Deprecated("Use colorFor(marker)", ReplaceWith("colorFor(marker)"))
        fun colorFor(category: RadarCategory, selected: Boolean): Color = when {
            selected -> BrandTeal
            category == RadarCategory.CAFE -> RadarCafe
            category == RadarCategory.FAST_FOOD -> RadarFastFood
            else -> RadarRestaurant
        }
    }
}
