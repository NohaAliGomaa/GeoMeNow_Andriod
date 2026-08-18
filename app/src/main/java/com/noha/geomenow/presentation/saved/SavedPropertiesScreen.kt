package com.noha.geomenow.presentation.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geomenow.designsystem.component.GeoEmptyState
import com.noha.geomenow.designsystem.component.GeoErrorState
import com.noha.geomenow.designsystem.component.GeoIconButton
import com.noha.geomenow.designsystem.component.GeoIconButtonVariant
import com.noha.geomenow.designsystem.component.GeoInverseButton
import com.noha.geomenow.designsystem.component.GeoLoadingState
import com.noha.geomenow.designsystem.component.GeoPropertyListingCard
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.component.GeoSearchField
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType

@Composable
fun SavedPropertiesRoute(
    onBack: () -> Unit,
    onOpenProperty: (String) -> Unit,
    onOpenArView: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onOpenArDiscovery: () -> Unit,
    onOpenExplore: () -> Unit = {},
    viewModel: SavedPropertiesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    SavedPropertiesScreen(
        state = state,
        onBack = onBack,
        onOpenProperty = onOpenProperty,
        onOpenArView = onOpenArView,
        onNavigate = onNavigate,
        onToggleSaved = viewModel::toggleSaved,
        onOpenArDiscovery = onOpenArDiscovery,
        onOpenExplore = onOpenExplore,
        onQueryChange = viewModel::onQueryChange,
        onRetry = viewModel::load
    )
}

@Composable
fun SavedPropertiesScreen(
    state: SavedPropertiesUiState,
    onBack: () -> Unit,
    onOpenProperty: (String) -> Unit,
    onOpenArView: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onToggleSaved: (String) -> Unit,
    onOpenArDiscovery: () -> Unit,
    onOpenExplore: () -> Unit = {},
    onQueryChange: (String) -> Unit = {},
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SavedPropertiesTopBar(onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = GeoMeNowSpacing.Sp4)) {
            GeoSearchField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                placeholder = stringResource(R.string.saved_search_placeholder),
                leadingIcon = GeoIcons.Search,
                trailingIcon = GeoIcons.Mic
            )
            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
            if (!state.isLoading && state.errorMessage == null) {
                Text(
                    text = stringResource(R.string.saved_count, state.totalCount),
                    style = GeoMeNowType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics {
                        contentDescription = state.totalCount.toString()
                    }
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            GeoPullToRefresh(
                isRefreshing = state.isLoading && state.properties.isNotEmpty(),
                onRefresh = onRetry
            ) {
            when {
                state.isLoading && state.properties.isEmpty() && state.errorMessage == null -> {
                    GeoLoadingState(
                        message = stringResource(R.string.saved_loading),
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.errorMessage != null -> {
                    GeoErrorState(
                        message = state.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(GeoMeNowSpacing.Sp4)
                    )
                }
                state.isEmpty -> {
                    SavedEmptyState(
                        onExplore = onOpenExplore,
                        onBrowseNearby = onOpenArDiscovery,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                state.filteredProperties.isEmpty() -> {
                    GeoEmptyState(
                        title = stringResource(R.string.search_no_matches),
                        body = stringResource(R.string.search_empty_body),
                        icon = GeoIcons.Search,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = GeoMeNowSpacing.Sp4,
                            end = GeoMeNowSpacing.Sp4,
                            top = GeoMeNowSpacing.Sp3,
                            bottom = GeoMeNowSpacing.Sp6
                        ),
                        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
                    ) {
                        items(state.filteredProperties, key = { it.id }) { property ->
                            GeoPropertyListingCard(
                                property = property,
                                onOpenProperty = { onOpenProperty(property.id) },
                                onOpenArView = { onOpenArView(property.id) },
                                onNavigate = { onNavigate(property.id) },
                                onToggleSaved = { onToggleSaved(property.id) }
                            )
                        }
                        item {
                            ExploreMoreArBanner(onOpenAr = onOpenArDiscovery)
                        }
                    }
                }
            }
            }

            if (state.isMutating && !state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(GeoMeNowSpacing.Sp3),
                    color = GeoMeNowColors.Teal500,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}

@Composable
private fun SavedEmptyState(
    onExplore: () -> Unit,
    onBrowseNearby: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = GeoMeNowSpacing.Sp5),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(R.drawable.search_empty_art),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(160.dp)
        )
        Text(stringResource(R.string.saved_empty_title), style = GeoMeNowType.HeadingM)
        Text(
            stringResource(R.string.saved_empty_body),
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        com.noha.geomenow.designsystem.component.GeoPrimaryButton(
            text = stringResource(R.string.saved_explore_properties),
            onClick = onExplore
        )
        com.noha.geomenow.designsystem.component.GeoSecondaryButton(
            text = stringResource(R.string.saved_browse_nearby),
            onClick = onBrowseNearby
        )
    }
}

@Composable
private fun SavedPropertiesTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = GeoMeNowSpacing.Sp2,
                end = GeoMeNowSpacing.Sp4,
                top = GeoMeNowSpacing.Sp3,
                bottom = GeoMeNowSpacing.Sp2
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GeoIconButton(
            icon = GeoIcons.Back,
            contentDescription = stringResource(R.string.common_back),
            onClick = onBack,
            variant = GeoIconButtonVariant.Neutral
        )
        Text(
            text = stringResource(R.string.saved_title),
            style = GeoMeNowType.HeadingM,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = GeoMeNowSpacing.Sp2)
        )
    }
}

@Composable
private fun ExploreMoreArBanner(onOpenAr: () -> Unit) {
    Surface(
        shape = GeoMeNowShapes.Large,
        color = GeoMeNowColors.Teal700,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            Surface(
                shape = GeoMeNowShapes.Medium,
                color = GeoMeNowColors.Teal500,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = GeoIcons.Camera,
                        contentDescription = null,
                        tint = GeoMeNowColors.White
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.saved_explore_more_title),
                    style = GeoMeNowType.Label,
                    color = GeoMeNowColors.White
                )
                Text(
                    text = stringResource(R.string.saved_explore_more_body),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.White.copy(alpha = 0.85f)
                )
            }
            GeoInverseButton(
                text = stringResource(R.string.saved_open_ar),
                onClick = onOpenAr,
                fillMaxWidth = false,
                size = com.noha.geomenow.designsystem.component.GeoButtonSize.Small
            )
        }
    }
}
