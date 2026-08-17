package com.noha.geomenow.domain.usecase.viewing

import com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard
import com.noha.geoarlearning.domain.geomenow.repository.ViewingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetUpcomingViewingsParams(val limit: Int = 10)

class GetUpcomingViewingsUseCase @Inject constructor(
    private val viewingRepository: ViewingRepository
) : UseCase<GetUpcomingViewingsParams, DataResult<List<UpcomingViewingCard>>> {
    override suspend fun invoke(params: GetUpcomingViewingsParams): DataResult<List<UpcomingViewingCard>> =
        viewingRepository.getUpcoming(params.limit)
}
