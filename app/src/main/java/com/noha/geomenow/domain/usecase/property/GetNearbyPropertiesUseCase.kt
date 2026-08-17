package com.noha.geomenow.domain.usecase.property

import com.noha.geoarlearning.domain.geomenow.model.property.NearbyPropertiesResult
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetNearbyPropertiesParams(
    val lat: Double,
    val lng: Double,
    val radiusMeters: Int = 3000,
    val limit: Int = 20
)

class GetNearbyPropertiesUseCase @Inject constructor(
    private val propertyRepository: PropertyRepository
) : UseCase<GetNearbyPropertiesParams, DataResult<NearbyPropertiesResult>> {
    override suspend fun invoke(
        params: GetNearbyPropertiesParams
    ): DataResult<NearbyPropertiesResult> =
        propertyRepository.getNearby(
            params.lat,
            params.lng,
            params.radiusMeters,
            params.limit
        )
}
