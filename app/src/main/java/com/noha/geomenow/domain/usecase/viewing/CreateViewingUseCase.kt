package com.noha.geomenow.domain.usecase.viewing

import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.model.viewing.CreateAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.repository.ViewingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

class CreateViewingUseCase @Inject constructor(
    private val viewingRepository: ViewingRepository
) : UseCase<CreateAppointmentRequest, DataResult<Appointment>> {
    override suspend fun invoke(params: CreateAppointmentRequest): DataResult<Appointment> =
        viewingRepository.create(params)
}
