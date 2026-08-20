package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentResult
import com.noha.geoarlearning.domain.geomenow.model.viewing.CreateAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.RescheduleAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface ViewingRepository {
    suspend fun create(request: CreateAppointmentRequest): DataResult<Appointment>
    suspend fun getUpcoming(limit: Int = 10): DataResult<List<UpcomingViewingCard>>
    suspend fun get(viewingId: String): DataResult<Appointment>
    suspend fun reschedule(
        viewingId: String,
        request: RescheduleAppointmentRequest
    ): DataResult<Appointment>
    suspend fun cancel(
        viewingId: String,
        request: CancelAppointmentRequest
    ): DataResult<CancelAppointmentResult>
    suspend fun updateStatus(viewingId: String, status: String): DataResult<Appointment>
}
