package com.noha.geomenow.presentation.messages

import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationPropertyRef
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationStatusPill
import com.noha.geoarlearning.domain.geomenow.model.messaging.CreateConversationRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.LastMessagePreview
import com.noha.geoarlearning.domain.geomenow.model.messaging.MarkReadRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.SendMessageRequest
import com.noha.geoarlearning.domain.geomenow.repository.MessagingRepository
import com.noha.geoarlearning.domain.geomenow.result.DataError
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MessagesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeMessagingRepository
    private lateinit var viewModel: MessagesViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeMessagingRepository()
        viewModel = MessagesViewModel(
            getConversations = com.noha.geomenow.domain.usecase.messaging.GetConversationsUseCase(repository),
            getUpcoming = com.noha.geomenow.domain.usecase.viewing.GetUpcomingViewingsUseCase(FakeViewingRepository()),
            companyInbox = false
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun load_success_mapsConversations() = runTest {
        repository.mode = FakeMessagingRepository.Mode.Success
        viewModel.load()
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.loading)
        assertNull(state.error)
        assertEquals(2, state.conversations.size)
        assertEquals(ConversationStatusPill.VIEWING_CONFIRMED, state.conversations.first().statusPill)
    }

    @Test
    fun load_empty_exposesEmptyList() = runTest {
        repository.mode = FakeMessagingRepository.Mode.Empty
        viewModel.load()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.conversations.isEmpty())
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun load_error_exposesError() = runTest {
        repository.mode = FakeMessagingRepository.Mode.Error
        viewModel.load()
        advanceUntilIdle()
        assertEquals("Failed to load conversations", viewModel.uiState.value.error)
    }

    @Test
    fun search_filtersByAgentAndProperty() = runTest {
        repository.mode = FakeMessagingRepository.Mode.Success
        viewModel.load()
        advanceUntilIdle()
        viewModel.onQueryChange("Lumina")
        assertEquals(1, viewModel.uiState.value.filteredConversations.size)
        assertEquals("c_lumina", viewModel.uiState.value.filteredConversations.first().id)
    }
}

class FakeMessagingRepository : MessagingRepository {
    enum class Mode { Success, Empty, Error }

    var mode: Mode = Mode.Success

    private val sample = listOf(
        Conversation(
            id = "c_lumina",
            property = ConversationPropertyRef(id = "p_lumina_tower", title = "The Lumina Tower"),
            agent = Agent(id = "a_sarah", name = "Sarah Mitchell", verified = true, online = true),
            lastMessage = LastMessagePreview("Viewing confirmed", "2026-08-07T14:58:00Z", unreadCount = 2),
            statusPill = ConversationStatusPill.VIEWING_CONFIRMED
        ),
        Conversation(
            id = "c_riverside",
            property = ConversationPropertyRef(id = "p_riverside_apartment", title = "Riverside Apartment"),
            agent = Agent(id = "a_james", name = "James Hartwell", verified = true, online = true),
            lastMessage = LastMessagePreview("AR tour ready", "2026-08-07T13:40:00Z", unreadCount = 1),
            statusPill = ConversationStatusPill.AR_TOUR_READY
        )
    )

    override suspend fun getConversations(cursor: String?, query: String?, inbox: String?): DataResult<PaginatedResponse<Conversation>> =
        when (mode) {
            Mode.Error -> DataResult.Error(DataError.Unknown("Failed to load conversations"))
            Mode.Empty -> DataResult.Success(PaginatedResponse(emptyList(), PaginationMeta(total = 0)))
            Mode.Success -> DataResult.Success(PaginatedResponse(sample, PaginationMeta(total = sample.size)))
        }

    override suspend fun getConversation(conversationId: String): DataResult<Conversation> =
        sample.find { it.id == conversationId }?.let { DataResult.Success(it) }
            ?: DataResult.Error(DataError.Unknown("Not found"))

    override suspend fun createConversation(request: CreateConversationRequest): DataResult<Conversation> =
        DataResult.Error(DataError.Unknown("n/a"))

    override suspend fun getMessages(conversationId: String, cursor: String?): DataResult<PaginatedResponse<Message>> =
        DataResult.Success(PaginatedResponse(emptyList(), PaginationMeta()))

    override suspend fun sendMessage(conversationId: String, request: SendMessageRequest): DataResult<Message> =
        DataResult.Error(DataError.Unknown("n/a"))

    override suspend fun uploadAttachment(
        conversationId: String,
        fileName: String,
        bytes: ByteArray?,
        mimeType: String?
    ): DataResult<MessageAttachment> =
        DataResult.Error(DataError.Unknown("n/a"))

    override suspend fun markRead(conversationId: String, request: MarkReadRequest): DataResult<Unit> =
        DataResult.Success(Unit)
}

private class FakeViewingRepository : com.noha.geoarlearning.domain.geomenow.repository.ViewingRepository {
    override suspend fun create(request: com.noha.geoarlearning.domain.geomenow.model.viewing.CreateAppointmentRequest) =
        DataResult.Error(DataError.Unknown("n/a"))

    override suspend fun getUpcoming(limit: Int) =
        DataResult.Success(emptyList<com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard>())

    override suspend fun get(viewingId: String) =
        DataResult.Error(DataError.Unknown("n/a"))

    override suspend fun reschedule(
        viewingId: String,
        request: com.noha.geoarlearning.domain.geomenow.model.viewing.RescheduleAppointmentRequest
    ) = DataResult.Error(DataError.Unknown("n/a"))

    override suspend fun cancel(
        viewingId: String,
        request: com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentRequest
    ) = DataResult.Error(DataError.Unknown("n/a"))

    override suspend fun updateStatus(viewingId: String, status: String) =
        DataResult.Error(DataError.Unknown("n/a"))
}
