package com.noha.geomenow.presentation.ar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.designsystem.component.GeoEmptyState
import com.noha.geomenow.designsystem.component.GeoErrorState
import com.noha.geomenow.designsystem.component.GeoIconButton
import com.noha.geomenow.designsystem.component.GeoIconButtonVariant
import com.noha.geomenow.designsystem.component.GeoLoadingState
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.domain.usecase.profile.GetArHistoryParams
import com.noha.geomenow.domain.usecase.profile.GetArHistoryUseCase
import com.noha.geomenow.presentation.common.PropertyImageResolver
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ArHistoryUiState(
    val isLoading: Boolean = false,
    val items: List<ArHistoryItem> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class ArHistoryViewModel @Inject constructor(
    private val getArHistory: GetArHistoryUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(ArHistoryUiState(isLoading = true))
    val uiState: StateFlow<ArHistoryUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getArHistory(GetArHistoryParams())) {
                is DataResult.Success -> _uiState.update {
                    it.copy(isLoading = false, items = result.data.items, errorMessage = null)
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(isLoading = false, items = emptyList(), errorMessage = result.error.userMessage)
                }
            }
        }
    }
}

@Composable
fun ArHistoryRoute(
    onBack: () -> Unit,
    onOpenProperty: (String) -> Unit,
    viewModel: ArHistoryViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ArHistoryScreen(
        state = state,
        onBack = onBack,
        onOpenProperty = onOpenProperty,
        onRetry = viewModel::load
    )
}

@Composable
fun ArHistoryScreen(
    state: ArHistoryUiState,
    onBack: () -> Unit,
    onOpenProperty: (String) -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = GeoMeNowSpacing.Sp4)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = GeoMeNowSpacing.Sp3),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GeoIconButton(
                icon = GeoIcons.Back,
                contentDescription = stringResource(R.string.common_back),
                onClick = onBack,
                variant = GeoIconButtonVariant.Neutral
            )
            Text(
                text = stringResource(R.string.ar_history_title),
                style = GeoMeNowType.HeadingM,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = GeoMeNowSpacing.Sp2)
            )
        }

        GeoPullToRefresh(
            isRefreshing = state.isLoading && state.items.isNotEmpty(),
            onRefresh = onRetry,
            modifier = Modifier.weight(1f)
        ) {
        when {
            state.isLoading && state.items.isEmpty() && state.errorMessage == null ->
                GeoLoadingState(message = stringResource(R.string.ar_history_loading))
            state.errorMessage != null && state.items.isEmpty() ->
                GeoErrorState(message = state.errorMessage, onRetry = onRetry)
            state.items.isEmpty() -> GeoEmptyState(
                title = stringResource(R.string.ar_history_empty_title),
                body = stringResource(R.string.ar_history_empty_body),
                icon = GeoIcons.ArView
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(bottom = GeoMeNowSpacing.Sp6),
                verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
            ) {
                items(state.items, key = { it.sessionId }) { item ->
                    ArHistoryRow(item = item, onClick = {
                        item.property?.id?.let(onOpenProperty)
                    })
                }
            }
        }
        }
    }
}

@Composable
private fun ArHistoryRow(item: ArHistoryItem, onClick: () -> Unit) {
    val property = item.property
    Surface(
        onClick = onClick,
        enabled = property != null,
        shape = GeoMeNowShapes.Large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            Surface(
                shape = GeoMeNowShapes.Medium,
                modifier = Modifier.size(64.dp)
            ) {
                Image(
                    painter = painterResource(
                        PropertyImageResolver.drawableResFor(
                            property?.id.orEmpty(),
                            property?.propertyType ?: PropertyType.UNKNOWN
                        )
                    ),
                    contentDescription = property?.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = property?.title ?: stringResource(R.string.ar_fallback_property),
                    style = GeoMeNowType.HeadingS,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.ar_history_duration,
                        (item.durationSeconds ?: 0) / 60
                    ),
                    style = GeoMeNowType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
