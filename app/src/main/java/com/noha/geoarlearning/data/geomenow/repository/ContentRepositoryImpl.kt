package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.content.FaqItem
import com.noha.geoarlearning.domain.geomenow.model.content.LegalDocument
import com.noha.geoarlearning.domain.geomenow.model.content.OnboardingContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportHelpContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportPrivacyContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicket
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicketRequest
import com.noha.geoarlearning.domain.geomenow.repository.ContentRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class ContentRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : ContentRepository {
    override suspend fun getFaqs(): DataResult<List<FaqItem>> =
        DataResultMapper.safeCall { dataSource.getFaqs() }

    override suspend fun getLegalDocument(doc: String): DataResult<LegalDocument> =
        DataResultMapper.safeCall { dataSource.getLegalDocument(doc) }

    override suspend fun getSupportPrivacy(): DataResult<SupportPrivacyContent> =
        DataResultMapper.safeCall { dataSource.getSupportPrivacy() }

    override suspend fun getSupportHelp(): DataResult<SupportHelpContent> =
        DataResultMapper.safeCall { dataSource.getSupportHelp() }

    override suspend fun getOnboardingContent(): DataResult<OnboardingContent> =
        DataResultMapper.safeCall { dataSource.getOnboardingContent() }

    override suspend fun createSupportTicket(request: SupportTicketRequest): DataResult<SupportTicket> =
        DataResultMapper.safeCall { dataSource.createSupportTicket(request) }
}
