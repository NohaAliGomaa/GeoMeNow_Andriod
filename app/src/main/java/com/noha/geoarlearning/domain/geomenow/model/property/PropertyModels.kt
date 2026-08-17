package com.noha.geoarlearning.domain.geomenow.model.property

import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.common.Money

enum class PropertyBadge {
    NEW,
    AR_READY,
    OPEN_HOUSE,
    VERIFIED
}

enum class PropertyType {
    APARTMENT,
    VILLA,
    TOWNHOUSE,
    COMMERCIAL,
    LAND,
    NEW_PROJECT,
    PENTHOUSE,
    LOFT,
    CONDO,
    UNKNOWN
}

data class PropertyImage(
    val id: String,
    val url: String,
    val label: String? = null,
    val sortOrder: Int = 0
)

data class PropertyMedia(
    val images: List<PropertyImage> = emptyList(),
    val imageCount: Int = 0,
    val tour3dUrl: String? = null,
    val floorPlanUrl: String? = null
)

data class PropertyAiInsight(
    val matchPercent: Int,
    val summary: String? = null,
    val deepDive: String? = null,
    val metrics: List<PropertyAiMetric> = emptyList()
)

data class PropertyAiMetric(
    val key: String,
    val label: String
)

/**
 * Compact listing card used on Explore, Saved, Home nearby/history.
 */
data class PropertySummary(
    val id: String,
    val title: String,
    val address: String? = null,
    val location: GeoLocation? = null,
    val distanceMeters: Double? = null,
    val price: Money,
    val beds: Int? = null,
    val baths: Int? = null,
    val sqft: Int? = null,
    val floor: Int? = null,
    val propertyType: PropertyType = PropertyType.UNKNOWN,
    val badges: List<PropertyBadge> = emptyList(),
    val aiMatchPercent: Int? = null,
    val thumbnailUrl: String? = null,
    val isSaved: Boolean = false,
    val viewedInAr: Boolean = false,
    val viewedAt: String? = null
)

/**
 * Full property detail payload.
 */
data class Property(
    val id: String,
    val title: String,
    val address: String,
    val location: GeoLocation,
    val distanceMeters: Double? = null,
    val price: Money,
    val priceVsAvgPercent: Double? = null,
    val beds: Int? = null,
    val baths: Int? = null,
    val sqft: Int? = null,
    val floor: Int? = null,
    val verified: Boolean = false,
    val arReady: Boolean = false,
    val description: String? = null,
    val descriptionFullAvailable: Boolean = false,
    val amenities: List<String> = emptyList(),
    val buildingAmenities: List<String> = emptyList(),
    val media: PropertyMedia = PropertyMedia(),
    val ai: PropertyAiInsight? = null,
    val agent: Agent? = null,
    val isSaved: Boolean = false,
    val badges: List<PropertyBadge> = emptyList()
)

/**
 * Lightweight preview for bottom sheets and navigation cards.
 */
data class PropertyPreview(
    val id: String,
    val title: String,
    val address: String? = null,
    val price: Money,
    val beds: Int? = null,
    val baths: Int? = null,
    val sqft: Int? = null,
    val floor: Int? = null,
    val distanceMeters: Double? = null,
    val aiMatchPercent: Int? = null,
    val thumbnailUrl: String? = null,
    val arReady: Boolean = false,
    val verified: Boolean = false,
    val amenities: List<String> = emptyList(),
    val aiSummary: String? = null
)

data class NeighborhoodPoi(
    val category: String,
    val label: String
)

data class PropertyShareLink(
    val url: String
)

data class MatchCount(
    val count: Int
)

data class NearbyPropertiesResult(
    val properties: List<PropertySummary>,
    val map: NearbyMapSnapshot? = null
)

data class NearbyMapSnapshot(
    val user: GeoLocation,
    val pins: List<MapPin> = emptyList()
)

data class MapPin(
    val propertyId: String,
    val location: GeoLocation
)

/**
 * Optional property / agent review model (agent rating cards; future review lists).
 */
data class Review(
    val id: String,
    val authorName: String,
    val authorAvatarUrl: String? = null,
    val rating: Float,
    val title: String? = null,
    val body: String? = null,
    val createdAt: String,
    val propertyId: String? = null,
    val agentId: String? = null
)
