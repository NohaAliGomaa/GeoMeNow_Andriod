package com.noha.geomenow.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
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
fun ScheduleStep2Route(
    viewModel: ScheduleViewingViewModel,
    onReview: () -> Unit,
    onEditBooking: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ScheduleStep2Screen(
        state = state,
        onBack = onBack,
        onEditBooking = onEditBooking,
        onViewingTypeSelected = viewModel::onViewingTypeSelected,
        onNoteChange = viewModel::onNoteChange,
        onQuickAdd = viewModel::onQuickAddChip,
        onAddAiSuggestion = viewModel::onAddAiSuggestionToNote,
        onReview = onReview
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleStep2Screen(
    state: ScheduleUiState,
    onBack: () -> Unit,
    onEditBooking: () -> Unit,
    onViewingTypeSelected: (ViewingType) -> Unit,
    onNoteChange: (String) -> Unit,
    onQuickAdd: (String) -> Unit,
    onAddAiSuggestion: () -> Unit,
    onReview: () -> Unit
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
            title = stringResource(R.string.schedule_title),
            subtitle = property?.let { "${it.title} · ${it.address.substringBefore(",")}" }
                ?: "",
            onBack = onBack
        )
        ScheduleStepProgress(
            step = 2,
            stepLabel = stringResource(R.string.schedule_step2_label)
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        ScheduleGhostLink(
                            text = stringResource(R.string.schedule_edit),
                            onClick = onEditBooking,
                            leadingIcon = GeoIcons.Edit
                        )
                    }
                    SchedulePropertyCard(
                        property = property,
                        imageRes = schedulePropertyImage(property.id),
                        compact = true
                    )
                    Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickStat(
                            icon = GeoIcons.Calendar,
                            label = stringResource(R.string.schedule_stat_date),
                            value = state.selectedDate?.let(ScheduleFormatters::formatShortDate)
                                ?: "—"
                        )
                        QuickStat(
                            icon = GeoIcons.Clock,
                            label = stringResource(R.string.schedule_stat_time),
                            value = state.selectedSlotStart
                                ?.let(ScheduleFormatters::formatSlotTime)
                                ?: "—"
                        )
                        QuickStat(
                            icon = GeoIcons.Hourglass,
                            label = stringResource(R.string.schedule_stat_duration),
                            value = stringResource(
                                R.string.schedule_duration_min,
                                state.durationMinutes
                            )
                        )
                        QuickStat(
                            icon = GeoIcons.Person,
                            label = stringResource(R.string.schedule_stat_agent),
                            value = state.agent?.name
                                ?.let(ScheduleFormatters::agentShortName)
                                ?: "—"
                        )
                    }
                }
            }

            ScheduleSectionCard {
                ScheduleSectionHeader(
                    icon = GeoIcons.Visibility,
                    title = stringResource(R.string.schedule_viewing_type),
                    subtitle = stringResource(R.string.schedule_viewing_type_subtitle)
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                ViewingTypeOption(
                    selected = state.viewingType == ViewingType.IN_PERSON,
                    title = stringResource(R.string.schedule_type_in_person),
                    body = stringResource(R.string.schedule_type_in_person_body),
                    recommended = true,
                    badges = listOf(
                        stringResource(R.string.schedule_type_badge_onsite) to GeoIcons.Place,
                        stringResource(R.string.schedule_type_badge_verified_agent) to GeoIcons.Check
                    ),
                    onClick = { onViewingTypeSelected(ViewingType.IN_PERSON) }
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
                ViewingTypeOption(
                    selected = state.viewingType == ViewingType.VIRTUAL,
                    title = stringResource(R.string.schedule_type_virtual),
                    body = stringResource(R.string.schedule_type_virtual_body),
                    recommended = false,
                    badges = listOf(
                        stringResource(R.string.schedule_type_badge_remote) to GeoIcons.Globe,
                        stringResource(R.string.schedule_type_badge_sms) to GeoIcons.Link
                    ),
                    onClick = { onViewingTypeSelected(ViewingType.VIRTUAL) }
                )
            }

            ScheduleSectionCard {
                ScheduleSectionHeader(
                    icon = GeoIcons.Chat,
                    title = stringResource(R.string.schedule_note_title),
                    subtitle = stringResource(R.string.schedule_note_subtitle)
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                BasicTextField(
                    value = state.note,
                    onValueChange = onNoteChange,
                    textStyle = GeoMeNowType.Body.copy(color = GeoMeNowColors.Neutral900),
                    cursorBrush = SolidColor(GeoMeNowColors.Teal500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp)
                        .clip(GeoMeNowShapes.TextField)
                        .background(GeoMeNowColors.FieldDefault)
                        .border(1.dp, GeoMeNowColors.OutlineSubtle, GeoMeNowShapes.TextField)
                        .padding(GeoMeNowSpacing.Sp4),
                    decorationBox = { inner ->
                        Box {
                            if (state.note.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.schedule_note_placeholder),
                                    style = GeoMeNowType.Body,
                                    color = GeoMeNowColors.Neutral500
                                )
                            }
                            inner()
                        }
                    }
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp1))
                Text(
                    text = stringResource(
                        R.string.schedule_note_count,
                        state.note.length,
                        ScheduleViewingViewModel.NOTE_MAX
                    ),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Neutral600
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
                    verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
                ) {
                    listOf(
                        R.string.schedule_chip_parking,
                        R.string.schedule_chip_amenities,
                        R.string.schedule_chip_pets,
                        R.string.schedule_chip_service
                    ).forEach { res ->
                        val label = stringResource(res)
                        Surface(
                            onClick = { onQuickAdd(label) },
                            shape = GeoMeNowShapes.Pill,
                            color = GeoMeNowColors.Teal50
                        ) {
                            Text(
                                text = label,
                                style = GeoMeNowType.Label,
                                color = GeoMeNowColors.Teal500,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            state.aiSuggestion?.let { suggestion ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = GeoMeNowShapes.PropertyCard,
                    color = GeoMeNowColors.Teal50
                ) {
                    Column(modifier = Modifier.padding(GeoMeNowSpacing.Sp4)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = GeoIcons.Lightbulb,
                                    contentDescription = null,
                                    tint = GeoMeNowColors.Teal500,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.schedule_ai_title),
                                    style = GeoMeNowType.HeadingS,
                                    color = GeoMeNowColors.Neutral900
                                )
                            }
                            if (suggestion.personalized) {
                                GeoStatusChip(
                                    label = stringResource(R.string.schedule_ai_personalized),
                                    tone = GeoChipTone.Teal
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
                        Text(
                            text = suggestion.suggestionText,
                            style = GeoMeNowType.Body,
                            color = GeoMeNowColors.Neutral700
                        )
                        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AgentAvatar(agent = state.agent, size = 32.dp)
                            Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp2))
                            Text(
                                text = stringResource(R.string.schedule_ai_agent_ready),
                                style = GeoMeNowType.Caption,
                                color = GeoMeNowColors.Neutral600,
                                modifier = Modifier.weight(1f)
                            )
                            ScheduleGhostLink(
                                text = stringResource(R.string.schedule_add_to_note),
                                onClick = onAddAiSuggestion,
                                trailingIcon = GeoIcons.Send
                            )
                        }
                    }
                }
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
            GeoPrimaryButton(
                text = stringResource(R.string.schedule_review_details),
                onClick = onReview,
                trailingIcon = GeoIcons.Forward
            )
            ScheduleGhostLink(
                text = stringResource(R.string.schedule_back_to_datetime),
                onClick = onBack,
                leadingIcon = GeoIcons.Back
            )
        }
    }
}

@Composable
private fun QuickStat(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GeoMeNowColors.Teal500,
            modifier = Modifier.size(18.dp)
        )
        Text(text = label, style = GeoMeNowType.Caption, color = GeoMeNowColors.Neutral500)
        Text(text = value, style = GeoMeNowType.Label, color = GeoMeNowColors.Neutral900)
    }
}

@Composable
private fun ViewingTypeOption(
    selected: Boolean,
    title: String,
    body: String,
    recommended: Boolean,
    badges: List<Pair<String, androidx.compose.ui.graphics.vector.ImageVector>>,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = GeoMeNowShapes.PropertyCard,
        color = GeoMeNowColors.White,
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.OutlineSubtle
        )
    ) {
        Column(modifier = Modifier.padding(GeoMeNowSpacing.Sp4)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = GeoMeNowType.HeadingS,
                    color = GeoMeNowColors.Neutral900,
                    modifier = Modifier.weight(1f)
                )
                if (recommended) {
                    GeoStatusChip(
                        label = stringResource(R.string.schedule_recommended),
                        tone = GeoChipTone.Teal
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = GeoIcons.Success,
                        contentDescription = null,
                        tint = GeoMeNowColors.Teal500,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = GeoMeNowType.Body,
                color = GeoMeNowColors.Neutral600
            )
            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
                verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
            ) {
                badges.forEach { (label, icon) ->
                    GeoStatusChip(label = label, tone = GeoChipTone.Neutral, leadingIcon = icon)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1100)
@Composable
private fun ScheduleStep2Preview() {
    GeoMeNowTheme {
        ScheduleStep2Screen(
            state = previewScheduleState(),
            onBack = {},
            onEditBooking = {},
            onViewingTypeSelected = {},
            onNoteChange = {},
            onQuickAdd = {},
            onAddAiSuggestion = {},
            onReview = {}
        )
    }
}
