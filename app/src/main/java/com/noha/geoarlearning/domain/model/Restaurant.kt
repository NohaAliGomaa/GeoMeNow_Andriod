package com.noha.geoarlearning.domain.model

import com.noha.geoarlearning.R

/**
 * User-created restaurant stored locally (Room today, REST API later).
 *
 * [distanceFromUser] and [estimatedWalkTimeMinutes] are presentation enrichments
 * computed by the repository from the current GPS position — not persisted.
 */
data class Restaurant(
    val id: String,
    val name: String,
    val description: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    /** WGS84 altitude in meters when known; improves geospatial AR anchors. */
    val altitudeMeters: Double? = null,
    val rating: Float,
    val category: String,
    /** Absolute path, content URI, or android.resource URI. Null → placeholder. */
    val imageUri: String? = null,
    val imageResId: Int = R.drawable.restaurant_1,
    val distanceFromUser: Double = 0.0,
    val estimatedWalkTimeMinutes: Int = 1,
    val isFavorite: Boolean = false,
    val createdAtEpochMs: Long = 0L
) {
    /** Backward-compatible alias used by existing AR / map UI. */
    val title: String get() = name

    /** Coil-compatible image model (URI string, absolute path, or drawable res id). */
    val imageModel: Any
        get() = normalizedImageUri
            ?: "android.resource://com.noha.geoarlearning/$imageResId"

    /**
     * Preferred image source for map / AR.
     * Normalizes legacy `file:/…` values produced by [java.io.File.toURI].
     */
    val imageUrl: String
        get() = normalizedImageUri
            ?: "android.resource://com.noha.geoarlearning/$imageResId"

    val image: String get() = imageUrl

    /** Absolute path or well-formed URI, or null when only [imageResId] applies. */
    val normalizedImageUri: String?
        get() {
            val raw = imageUri?.takeIf { it.isNotBlank() } ?: return null
            return when {
                raw.startsWith("/") -> raw
                raw.startsWith("file:") -> {
                    android.net.Uri.parse(raw).path?.takeIf { it.isNotBlank() } ?: raw
                }
                else -> raw
            }
        }

    fun toGeoPoint() = com.noha.geoar.core.model.GeoPoint(
        latitude = latitude,
        longitude = longitude,
        altitudeMeters = altitudeMeters
    )
}
