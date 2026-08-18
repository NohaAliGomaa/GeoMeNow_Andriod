package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.property.MatchCount
import com.noha.geoarlearning.domain.geomenow.model.property.NearbyPropertiesResult
import com.noha.geoarlearning.domain.geomenow.model.property.NeighborhoodPoi
import com.noha.geoarlearning.domain.geomenow.model.property.DiscoverySettings
import com.noha.geoarlearning.domain.geomenow.model.property.AreaOption
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyPreview
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyShareLink
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyTypeOption
import com.noha.geoarlearning.domain.geomenow.model.search.SearchFilter
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface PropertyRepository {
    suspend fun getDiscoverySettings(): DataResult<DiscoverySettings>
    suspend fun getPropertyTypes(): DataResult<List<PropertyTypeOption>>
    suspend fun getAreas(): DataResult<List<AreaOption>>

    suspend fun search(
        filter: SearchFilter,
        cursor: String? = null,
        limit: Int = 20
    ): DataResult<PaginatedResponse<PropertySummary>>

    suspend fun getNearby(
        lat: Double,
        lng: Double,
        radiusMeters: Int = 3000,
        limit: Int = 20
    ): DataResult<NearbyPropertiesResult>

    suspend fun getMatchCount(
        lat: Double? = null,
        lng: Double? = null,
        filter: SearchFilter? = null
    ): DataResult<MatchCount>

    suspend fun getProperty(
        propertyId: String,
        lat: Double? = null,
        lng: Double? = null
    ): DataResult<Property>

    suspend fun getPreview(
        propertyId: String,
        lat: Double? = null,
        lng: Double? = null
    ): DataResult<PropertyPreview>

    suspend fun getNearbyPois(propertyId: String): DataResult<List<NeighborhoodPoi>>

    suspend fun getRelated(
        propertyId: String,
        cursor: String? = null,
        limit: Int = 10
    ): DataResult<PaginatedResponse<PropertySummary>>

    suspend fun createShareLink(propertyId: String): DataResult<PropertyShareLink>

    suspend fun getViewingAvailability(
        propertyId: String,
        from: String? = null,
        to: String? = null,
        durationMinutes: Int? = null
    ): DataResult<ViewingAvailability>
}
