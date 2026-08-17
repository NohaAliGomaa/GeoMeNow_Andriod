package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.ai.CreateGeoChatSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatActionRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatMessage
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSendAccepted
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSession
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSummary
import com.noha.geoarlearning.domain.geomenow.model.ai.SendGeoChatMessageRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestion
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestionRequest
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface AiRepository {
    suspend fun getGeoChatSummary(): DataResult<GeoChatSummary>
    suspend fun createSession(request: CreateGeoChatSessionRequest): DataResult<GeoChatSession>
    suspend fun sendMessage(
        sessionId: String,
        request: SendGeoChatMessageRequest
    ): DataResult<GeoChatSendAccepted>
    suspend fun getMessages(
        sessionId: String,
        cursor: String? = null
    ): DataResult<PaginatedResponse<GeoChatMessage>>
    suspend fun postAction(
        sessionId: String,
        request: GeoChatActionRequest
    ): DataResult<Map<String, Any?>>
    suspend fun getViewingNoteSuggestion(
        request: ViewingNoteSuggestionRequest
    ): DataResult<ViewingNoteSuggestion>
}
