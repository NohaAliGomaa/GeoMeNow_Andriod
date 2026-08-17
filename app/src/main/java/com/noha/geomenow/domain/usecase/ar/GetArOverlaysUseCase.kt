package com.noha.geomenow.domain.usecase.ar

import com.noha.geoarlearning.domain.geomenow.model.ar.ArOverlaysResult
import com.noha.geoarlearning.domain.geomenow.repository.ArExperienceRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetArOverlaysParams(
    val sessionId: String,
    val lat: Double,
    val lng: Double,
    val radiusMeters: Int = 500
)

class GetArOverlaysUseCase @Inject constructor(
    private val arExperienceRepository: ArExperienceRepository
) : UseCase<GetArOverlaysParams, DataResult<ArOverlaysResult>> {
    override suspend fun invoke(params: GetArOverlaysParams): DataResult<ArOverlaysResult> =
        arExperienceRepository.getOverlays(
            params.sessionId,
            params.lat,
            params.lng,
            params.radiusMeters
        )
}
