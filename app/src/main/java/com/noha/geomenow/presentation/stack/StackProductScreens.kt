package com.noha.geomenow.presentation.stack

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.component.formatPriceLabel
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.presentation.common.PropertyPhoto
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.ai.CreateGeoChatSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatMessage
import com.noha.geoarlearning.domain.geomenow.model.ai.SendGeoChatMessageRequest
import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.repository.AiRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesParams
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import com.noha.geomenow.data.session.GeoMeNowSession
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val repository: AiRepository,
    @ApplicationContext context: Context
) : ViewModel() {
    private val session = GeoMeNowSession(context)

    private val _messages = MutableStateFlow<List<GeoChatMessage>>(emptyList())
    val messages: StateFlow<List<GeoChatMessage>> = _messages.asStateFlow()
    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()
    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    private var sessionId: String? = null

    fun load() {
        if (sessionId != null) return
        viewModelScope.launch {
            _error.value = null
            val lat = session.locationLatitude
            val lng = session.locationLongitude
            if (lat == null || lng == null) {
                _error.value = "Current location is unavailable."
                return@launch
            }
            when (val created = repository.createSession(CreateGeoChatSessionRequest(GeoLocation(lat, lng)))) {
                is DataResult.Success -> {
                    sessionId = created.data.sessionId
                    when (val r = repository.getMessages(created.data.sessionId)) {
                        is DataResult.Success -> {
                            _messages.value = r.data.items
                            _suggestions.value = extractSuggestions(r.data.items)
                        }
                        is DataResult.Error -> _error.value = r.error.userMessage
                    }
                }
                is DataResult.Error -> _error.value = created.error.userMessage
            }
        }
    }

    fun send(text: String) {
        val clean = text.trim()
        val id = sessionId ?: return
        if (clean.isBlank() || _isSending.value) return
        viewModelScope.launch {
            _isSending.value = true
            _error.value = null
            try {
                when (val r = repository.sendMessage(id, SendGeoChatMessageRequest(clean))) {
                    is DataResult.Success -> {
                        when (val m = repository.getMessages(id)) {
                            is DataResult.Success -> {
                                _messages.value = m.data.items
                                _suggestions.value = extractSuggestions(m.data.items)
                            }
                            is DataResult.Error -> _error.value = m.error.userMessage
                        }
                    }
                    is DataResult.Error -> _error.value = r.error.userMessage
                }
            } finally {
                _isSending.value = false
            }
        }
    }

    fun retry() {
        sessionId = null
        _messages.value = emptyList()
        _suggestions.value = emptyList()
        _error.value = null
        load()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val id = sessionId
                if (id == null) {
                    load()
                    return@launch
                }
                when (val m = repository.getMessages(id)) {
                    is DataResult.Success -> {
                        _messages.value = m.data.items
                        _suggestions.value = extractSuggestions(m.data.items)
                        _error.value = null
                    }
                    is DataResult.Error -> _error.value = m.error.userMessage
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private fun extractSuggestions(messages: List<GeoChatMessage>): List<String> =
        messages.asReversed()
            .firstOrNull { it.sender.equals("assistant", true) }
            ?.links
            ?.filter { it.type == "suggestion" }
            ?.map { it.label }
            .orEmpty()
}

@Composable
fun AiChatRoute(onBack: () -> Unit, onOpenProperty: (String) -> Unit, viewModel: AiChatViewModel = hiltViewModel()) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val isSending by viewModel.isSending.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var text by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.load() }

    Column(Modifier.fillMaxSize().background(GeoMeNowColors.White)) {
        // Figma-style purple header. Keep the title row and analysis status in a
        // real Column so they never overlap on different screen sizes.
        Surface(color = Color(0xFF2D176F), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.ArrowBack, stringResource(R.string.common_back), tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF7B3FE4),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            null,
                            tint = Color.White,
                            modifier = Modifier.padding(11.dp)
                        )
                    }
                    Column(Modifier.padding(start = 10.dp).weight(1f)) {
                        Text(
                            stringResource(R.string.ai_assistant_name),
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            stringResource(R.string.ai_online_premium),
                            color = Color(0xFFBFF7D6),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = .18f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("✦", color = Color(0xFFD8B4FE), fontSize = 22.sp)
                        Text(
                            stringResource(R.string.ai_analyzing),
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            modifier = Modifier.padding(start = 9.dp)
                        )
                        Spacer(Modifier.weight(1f))
                        Surface(shape = CircleShape, color = Color(0xFF82D8E5), modifier = Modifier.size(10.dp)) {}
                    }
                }
            }
        }

        GeoPullToRefresh(
            isRefreshing = isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.weight(1f)
        ) {
        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && !isSending && error == null) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF7B3FE4).copy(alpha = 0.12f),
                            modifier = Modifier.size(80.dp)
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                null,
                                tint = Color(0xFF7B3FE4),
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(stringResource(R.string.ai_intro), color = GeoMeNowColors.Neutral600, fontSize = 14.sp, lineHeight = 22.sp, modifier = Modifier.padding(horizontal = 24.dp))
                    }
                }
            } else if (messages.isNotEmpty()) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f).height(1.dp).background(GeoMeNowColors.Neutral200))
                        Text(stringResource(R.string.ai_today), color = GeoMeNowColors.Neutral400, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                        Box(Modifier.weight(1f).height(1.dp).background(GeoMeNowColors.Neutral200))
                    }
                }
                item {
                    Text(
                        stringResource(R.string.ai_welcome),
                        color = GeoMeNowColors.Neutral500,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            itemsIndexed(messages, key = { _, m -> m.id }) { _, m ->
                val user = m.sender.equals("user", true)
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (user) Alignment.End else Alignment.Start) {
                    if (m.text.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = if (user) GeoMeNowColors.Teal500 else Color(0xFFF4F4F4),
                            modifier = Modifier.fillMaxWidth(if (user) .84f else .86f)
                        ) {
                            Text(
                                m.text,
                                color = if (user) Color.White else GeoMeNowColors.Neutral900,
                                fontSize = 16.sp,
                                lineHeight = 25.sp,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                            )
                        }
                    }
                    if (!user && m.properties.isNotEmpty()) {
                        Column(
                            Modifier.fillMaxWidth(.86f).padding(top = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            m.properties.forEach { property ->
                                PropertyListRow(property = property, onClick = { onOpenProperty(property.id) })
                            }
                        }
                    }
                    if (!user && m.properties.isEmpty() && m.links.any { it.type == "listing" && it.targetId != null }) {
                        Column(Modifier.fillMaxWidth(.86f).padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            m.links.forEach { link ->
                                if (link.type == "listing" && link.targetId != null) {
                                    Button(
                                        onClick = { onOpenProperty(link.targetId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = GeoMeNowColors.Teal50, contentColor = GeoMeNowColors.Teal700),
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text(link.label) }
                                }
                            }
                        }
                    }
                }
            }

            if (isSending) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        Surface(shape = RoundedCornerShape(18.dp), color = GeoMeNowColors.Neutral100) {
                            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = GeoMeNowColors.AiPurple)
                                Text(stringResource(R.string.ai_thinking), color = GeoMeNowColors.Neutral600, modifier = Modifier.padding(start = 10.dp))
                            }
                        }
                    }
                }
            }

            if (error != null) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = Color(0xFFFFF1F1), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(error ?: stringResource(R.string.ai_error), color = Color(0xFF9B1C1C), modifier = Modifier.weight(1f))
                            Button(onClick = viewModel::retry) { Text(stringResource(R.string.ai_retry)) }
                        }
                    }
                }
            }
        }
        }

        val budgetChip = stringResource(R.string.ai_chip_budget)
        val mapChip = stringResource(R.string.ai_chip_map)
        val scheduleChip = stringResource(R.string.ai_chip_schedule)
        val chipLabels = suggestions.ifEmpty { listOf(budgetChip, mapChip, scheduleChip) }
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chipLabels.forEach { label ->
                FilterChip(
                    selected = false,
                    onClick = {
                        text = ""
                        viewModel.send(label)
                    },
                    enabled = !isSending,
                    label = { Text(label, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            GeoIcons.Chat,
                            null,
                            modifier = Modifier.size(16.dp),
                            tint = GeoMeNowColors.Neutral600
                        )
                    }
                )
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.ai_placeholder), fontSize = 15.sp) },
                    shape = RoundedCornerShape(26.dp),
                    singleLine = false,
                    maxLines = 4,
                    enabled = !isSending,
                    leadingIcon = {
                        Icon(GeoIcons.Attach, null, tint = GeoMeNowColors.Neutral400)
                    },
                    trailingIcon = {
                        Icon(GeoIcons.Mic, null, tint = GeoMeNowColors.Neutral400)
                    },
                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GeoMeNowColors.Teal500,
                        unfocusedBorderColor = GeoMeNowColors.Neutral300
                    )
                )
                IconButton(
                    enabled = text.isNotBlank() && !isSending,
                    onClick = {
                        val outgoing = text.trim()
                        if (outgoing.isNotEmpty()) {
                            text = ""
                            viewModel.send(outgoing)
                        }
                    },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(52.dp)
                        .background(GeoMeNowColors.Teal500, RoundedCornerShape(14.dp))
                ) {
                    Icon(
                        GeoIcons.Send,
                        stringResource(R.string.ai_send_content_description),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                stringResource(R.string.ai_disclaimer),
                color = GeoMeNowColors.Neutral400,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }
    }
}


@Composable fun TopBar(title: String, onBack: () -> Unit, trailing: @Composable (() -> Unit)? = null) { Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null) }; Text(title, color = GeoMeNowColors.Neutral900, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f)); trailing?.invoke() } }
@Composable
private fun PropertyListRow(property: PropertySummary, onClick: () -> Unit) {
    val price = property.priceLabel?.takeIf { it.isNotBlank() } ?: formatPriceLabel(property.price)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = GeoMeNowColors.Neutral100,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            PropertyPhoto(
                property = property,
                contentDescription = property.title,
                modifier = Modifier.size(68.dp).clip(RoundedCornerShape(12.dp))
            )
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(property.title, fontWeight = FontWeight.Bold, color = GeoMeNowColors.Neutral900)
                Text(property.address.orEmpty(), color = GeoMeNowColors.Neutral600, fontSize = 12.sp)
                Text(price, color = GeoMeNowColors.Teal700, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.ChevronRight, null, tint = GeoMeNowColors.Neutral500)
        }
    }
}
