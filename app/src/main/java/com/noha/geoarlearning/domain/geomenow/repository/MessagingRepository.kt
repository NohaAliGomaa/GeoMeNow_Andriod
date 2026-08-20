package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.CreateConversationRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.MarkReadRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.SendMessageRequest
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface MessagingRepository {
    suspend fun getConversations(
        cursor: String? = null,
        query: String? = null,
        inbox: String? = null
    ): DataResult<PaginatedResponse<Conversation>>

    suspend fun getConversation(conversationId: String): DataResult<Conversation>
    suspend fun createConversation(request: CreateConversationRequest): DataResult<Conversation>
    suspend fun getMessages(
        conversationId: String,
        cursor: String? = null
    ): DataResult<PaginatedResponse<Message>>

    suspend fun sendMessage(
        conversationId: String,
        request: SendMessageRequest
    ): DataResult<Message>

    suspend fun uploadAttachment(
        conversationId: String,
        fileName: String,
        bytes: ByteArray? = null,
        mimeType: String? = null
    ): DataResult<MessageAttachment>

    suspend fun markRead(
        conversationId: String,
        request: MarkReadRequest
    ): DataResult<Unit>
}
