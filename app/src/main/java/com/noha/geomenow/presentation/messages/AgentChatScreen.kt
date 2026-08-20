package com.noha.geomenow.presentation.messages

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationPropertyRef
import com.noha.geoarlearning.domain.geomenow.model.messaging.InChatPropertyCard
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageSender
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageType
import com.noha.geoarlearning.domain.geomenow.model.messaging.ViewingBanner
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geomenow.designsystem.component.GeoButtonSize
import com.noha.geomenow.designsystem.component.GeoErrorState
import com.noha.geomenow.designsystem.component.GeoGhostButton
import com.noha.geomenow.designsystem.component.GeoLoadingState
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.component.GeoSecondaryButton
import com.noha.geomenow.designsystem.component.formatPriceLabel
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.presentation.common.PropertyImageResolver
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

@Composable
fun AgentChatRoute(
    conversationId: String,
    onBack: () -> Unit,
    onSchedule: (propertyId: String) -> Unit,
    onOpenProperty: (propertyId: String) -> Unit,
    onOpenArView: (propertyId: String) -> Unit,
    onNavigate: (propertyId: String) -> Unit,
    viewModel: AgentChatViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val attachLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)
        val name = resolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && index >= 0) cursor.getString(index) else null
        } ?: "attachment"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@rememberLauncherForActivityResult
        viewModel.uploadAttachment(name, bytes, mimeType)
    }

    LaunchedEffect(conversationId) {
        viewModel.load(conversationId)
    }

    AgentChatScreen(
        state = state,
        onBack = onBack,
        onSchedule = onSchedule,
        onOpenProperty = onOpenProperty,
        onOpenArView = onOpenArView,
        onNavigate = onNavigate,
        onSend = viewModel::send,
        onAttach = {
            attachLauncher.launch(
                arrayOf(
                    "image/jpeg",
                    "image/png",
                    "image/webp",
                    "image/gif",
                    "application/pdf"
                )
            )
        },
        onRetry = viewModel::retry
    )
}

@Composable
private fun AgentChatScreen(
    state: AgentChatUiState,
    onBack: () -> Unit,
    onSchedule: (propertyId: String) -> Unit,
    onOpenProperty: (propertyId: String) -> Unit,
    onOpenArView: (propertyId: String) -> Unit,
    onNavigate: (propertyId: String) -> Unit,
    onSend: (String) -> Unit,
    onAttach: () -> Unit,
    onRetry: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val conversation = state.conversation
    val propertyId = conversation?.property?.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoMeNowColors.White)
    ) {
        when {
            state.loading && conversation == null -> {
                AgentChatBackBar(onBack = onBack)
                GeoPullToRefresh(
                    isRefreshing = false,
                    onRefresh = onRetry,
                    modifier = Modifier.weight(1f)
                ) {
                    GeoLoadingState(
                        modifier = Modifier.fillMaxSize(),
                        message = stringResource(R.string.agent_chat_loading)
                    )
                }
            }
            state.error != null && conversation == null -> {
                AgentChatBackBar(onBack = onBack)
                GeoPullToRefresh(
                    isRefreshing = false,
                    onRefresh = onRetry,
                    modifier = Modifier.weight(1f)
                ) {
                    GeoErrorState(
                        message = state.error,
                        onRetry = onRetry,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(GeoMeNowSpacing.Sp5)
                    )
                }
            }
            conversation != null -> {
                AgentChatHeader(
                    conversation = conversation,
                    onBack = onBack,
                    onCall = { /* phone dialer is not wired */ }
                )

                PropertySummaryCard(
                    property = conversation.property,
                    onDetails = { onOpenProperty(conversation.property.id) },
                    onArView = { onOpenArView(conversation.property.id) },
                    onNavigate = { onNavigate(conversation.property.id) }
                )

                conversation.viewingBanner?.let { banner ->
                    ViewingConfirmedBanner(
                        banner = banner,
                        onReschedule = { onSchedule(conversation.property.id) }
                    )
                }

                GeoPullToRefresh(
                    isRefreshing = state.loading,
                    onRefresh = onRetry,
                    modifier = Modifier.weight(1f)
                ) {
                    MessageList(
                        messages = state.messages,
                        modifier = Modifier.fillMaxSize(),
                        onOpenProperty = onOpenProperty,
                        onOpenArView = onOpenArView
                    )
                }

                if (state.error != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GeoMeNowColors.ErrorContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = GeoMeNowSpacing.Sp3)
                    ) {
                        Row(
                            modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.error,
                                color = GeoMeNowColors.OnError,
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp
                            )
                            GeoGhostButton(
                                text = stringResource(R.string.ai_retry),
                                onClick = onRetry
                            )
                        }
                    }
                }

                QuickActionChips(
                    onSchedule = { propertyId?.let(onSchedule) },
                    onLaunchAr = { propertyId?.let(onOpenArView) },
                    onFloorPlan = { /* attachment preview is not wired */ }
                )

                if (state.uploading) {
                    LinearProgressIndicator(
                        progress = { state.uploadProgress ?: 0.3f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                }

                ChatInputBar(
                    text = text,
                    onTextChange = { text = it },
                    sending = state.sending || state.uploading,
                    onAttach = onAttach,
                    onSend = {
                        val outgoing = text.trim()
                        if (outgoing.isNotEmpty()) {
                            text = ""
                            onSend(outgoing)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AgentChatBackBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GeoMeNowColors.Teal700)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(GeoMeNowSpacing.IconButtonLarge)) {
            Icon(
                imageVector = GeoIcons.Back,
                contentDescription = stringResource(R.string.agent_chat_back),
                tint = GeoMeNowColors.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun AgentChatHeader(
    conversation: Conversation,
    onBack: () -> Unit,
    onCall: () -> Unit
) {
    val onlineLabel = stringResource(R.string.agent_chat_online)

    Surface(color = GeoMeNowColors.Teal700, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(GeoMeNowSpacing.IconButtonLarge)) {
                Icon(
                    imageVector = GeoIcons.Back,
                    contentDescription = stringResource(R.string.agent_chat_back),
                    tint = GeoMeNowColors.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box {
                Surface(
                    shape = CircleShape,
                    color = GeoMeNowColors.White,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = GeoIcons.Person,
                        contentDescription = null,
                        tint = GeoMeNowColors.Teal700,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                if (conversation.agent.online) {
                    Surface(
                        shape = CircleShape,
                        color = GeoMeNowColors.Success,
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.BottomEnd)
                    ) {}
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = conversation.agent.name,
                        color = GeoMeNowColors.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (conversation.agent.verified) {
                        Icon(
                            imageVector = GeoIcons.Check,
                            contentDescription = stringResource(R.string.property_details_verified),
                            tint = GeoMeNowColors.White,
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(16.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(
                        R.string.agent_chat_header_subtitle,
                        conversation.property.title,
                        onlineLabel
                    ),
                    color = GeoMeNowColors.White.copy(alpha = 0.78f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onCall, modifier = Modifier.size(GeoMeNowSpacing.IconButtonLarge)) {
                Icon(
                    imageVector = GeoIcons.Phone,
                    contentDescription = stringResource(R.string.agent_chat_call),
                    tint = GeoMeNowColors.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun PropertySummaryCard(
    property: ConversationPropertyRef,
    onDetails: () -> Unit,
    onArView: () -> Unit,
    onNavigate: () -> Unit
) {
    val meta = buildPropertyMeta(property)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GeoMeNowColors.Teal50,
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            val networkUrl = PropertyImageResolver.networkUrlOrNull(property.thumbnailUrl)
            if (networkUrl != null) {
                coil.compose.AsyncImage(
                    model = networkUrl,
                    contentDescription = property.title,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                    fallback = painterResource(PropertyImageResolver.drawableResFor(property.id)),
                    error = painterResource(PropertyImageResolver.drawableResFor(property.id))
                )
            } else {
                Image(
                    painter = painterResource(PropertyImageResolver.drawableResFor(property.id)),
                    contentDescription = property.title,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(
                    text = property.title,
                    color = GeoMeNowColors.Neutral900,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        color = GeoMeNowColors.Neutral600,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    GeoGhostButton(
                        text = stringResource(R.string.agent_chat_details),
                        onClick = onDetails,
                        modifier = Modifier.weight(1f)
                    )
                    GeoGhostButton(
                        text = stringResource(R.string.agent_chat_ar_short),
                        onClick = onArView,
                        modifier = Modifier.weight(1f)
                    )
                    GeoGhostButton(
                        text = stringResource(R.string.property_details_navigate),
                        onClick = onNavigate,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun buildPropertyMeta(property: ConversationPropertyRef): String {
    val address = property.address?.takeIf { it.isNotBlank() }
    val price = property.priceLabel?.takeIf { it.isNotBlank() }
    return when {
        address != null && price != null ->
            stringResource(R.string.agent_chat_property_meta, address, price)
        address != null -> address
        price != null -> price
        else -> ""
    }
}

@Composable
private fun ViewingConfirmedBanner(
    banner: ViewingBanner,
    onReschedule: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFDDF7EB),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = GeoIcons.Success,
                contentDescription = null,
                tint = Color(0xFF078A68),
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = banner.statusLabel,
                color = Color(0xFF078A68),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            )
            if (banner.canReschedule) {
                GeoGhostButton(
                    text = stringResource(R.string.agent_chat_reschedule),
                    onClick = onReschedule
                )
            }
        }
    }
}

@Composable
private fun MessageList(
    messages: List<Message>,
    modifier: Modifier = Modifier,
    onOpenProperty: (String) -> Unit,
    onOpenArView: (String) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(messages, key = { "${it.id}_${it.createdAt}_${it.clientMessageId.orEmpty()}" }) { message ->
            when (message.type) {
                MessageType.TEXT -> TextBubble(message)
                MessageType.PROPERTY_CARD -> PropertyCardBubble(
                    card = message.propertyCard,
                    onOpenProperty = onOpenProperty,
                    onOpenArView = onOpenArView
                )
                MessageType.FILE -> FileBubble(attachment = message.attachment)
                MessageType.BANNER -> BannerBubble(text = message.text.orEmpty())
            }
        }
    }
}

@Composable
private fun TextBubble(message: Message) {
    // USER = "mine" (consumer, corporate, or agent who sent it). AGENT/SYSTEM = other side.
    val isMine = message.sender == MessageSender.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = if (isMine) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral100,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = message.text.orEmpty(),
                color = if (isMine) GeoMeNowColors.White else GeoMeNowColors.Neutral900,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun PropertyCardBubble(
    card: InChatPropertyCard?,
    onOpenProperty: (String) -> Unit,
    onOpenArView: (String) -> Unit
) {
    val property = card?.property ?: return

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = GeoMeNowColors.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Image(
                    painter = painterResource(PropertyImageResolver.drawableResFor(property)),
                    contentDescription = property.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = property.title,
                    color = GeoMeNowColors.Neutral900,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(top = 10.dp)
                )
                PropertyCardSpecs(property)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GeoSecondaryButton(
                        text = stringResource(R.string.agent_chat_details),
                        onClick = { onOpenProperty(property.id) },
                        size = GeoButtonSize.Small,
                        fillMaxWidth = false,
                        modifier = Modifier.weight(1f)
                    )
                    if (card.arReady && card.exploreInArEnabled) {
                        GeoPrimaryButton(
                            text = stringResource(R.string.agent_chat_explore_ar),
                            onClick = { onOpenArView(property.id) },
                            size = GeoButtonSize.Small,
                            leadingIcon = GeoIcons.ArView,
                            fillMaxWidth = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyCardSpecs(property: PropertySummary) {
    val parts = buildList {
        property.address?.takeIf { it.isNotBlank() }?.let { add(it) }
        property.beds?.let { add(stringResource(R.string.property_details_beds, it)) }
        property.baths?.let { add(stringResource(R.string.property_details_baths, it)) }
        property.sqft?.let { add(stringResource(R.string.property_details_sqft, it)) }
    }
    if (parts.isEmpty()) {
        Text(
            text = formatPriceLabel(property.price),
            color = GeoMeNowColors.Teal700,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
    } else {
        Text(
            text = parts.joinToString("  •  "),
            color = GeoMeNowColors.Neutral600,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FileBubble(attachment: MessageAttachment?) {
    val file = attachment ?: return

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = GeoMeNowColors.Neutral100,
            modifier = Modifier.fillMaxWidth(0.82f)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GeoMeNowColors.Teal50,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = GeoIcons.Attach,
                        contentDescription = null,
                        tint = GeoMeNowColors.Teal700,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(
                        text = file.name,
                        color = GeoMeNowColors.Neutral900,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatFileSize(file.sizeBytes),
                        color = GeoMeNowColors.Neutral600,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BannerBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = GeoMeNowShapes.Pill,
            color = GeoMeNowColors.SuccessContainer
        ) {
            Text(
                text = text,
                color = GeoMeNowColors.OnSuccess,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun QuickActionChips(
    onSchedule: () -> Unit,
    onLaunchAr: () -> Unit,
    onFloorPlan: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GeoSecondaryButton(
            text = stringResource(R.string.agent_chat_quick_schedule),
            onClick = onSchedule,
            size = GeoButtonSize.Small,
            fillMaxWidth = false
        )
        GeoSecondaryButton(
            text = stringResource(R.string.agent_chat_quick_launch_ar),
            onClick = onLaunchAr,
            size = GeoButtonSize.Small,
            leadingIcon = GeoIcons.ArView,
            fillMaxWidth = false
        )
        GeoSecondaryButton(
            text = stringResource(R.string.agent_chat_quick_floor_plan),
            onClick = onFloorPlan,
            size = GeoButtonSize.Small,
            fillMaxWidth = false
        )
    }
}

@Composable
private fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    sending: Boolean,
    onAttach: () -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onAttach, enabled = !sending) {
            Icon(
                imageVector = GeoIcons.Attach,
                contentDescription = stringResource(R.string.agent_chat_attach),
                tint = GeoMeNowColors.Neutral500,
                modifier = Modifier.size(22.dp)
            )
        }

        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text(
                    text = stringResource(R.string.agent_chat_placeholder),
                    fontSize = 14.sp
                )
            },
            shape = RoundedCornerShape(24.dp),
            singleLine = true,
            enabled = !sending,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GeoMeNowColors.Teal500,
                unfocusedBorderColor = GeoMeNowColors.Neutral300
            )
        )

        IconButton(onClick = { /* voice input is not wired */ }) {
            Icon(
                imageVector = GeoIcons.Mic,
                contentDescription = stringResource(R.string.agent_chat_mic),
                tint = GeoMeNowColors.Neutral500,
                modifier = Modifier.size(22.dp)
            )
        }

        IconButton(
            enabled = text.isNotBlank() && !sending,
            onClick = onSend,
            modifier = Modifier.size(GeoMeNowSpacing.IconButtonLarge)
        ) {
            if (sending) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = GeoMeNowColors.Teal500
                )
            } else {
                Icon(
                    imageVector = GeoIcons.Send,
                    contentDescription = stringResource(R.string.agent_chat_send),
                    tint = if (text.isNotBlank()) GeoMeNowColors.Teal700 else GeoMeNowColors.Neutral400,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return stringResource(R.string.agent_chat_file_unknown_size)
    val units = arrayOf("B", "KB", "MB", "GB")
    val digitGroups = (log10(bytes.toDouble()) / log10(1024.0)).toInt().coerceIn(0, units.lastIndex)
    val size = bytes / 1024.0.pow(digitGroups.toDouble())
    val formatted = if (digitGroups == 0) {
        bytes.toString()
    } else {
        String.format(Locale.US, "%.1f", size)
    }
    return stringResource(R.string.agent_chat_file_size, "$formatted ${units[digitGroups]}")
}
