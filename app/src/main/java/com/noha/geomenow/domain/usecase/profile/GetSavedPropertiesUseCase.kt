package com.noha.geomenow.domain.usecase.profile

import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetSavedPropertiesParams(
    val cursor: String? = null,
    val limit: Int = 20
)

class GetSavedPropertiesUseCase @Inject constructor(
    private val userRepository: UserRepository
) : UseCase<GetSavedPropertiesParams, DataResult<PaginatedResponse<PropertySummary>>> {
    override suspend fun invoke(
        params: GetSavedPropertiesParams
    ): DataResult<PaginatedResponse<PropertySummary>> =
        userRepository.getSavedProperties(params.cursor, params.limit)
}
