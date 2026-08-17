package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.routing.DirectionsRequest
import com.noha.geoarlearning.domain.geomenow.model.routing.NavigationRoute
import com.noha.geoarlearning.domain.geomenow.model.routing.TravelEstimate
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface DirectionsRepository {
    suspend fun getTravelEstimate(
        originLat: Double,
        originLng: Double,
        propertyId: String
    ): DataResult<TravelEstimate>

    suspend fun getDirections(request: DirectionsRequest): DataResult<NavigationRoute>
}
