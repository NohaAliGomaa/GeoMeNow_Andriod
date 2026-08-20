package com.noha.geoarlearning.domain.geomenow.model.content

data class FaqItem(
    val id: String,
    val question: String,
    val answer: String,
    val category: String? = null
)

data class LegalDocument(
    val doc: String,
    val title: String,
    val html: String
)

data class OnboardingStepContent(
    val step: Int,
    val title: String,
    val body: String,
    val imageUrl: String? = null
)

data class OnboardingContent(
    val steps: List<OnboardingStepContent>
)

data class SupportTicketRequest(
    val subject: String,
    val body: String,
    val category: String = "general"
)

data class SupportTicket(
    val ticketId: String,
    val avgResponseHint: String? = null
)

data class SupportPrivacyContent(
    val title: String,
    val lastUpdated: String?,
    val sections: List<SupportSection>,
    val contactEmail: String?
)

data class SupportHelpContent(
    val title: String,
    val intro: String?,
    val faqs: List<FaqItem>,
    val contactEmail: String?
)

data class SupportSection(
    val heading: String,
    val body: String
)

/** Raw JSON string from POST /auth/me/data-export. */
data class UserDataExport(
    val json: String
)
