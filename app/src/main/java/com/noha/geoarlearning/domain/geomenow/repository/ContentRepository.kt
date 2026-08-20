package com.noha.geoarlearning.domain.geomenow.repository

import com.noha.geoarlearning.domain.geomenow.model.content.FaqItem
import com.noha.geoarlearning.domain.geomenow.model.content.LegalDocument
import com.noha.geoarlearning.domain.geomenow.model.content.OnboardingContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportHelpContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportPrivacyContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicket
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicketRequest
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface ContentRepository {
    suspend fun getFaqs(): DataResult<List<FaqItem>>
    suspend fun getLegalDocument(doc: String): DataResult<LegalDocument>
    suspend fun getSupportPrivacy(): DataResult<SupportPrivacyContent>
    suspend fun getSupportHelp(): DataResult<SupportHelpContent>
    suspend fun getOnboardingContent(): DataResult<OnboardingContent>
    suspend fun createSupportTicket(request: SupportTicketRequest): DataResult<SupportTicket>
}
