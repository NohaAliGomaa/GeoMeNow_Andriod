package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentResult
import com.noha.geoarlearning.domain.geomenow.model.viewing.CreateAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.RescheduleAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard
import com.noha.geoarlearning.domain.geomenow.repository.ViewingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class ViewingRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : ViewingRepository {
    override suspend fun create(request: CreateAppointmentRequest): DataResult<Appointment> =
        DataResultMapper.safeCall { dataSource.createViewing(request) }

    override suspend fun getUpcoming(limit: Int): DataResult<List<UpcomingViewingCard>> =
        DataResultMapper.safeCall { dataSource.getUpcomingViewings(limit) }

    override suspend fun get(viewingId: String): DataResult<Appointment> =
        DataResultMapper.safeCall { dataSource.getViewing(viewingId) }

    override suspend fun reschedule(
        viewingId: String,
        request: RescheduleAppointmentRequest
    ): DataResult<Appointment> =
        DataResultMapper.safeCall { dataSource.rescheduleViewing(viewingId, request) }

    override suspend fun cancel(
        viewingId: String,
        request: CancelAppointmentRequest
    ): DataResult<CancelAppointmentResult> =
        DataResultMapper.safeCall { dataSource.cancelViewing(viewingId, request) }

    override suspend fun updateStatus(viewingId: String, status: String): DataResult<Appointment> =
        DataResultMapper.safeCall { dataSource.patchViewingStatus(viewingId, status) }
}
