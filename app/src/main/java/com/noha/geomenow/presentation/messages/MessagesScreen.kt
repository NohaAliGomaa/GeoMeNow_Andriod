package com.noha.geomenow.presentation.messages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationStatusPill
import com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.designsystem.component.GeoErrorState
import com.noha.geomenow.designsystem.component.GeoLoadingState
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoSearchField
import com.noha.geomenow.designsystem.component.GeoSecondaryButton
import com.noha.geomenow.designsystem.component.GeoStatusChip
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.domain.usecase.messaging.GetConversationsParams
import com.noha.geomenow.domain.usecase.messaging.GetConversationsUseCase
import com.noha.geomenow.domain.usecase.viewing.GetUpcomingViewingsParams
import com.noha.geomenow.domain.usecase.viewing.GetUpcomingViewingsUseCase
import com.noha.geomenow.presentation.common.PropertyImageResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MessagesUiState(
    val loading: Boolean = false,
    val conversations: List<Conversation> = emptyList(),
    val viewings: List<UpcomingViewingCard> = emptyList(),
    val searchQuery: String = "",
    val error: String? = null
) {
    val filteredConversations: List<Conversation>
        get() {
            val query = searchQuery.trim().lowercase(Locale.getDefault())
            if (query.isEmpty()) return conversations
            return conversations.filter { conversation ->
                runCatching {
                    conversation.agent.name.lowercase(Locale.getDefault()).contains(query) ||
                        conversation.property.title.lowercase(Locale.getDefault()).contains(query) ||
                        conversation.lastMessage?.preview.orEmpty()
                            .lowercase(Locale.getDefault())
                            .contains(query)
                }.getOrDefault(false)
            }
        }
    val unreadTotal: Int get() = conversations.sumOf { it.lastMessage?.unreadCount ?: 0 }
}

@HiltViewModel
class MessagesViewModel @Inject constructor(
    private val getConversations: GetConversationsUseCase,
    private val getUpcoming: GetUpcomingViewingsUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(MessagesUiState())
    val uiState: StateFlow<MessagesUiState> = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            runCatching {
                val conv = getConversations(GetConversationsParams())
                val views = getUpcoming(GetUpcomingViewingsParams())
                val conversations = (conv as? DataResult.Success)?.data?.items.orEmpty()
                    .distinctBy { it.id }
                val viewings = (views as? DataResult.Success)?.data.orEmpty()
                    .distinctBy { it.appointment.id }
                val error = (conv as? DataResult.Error)?.error?.userMessage
                _uiState.update {
                    it.copy(
                        loading = false,
                        conversations = conversations,
                        viewings = viewings,
                        error = error
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        loading = false,
                        error = throwable.message ?: "Unable to load messages"
                    )
                }
            }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}

@Composable
fun MessagesRoute(
    onOpenAgentChat: (String) -> Unit,
    onOpenAi: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArHistory: () -> Unit,
    onBookViewing: (String) -> Unit,
    viewModel: MessagesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }
    MessagesScreen(
        state = state,
        onOpenAgentChat = onOpenAgentChat,
        onOpenAi = onOpenAi,
        onOpenExplore = onOpenExplore,
        onOpenSaved = onOpenSaved,
        onOpenArHistory = onOpenArHistory,
        onBookViewing = onBookViewing,
        onRetry = viewModel::load,
        onQueryChange = viewModel::onQueryChange
    )
}

@Composable
fun MessagesScreen(
    state: MessagesUiState,
    onOpenAgentChat: (String) -> Unit,
    onOpenAi: () -> Unit,
    onOpenExplore: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArHistory: () -> Unit,
    onBookViewing: (String) -> Unit,
    onRetry: () -> Unit,
    onQueryChange: (String) -> Unit
) {
    Column(Modifier.fillMaxSize().background(GeoMeNowColors.Neutral100)) {
        MessagesHeader(
            activeCount = state.conversations.size.coerceAtLeast(if (state.loading) 0 else state.conversations.size),
            query = state.searchQuery,
            onQueryChange = onQueryChange
        )
        when {
            state.loading -> GeoLoadingState(message = stringResource(R.string.messages_loading), modifier = Modifier.fillMaxSize())
            state.error != null -> GeoErrorState(message = state.error, onRetry = onRetry, modifier = Modifier.fillMaxSize().padding(16.dp))
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { GeoChatBanner(onOpenAi = onOpenAi) }
                    if (state.conversations.isEmpty()) {
                        item {
                            MessagesEmptyBlock(onOpenAi = onOpenAi, onOpenExplore = onOpenExplore)
                        }
                    } else {
                        item {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(stringResource(R.string.messages_property_conversations), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GeoMeNowColors.Neutral900)
                                if (state.unreadTotal > 0) {
                                    Text(
                                        stringResource(R.string.messages_unread_count, state.unreadTotal),
                                        color = GeoMeNowColors.Teal700,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GeoMeNowColors.Teal50)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        items(state.filteredConversations, key = { it.id }) { conversation ->
                            ConversationRow(conversation) { onOpenAgentChat(conversation.id) }
                        }
                        if (state.viewings.isNotEmpty()) {
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(stringResource(R.string.messages_upcoming_viewings), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                                    Text(stringResource(R.string.messages_see_all), color = GeoMeNowColors.Teal500, fontWeight = FontWeight.Bold)
                                }
                            }
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(state.viewings, key = { it.appointment.id }) { card ->
                                        UpcomingCard(card) {
                                            onBookViewing(card.appointment.propertyId)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { QuickActionsRow(onOpenAi, onOpenSaved, onBookViewing, onOpenArHistory, state) }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun MessagesHeader(activeCount: Int, query: String, onQueryChange: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(GeoMeNowColors.Teal500, GeoMeNowColors.Teal700)))
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Text(stringResource(R.string.messages_title), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(4.dp))
        Text(stringResource(R.string.messages_subtitle, activeCount), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
        Spacer(Modifier.height(14.dp))
        GeoSearchField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.messages_search_hint),
            trailingIcon = GeoIcons.Mic
        )
    }
}

@Composable
private fun GeoChatBanner(onOpenAi: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF3A1A7A), Color(0xFF2D176F))))
            .clickable(onClick = onOpenAi)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(GeoMeNowColors.AiPurple), contentAlignment = Alignment.Center) {
                Icon(GeoIcons.Chat, null, tint = Color.White)
            }
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.messages_ai), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.messages_live),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF2E7D32)).padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Text(stringResource(R.string.messages_ai_subtitle), color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
            }
            Box(Modifier.size(36.dp).clip(CircleShape).background(GeoMeNowColors.Teal500), contentAlignment = Alignment.Center) {
                Icon(GeoIcons.Forward, null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BannerChip(GeoIcons.Explore, stringResource(R.string.messages_ai_trends))
            BannerChip(GeoIcons.Place, stringResource(R.string.messages_ai_neighbourhood))
        }
    }
}

@Composable
private fun BannerChip(icon: ImageVector, label: String) {
    Row(
        Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(14.dp))
        Text(label, color = GeoMeNowColors.Teal700, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
private fun MessagesEmptyBlock(onOpenAi: () -> Unit, onOpenExplore: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.messages_empty), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = GeoMeNowColors.Neutral900)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.messages_empty_body), color = GeoMeNowColors.Neutral500, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 12.dp))
        Image(
            painterResource(R.drawable.messages_empty_art),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(180.dp).padding(vertical = 12.dp),
            contentScale = ContentScale.Fit
        )
        GeoPrimaryButton(text = stringResource(R.string.messages_ask_ai), onClick = onOpenAi, leadingIcon = GeoIcons.Chat)
        Spacer(Modifier.height(8.dp))
        GeoSecondaryButton(text = stringResource(R.string.messages_explore_properties), onClick = onOpenExplore, leadingIcon = GeoIcons.Search)
    }
}

@Composable
private fun QuickActionsRow(
    onOpenAi: () -> Unit,
    onOpenSaved: () -> Unit,
    onBookViewing: (String) -> Unit,
    onOpenArHistory: () -> Unit,
    state: MessagesUiState
) {
    Column {
        Text(stringResource(R.string.messages_quick_actions), fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = GeoMeNowColors.Neutral900)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickTile(GeoIcons.Chat, stringResource(R.string.messages_ask_ai_short), GeoMeNowColors.AiPurple, Modifier.weight(1f), onOpenAi)
            QuickTile(GeoIcons.Favorite, stringResource(R.string.messages_saved), GeoMeNowColors.Teal500, Modifier.weight(1f), onOpenSaved)
            QuickTile(GeoIcons.Calendar, stringResource(R.string.messages_book_viewing), GeoMeNowColors.Teal500, Modifier.weight(1f)) {
                state.conversations.firstOrNull()?.property?.id?.let(onBookViewing)
            }
            QuickTile(GeoIcons.Camera, stringResource(R.string.messages_ar_history), GeoMeNowColors.Teal500, Modifier.weight(1f), onOpenArHistory)
        }
    }
}

@Composable
private fun QuickTile(icon: ImageVector, label: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = GeoMeNowColors.Neutral700)
    }
}

@Composable
private fun ConversationRow(conversation: Conversation, onClick: () -> Unit) {
    val unreadCount = conversation.lastMessage?.unreadCount ?: 0
    val rowDescription = stringResource(R.string.messages_conversation_content_description, conversation.agent.name, conversation.property.title)
    val formattedTime = conversation.lastMessage?.sentAt?.let { formatConversationTime(it) }.orEmpty()
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth().border(1.dp, GeoMeNowColors.Neutral200, RoundedCornerShape(18.dp)).semantics { contentDescription = rowDescription }
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Image(
                painterResource(PropertyImageResolver.drawableResFor(conversation.property.id)),
                contentDescription = null,
                modifier = Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(conversation.property.title, fontWeight = FontWeight.Bold, color = GeoMeNowColors.Neutral900, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (formattedTime.isNotEmpty()) Text(formattedTime, color = GeoMeNowColors.Neutral400, style = GeoMeNowType.Caption)
                }
                Text(
                    listOfNotNull(conversation.property.address, conversation.property.priceLabel).joinToString(" · "),
                    color = GeoMeNowColors.Neutral500,
                    fontSize = 12.sp,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(conversation.agent.name, color = GeoMeNowColors.Neutral700, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.messages_verified_agent), color = GeoMeNowColors.Teal500, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                if (conversation.statusPill != ConversationStatusPill.NONE) {
                    Spacer(Modifier.height(4.dp))
                    ConversationStatusPillChip(conversation.statusPill)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(conversation.lastMessage?.preview.orEmpty(), color = GeoMeNowColors.Neutral600, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (unreadCount > 0) {
                        Box(Modifier.size(20.dp).clip(CircleShape).background(GeoMeNowColors.Teal500), contentAlignment = Alignment.Center) {
                            Text(unreadCount.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UpcomingCard(card: UpcomingViewingCard, onClick: () -> Unit) {
    val title = card.appointment.property?.title ?: card.appointment.propertyId
    Column(
        Modifier
            .width(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        Box {
            Image(
                painterResource(PropertyImageResolver.drawableResFor(card.appointment.propertyId)),
                null,
                Modifier.fillMaxWidth().height(92.dp),
                contentScale = ContentScale.Crop
            )
            Text(
                card.statusLabel,
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (card.statusLabel.contains("Confirm", true)) Color(0xFF2E7D32) else Color(0xFFE65100))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(GeoIcons.Calendar, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(14.dp))
            Text(card.appointment.slotStart.take(16), color = GeoMeNowColors.Neutral600, fontSize = 11.sp, modifier = Modifier.weight(1f).padding(start = 4.dp))
            Text(stringResource(R.string.messages_view), color = GeoMeNowColors.Teal500, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ConversationStatusPillChip(pill: ConversationStatusPill) {
    val (label, tone) = when (pill) {
        ConversationStatusPill.VIEWING_CONFIRMED ->
            stringResource(R.string.messages_status_viewing_confirmed) to GeoChipTone.Success
        ConversationStatusPill.AR_TOUR_READY ->
            stringResource(R.string.messages_status_ar_tour_ready) to GeoChipTone.Ai
        ConversationStatusPill.OFFER_PENDING ->
            stringResource(R.string.messages_status_offer_pending) to GeoChipTone.Warning
        ConversationStatusPill.NONE -> return
    }
    GeoStatusChip(label = label, tone = tone)
}

@Composable
private fun formatConversationTime(iso: String): String {
    val yesterdayLabel = stringResource(R.string.messages_time_yesterday)
    return try {
        val sent = Instant.parse(iso).atZone(ZoneId.systemDefault())
        val now = ZonedDateTime.now(ZoneId.systemDefault())
        val daysBetween = ChronoUnit.DAYS.between(sent.toLocalDate(), now.toLocalDate())
        val locale = Locale.getDefault()
        when {
            daysBetween == 0L -> sent.format(DateTimeFormatter.ofPattern("h:mm a", locale))
            daysBetween == 1L -> yesterdayLabel
            daysBetween < 7L -> sent.format(DateTimeFormatter.ofPattern("EEE", locale))
            sent.year == now.year -> sent.format(DateTimeFormatter.ofPattern("MMM d", locale))
            else -> sent.format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
        }
    } catch (_: Exception) {
        iso.take(10)
    }
}
