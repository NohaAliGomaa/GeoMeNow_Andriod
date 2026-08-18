package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.model.notification.NotificationUnreadCount
import com.noha.geoarlearning.domain.geomenow.model.notification.RegisterDeviceTokenRequest
import com.noha.geoarlearning.domain.geomenow.model.notification.UnregisterDeviceTokenRequest
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    suspend fun getNotifications(cursor: String? = null): DataResult<PaginatedResponse<AppNotification>>
    suspend fun getUnreadCount(): DataResult<NotificationUnreadCount>
    suspend fun markAllRead(): DataResult<Unit>
    suspend fun markRead(notificationId: String): DataResult<Unit>

    /**
     * Live Server-Sent Events from `GET /notifications/stream`.
     * Emits newly arrived notifications while collected.
     */
    fun observeNotificationStream(): Flow<AppNotification>

    suspend fun registerDeviceToken(request: RegisterDeviceTokenRequest): DataResult<Unit>
    suspend fun unregisterDeviceToken(request: UnregisterDeviceTokenRequest): DataResult<Unit>
}
