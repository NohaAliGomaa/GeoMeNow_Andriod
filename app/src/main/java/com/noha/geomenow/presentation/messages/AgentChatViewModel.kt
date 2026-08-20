package com.noha.geomenow.presentation.messages

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.CreateConversationRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.MarkReadRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageSender
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageType
import com.noha.geoarlearning.domain.geomenow.model.messaging.SendMessageRequest
import com.noha.geoarlearning.domain.geomenow.repository.MessagingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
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
    val sending: Boolean = false,
    val uploading: Boolean = false,
    val uploadProgress: Float? = null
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
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            val resolvedId = resolveConversationId(id)
            if (resolvedId == null) {
                _uiState.update {
                    it.copy(loading = false, error = "Unable to start conversation.")
                }
                return@launch
            }
            conversationId = resolvedId
            when (val conversationResult = repository.getConversation(resolvedId)) {
                is DataResult.Error -> {
                    val msg = conversationResult.error.userMessage
                    val isAuth = msg?.contains("Unauthenticated", ignoreCase = true) == true ||
                        msg?.contains("401") == true
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = if (isAuth) "Sign in to chat with agents." else msg
                        )
                    }
                }
                is DataResult.Success -> {
                    runCatching {
                        repository.markRead(
                            resolvedId,
                            MarkReadRequest(upToMessageId = conversationResult.data.lastMessage?.sentAt.orEmpty())
                        )
                    }
                    when (val messagesResult = repository.getMessages(resolvedId)) {
                        is DataResult.Error -> {
                            _uiState.update {
                                it.copy(
                                    loading = false,
                                    conversation = conversationResult.data,
                                    messages = emptyList(),
                                    error = messagesResult.error.userMessage
                                )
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
                        id = if (_uiState.value.messages.any { it.id == result.data.id }) {
                            clientId
                        } else {
                            result.data.id
                        },
                        clientMessageId = clientId,
                        text = result.data.text ?: clean,
                        sender = MessageSender.USER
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

    fun uploadAttachment(fileName: String, bytes: ByteArray, mimeType: String?) {
        if (conversationId.isBlank() || _uiState.value.uploading) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(uploading = true, uploadProgress = 0f, error = null)
            }
            when (
                val upload = repository.uploadAttachment(
                    conversationId = conversationId,
                    fileName = fileName,
                    bytes = bytes,
                    mimeType = mimeType
                )
            ) {
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            uploading = false,
                            uploadProgress = null,
                            error = upload.error.userMessage
                        )
                    }
                }
                is DataResult.Success -> {
                    _uiState.update { it.copy(uploadProgress = 0.7f) }
                    appendAttachmentMessage(upload.data)
                    // Some backends only store the file; send a follow-up text so the
                    // thread still shows activity when the upload response is not a message.
                    if (_uiState.value.messages.none { it.attachment?.id == upload.data.id }) {
                        repository.sendMessage(
                            conversationId,
                            SendMessageRequest(
                                type = MessageType.FILE,
                                text = upload.data.name,
                                attachmentId = upload.data.id
                            )
                        )
                    }
                    _uiState.update {
                        it.copy(uploading = false, uploadProgress = null)
                    }
                }
            }
        }
    }

    fun retry() {
        if (conversationId.isNotBlank()) {
            load(conversationId)
        }
    }

    private suspend fun resolveConversationId(rawId: String): String? {
        return when {
            rawId.startsWith("property:") -> {
                val propertyId = rawId.removePrefix("property:")
                when (
                    val created = repository.createConversation(
                        CreateConversationRequest(propertyId = propertyId)
                    )
                ) {
                    is DataResult.Success -> created.data.id
                    is DataResult.Error -> {
                        // Reuse an existing thread for the same property when create fails.
                        val existing = (repository.getConversations() as? DataResult.Success)
                            ?.data
                            ?.items
                            ?.firstOrNull { it.property.id == propertyId }
                        existing?.id
                    }
                }
            }
            rawId.startsWith("agent:") -> {
                val agentId = rawId.removePrefix("agent:")
                val existing = (repository.getConversations() as? DataResult.Success)
                    ?.data
                    ?.items
                    ?.firstOrNull { it.agent.id == agentId }
                existing?.id
            }
            else -> rawId
        }
    }

    private fun appendAttachmentMessage(attachment: MessageAttachment) {
        val local = Message(
            id = "att_${System.currentTimeMillis()}",
            conversationId = conversationId,
            sender = MessageSender.USER,
            type = MessageType.FILE,
            text = attachment.name,
            attachment = attachment,
            createdAt = Instant.now().toString()
        )
        _uiState.update {
            it.copy(messages = it.messages + local)
        }
    }
}
