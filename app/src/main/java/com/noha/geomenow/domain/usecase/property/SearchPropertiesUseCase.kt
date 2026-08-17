package com.noha.geomenow.domain.usecase.property

import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.search.SearchFilter
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class SearchPropertiesParams(
    val filter: SearchFilter,
    val cursor: String? = null,
    val limit: Int = 20
)

class SearchPropertiesUseCase @Inject constructor(
    private val propertyRepository: PropertyRepository
) : UseCase<SearchPropertiesParams, DataResult<PaginatedResponse<PropertySummary>>> {
    override suspend fun invoke(
        params: SearchPropertiesParams
    ): DataResult<PaginatedResponse<PropertySummary>> =
        propertyRepository.search(params.filter, params.cursor, params.limit)
}
