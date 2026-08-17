package com.noha.geomenow.domain.usecase.viewing

import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetViewingAvailabilityParams(
    val propertyId: String,
    val from: String? = null,
    val to: String? = null
)

class GetViewingAvailabilityUseCase @Inject constructor(
    private val propertyRepository: PropertyRepository
) : UseCase<GetViewingAvailabilityParams, DataResult<ViewingAvailability>> {
    override suspend fun invoke(
        params: GetViewingAvailabilityParams
    ): DataResult<ViewingAvailability> =
        propertyRepository.getViewingAvailability(params.propertyId, params.from, params.to)
}
