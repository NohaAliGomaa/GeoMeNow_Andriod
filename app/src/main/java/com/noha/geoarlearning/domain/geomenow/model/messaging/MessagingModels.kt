package com.noha.geoarlearning.domain.geomenow.model.messaging

import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary

enum class ConversationStatusPill {
    VIEWING_CONFIRMED,
    AR_TOUR_READY,
    OFFER_PENDING,
    NONE
}

enum class MessageSender {
    USER,
    AGENT,
    SYSTEM
}

enum class MessageType {
    TEXT,
    PROPERTY_CARD,
    FILE,
    BANNER
}

data class ConversationPropertyRef(
    val id: String,
    val title: String,
    val priceLabel: String? = null,
    val address: String? = null,
    val thumbnailUrl: String? = null
)

data class LastMessagePreview(
    val preview: String,
    val sentAt: String,
    val unreadCount: Int = 0,
    val read: Boolean = false
)

data class Conversation(
    val id: String,
    val property: ConversationPropertyRef,
    val agent: Agent,
    val lastMessage: LastMessagePreview? = null,
    val statusPill: ConversationStatusPill = ConversationStatusPill.NONE,
    val viewingBanner: ViewingBanner? = null
)

data class ViewingBanner(
    val viewingId: String,
    val statusLabel: String,
    val canReschedule: Boolean = true
)

data class MessageAttachment(
    val id: String? = null,
    val name: String,
    val sizeBytes: Long,
    val url: String,
    val mimeType: String? = null
)

data class InChatPropertyCard(
    val property: PropertySummary,
    val arReady: Boolean = false,
    val exploreInArEnabled: Boolean = true
)

data class Message(
    val id: String,
    val conversationId: String? = null,
    val sender: MessageSender,
    val type: MessageType = MessageType.TEXT,
    val text: String? = null,
    val attachment: MessageAttachment? = null,
    val propertyCard: InChatPropertyCard? = null,
    val createdAt: String,
    val clientMessageId: String? = null
)

data class SendMessageRequest(
    val type: MessageType = MessageType.TEXT,
    val text: String? = null,
    val clientMessageId: String? = null,
    val attachmentId: String? = null
)

data class CreateConversationRequest(
    val propertyId: String,
    val agentId: String? = null,
    val body: String = DEFAULT_OPENING_MESSAGE
) {
    companion object {
        const val DEFAULT_OPENING_MESSAGE = "Hello, is this still available?"
    }
}

data class MarkReadRequest(
    val upToMessageId: String
)
