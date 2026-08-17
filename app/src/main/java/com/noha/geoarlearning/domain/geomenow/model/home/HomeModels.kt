package com.noha.geoarlearning.domain.geomenow.model.home

import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode

data class HomeGreeting(
    val timeOfDay: String,
    val displayName: String
)

data class HomeArLaunchCard(
    val nearbyCount: Int,
    val radiusMeters: Int,
    val scanReady: Boolean
)

data class HomeAiCard(
    val headline: String,
    val badges: List<String> = emptyList(),
    val cta: String
)

data class PreferenceChip(
    val id: String,
    val label: String,
    val matched: Boolean = false
)

/**
 * Aggregate payload for the Home tab.
 */
data class HomeFeed(
    val greeting: HomeGreeting,
    val gpsActive: Boolean = true,
    val arLaunch: HomeArLaunchCard? = null,
    val aiCard: HomeAiCard? = null,
    val preferenceChips: List<PreferenceChip> = emptyList(),
    val activeMode: TransactionMode = TransactionMode.RENT
)

enum class HistoryEventType {
    VIEW,
    AR_VIEW,
    DETAIL_OPEN
}

data class HistoryEventRequest(
    val propertyId: String,
    val event: HistoryEventType
)

/**
 * Home "Continue Exploring" item is a [PropertySummary] with history fields populated.
 */
typealias ContinueExploringItem = PropertySummary
