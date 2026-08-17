package com.noha.geomenow.presentation.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.SendMessageRequest
import com.noha.geoarlearning.domain.geomenow.repository.MessagingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AgentChatUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val conversation: Conversation? = null,
    val messages: List<Message> = emptyList(),
    val sending: Boolean = false
)

@HiltViewModel
class AgentChatViewModel @Inject constructor(
    private val repository: MessagingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AgentChatUiState())
    val uiState: StateFlow<AgentChatUiState> = _uiState.asStateFlow()

    private var conversationId: String = ""

    fun load(id: String) {
        if (id.isBlank()) return
        conversationId = id
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            when (val conversationResult = repository.getConversation(id)) {
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(loading = false, error = conversationResult.error.userMessage)
                    }
                }
                is DataResult.Success -> {
                    when (val messagesResult = repository.getMessages(id)) {
                        is DataResult.Error -> {
                            _uiState.update {
                                it.copy(loading = false, error = messagesResult.error.userMessage)
                            }
                        }
                        is DataResult.Success -> {
                            _uiState.update {
                                it.copy(
                                    loading = false,
                                    conversation = conversationResult.data,
                                    messages = messagesResult.data.items,
                                    error = null
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun send(text: String) {
        val clean = text.trim()
        if (clean.isBlank() || conversationId.isBlank() || _uiState.value.sending) return
        viewModelScope.launch {
            _uiState.update { it.copy(sending = true, error = null) }
            when (val result = repository.sendMessage(conversationId, SendMessageRequest(text = clean))) {
                is DataResult.Success -> {
                    val clientId = "local_${System.currentTimeMillis()}"
                    val sent = result.data.copy(
                        id = if (_uiState.value.messages.any { it.id == result.data.id }) clientId else result.data.id,
                        clientMessageId = clientId,
                        text = result.data.text ?: clean
                    )
                    _uiState.update {
                        it.copy(
                            sending = false,
                            messages = (it.messages + sent).distinctBy { message -> message.id }
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(sending = false, error = result.error.userMessage)
                    }
                }
            }
        }
    }

    fun retry() {
        if (conversationId.isNotBlank()) load(conversationId)
    }
}
