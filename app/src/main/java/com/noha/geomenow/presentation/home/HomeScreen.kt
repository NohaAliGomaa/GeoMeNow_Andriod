package com.noha.geomenow.presentation.home

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.CameraPositionState
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.home.HomeAiCard
import com.noha.geoarlearning.domain.geomenow.model.home.HomeArLaunchCard
import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.model.home.HomeGreeting
import com.noha.geoarlearning.domain.geomenow.model.home.PreferenceChip
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode
import com.noha.geomenow.designsystem.component.GeoFilterChip
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.component.GeoSearchField
import com.noha.geomenow.designsystem.component.GeoStatusChip
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.data.session.resolveGeoMeNowCoordinates
import com.noha.geomenow.presentation.common.PropertyImageResolver
import coil.compose.AsyncImage
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun HomeRoute(
    onOpenExplore: () -> Unit,
    onOpenArView: () -> Unit,
    onOpenPropertyAr: (String) -> Unit,
    onOpenProperty: (String) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArHistory: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Refresh GPS every time Home becomes visible (app open / return from background).
    LifecycleResumeEffect(Unit) {
        val job = scope.launch {
            val coordinates = resolveGeoMeNowCoordinates(context) ?: return@launch
            viewModel.load(lat = coordinates.latitude, lng = coordinates.longitude)
        }
        onPauseOrDispose { job.cancel() }
    }

    HomeScreen(
        state = state,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCategorySelected = viewModel::onCategorySelected,
        onOpenExplore = onOpenExplore,
        onOpenArView = onOpenArView,
        onOpenPropertyAr = onOpenPropertyAr,
        onOpenProperty = onOpenProperty,
        onOpenSaved = onOpenSaved,
        onOpenArHistory = onOpenArHistory,
        onOpenAiAssistant = onOpenAiAssistant,
        onRetry = viewModel::retry
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (Int) -> Unit,
    onOpenExplore: () -> Unit,
    onOpenArView: () -> Unit,
    onOpenPropertyAr: (String) -> Unit,
    onOpenProperty: (String) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArHistory: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scroll = rememberScrollState()
    val isSearching = state.searchQuery.isNotBlank()
    val hasContent = state.feed != null || state.nearbyProperties.isNotEmpty()
    GeoPullToRefresh(
        isRefreshing = state.isLoading && hasContent,
        onRefresh = onRetry,
        modifier = modifier.background(MaterialTheme.colorScheme.background)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = GeoMeNowSpacing.Sp4, vertical = GeoMeNowSpacing.Sp3),
        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
    ) {
        HomeHeader(gpsActive = state.feed?.gpsActive == true)
        HomeHeroCopy(feed = state.feed)
        SearchAndFilters(
            query = state.searchQuery,
            onQueryChange = onSearchQueryChange,
            onOpenFilters = onOpenExplore
        )
        HomeCategoryTabs(
            selectedIndex = state.selectedCategoryIndex,
            onCategorySelected = onCategorySelected
        )

        when {
            state.isLoading && !hasContent -> HomeLoading()
            state.errorMessage != null -> HomeError(
                message = state.errorMessage,
                onRetry = onRetry
            )
            state.feed == null && state.nearbyProperties.isEmpty() -> HomeEmpty(onOpenExplore)
            else -> {
                if (!isSearching) {
                    state.feed?.arLaunch?.let {
                        ArLaunchCard(card = it, onOpenArView = onOpenArView)
                    }
                    state.feed?.aiCard?.let {
                        AiAssistantCard(
                            card = it,
                            onOpenAiAssistant = onOpenAiAssistant
                        )
                    }
                    PreferenceChips(chips = state.feed?.preferenceChips.orEmpty())
                    ContinueExploringSection(
                        properties = state.recentlyViewed.filter {
                            it.id.isNotBlank() && it.title.isNotBlank()
                        },
                        onOpenProperty = onOpenProperty,
                        onOpenSaved = onOpenArHistory
                    )
                }
                if (state.nearbyProperties.isNotEmpty()) {
                    NearbyPropertiesSection(
                        properties = state.nearbyProperties,
                        radiusKm = state.nearbyRadiusKm,
                        showMap = !isSearching,
                        onOpenExplore = onOpenExplore,
                        onOpenProperty = onOpenProperty,
                        onOpenPropertyAr = onOpenPropertyAr
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp6))
    }
    }
}

@Composable
private fun HomeHeader(gpsActive: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.geomenow_logo),
            contentDescription = stringResource(R.string.home_logo_content_description),
            modifier = Modifier.height(40.dp),
            contentScale = ContentScale.Fit
        )
        if (gpsActive) {
            GeoStatusChip(
                label = stringResource(R.string.home_gps_active),
                tone = GeoChipTone.Success,
                leadingIcon = GeoIcons.Check
            )
        }
    }
}

@Composable
private fun HomeHeroCopy(feed: HomeFeed?) {
    val context = LocalContext.current
    val session = remember(context) { GeoMeNowSession(context) }
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1)) {
        val greeting = feed?.greeting
        if (greeting != null) {
            val timeOfDay = when (greeting.timeOfDay.lowercase(Locale.US)) {
                "morning" -> stringResource(R.string.home_time_morning)
                "afternoon" -> stringResource(R.string.home_time_afternoon)
                "evening" -> stringResource(R.string.home_time_evening)
                "night" -> stringResource(R.string.home_time_night)
                else -> greeting.timeOfDay
            }
            Text(
                text = stringResource(
                    R.string.home_greeting,
                    timeOfDay,
                    session.userName?.takeIf { it.isNotBlank() } ?: greeting.displayName
                ),
                style = GeoMeNowType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = stringResource(R.string.home_title),
            style = GeoMeNowType.Display,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun SearchAndFilters(
    query: String,
    onQueryChange: (String) -> Unit,
    onOpenFilters: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GeoSearchField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = stringResource(R.string.home_search_placeholder),
            modifier = Modifier.weight(1f)
        )
        Surface(
            onClick = onOpenFilters,
            shape = GeoMeNowShapes.Small,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = GeoIcons.Filter,
                    contentDescription = stringResource(R.string.home_filter_content_description),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun HomeCategoryTabs(
    selectedIndex: Int,
    onCategorySelected: (Int) -> Unit
) {
    val categories = listOf(
        R.string.home_category_buy,
        R.string.home_category_rent,
        R.string.home_category_commercial,
        R.string.home_category_new_projects
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        categories.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            TextButton(
                onClick = { onCategorySelected(index) },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(label), style = GeoMeNowType.Caption)
                    Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp1))
                    Box(
                        modifier = Modifier
                            .width(36.dp)
                            .height(2.dp)
                            .clip(GeoMeNowShapes.Pill)
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.Transparent
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ArLaunchCard(
    card: HomeArLaunchCard,
    onOpenArView: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Large,
        color = GeoMeNowColors.Teal500
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(GeoMeNowColors.Teal500, GeoMeNowColors.Teal700)
                    )
                )
                .padding(GeoMeNowSpacing.Sp4)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)) {
                Text(
                    text = stringResource(R.string.home_ar_mode_count, card.nearbyCount),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Teal100
                )
                Text(
                    text = stringResource(R.string.home_ar_title),
                    style = GeoMeNowType.HeadingM,
                    color = GeoMeNowColors.White
                )
                Text(
                    text = stringResource(R.string.home_ar_body),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Teal50
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    GeoPrimaryButton(
                        text = stringResource(R.string.home_launch_ar),
                        onClick = onOpenArView,
                        leadingIcon = GeoIcons.ArView,
                        trailingIcon = GeoIcons.Forward,
                        fillMaxWidth = false
                    )
                    Surface(
                        shape = GeoMeNowShapes.Large,
                        color = GeoMeNowColors.Teal900.copy(alpha = 0.35f),
                        modifier = Modifier.size(width = 72.dp, height = 84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = GeoIcons.Home,
                                contentDescription = null,
                                tint = GeoMeNowColors.Teal100,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)) {
                    ArMetaItem(
                        icon = GeoIcons.Location,
                        text = stringResource(
                            R.string.home_ar_distance_count,
                            card.nearbyCount,
                            oneDecimal(card.radiusMeters / 1609.34)
                        )
                    )
                    ArMetaItem(
                        icon = GeoIcons.Search,
                        text = stringResource(R.string.home_scan_ready)
                    )
                    ArMetaItem(
                        icon = GeoIcons.Info,
                        text = stringResource(R.string.home_instant_info)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArMetaItem(icon: ImageVector, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = GeoMeNowColors.Teal50, modifier = Modifier.size(14.dp))
        Text(text = text, style = GeoMeNowType.Caption, color = GeoMeNowColors.Teal50)
    }
}

@Composable
private fun AiAssistantCard(
    card: HomeAiCard,
    onOpenAiAssistant: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Large,
        color = GeoMeNowColors.AiPurple
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(GeoMeNowColors.AiPurple, Color(0xFF5B2ED6))
                    )
                )
                .padding(GeoMeNowSpacing.Sp4),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(icon = GeoIcons.Chat, container = Color(0x33FFFFFF), tint = GeoMeNowColors.White)
                Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_ai_title),
                        style = GeoMeNowType.HeadingS,
                        color = GeoMeNowColors.White
                    )
                    Text(
                        text = stringResource(R.string.home_ai_subtitle),
                        style = GeoMeNowType.Caption,
                        color = GeoMeNowColors.AiSurface
                    )
                }
                card.badges.take(2).forEach { badge ->
                    GeoStatusChip(
                        label = homeBadgeLabel(badge),
                        tone = GeoChipTone.Success
                    )
                }
            }
            Surface(
                shape = GeoMeNowShapes.Medium,
                color = Color(0x24FFFFFF)
            ) {
                Text(
                    text = stringResource(R.string.home_ai_headline),
                    modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.White
                )
            }
            GeoPrimaryButton(
                text = stringResource(R.string.home_ai_cta),
                onClick = onOpenAiAssistant,
                leadingIcon = GeoIcons.Search,
                trailingIcon = GeoIcons.Forward
            )
        }
    }
}

@Composable
private fun PreferenceChips(chips: List<PreferenceChip>) {
    if (chips.isEmpty()) return
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
        contentPadding = PaddingValues(horizontal = 0.dp)
    ) {
        items(chips) { chip ->
            GeoFilterChip(
                label = preferenceChipLabel(chip),
                selected = chip.matched,
                onClick = {},
                enabled = false,
                leadingIcon = GeoIcons.Home
            )
        }
    }
}

@Composable
private fun ContinueExploringSection(
    properties: List<PropertySummary>,
    onOpenProperty: (String) -> Unit,
    onOpenSaved: () -> Unit
) {
    if (properties.isEmpty()) return
    SectionHeader(
        titleRes = R.string.home_continue_exploring,
        subtitleRes = R.string.home_continue_subtitle,
        actionRes = R.string.home_ar_history,
        onAction = onOpenSaved
    )
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3),
        contentPadding = PaddingValues(end = GeoMeNowSpacing.Sp4)
    ) {
        items(properties) { property ->
            ContinuePropertyCard(
                property = property,
                onClick = { onOpenProperty(property.id) }
            )
        }
    }
}

@Composable
private fun ContinuePropertyCard(
    property: PropertySummary,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(156.dp),
        shape = GeoMeNowShapes.Large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column {
            PropertyImage(
                property = property,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
            )
            Column(
                modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
                verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1)
            ) {
                Text(
                    text = property.title,
                    style = GeoMeNowType.Caption,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = priceLabel(property.price, property.priceLabel),
                    style = GeoMeNowType.HeadingS,
                    color = MaterialTheme.colorScheme.primary
                )
                PropertySpecs(property = property)
                Text(
                    text = stringResource(R.string.home_continue),
                    style = GeoMeNowType.Label,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun NearbyPropertiesSection(
    properties: List<PropertySummary>,
    radiusKm: Double?,
    showMap: Boolean = true,
    onOpenExplore: () -> Unit,
    onOpenProperty: (String) -> Unit,
    onOpenPropertyAr: (String) -> Unit
) {
    // The server reports an unlimited discovery radius as 0, in which case the list
    // spans any distance and must not claim a fixed range.
    val subtitle = if (radiusKm != null && radiusKm > 0.0) {
        stringResource(
            R.string.home_nearby_subtitle,
            properties.size,
            oneDecimal(radiusKm * 1000.0 / 1609.34)
        )
    } else {
        stringResource(R.string.home_nearby_subtitle_nearest, properties.size)
    }
    SectionHeader(
        titleRes = R.string.home_nearby_properties,
        subtitle = subtitle,
        actionRes = R.string.home_view_all,
        onAction = onOpenExplore
    )
    if (showMap) {
        MiniMapPreview()
    }
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)) {
        properties.forEach { property ->
            NearbyPropertyRow(
                property = property,
                onOpenProperty = { onOpenProperty(property.id) },
                onOpenPropertyAr = { onOpenPropertyAr(property.id) }
            )
        }
    }
}

@Composable
private fun MiniMapPreview() {
    val context = LocalContext.current
    val session = remember(context) { GeoMeNowSession(context) }
    val userLat = session.locationLatitude ?: return
    val userLng = session.locationLongitude ?: return
    val user = LatLng(userLat, userLng)
    val cameraPositionState = rememberCameraPositionState {
        position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(user, 13.2f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp),
        shape = RoundedCornerShape(18.dp),
        color = GeoMeNowColors.Teal50
    ) {
        Box(Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false),
                uiSettings = MapUiSettings(zoomControlsEnabled = false, compassEnabled = false, mapToolbarEnabled = false)
            ) {
                Marker(state = MarkerState(user), title = stringResource(R.string.home_you))
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = .94f),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(10.dp)
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(Modifier.size(9.dp).clip(CircleShape).background(GeoMeNowColors.Teal500))
                    Text(
                        text = stringResource(R.string.home_map_view),
                        style = GeoMeNowType.Caption,
                        color = GeoMeNowColors.Teal700,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = .95f),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .size(38.dp)
            ) {
                Icon(GeoIcons.Location, contentDescription = null, tint = GeoMeNowColors.Teal700, modifier = Modifier.padding(9.dp))
            }
        }
    }
}

@Composable
private fun NearbyPropertyRow(
    property: PropertySummary,
    onOpenProperty: () -> Unit,
    onOpenPropertyAr: () -> Unit
) {
    Surface(
        onClick = onOpenProperty,
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PropertyImage(
                property = property,
                modifier = Modifier
                    .size(72.dp)
                    .clip(GeoMeNowShapes.Medium)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1)
            ) {
                Text(
                    text = property.title,
                    style = GeoMeNowType.HeadingS,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                property.distanceMeters?.let {
                    Text(
                        text = stringResource(R.string.home_distance_miles, oneDecimal(it / 1609.34)),
                        style = GeoMeNowType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = priceLabel(property.price, property.priceLabel),
                    style = GeoMeNowType.HeadingS,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            GeoPrimaryButton(
                text = stringResource(R.string.home_ar),
                onClick = onOpenPropertyAr,
                leadingIcon = GeoIcons.ArView,
                fillMaxWidth = false
            )
        }
    }
}

@Composable
private fun SectionHeader(
    @StringRes titleRes: Int,
    @StringRes subtitleRes: Int? = null,
    subtitle: String? = null,
    @StringRes actionRes: Int,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(titleRes),
                style = GeoMeNowType.HeadingS,
                color = MaterialTheme.colorScheme.onSurface
            )
            val subtitleText = subtitleRes?.let { stringResource(it) } ?: subtitle
            if (subtitleText != null) {
                Text(
                    text = subtitleText,
                    style = GeoMeNowType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        TextButton(onClick = onAction) {
            Text(
                text = stringResource(actionRes),
                style = GeoMeNowType.Caption,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = GeoIcons.Forward,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun PropertyImage(
    property: PropertySummary,
    modifier: Modifier = Modifier
) {
    val networkUrl = PropertyImageResolver.networkUrlOrNull(property.thumbnailUrl)
    if (networkUrl != null) {
        AsyncImage(
            model = networkUrl,
            contentDescription = stringResource(
                R.string.home_property_image_content_description,
                property.title
            ),
            modifier = modifier,
            contentScale = ContentScale.Crop,
            fallback = painterResource(PropertyImageResolver.drawableResFor(property)),
            error = painterResource(PropertyImageResolver.drawableResFor(property))
        )
    } else {
        Image(
            painter = painterResource(PropertyImageResolver.drawableResFor(property)),
            contentDescription = stringResource(
                R.string.home_property_image_content_description,
                property.title
            ),
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun PropertySpecs(property: PropertySummary) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        property.beds?.let {
            SpecItem(icon = GeoIcons.Bed, text = stringResource(R.string.home_beds, it))
        }
        property.baths?.let {
            SpecItem(icon = GeoIcons.Bath, text = stringResource(R.string.home_baths, it))
        }
        property.sqft?.let {
            SpecItem(icon = GeoIcons.Sqft, text = stringResource(R.string.home_sqft, it))
        }
    }
}

@Composable
private fun SpecItem(icon: ImageVector, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(12.dp)
        )
        Text(text = text, style = GeoMeNowType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun IconBubble(
    icon: ImageVector,
    container: Color,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun HomeLoading() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
        Text(
            text = stringResource(R.string.home_loading),
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun HomeError(message: String, onRetry: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Large,
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Column(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp5),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            Text(text = message, color = MaterialTheme.colorScheme.onErrorContainer)
            GeoPrimaryButton(text = stringResource(R.string.home_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun HomeEmpty(onOpenExplore: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Large,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp5),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            Text(
                text = stringResource(R.string.home_empty_title),
                style = GeoMeNowType.HeadingM,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.home_empty_body),
                style = GeoMeNowType.Body,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GeoPrimaryButton(text = stringResource(R.string.home_view_all), onClick = onOpenExplore)
        }
    }
}


@Composable
private fun preferenceChipLabel(chip: PreferenceChip): String = when (chip.id.lowercase(Locale.US)) {
    "near_work" -> stringResource(R.string.home_chip_near_work)
    "under_budget" -> stringResource(R.string.home_chip_under_budget)
    else -> chip.label
}

@Composable
private fun homeBadgeLabel(badge: String): String = when (badge.lowercase(Locale.US)) {
    "smart" -> stringResource(R.string.home_badge_smart)
    "live" -> stringResource(R.string.home_badge_live)
    else -> badge.replaceFirstChar { it.titlecase(Locale.getDefault()) }
}

@Composable
private fun priceLabel(price: Money, apiPriceLabel: String? = null): String {
    if (!apiPriceLabel.isNullOrBlank()) return apiPriceLabel
    val amount = NumberFormat.getIntegerInstance(Locale.US).format(price.amount.toLong())
    val symbol = when (price.currency.uppercase(Locale.US)) {
        "USD" -> "$"
        "SAR" -> "SAR "
        "AED" -> "AED "
        "EUR" -> "€"
        "GBP" -> "£"
        else -> if (price.currency.isNotBlank()) "${price.currency} " else "$"
    }
    val periodSuffix = when (price.period?.lowercase(Locale.US)) {
        "month" -> "/" + stringResource(R.string.home_price_period_month)
        "year" -> "/" + stringResource(R.string.home_price_period_year)
        "week" -> "/" + stringResource(R.string.home_price_period_week)
        else -> ""
    }
    return "$symbol$amount$periodSuffix"
}

private fun oneDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun HomeScreenPreview() {
    GeoMeNowTheme {
        HomeScreen(
            state = previewHomeState(),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onOpenExplore = {},
            onOpenArView = {},
            onOpenPropertyAr = {},
            onOpenProperty = {},
            onOpenSaved = {},
            onOpenArHistory = {},
            onOpenAiAssistant = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun HomeScreenDarkPreview() {
    GeoMeNowTheme(darkTheme = true) {
        HomeScreen(
            state = previewHomeState(),
            onSearchQueryChange = {},
            onCategorySelected = {},
            onOpenExplore = {},
            onOpenArView = {},
            onOpenPropertyAr = {},
            onOpenProperty = {},
            onOpenSaved = {},
            onOpenArHistory = {},
            onOpenAiAssistant = {},
            onRetry = {}
        )
    }
}

private fun previewHomeState() = HomeUiState(
    feed = HomeFeed(
        greeting = HomeGreeting(timeOfDay = "morning", displayName = "Alex"),
        gpsActive = true,
        arLaunch = HomeArLaunchCard(nearbyCount = 14, radiusMeters = 800, scanReady = true),
        aiCard = HomeAiCard(
            headline = "Based on your commute and budget, Downtown District is your best match right now.",
            badges = listOf("smart", "live"),
            cta = "find_best_area"
        ),
        preferenceChips = listOf(
            PreferenceChip(id = "near_work", label = "Near Work", matched = true),
            PreferenceChip(id = "under_budget", label = "Under Budget", matched = true)
        ),
        activeMode = TransactionMode.RENT
    ),
    nearbyProperties = listOf(
        PropertySummary(
            id = "p_maple_street_condo",
            title = "Maple Street Condo",
            address = "45 Maple St",
            distanceMeters = 320.0,
            price = Money(2100.0, "USD", "month"),
            beds = 2,
            baths = 1,
            sqft = 780,
            propertyType = PropertyType.CONDO,
            badges = listOf(PropertyBadge.AR_READY)
        ),
        PropertySummary(
            id = "p_riverside_apartment",
            title = "Riverside Apartment",
            address = "124 Water St",
            distanceMeters = 450.0,
            price = Money(2400.0, "USD", "month"),
            beds = 2,
            baths = 1,
            sqft = 860,
            propertyType = PropertyType.APARTMENT,
            badges = listOf(PropertyBadge.AR_READY)
        )
    )
)
