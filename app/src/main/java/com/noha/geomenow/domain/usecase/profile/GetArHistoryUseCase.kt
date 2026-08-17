package com.noha.geomenow.domain.usecase.profile

import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetArHistoryParams(
    val cursor: String? = null,
    val limit: Int = 20
)

class GetArHistoryUseCase @Inject constructor(
    private val userRepository: UserRepository
) : UseCase<GetArHistoryParams, DataResult<PaginatedResponse<ArHistoryItem>>> {
    override suspend fun invoke(
        params: GetArHistoryParams
    ): DataResult<PaginatedResponse<ArHistoryItem>> =
        userRepository.getArHistory(params.cursor, params.limit)
}
