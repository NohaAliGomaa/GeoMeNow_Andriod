package com.noha.geoarlearning.domain.geomenow.model.ai

import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary

enum class AiJobStatus {
    ANALYZING,
    COMPLETE,
    FAILED
}

enum class GeoChatAction {
    ADJUST_BUDGET,
    SHOW_ON_MAP,
    SCHEDULE_VIEWING,
    MARKET_TRENDS,
    NEIGHBOURHOOD
}

data class GeoChatSummary(
    val status: String,
    val title: String,
    val teaser: String? = null,
    val actions: List<String> = emptyList()
)

data class GeoChatSession(
    val sessionId: String
)

data class CreateGeoChatSessionRequest(
    val location: GeoLocation? = null
)

data class SendGeoChatMessageRequest(
    val text: String
)

data class GeoChatMessageLink(
    val type: String,
    val label: String,
    val targetId: String? = null,
    val url: String? = null
)

data class GeoChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val createdAt: String,
    val links: List<GeoChatMessageLink> = emptyList(),
    val properties: List<PropertySummary> = emptyList()
)

data class GeoChatSendAccepted(
    val userMessage: GeoChatMessage,
    val jobId: String,
    val status: AiJobStatus,
    val analyzingListingsCount: Int? = null
)

data class GeoChatActionRequest(
    val action: GeoChatAction,
    val payload: Map<String, String> = emptyMap()
)

data class ViewingNoteSuggestion(
    val suggestionText: String,
    val highlightTerms: List<String> = emptyList(),
    val personalized: Boolean = true
)

data class ViewingNoteSuggestionRequest(
    val propertyId: String
)
