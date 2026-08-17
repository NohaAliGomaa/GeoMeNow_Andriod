package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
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
import com.noha.geoarlearning.domain.geomenow.repository.AiRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class AiRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : AiRepository {
    override suspend fun getGeoChatSummary(): DataResult<GeoChatSummary> =
        DataResultMapper.safeCall { dataSource.getGeoChatSummary() }

    override suspend fun createSession(request: CreateGeoChatSessionRequest): DataResult<GeoChatSession> =
        DataResultMapper.safeCall { dataSource.createGeoChatSession(request) }

    override suspend fun sendMessage(
        sessionId: String,
        request: SendGeoChatMessageRequest
    ): DataResult<GeoChatSendAccepted> =
        DataResultMapper.safeCall { dataSource.sendGeoChatMessage(sessionId, request) }

    override suspend fun getMessages(
        sessionId: String,
        cursor: String?
    ): DataResult<PaginatedResponse<GeoChatMessage>> =
        DataResultMapper.safeCall { dataSource.getGeoChatMessages(sessionId, cursor) }

    override suspend fun postAction(
        sessionId: String,
        request: GeoChatActionRequest
    ): DataResult<Map<String, Any?>> =
        DataResultMapper.safeCall { dataSource.postGeoChatAction(sessionId, request) }

    override suspend fun getViewingNoteSuggestion(
        request: ViewingNoteSuggestionRequest
    ): DataResult<ViewingNoteSuggestion> =
        DataResultMapper.safeCall { dataSource.getViewingNoteSuggestion(request) }
}
