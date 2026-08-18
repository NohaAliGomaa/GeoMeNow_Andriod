package com.noha.geomenow.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.viewing.DayAvailabilityStatus
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingDayAvailability
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingTimeSlot
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import java.text.DateFormatSymbols
import java.time.LocalDate
import java.time.YearMonth
import java.util.Calendar
import java.util.Locale

@Composable
fun ScheduleStep1Route(
    viewModel: ScheduleViewingViewModel,
    onContinue: () -> Unit,
    onCancel: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ScheduleStep1Screen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::load,
        onMonthChange = viewModel::onMonthChange,
        onDateSelected = viewModel::onDateSelected,
        onSlotSelected = viewModel::onSlotSelected,
        onDurationSelected = viewModel::onDurationSelected,
        onContinue = onContinue,
        onCancel = onCancel
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleStep1Screen(
    state: ScheduleUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMonthChange: (Long) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onSlotSelected: (String) -> Unit,
    onDurationSelected: (Int) -> Unit,
    onContinue: () -> Unit,
    onCancel: () -> Unit
) {
    val property = state.property

    if (state.isLoading && property == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(GeoMeNowColors.Neutral100)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            ScheduleTopBar(
                title = stringResource(R.string.schedule_title),
                subtitle = stringResource(R.string.schedule_loading),
                onBack = onBack
            )
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = GeoMeNowColors.Teal500)
            }
        }
        return
    }

    if (property == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(GeoMeNowColors.Neutral100)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(GeoMeNowSpacing.Sp6),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = state.errorMessage
                    ?: stringResource(R.string.schedule_error_generic),
                style = GeoMeNowType.Body,
                color = GeoMeNowColors.Neutral700,
                textAlign = TextAlign.Center
            )
            TextButton(onClick = onRetry) {
                Text(stringResource(R.string.schedule_retry))
            }
        }
        return
    }

    val subtitle = property.title + " · " + property.address.substringBefore(",")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoMeNowColors.Neutral100)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScheduleTopBar(
            title = stringResource(R.string.schedule_title),
            subtitle = subtitle,
            onBack = onBack
        )
        ScheduleStepProgress(
            step = 1,
            stepLabel = stringResource(R.string.schedule_step1_label)
        )

        GeoPullToRefresh(
            isRefreshing = state.isLoading,
            onRefresh = onRetry,
            modifier = Modifier.weight(1f)
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = GeoMeNowSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
        ) {
            ScheduleSectionCard {
                SchedulePropertyCard(
                    property = property,
                    imageRes = schedulePropertyImage(property.id)
                )
            }
            ScheduleSectionCard {
                ScheduleSectionHeader(
                    icon = GeoIcons.Calendar,
                    title = stringResource(R.string.schedule_choose_date),
                    subtitle = stringResource(R.string.schedule_choose_date_subtitle)
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                AvailabilityCalendar(
                    month = state.visibleMonth,
                    availability = state.availability,
                    selectedDate = state.selectedDate,
                    onMonthChange = onMonthChange,
                    onDateSelected = onDateSelected
                )
            }
            ScheduleSectionCard {
                ScheduleSectionHeader(
                    icon = GeoIcons.Clock,
                    title = stringResource(R.string.schedule_available_times),
                    subtitle = if (state.selectedDate == null) {
                        stringResource(R.string.schedule_select_date_first)
                    } else {
                        stringResource(R.string.schedule_pick_a_time)
                    }
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                if (state.selectedDate == null) {
                    Text(
                        text = stringResource(R.string.schedule_pick_date_empty),
                        style = GeoMeNowType.Body,
                        color = GeoMeNowColors.Neutral500
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
                        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
                    ) {
                        state.slotsForSelectedDate.forEach { slot ->
                            TimeSlotChip(
                                slot = slot,
                                selected = state.selectedSlotStart == slot.start,
                                onClick = { if (slot.available) onSlotSelected(slot.start) }
                            )
                        }
                    }
                }
            }
            ScheduleSectionCard {
                ScheduleSectionHeader(
                    icon = GeoIcons.Hourglass,
                    title = stringResource(R.string.schedule_duration),
                    subtitle = stringResource(R.string.schedule_duration_subtitle)
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
                    state.durations.forEach { minutes ->
                        val selected = state.durationMinutes == minutes
                        Surface(
                            onClick = { onDurationSelected(minutes) },
                            shape = GeoMeNowShapes.Pill,
                            color = if (selected) {
                                GeoMeNowColors.Teal500
                            } else {
                                GeoMeNowColors.Neutral100
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = stringResource(R.string.schedule_duration_min, minutes),
                                style = GeoMeNowType.Label,
                                color = if (selected) {
                                    GeoMeNowColors.White
                                } else {
                                    GeoMeNowColors.Neutral700
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
                Text(
                    text = durationHint(state.durationMinutes),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Neutral600
                )
            }
            AgentGreetingCard(agent = state.agent)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = GeoIcons.Shield,
                    contentDescription = null,
                    tint = GeoMeNowColors.Teal500,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.schedule_cancellation_short),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Neutral600
                )
            }
            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
        }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(GeoMeNowColors.Neutral100)
                .padding(horizontal = GeoMeNowSpacing.ScreenHorizontal)
                .padding(bottom = GeoMeNowSpacing.Sp4, top = GeoMeNowSpacing.Sp2),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
        ) {
            SelectedSlotSummaryBar(
                label = stringResource(R.string.schedule_selected_slot),
                summary = state.selectedSlotSummary
                    ?: stringResource(R.string.schedule_no_slot_selected)
            )
            GeoPrimaryButton(
                text = stringResource(R.string.schedule_continue),
                onClick = onContinue,
                enabled = state.canContinueStep1,
                leadingIcon = GeoIcons.Calendar,
                trailingIcon = GeoIcons.Forward
            )
            ScheduleGhostLink(
                text = stringResource(R.string.schedule_cancel_viewing),
                onClick = onCancel,
                leadingIcon = GeoIcons.Close,
                color = GeoMeNowColors.Neutral600
            )
        }
    }
}

@Composable
private fun AgentGreetingCard(agent: Agent?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.PropertyCard,
        color = GeoMeNowColors.Teal50
    ) {
        Column(modifier = Modifier.padding(GeoMeNowSpacing.Sp4)) {
            ScheduleSectionHeader(
                icon = GeoIcons.Person,
                title = stringResource(R.string.schedule_agent_greet_title),
                subtitle = stringResource(R.string.schedule_agent_greet_body)
            )
            if (agent != null) {
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AgentAvatar(agent = agent)
                    Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
                    Column {
                        Text(
                            text = agent.name,
                            style = GeoMeNowType.BodyEmphasized,
                            color = GeoMeNowColors.Neutral900
                        )
                        Text(
                            text = agent.title
                                ?: stringResource(R.string.schedule_agent_default_title),
                            style = GeoMeNowType.Caption,
                            color = GeoMeNowColors.Neutral600
                        )
                        agent.rating?.let { rating ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = GeoIcons.Star,
                                    contentDescription = null,
                                    tint = GeoMeNowColors.Warning,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "%.1f".format(rating),
                                    style = GeoMeNowType.Caption,
                                    color = GeoMeNowColors.Neutral700
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailabilityCalendar(
    month: YearMonth,
    availability: ViewingAvailability?,
    selectedDate: LocalDate?,
    onMonthChange: (Long) -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    val availabilityByDate = availability?.days?.associateBy { it.date }.orEmpty()
    val firstOfMonth = month.atDay(1)
    val daysInMonth = month.lengthOfMonth()
    val startOffset = (firstOfMonth.dayOfWeek.value % 7) // Sunday-first: Sun=0

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { onMonthChange(-1) }) {
                Icon(GeoIcons.ChevronLeft, contentDescription = null, tint = GeoMeNowColors.Teal500)
            }
            Text(
                text = ScheduleFormatters.formatMonthYear(month.year, month.monthValue),
                style = GeoMeNowType.HeadingS,
                color = GeoMeNowColors.Neutral900
            )
            TextButton(onClick = { onMonthChange(1) }) {
                Icon(GeoIcons.Forward, contentDescription = null, tint = GeoMeNowColors.Teal500)
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdayHeaders().forEach { day ->
                Text(
                    text = day,
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Neutral500,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
        val cells = buildList {
            repeat(startOffset) { add(null as LocalDate?) }
            for (day in 1..daysInMonth) add(month.atDay(day))
            while (size % 7 != 0) add(null)
        }
        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (date != null) {
                            val dayInfo = availabilityByDate[date.toString()]
                            val available =
                                dayInfo?.status == DayAvailabilityStatus.AVAILABLE
                            val selected = selectedDate == date
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) GeoMeNowColors.Teal500 else Color.Transparent
                                    )
                                    .clickable(enabled = available) { onDateSelected(date) },
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = date.dayOfMonth.toString(),
                                    style = GeoMeNowType.Body,
                                    color = when {
                                        selected -> GeoMeNowColors.White
                                        available -> GeoMeNowColors.Neutral900
                                        else -> GeoMeNowColors.Neutral400
                                    }
                                )
                                if (!selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    available -> GeoMeNowColors.Teal500
                                                    dayInfo != null -> GeoMeNowColors.Neutral300
                                                    else -> Color.Transparent
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
        ) {
            LegendDot(GeoMeNowColors.Teal500, stringResource(R.string.schedule_legend_available))
            LegendDot(GeoMeNowColors.Neutral300, stringResource(R.string.schedule_legend_unavailable))
            LegendDot(GeoMeNowColors.Teal500, stringResource(R.string.schedule_legend_selected), filled = true)
        }
    }
}

@Composable
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String, filled: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(if (filled) 12.dp else 8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = GeoMeNowType.Caption, color = GeoMeNowColors.Neutral600)
    }
}

@Composable
private fun TimeSlotChip(
    slot: ViewingTimeSlot,
    selected: Boolean,
    onClick: () -> Unit
) {
    val enabled = slot.available
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = GeoMeNowShapes.Pill,
        color = when {
            selected -> GeoMeNowColors.Teal500
            !enabled -> GeoMeNowColors.Neutral100
            else -> GeoMeNowColors.White
        },
        border = if (!selected && enabled) {
            androidx.compose.foundation.BorderStroke(1.dp, GeoMeNowColors.OutlineSubtle)
        } else null
    ) {
        Text(
            text = ScheduleFormatters.formatSlotTime(slot.start),
            style = GeoMeNowType.Label,
            color = when {
                selected -> GeoMeNowColors.White
                !enabled -> GeoMeNowColors.Neutral400
                else -> GeoMeNowColors.Neutral800
            },
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

private fun weekdayHeaders(): List<String> {
    val symbols = DateFormatSymbols.getInstance(Locale.getDefault())
    val names = symbols.shortWeekdays
    return listOf(
        Calendar.SUNDAY,
        Calendar.MONDAY,
        Calendar.TUESDAY,
        Calendar.WEDNESDAY,
        Calendar.THURSDAY,
        Calendar.FRIDAY,
        Calendar.SATURDAY
    ).map { day ->
        names.getOrNull(day).orEmpty().ifBlank { "?" }.take(1).uppercase(Locale.getDefault())
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1200)
@Composable
private fun ScheduleStep1Preview() {
    GeoMeNowTheme {
        ScheduleStep1Screen(
            state = previewScheduleState(),
            onBack = {},
            onRetry = {},
            onMonthChange = {},
            onDateSelected = {},
            onSlotSelected = {},
            onDurationSelected = {},
            onContinue = {},
            onCancel = {}
        )
    }
}

internal fun previewScheduleState() = ScheduleUiState(
    propertyId = "p_marina_tower",
    property = Property(
        id = "p_marina_tower",
        title = "Marina Tower",
        address = "450 Harbor Blvd, Dubai Marina",
        location = GeoLocation(25.0805, 55.1403),
        price = Money(2_850_000.0, "AED"),
        beds = 3,
        baths = 4,
        sqft = 1842,
        verified = true,
        arReady = true
    ),
    availability = ViewingAvailability(
        days = listOf(
            ViewingDayAvailability(
                date = "2026-07-22",
                status = DayAvailabilityStatus.AVAILABLE,
                slots = listOf(
                    ViewingTimeSlot(
                        start = "2026-07-22T10:00:00+04:00",
                        end = "2026-07-22T10:45:00+04:00",
                        available = true
                    )
                )
            )
        ),
        durationsMinutes = listOf(30, 45, 60),
        agent = Agent(
            id = "a_james",
            name = "James Hartwell",
            title = "Senior Listing Agent",
            rating = 4.9f,
            verified = true
        )
    ),
    visibleMonth = YearMonth.of(2026, 7),
    selectedDate = LocalDate.of(2026, 7, 22),
    selectedSlotStart = "2026-07-22T10:00:00+04:00",
    durationMinutes = 45
)
