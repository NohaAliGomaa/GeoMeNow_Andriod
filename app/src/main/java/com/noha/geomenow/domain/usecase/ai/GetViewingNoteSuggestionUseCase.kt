package com.noha.geomenow.domain.usecase.ai

import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestion
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestionRequest
import com.noha.geoarlearning.domain.geomenow.repository.AiRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

class GetViewingNoteSuggestionUseCase @Inject constructor(
    private val aiRepository: AiRepository
) : UseCase<ViewingNoteSuggestionRequest, DataResult<ViewingNoteSuggestion>> {
    override suspend fun invoke(
        params: ViewingNoteSuggestionRequest
    ): DataResult<ViewingNoteSuggestion> =
        aiRepository.getViewingNoteSuggestion(params)
}
