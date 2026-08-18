package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.model.notification.NotificationUnreadCount
import com.noha.geoarlearning.domain.geomenow.model.notification.RegisterDeviceTokenRequest
import com.noha.geoarlearning.domain.geomenow.model.notification.UnregisterDeviceTokenRequest
import com.noha.geoarlearning.domain.geomenow.repository.NotificationRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class NotificationRepositoryImpl(
    private val dataSource: GeoMeNowDataSource,
    private val notificationStream: () -> Flow<AppNotification> = { emptyFlow() }
) : NotificationRepository {
    override suspend fun getNotifications(cursor: String?): DataResult<PaginatedResponse<AppNotification>> =
        DataResultMapper.safeCall { dataSource.getNotifications(cursor) }

    override suspend fun getUnreadCount(): DataResult<NotificationUnreadCount> =
        DataResultMapper.safeCall { dataSource.getNotificationUnreadCount() }

    override suspend fun markAllRead(): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.markAllNotificationsRead() }

    override suspend fun markRead(notificationId: String): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.markNotificationRead(notificationId) }

    override fun observeNotificationStream(): Flow<AppNotification> = notificationStream()

    override suspend fun registerDeviceToken(request: RegisterDeviceTokenRequest): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.registerDeviceToken(request) }

    override suspend fun unregisterDeviceToken(request: UnregisterDeviceTokenRequest): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.unregisterDeviceToken(request) }
}
