package com.noha.geomenow.presentation.schedule

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestion
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestionRequest
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.viewing.CreateAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.DayAvailabilityStatus
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingTimeSlot
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingType
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.ai.GetViewingNoteSuggestionUseCase
import com.noha.geomenow.domain.usecase.property.GetPropertyDetailParams
import com.noha.geomenow.domain.usecase.property.GetPropertyDetailUseCase
import com.noha.geomenow.domain.usecase.viewing.CreateViewingUseCase
import com.noha.geomenow.domain.usecase.viewing.GetViewingAvailabilityParams
import com.noha.geomenow.domain.usecase.viewing.GetViewingAvailabilityUseCase
import com.noha.geomenow.navigation.GeoMeNowRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class ScheduleUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val propertyId: String = "",
    val property: Property? = null,
    val availability: ViewingAvailability? = null,
    val visibleMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate? = null,
    val selectedSlotStart: String? = null,
    val durationMinutes: Int = 45,
    val viewingType: ViewingType = ViewingType.IN_PERSON,
    val note: String = "",
    val aiSuggestion: ViewingNoteSuggestion? = null,
    val createdViewingId: String? = null,
    val errorMessage: String? = null,
    val submitError: String? = null
) {
    val agent: Agent? get() = availability?.agent ?: property?.agent
    val durations: List<Int>
        get() = availability?.durationsMinutes?.takeIf { it.isNotEmpty() } ?: listOf(30, 45, 60)

    val slotsForSelectedDate: List<ViewingTimeSlot>
        get() {
            val date = selectedDate ?: return emptyList()
            val key = date.toString()
            return availability?.days?.firstOrNull { it.date == key }?.slots.orEmpty()
        }

    val canContinueStep1: Boolean
        get() = selectedDate != null && !selectedSlotStart.isNullOrBlank()

    val selectedSlotSummary: String?
        get() {
            val start = selectedSlotStart ?: return null
            return runCatching {
                val odt = OffsetDateTime.parse(start)
                val datePart = odt.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
                val timePart = odt.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
                "$datePart · $timePart · $durationMinutes min"
            }.getOrNull()
        }
}

@HiltViewModel
class ScheduleViewingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPropertyDetail: GetPropertyDetailUseCase,
    private val getViewingAvailability: GetViewingAvailabilityUseCase,
    private val getViewingNoteSuggestion: GetViewingNoteSuggestionUseCase,
    private val createViewing: CreateViewingUseCase
) : ViewModel() {

    private val propertyId: String =
        checkNotNull(savedStateHandle[GeoMeNowRoutes.Args.PROPERTY_ID])

    private val _uiState = MutableStateFlow(ScheduleUiState(propertyId = propertyId))
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val propertyDeferred = async {
                getPropertyDetail(GetPropertyDetailParams(propertyId = propertyId))
            }
            val availabilityDeferred = async {
                getViewingAvailability(GetViewingAvailabilityParams(propertyId = propertyId))
            }
            val suggestionDeferred = async {
                getViewingNoteSuggestion(ViewingNoteSuggestionRequest(propertyId = propertyId))
            }

            val propertyResult = propertyDeferred.await()
            val availabilityResult = availabilityDeferred.await()
            val suggestionResult = suggestionDeferred.await()

            val property = (propertyResult as? DataResult.Success)?.data
            val availability = (availabilityResult as? DataResult.Success)?.data
            val suggestion = (suggestionResult as? DataResult.Success)?.data

            val firstAvailable = availability?.days
                ?.firstOrNull { it.status == DayAvailabilityStatus.AVAILABLE }
                ?.date
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

            // The calendar always opens on the device's current month.
            // Mock availability is shifted forward when its fixture is stale.
            val today = LocalDate.now()
            val month = YearMonth.from(today)
            val defaultDuration = availability?.durationsMinutes
                ?.firstOrNull { it == 45 }
                ?: availability?.durationsMinutes?.firstOrNull()
                ?: 45

            val error = when {
                propertyResult is DataResult.Error -> propertyResult.error.userMessage
                availabilityResult is DataResult.Error -> availabilityResult.error.userMessage
                property == null -> null
                else -> null
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    property = property,
                    availability = availability,
                    visibleMonth = month,
                    selectedDate = firstAvailable?.takeIf { !it.isBefore(today) },
                    durationMinutes = defaultDuration,
                    aiSuggestion = suggestion,
                    errorMessage = error
                )
            }
        }
    }

    fun onMonthChange(delta: Long) {
        _uiState.update { it.copy(visibleMonth = it.visibleMonth.plusMonths(delta)) }
    }

    fun onDateSelected(date: LocalDate) {
        val day = _uiState.value.availability?.days?.firstOrNull { it.date == date.toString() }
        if (day == null || day.status == DayAvailabilityStatus.UNAVAILABLE) return
        _uiState.update {
            it.copy(
                selectedDate = date,
                selectedSlotStart = null
            )
        }
    }

    fun onSlotSelected(slotStart: String) {
        _uiState.update { it.copy(selectedSlotStart = slotStart) }
    }

    fun onDurationSelected(minutes: Int) {
        _uiState.update { it.copy(durationMinutes = minutes) }
    }

    fun onViewingTypeSelected(type: ViewingType) {
        _uiState.update { it.copy(viewingType = type) }
    }

    fun onNoteChange(value: String) {
        _uiState.update { it.copy(note = value.take(NOTE_MAX)) }
    }

    fun onQuickAddChip(label: String) {
        _uiState.update { state ->
            val addition = if (state.note.isBlank()) label else ", $label"
            val next = (state.note + addition).take(NOTE_MAX)
            state.copy(note = next)
        }
    }

    fun onAddAiSuggestionToNote() {
        val suggestion = _uiState.value.aiSuggestion?.suggestionText ?: return
        _uiState.update { state ->
            val next = if (state.note.isBlank()) suggestion else "${state.note}\n$suggestion"
            state.copy(note = next.take(NOTE_MAX))
        }
    }

    fun confirmViewing(onSuccess: (viewingId: String) -> Unit) {
        val state = _uiState.value
        val slotStart = state.selectedSlotStart ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitError = null) }
            val result = createViewing(
                CreateAppointmentRequest(
                    propertyId = state.propertyId,
                    slotStart = slotStart,
                    durationMinutes = state.durationMinutes,
                    type = state.viewingType,
                    note = state.note.takeIf { it.isNotBlank() },
                    agentId = state.agent?.id
                )
            )
            when (result) {
                is DataResult.Success -> {
                    val id = result.data.id
                    _uiState.update {
                        it.copy(isSubmitting = false, createdViewingId = id)
                    }
                    onSuccess(id)
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitError = result.error.userMessage
                        )
                    }
                }
            }
        }
    }

    companion object {
        const val NOTE_MAX = 300
    }
}
