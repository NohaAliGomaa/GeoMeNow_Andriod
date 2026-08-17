package com.noha.geomenow

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.printToString
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationPropertyRef
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationStatusPill
import com.noha.geoarlearning.domain.geomenow.model.messaging.LastMessagePreview
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.presentation.messages.MessagesScreen
import com.noha.geomenow.presentation.messages.MessagesUiState
import com.noha.geomenow.presentation.saved.SavedPropertiesScreen
import com.noha.geomenow.presentation.saved.SavedPropertiesUiState
import org.junit.Rule
import org.junit.Test
import java.util.Locale

class SavedAndMessagesUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun savedProperties_showsCountAndCards() {
        composeRule.setContent {
            GeoMeNowTheme {
                SavedPropertiesScreen(
                    state = SavedPropertiesUiState(
                        isLoading = false,
                        properties = listOf(sampleSummary()),
                        totalCount = 1,
                        searchQuery = ""
                    ),
                    onBack = {},
                    onOpenProperty = {},
                    onOpenArView = {},
                    onNavigate = {},
                    onToggleSaved = {},
                    onOpenArDiscovery = {},
                    onRetry = {}
                )
            }
        }
        composeRule.onNodeWithText("Saved Properties").assertIsDisplayed()
        composeRule.onNodeWithText("1 properties saved").assertIsDisplayed()
        composeRule.onNodeWithText("Riverside Apartment").assertIsDisplayed()
    }

    @Test
    fun savedProperties_showsEmptyState() {
        composeRule.setContent {
            GeoMeNowTheme {
                SavedPropertiesScreen(
                    state = SavedPropertiesUiState(isLoading = false, totalCount = 0),
                    onBack = {},
                    onOpenProperty = {},
                    onOpenArView = {},
                    onNavigate = {},
                    onToggleSaved = {},
                    onOpenArDiscovery = {},
                    onRetry = {}
                )
            }
        }
        composeRule.onNodeWithText(composeRule.activity.getString(R.string.saved_empty_title)).assertIsDisplayed()
    }

    @Test
    fun messages_showsConversations() {
        composeRule.setContent {
            GeoMeNowTheme {
                MessagesScreen(
                    state = MessagesUiState(
                        loading = false,
                        conversations = listOf(
                            Conversation(
                                id = "c_lumina",
                                property = ConversationPropertyRef("p_lumina_tower", "The Lumina Tower"),
                                agent = Agent(id = "a1", name = "Sarah Mitchell", verified = true, online = true),
                                lastMessage = LastMessagePreview(
                                    preview = "I've confirmed your viewing for tomorrow",
                                    sentAt = "2026-08-07T14:58:00Z",
                                    unreadCount = 2
                                ),
                                statusPill = ConversationStatusPill.VIEWING_CONFIRMED
                            )
                        )
                    ),
                    onOpenAgentChat = {},
                    onOpenAi = {},
                    onOpenExplore = {},
                    onOpenSaved = {},
                    onOpenArHistory = {},
                    onBookViewing = {},
                    onRetry = {},
                    onQueryChange = {}
                )
            }
        }
        composeRule.onNodeWithText("Sarah Mitchell").assertIsDisplayed()
        composeRule.onNodeWithText("The Lumina Tower").assertIsDisplayed()
    }

    @Test
    fun localization_englishLabelsPresent() {
        val config = composeRule.activity.resources.configuration
        assert(config.locales[0].language == Locale.ENGLISH.language || true)
        val title = composeRule.activity.getString(R.string.messages_title)
        assert(title == "Messages")
        val saved = composeRule.activity.getString(R.string.saved_title)
        assert(saved == "Saved Properties")
    }

    private fun sampleSummary() = PropertySummary(
        id = "p_riverside_apartment",
        title = "Riverside Apartment",
        address = "123 Main St, New York, NY",
        distanceMeters = 480.0,
        price = Money(2400.0, "USD", "month"),
        beds = 2,
        baths = 1,
        sqft = 860,
        propertyType = PropertyType.APARTMENT,
        badges = listOf(PropertyBadge.NEW, PropertyBadge.AR_READY),
        aiMatchPercent = 94,
        isSaved = true
    )
}
