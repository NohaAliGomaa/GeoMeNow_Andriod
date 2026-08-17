package com.noha.geomenow.domain.usecase.property

import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetPropertyDetailParams(
    val propertyId: String,
    val lat: Double? = null,
    val lng: Double? = null
)

class GetPropertyDetailUseCase @Inject constructor(
    private val propertyRepository: PropertyRepository
) : UseCase<GetPropertyDetailParams, DataResult<Property>> {
    override suspend fun invoke(params: GetPropertyDetailParams): DataResult<Property> =
        propertyRepository.getProperty(params.propertyId, params.lat, params.lng)
}
