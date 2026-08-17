package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.property.MatchCount
import com.noha.geoarlearning.domain.geomenow.model.property.NearbyPropertiesResult
import com.noha.geoarlearning.domain.geomenow.model.property.NeighborhoodPoi
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyPreview
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyShareLink
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.search.SearchFilter
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class PropertyRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : PropertyRepository {
    override suspend fun search(
        filter: SearchFilter,
        cursor: String?,
        limit: Int
    ): DataResult<PaginatedResponse<PropertySummary>> =
        DataResultMapper.safeCall { dataSource.searchProperties(filter, cursor, limit) }

    override suspend fun getNearby(
        lat: Double,
        lng: Double,
        radiusMeters: Int,
        limit: Int
    ): DataResult<NearbyPropertiesResult> =
        DataResultMapper.safeCall { dataSource.getNearbyProperties(lat, lng, radiusMeters, limit) }

    override suspend fun getMatchCount(lat: Double?, lng: Double?): DataResult<MatchCount> =
        DataResultMapper.safeCall { dataSource.getMatchCount(lat, lng) }

    override suspend fun getProperty(
        propertyId: String,
        lat: Double?,
        lng: Double?
    ): DataResult<Property> =
        DataResultMapper.safeCall { dataSource.getProperty(propertyId, lat, lng) }

    override suspend fun getPreview(
        propertyId: String,
        lat: Double?,
        lng: Double?
    ): DataResult<PropertyPreview> =
        DataResultMapper.safeCall { dataSource.getPropertyPreview(propertyId, lat, lng) }

    override suspend fun getNearbyPois(propertyId: String): DataResult<List<NeighborhoodPoi>> =
        DataResultMapper.safeCall { dataSource.getNearbyPois(propertyId) }

    override suspend fun getRelated(
        propertyId: String,
        cursor: String?,
        limit: Int
    ): DataResult<PaginatedResponse<PropertySummary>> =
        DataResultMapper.safeCall { dataSource.getRelatedProperties(propertyId, cursor, limit) }

    override suspend fun createShareLink(propertyId: String): DataResult<PropertyShareLink> =
        DataResultMapper.safeCall { dataSource.createShareLink(propertyId) }

    override suspend fun getViewingAvailability(
        propertyId: String,
        from: String?,
        to: String?
    ): DataResult<ViewingAvailability> =
        DataResultMapper.safeCall { dataSource.getViewingAvailability(propertyId, from, to) }
}
