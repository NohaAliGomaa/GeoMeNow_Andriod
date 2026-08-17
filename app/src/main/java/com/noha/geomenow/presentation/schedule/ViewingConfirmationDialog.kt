package com.noha.geomenow.presentation.schedule

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingStatus
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingType
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.designsystem.component.GeoConfirmDialog
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoStatusChip
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.domain.usecase.viewing.GetViewingParams
import com.noha.geomenow.domain.usecase.viewing.GetViewingUseCase
import com.noha.geomenow.navigation.GeoMeNowRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class ViewingConfirmationUiState(
    val isLoading: Boolean = false,
    val appointment: Appointment? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ViewingConfirmationViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getViewing: GetViewingUseCase
) : ViewModel() {

    private val viewingId: String =
        checkNotNull(savedStateHandle[GeoMeNowRoutes.Args.VIEWING_ID])

    private val _uiState = MutableStateFlow(ViewingConfirmationUiState())
    val uiState: StateFlow<ViewingConfirmationUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getViewing(GetViewingParams(viewingId))) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, appointment = result.data)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ViewingConfirmationRoute(
    onBackToHome: () -> Unit,
    onViewInMessages: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: ViewingConfirmationViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ViewingConfirmationDialog(
        state = state,
        onBackToHome = onBackToHome,
        onViewInMessages = onViewInMessages,
        onDismiss = onDismiss,
        onRetry = viewModel::load
    )
}

@Composable
fun ViewingConfirmationDialog(
    state: ViewingConfirmationUiState,
    onBackToHome: () -> Unit,
    onViewInMessages: () -> Unit,
    onDismiss: () -> Unit,
    onRetry: () -> Unit = {}
) {
    val appointment = state.appointment
    val agentName = appointment?.agent?.name
        ?: stringResource(R.string.schedule_your_agent)

    GeoConfirmDialog(
        title = stringResource(R.string.schedule_confirmation_title),
        body = "",
        onDismissRequest = onDismiss,
        icon = GeoIcons.Calendar,
        extraContent = {
            if (state.isLoading) {
                CircularProgressIndicator(color = GeoMeNowColors.Teal500)
            } else if (appointment == null) {
                Text(
                    text = state.errorMessage
                        ?: stringResource(R.string.schedule_error_generic),
                    style = GeoMeNowType.Body,
                    color = GeoMeNowColors.Neutral600,
                    textAlign = TextAlign.Center
                )
                ScheduleGhostLink(
                    text = stringResource(R.string.schedule_retry),
                    onClick = onRetry
                )
            } else {
                Text(
                    text = buildAnnotatedString {
                        append(stringResource(R.string.schedule_confirmation_body_prefix))
                        withStyle(
                            SpanStyle(
                                color = GeoMeNowColors.Teal500,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(agentName)
                        }
                        append(stringResource(R.string.schedule_confirmation_body_mid))
                        withStyle(
                            SpanStyle(
                                color = GeoMeNowColors.Teal500,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(stringResource(R.string.schedule_confirmation_messages))
                        }
                        append(stringResource(R.string.schedule_confirmation_body_suffix))
                    },
                    style = GeoMeNowType.Body,
                    color = GeoMeNowColors.Neutral600,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = GeoMeNowShapes.Medium,
                    color = GeoMeNowColors.Neutral100
                ) {
                    Row(
                        modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = GeoMeNowShapes.Small,
                            color = GeoMeNowColors.Teal50,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = GeoIcons.Calendar,
                                contentDescription = null,
                                tint = GeoMeNowColors.Teal500,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
                        Column {
                            Text(
                                text = formatConfirmationSlot(appointment),
                                style = GeoMeNowType.BodyEmphasized,
                                color = GeoMeNowColors.Neutral900
                            )
                            Text(
                                text = stringResource(
                                    R.string.schedule_confirmation_property_line,
                                    appointment.property?.title
                                        ?: stringResource(R.string.schedule_property_label),
                                    appointment.durationMinutes,
                                    ScheduleFormatters.viewingTypeLabel(appointment.type)
                                ),
                                style = GeoMeNowType.Caption,
                                color = GeoMeNowColors.Neutral600
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = GeoMeNowShapes.Medium,
                    color = GeoMeNowColors.Neutral100
                ) {
                    Row(
                        modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AgentAvatar(agent = appointment.agent, size = 40.dp)
                        Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = appointment.agent?.name
                                        ?: stringResource(R.string.schedule_your_agent),
                                    style = GeoMeNowType.BodyEmphasized,
                                    color = GeoMeNowColors.Neutral900
                                )
                                appointment.agent?.rating?.let {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = GeoIcons.Star,
                                        contentDescription = null,
                                        tint = GeoMeNowColors.Warning,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "%.1f".format(it),
                                        style = GeoMeNowType.Caption,
                                        color = GeoMeNowColors.Neutral700
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.schedule_assigned_agent),
                                style = GeoMeNowType.Caption,
                                color = GeoMeNowColors.Neutral600
                            )
                        }
                        if (appointment.agentNotified) {
                            GeoStatusChip(
                                label = stringResource(R.string.schedule_notified),
                                tone = GeoChipTone.Success
                            )
                        }
                    }
                }
            }
        },
        primaryAction = {
            GeoPrimaryButton(
                text = stringResource(R.string.schedule_back_to_home),
                onClick = onBackToHome,
                leadingIcon = GeoIcons.Home,
                trailingIcon = GeoIcons.Forward
            )
        },
        secondaryAction = {
            ScheduleGhostLink(
                text = stringResource(R.string.schedule_view_in_messages),
                onClick = onViewInMessages,
                trailingIcon = GeoIcons.Forward
            )
        }
    )
}

@Composable
private fun formatConfirmationSlot(appointment: Appointment): String {
    return runCatching {
        val odt = OffsetDateTime.parse(appointment.slotStart)
        val locale = Locale.getDefault()
        val date = odt.format(DateTimeFormatter.ofPattern("EEE, MMM d", locale))
        val time = odt.format(DateTimeFormatter.ofPattern("h:mm a", locale))
        val duration = stringResource(R.string.schedule_duration_min, appointment.durationMinutes)
        "$date · $time · $duration"
    }.getOrDefault(appointment.slotStart)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 800)
@Composable
private fun ViewingConfirmationPreview() {
    GeoMeNowTheme {
        ViewingConfirmationDialog(
            state = ViewingConfirmationUiState(
                appointment = Appointment(
                    id = "v_marina_001",
                    propertyId = "p_marina_tower",
                    property = PropertySummary(
                        id = "p_marina_tower",
                        title = "Marina Tower",
                        address = "450 Harbor Blvd",
                        price = Money(2_850_000.0, "AED")
                    ),
                    slotStart = "2026-07-22T10:00:00+04:00",
                    durationMinutes = 45,
                    type = ViewingType.IN_PERSON,
                    status = ViewingStatus.REQUESTED,
                    agent = Agent(
                        id = "a_james",
                        name = "James Hartwell",
                        rating = 4.9f
                    ),
                    agentNotified = true
                )
            ),
            onBackToHome = {},
            onViewInMessages = {},
            onDismiss = {}
        )
    }
}
