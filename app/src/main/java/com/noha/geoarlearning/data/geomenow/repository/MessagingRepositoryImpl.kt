package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.CreateConversationRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.MarkReadRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.SendMessageRequest
import com.noha.geoarlearning.domain.geomenow.repository.MessagingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class MessagingRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : MessagingRepository {
    override suspend fun getConversations(
        cursor: String?,
        query: String?,
        inbox: String?
    ): DataResult<PaginatedResponse<Conversation>> =
        DataResultMapper.safeCall { dataSource.getConversations(cursor, query, inbox) }

    override suspend fun getConversation(conversationId: String): DataResult<Conversation> =
        DataResultMapper.safeCall { dataSource.getConversation(conversationId) }

    override suspend fun createConversation(request: CreateConversationRequest): DataResult<Conversation> =
        DataResultMapper.safeCall { dataSource.createConversation(request) }

    override suspend fun getMessages(
        conversationId: String,
        cursor: String?
    ): DataResult<PaginatedResponse<Message>> =
        DataResultMapper.safeCall { dataSource.getMessages(conversationId, cursor) }

    override suspend fun sendMessage(
        conversationId: String,
        request: SendMessageRequest
    ): DataResult<Message> =
        DataResultMapper.safeCall { dataSource.sendMessage(conversationId, request) }

    override suspend fun uploadAttachment(
        conversationId: String,
        fileName: String,
        bytes: ByteArray?,
        mimeType: String?
    ): DataResult<MessageAttachment> =
        DataResultMapper.safeCall {
            dataSource.uploadAttachment(conversationId, fileName, bytes, mimeType)
        }

    override suspend fun markRead(
        conversationId: String,
        request: MarkReadRequest
    ): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.markConversationRead(conversationId, request) }
}
