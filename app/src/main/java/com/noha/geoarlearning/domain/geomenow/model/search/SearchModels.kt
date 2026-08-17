package com.noha.geoarlearning.domain.geomenow.model.search

import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode

enum class PropertySort {
    BEST_MATCH,
    DISTANCE,
    PRICE_ASC,
    PRICE_DESC,
    NEWEST
}

/**
 * Explore / search filter state.
 */
data class SearchFilter(
    val query: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val mode: TransactionMode? = null,
    val types: List<String> = emptyList(),
    val priceMin: Double? = null,
    val priceMax: Double? = null,
    val bedsMin: Int? = null,
    val bathsMin: Int? = null,
    val area: String? = null,
    val radiusMeters: Int? = null,
    val sort: PropertySort = PropertySort.BEST_MATCH
)

data class RecentSearch(
    val id: String,
    val query: String,
    val createdAt: String
)

data class SavedSearch(
    val id: String,
    val name: String,
    val filters: SearchFilter,
    val createdAt: String? = null
)

data class CreateSavedSearchRequest(
    val name: String,
    val filters: SearchFilter
)
