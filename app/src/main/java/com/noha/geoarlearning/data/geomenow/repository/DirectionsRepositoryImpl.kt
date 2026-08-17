package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.routing.DirectionsRequest
import com.noha.geoarlearning.domain.geomenow.model.routing.NavigationRoute
import com.noha.geoarlearning.domain.geomenow.model.routing.TravelEstimate
import com.noha.geoarlearning.domain.geomenow.repository.DirectionsRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class DirectionsRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : DirectionsRepository {
    override suspend fun getTravelEstimate(
        originLat: Double,
        originLng: Double,
        propertyId: String
    ): DataResult<TravelEstimate> =
        DataResultMapper.safeCall { dataSource.getTravelEstimate(originLat, originLng, propertyId) }

    override suspend fun getDirections(request: DirectionsRequest): DataResult<NavigationRoute> =
        DataResultMapper.safeCall { dataSource.getDirections(request) }
}
