package com.noha.geomenow.domain.usecase.ar

import com.noha.geoarlearning.domain.geomenow.model.ar.ArReadiness
import com.noha.geoarlearning.domain.geomenow.repository.ArExperienceRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetArReadinessParams(val lat: Double, val lng: Double)

class GetArReadinessUseCase @Inject constructor(
    private val arExperienceRepository: ArExperienceRepository
) : UseCase<GetArReadinessParams, DataResult<ArReadiness>> {
    override suspend fun invoke(params: GetArReadinessParams): DataResult<ArReadiness> =
        arExperienceRepository.getReadiness(params.lat, params.lng)
}
