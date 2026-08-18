package com.noha.geoarlearning.domain.geomenow.model.notification

enum class NotificationType {
    MESSAGE,
    VIEWING_CONFIRMED,
    VIEWING_REMINDER,
    OFFER_UPDATE,
    AR_READY,
    SYSTEM
}

data class AppNotification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val body: String,
    val createdAt: String,
    val read: Boolean = false,
    val deepLink: String? = null,
    val conversationId: String? = null,
    val viewingId: String? = null,
    val propertyId: String? = null
)

data class NotificationUnreadCount(
    val count: Int
)

data class RegisterDeviceTokenRequest(
    val token: String,
    val platform: String,
    val deviceName: String? = null
)

data class UnregisterDeviceTokenRequest(
    val token: String
)
