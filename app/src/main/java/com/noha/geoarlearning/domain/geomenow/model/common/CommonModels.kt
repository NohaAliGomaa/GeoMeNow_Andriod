package com.noha.geoarlearning.domain.geomenow.model.common

/**
 * WGS84 geographic coordinate used across search, AR, and routing.
 */
data class GeoLocation(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double? = null,
    val accuracyMeters: Double? = null,
    val headingDegrees: Double? = null
)

/**
 * Monetary amount as returned by the API.
 */
data class Money(
    val amount: Double,
    val currency: String,
    /** e.g. "month" for rent, null for sale price */
    val period: String? = null
)

/**
 * Cursor-based pagination metadata from API `meta`.
 */
data class PaginationMeta(
    val nextCursor: String? = null,
    val hasMore: Boolean = false,
    val total: Int? = null,
    val limit: Int? = null,
    val sort: String? = null
)

/**
 * Generic paginated list wrapper.
 */
data class PaginatedResponse<T>(
    val items: List<T>,
    val meta: PaginationMeta = PaginationMeta()
)

/**
 * API error envelope: `{ "error": { "code", "message", "details?" } }`.
 */
data class ApiError(
    val code: String,
    val message: String,
    val details: Map<String, String>? = null
)

data class ErrorResponse(
    val error: ApiError
)

/**
 * Generic success envelope when only a message is returned.
 */
data class MessageResponse(
    val message: String
)
