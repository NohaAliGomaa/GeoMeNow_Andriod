package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.repository.NotificationRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class NotificationRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : NotificationRepository {
    override suspend fun getNotifications(cursor: String?): DataResult<PaginatedResponse<AppNotification>> =
        DataResultMapper.safeCall { dataSource.getNotifications(cursor) }
}
