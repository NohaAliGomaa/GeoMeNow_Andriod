package com.noha.geoarlearning.domain.geomenow.model.viewing

import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary

enum class ViewingType {
    IN_PERSON,
    VIRTUAL
}

enum class ViewingStatus {
    REQUESTED,
    PENDING,
    CONFIRMED,
    CANCELLED,
    COMPLETED
}

enum class DayAvailabilityStatus {
    AVAILABLE,
    UNAVAILABLE,
    SELECTED
}

/**
 * Scheduled property viewing / appointment.
 */
data class Appointment(
    val id: String,
    val propertyId: String,
    val property: PropertySummary? = null,
    val slotStart: String,
    val durationMinutes: Int,
    val type: ViewingType,
    val status: ViewingStatus,
    val note: String? = null,
    val agent: Agent? = null,
    val agentNotified: Boolean = false,
    val cancellationPolicy: String? = null
)

data class ViewingTimeSlot(
    val start: String,
    val end: String,
    val available: Boolean,
    /** Baangol `agent_id` for the slot, when the API supplies one. */
    val agentId: String? = null
)

data class ViewingDayAvailability(
    val date: String,
    val status: DayAvailabilityStatus,
    val slots: List<ViewingTimeSlot> = emptyList()
)

data class ViewingAvailability(
    val days: List<ViewingDayAvailability>,
    val durationsMinutes: List<Int> = listOf(30, 45, 60),
    val agent: Agent? = null
)

data class CreateAppointmentRequest(
    val propertyId: String,
    val slotStart: String,
    val durationMinutes: Int,
    val type: ViewingType,
    val note: String? = null,
    val agentId: String? = null
)

data class RescheduleAppointmentRequest(
    val slotStart: String,
    val durationMinutes: Int
)

data class CancelAppointmentRequest(
    val reason: String? = null
)

data class CancelAppointmentResult(
    val status: ViewingStatus
)

/**
 * Upcoming viewing card on Messages Home.
 */
data class UpcomingViewingCard(
    val appointment: Appointment,
    val imageUrl: String? = null,
    val statusLabel: String
)
