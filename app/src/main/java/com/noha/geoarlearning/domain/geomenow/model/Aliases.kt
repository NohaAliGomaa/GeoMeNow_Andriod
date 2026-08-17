package com.noha.geoarlearning.domain.geomenow.model

import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.model.user.AppSettings
import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment

/**
 * Convenient aliases matching product vocabulary from the API / Figma analysis.
 */
typealias Location = GeoLocation
typealias PaginationResponse<T> = PaginatedResponse<T>
typealias Settings = AppSettings
typealias Notification = AppNotification
typealias Viewing = Appointment
