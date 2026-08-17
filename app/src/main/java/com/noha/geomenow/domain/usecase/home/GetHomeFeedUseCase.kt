package com.noha.geomenow.domain.usecase.home

import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.repository.HomeRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetHomeFeedParams(
    val lat: Double,
    val lng: Double,
    val mode: String? = null
)

class GetHomeFeedUseCase @Inject constructor(
    private val homeRepository: HomeRepository
) : UseCase<GetHomeFeedParams, DataResult<HomeFeed>> {
    override suspend fun invoke(params: GetHomeFeedParams): DataResult<HomeFeed> =
        homeRepository.getHomeFeed(params.lat, params.lng, params.mode)
}
