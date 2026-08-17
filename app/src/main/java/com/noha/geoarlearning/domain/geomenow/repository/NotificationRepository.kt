package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface NotificationRepository {
    suspend fun getNotifications(cursor: String? = null): DataResult<PaginatedResponse<AppNotification>>
}
