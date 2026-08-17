package com.noha.geomenow.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingType
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoStatusChip
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType

@Composable
fun ScheduleStep3Route(
    viewModel: ScheduleViewingViewModel,
    onConfirmed: (viewingId: String) -> Unit,
    onEdit: () -> Unit,
    onChatAgent: (agentId: String) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ScheduleStep3Screen(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onChatAgent = {
            state.agent?.id?.let(onChatAgent)
        },
        onConfirm = { viewModel.confirmViewing(onConfirmed) }
    )
}

@Composable
fun ScheduleStep3Screen(
    state: ScheduleUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onChatAgent: () -> Unit,
    onConfirm: () -> Unit
) {
    val property = state.property
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoMeNowColors.Neutral100)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScheduleTopBar(
            title = stringResource(R.string.schedule_review_title),
            subtitle = property?.let { "${it.title} · ${it.address.substringBefore(",")}" }
                ?: "",
            onBack = onBack
        )
        ScheduleStepProgress(
            step = 3,
            stepLabel = stringResource(R.string.schedule_step3_label)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = GeoMeNowSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
        ) {
            if (property != null) {
                ScheduleSectionCard {
                    ScheduleSectionHeader(
                        icon = GeoIcons.Apartment,
                        title = stringResource(R.string.schedule_property_label)
                    )
                    Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                    SchedulePropertyCard(
                        property = property,
                        imageRes = schedulePropertyImage(property.id),
                        compact = true
                    )
                }
            }

            ScheduleSectionCard {
                ScheduleSectionHeader(
                    icon = GeoIcons.Visibility,
                    title = stringResource(R.string.schedule_viewing_details),
                    trailing = {
                        ScheduleGhostLink(
                            text = stringResource(R.string.schedule_edit),
                            onClick = onEdit,
                            leadingIcon = GeoIcons.Edit
                        )
                    }
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                DetailRow(
                    icon = GeoIcons.Calendar,
                    label = stringResource(R.string.schedule_stat_date),
                    value = state.selectedDate?.let(ScheduleFormatters::formatLongDate)
                        ?: state.selectedSlotStart
                            ?.let(ScheduleFormatters::formatLongDateFromSlot)
                        ?: "—"
                )
                DetailRow(
                    icon = GeoIcons.Clock,
                    label = stringResource(R.string.schedule_stat_time),
                    value = state.selectedSlotStart
                        ?.let(ScheduleFormatters::formatSlotTime)
                        ?: "—",
                    badge = stringResource(R.string.schedule_available_badge),
                    badgeTone = GeoChipTone.Success
                )
                DetailRow(
                    icon = GeoIcons.Hourglass,
                    label = stringResource(R.string.schedule_stat_duration),
                    value = stringResource(
                        R.string.schedule_duration_minutes,
                        state.durationMinutes
                    )
                )
                DetailRow(
                    icon = GeoIcons.Person,
                    label = stringResource(R.string.schedule_viewing_type),
                    value = when (state.viewingType) {
                        ViewingType.IN_PERSON ->
                            stringResource(R.string.schedule_type_in_person)
                        ViewingType.VIRTUAL ->
                            stringResource(R.string.schedule_type_virtual)
                    },
                    badge = if (state.viewingType == ViewingType.IN_PERSON) {
                        stringResource(R.string.schedule_recommended)
                    } else null,
                    badgeTone = GeoChipTone.Teal
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = GeoMeNowSpacing.Sp2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AgentAvatar(agent = state.agent)
                    Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.schedule_assigned_agent),
                            style = GeoMeNowType.Caption,
                            color = GeoMeNowColors.Neutral500
                        )
                        Text(
                            text = state.agent?.name ?: "—",
                            style = GeoMeNowType.BodyEmphasized,
                            color = GeoMeNowColors.Neutral900
                        )
                        state.agent?.rating?.let {
                            Text(
                                text = stringResource(R.string.schedule_agent_rating, it),
                                style = GeoMeNowType.Caption,
                                color = GeoMeNowColors.Neutral600
                            )
                        }
                    }
                    ScheduleGhostLink(
                        text = stringResource(R.string.schedule_chat),
                        onClick = onChatAgent,
                        leadingIcon = GeoIcons.Chat
                    )
                }
                if (state.note.isNotBlank()) {
                    DetailRow(
                        icon = GeoIcons.Chat,
                        label = stringResource(R.string.schedule_note_title),
                        value = "“${state.note}”"
                    )
                }
            }

            ScheduleSectionCard {
                ScheduleSectionHeader(
                    icon = GeoIcons.Info,
                    title = stringResource(R.string.schedule_what_next)
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                NextStep(
                    number = 1,
                    title = stringResource(R.string.schedule_next_1_title),
                    body = stringResource(
                        R.string.schedule_next_1_body,
                        state.agent?.name ?: stringResource(R.string.schedule_your_agent)
                    )
                )
                NextStep(
                    number = 2,
                    title = stringResource(R.string.schedule_next_2_title),
                    body = stringResource(R.string.schedule_next_2_body)
                )
                NextStep(
                    number = 3,
                    title = stringResource(R.string.schedule_next_3_title),
                    body = stringResource(
                        R.string.schedule_next_3_body,
                        property?.address ?: ""
                    )
                )
            }

            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = GeoIcons.Refresh,
                    contentDescription = null,
                    tint = GeoMeNowColors.Teal500,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp2))
                Text(
                    text = buildAnnotatedString {
                        append(stringResource(R.string.schedule_cancellation_policy_prefix))
                        withStyle(
                            SpanStyle(
                                color = GeoMeNowColors.Teal500,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(stringResource(R.string.schedule_my_bookings))
                        }
                        append(".")
                    },
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Neutral600
                )
            }

            state.submitError?.let {
                Text(
                    text = it,
                    style = GeoMeNowType.Body,
                    color = GeoMeNowColors.Error
                )
            }
            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = GeoMeNowSpacing.ScreenHorizontal)
                .padding(bottom = GeoMeNowSpacing.Sp4, top = GeoMeNowSpacing.Sp2),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
        ) {
            SelectedSlotSummaryBar(
                label = stringResource(R.string.schedule_ready_to_confirm),
                summary = state.selectedSlotSummary
                    ?: stringResource(R.string.schedule_no_slot_selected),
                badge = ScheduleFormatters.viewingTypeLabel(state.viewingType)
            )
            if (state.isSubmitting) {
                CircularProgressIndicator(color = GeoMeNowColors.Teal500)
            } else {
                GeoPrimaryButton(
                    text = stringResource(R.string.schedule_confirm_viewing),
                    onClick = onConfirm,
                    enabled = state.canContinueStep1,
                    leadingIcon = GeoIcons.Check,
                    trailingIcon = GeoIcons.Forward
                )
            }
            ScheduleGhostLink(
                text = stringResource(R.string.schedule_back_to_preferences),
                onClick = onBack,
                leadingIcon = GeoIcons.Back
            )
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    badge: String? = null,
    badgeTone: GeoChipTone = GeoChipTone.Teal
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = GeoMeNowSpacing.Sp2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GeoMeNowColors.Teal500,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = GeoMeNowType.Caption, color = GeoMeNowColors.Neutral500)
            Text(text = value, style = GeoMeNowType.BodyEmphasized, color = GeoMeNowColors.Neutral900)
        }
        if (badge != null) {
            GeoStatusChip(label = badge, tone = badgeTone)
        }
    }
}

@Composable
private fun NextStep(number: Int, title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = GeoMeNowSpacing.Sp2),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = GeoMeNowColors.Teal500,
            modifier = Modifier.size(24.dp)
        ) {
            Text(
                text = number.toString(),
                style = GeoMeNowType.Label,
                color = GeoMeNowColors.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
        Column {
            Text(
                text = title,
                style = GeoMeNowType.BodyEmphasized,
                color = GeoMeNowColors.Neutral900
            )
            Text(
                text = body,
                style = GeoMeNowType.Caption,
                color = GeoMeNowColors.Neutral600
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1200)
@Composable
private fun ScheduleStep3Preview() {
    GeoMeNowTheme {
        ScheduleStep3Screen(
            state = previewScheduleState().copy(
                note = "Parking availability? What are the building amenities?"
            ),
            onBack = {},
            onEdit = {},
            onChatAgent = {},
            onConfirm = {}
        )
    }
}
