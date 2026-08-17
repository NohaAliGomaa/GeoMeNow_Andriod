package com.noha.geomenow.domain.usecase.viewing

import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.repository.ViewingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetViewingParams(val viewingId: String)

class GetViewingUseCase @Inject constructor(
    private val viewingRepository: ViewingRepository
) : UseCase<GetViewingParams, DataResult<Appointment>> {
    override suspend fun invoke(params: GetViewingParams): DataResult<Appointment> =
        viewingRepository.get(params.viewingId)
}
