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
