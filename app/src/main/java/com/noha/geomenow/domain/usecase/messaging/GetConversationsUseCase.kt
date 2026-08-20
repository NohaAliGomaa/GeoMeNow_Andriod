package com.noha.geomenow.domain.usecase.messaging

import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.repository.MessagingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class GetConversationsParams(
    val cursor: String? = null,
    val query: String? = null,
    val inbox: String? = null
)

class GetConversationsUseCase @Inject constructor(
    private val messagingRepository: MessagingRepository
) : UseCase<GetConversationsParams, DataResult<PaginatedResponse<Conversation>>> {
    override suspend fun invoke(
        params: GetConversationsParams
    ): DataResult<PaginatedResponse<Conversation>> =
        messagingRepository.getConversations(params.cursor, params.query, params.inbox)
}
