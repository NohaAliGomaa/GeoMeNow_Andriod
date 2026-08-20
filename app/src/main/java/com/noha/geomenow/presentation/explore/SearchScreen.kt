package com.noha.geomenow.presentation.explore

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geoarlearning.domain.geomenow.model.search.PropertySort
import com.noha.geomenow.designsystem.component.GeoFilterChip
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoPropertyListingCard
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.component.GeoSearchField
import com.noha.geomenow.designsystem.component.GeoSecondaryButton
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import java.util.Locale

@Composable
fun SearchRoute(
    onOpenProperty: (String) -> Unit,
    onOpenArView: () -> Unit,
    onOpenPropertyAr: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onOpenFilters: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    /** null = closed; "full" = all filters; 0..3 = chip sheets; "sort" = sort only */
    var filterSheet by remember { mutableStateOf<String?>(null) }
    SearchScreen(
        state = state,
        onQueryChange = viewModel::onQueryChange,
        onFilterSelected = { index ->
            viewModel.onFilterSelected(index)
            filterSheet = index.toString()
        },
        onOpenProperty = onOpenProperty,
        onOpenArView = onOpenArView,
        onOpenPropertyAr = onOpenPropertyAr,
        onNavigate = onNavigate,
        onToggleSaved = viewModel::toggleSaved,
        onOpenFilters = { filterSheet = "full" },
        onOpenSort = { filterSheet = "sort" },
        onRetry = viewModel::retry,
        onResetFilters = viewModel::resetFilters,
        onLoadMore = viewModel::loadMore,
        onSaveSearch = viewModel::saveCurrentSearch
    )
    filterSheet?.let { sheet ->
        SearchFiltersDialog(
            state = state,
            section = when (sheet) {
                "0" -> FilterSection.TYPE
                "1" -> FilterSection.PRICE
                "2" -> FilterSection.BEDS
                "3" -> FilterSection.AREA
                "sort" -> FilterSection.SORT
                else -> FilterSection.FULL
            },
            onDismiss = { filterSheet = null },
            onApply = { types, priceMax, bedsMin, areaId, radius, sort ->
                viewModel.applyFilters(types, priceMax, bedsMin, areaId, radius, sort)
                filterSheet = null
            }
        )
    }
}

private enum class FilterSection { FULL, TYPE, PRICE, BEDS, AREA, SORT }

@Composable
fun SearchScreen(
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onFilterSelected: (Int) -> Unit,
    onOpenProperty: (String) -> Unit,
    onOpenArView: () -> Unit,
    onOpenPropertyAr: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onToggleSaved: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenSort: () -> Unit = onOpenFilters,
    onRetry: () -> Unit,
    onResetFilters: () -> Unit = {},
    onLoadMore: () -> Unit,
    onSaveSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    GeoPullToRefresh(
        isRefreshing = state.isLoading && state.properties.isNotEmpty(),
        onRefresh = onRetry,
        modifier = modifier.background(MaterialTheme.colorScheme.background)
    ) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = GeoMeNowSpacing.Sp4,
            top = GeoMeNowSpacing.Sp4,
            end = GeoMeNowSpacing.Sp4,
            bottom = GeoMeNowSpacing.Sp8
        ),
        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
    ) {
        item {
            SearchTopBar(
                query = state.query,
                onQueryChange = onQueryChange,
                onOpenFilters = onOpenFilters
            )
        }
        item {
            SearchHistoryRows(state.recentSearches, state.savedSearchCount, onSaveSearch)
        }
        item {
            SearchFilterRow(
                selectedIndex = state.selectedFilterIndex,
                onFilterSelected = onFilterSelected
            )
        }
        item {
            SearchResultsHeader(
                count = state.totalResults,
                onSort = onOpenSort
            )
        }
        when {
            state.isLoading && state.properties.isEmpty() -> item { SearchLoading() }
            state.errorMessage != null -> item {
                SearchError(message = state.errorMessage, onRetry = onRetry)
            }
            state.properties.isEmpty() -> item {
                SearchEmpty(onResetFilters = onResetFilters, onExploreNearby = onOpenArView)
            }
            else -> {
                items(state.properties, key = { it.id }) { property ->
                    GeoPropertyListingCard(
                        property = property,
                        onOpenProperty = { onOpenProperty(property.id) },
                        onOpenArView = { onOpenPropertyAr(property.id) },
                        onNavigate = { onNavigate(property.id) },
                        onToggleSaved = { onToggleSaved(property.id) }
                    )
                }
                if (state.canLoadMore) {
                    item {
                        GeoSecondaryButton(
                            text = if (state.isLoadingMore) {
                                stringResource(R.string.search_loading)
                            } else {
                                stringResource(R.string.search_load_more)
                            },
                            onClick = onLoadMore,
                            enabled = !state.isLoadingMore
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun SearchFiltersDialog(
    state: SearchUiState,
    section: FilterSection,
    onDismiss: () -> Unit,
    onApply: (Set<String>, Double?, Int?, String?, Int, PropertySort) -> Unit
) {
    var selectedTypes by remember(state.propertyTypes) { mutableStateOf(state.propertyTypes) }
    var priceMax by remember(state.priceMax) { mutableStateOf(state.priceMax ?: 8000.0) }
    var beds by remember(state.bedsMin) { mutableStateOf(state.bedsMin ?: 0) }
    var selectedAreaId by remember(state.selectedAreaId) { mutableStateOf(state.selectedAreaId) }
    var radius by remember(state.radiusMeters) { mutableStateOf(state.radiusMeters.toFloat()) }
    var sort by remember(state.sort) { mutableStateOf(state.sort) }
    val types = state.propertyTypeOptions
    val title = when (section) {
        FilterSection.FULL -> stringResource(R.string.search_filters_title)
        FilterSection.TYPE -> stringResource(R.string.search_filter_type)
        FilterSection.PRICE -> stringResource(R.string.search_filter_price)
        FilterSection.BEDS -> stringResource(R.string.search_filter_beds_baths)
        FilterSection.AREA -> stringResource(R.string.search_filter_area)
        FilterSection.SORT -> stringResource(R.string.search_sort_title)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (section == FilterSection.FULL) {
                    SearchHistoryRows(state.recentSearches, state.savedSearchCount)
                }
                if (section == FilterSection.FULL || section == FilterSection.TYPE) {
                    Text(stringResource(R.string.search_property_type), style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(types) { type ->
                            GeoFilterChip(
                                label = type.name,
                                selected = type.id in selectedTypes,
                                onClick = {
                                    selectedTypes = if (type.id in selectedTypes) {
                                        selectedTypes - type.id
                                    } else {
                                        selectedTypes + type.id
                                    }
                                },
                                showCheckWhenSelected = false
                            )
                        }
                    }
                }
                if (section == FilterSection.FULL || section == FilterSection.PRICE) {
                    Text(stringResource(R.string.search_max_price, priceMax.toInt()))
                    Slider(
                        value = priceMax.toFloat(),
                        onValueChange = { priceMax = it.toDouble() },
                        valueRange = 800f..8000f
                    )
                }
                if (section == FilterSection.FULL || section == FilterSection.BEDS) {
                    Text(
                        stringResource(
                            R.string.search_min_beds,
                            if (beds == 0) stringResource(R.string.search_any) else "$beds"
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (0..4).forEach { count ->
                            Surface(
                                onClick = { beds = count },
                                shape = CircleShape,
                                color = if (beds == count) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral100
                            ) {
                                Text(
                                    if (count == 0) stringResource(R.string.search_any) else "$count+",
                                    color = if (beds == count) Color.White else Color.Black,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
                if (section == FilterSection.FULL || section == FilterSection.AREA) {
                    if (state.areaOptions.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.areaOptions, key = { it.id }) { area ->
                                GeoFilterChip(
                                    label = listOfNotNull(area.name, area.city)
                                        .distinct()
                                        .joinToString(", "),
                                    selected = selectedAreaId == area.id,
                                    onClick = {
                                        selectedAreaId =
                                            if (selectedAreaId == area.id) null else area.id
                                    },
                                    showCheckWhenSelected = false
                                )
                            }
                        }
                    }
                    Text(stringResource(R.string.search_radius, radius.toInt()))
                    Slider(value = radius, onValueChange = { radius = it }, valueRange = 100f..5000f)
                }
                if (section == FilterSection.FULL || section == FilterSection.SORT) {
                    Text(stringResource(R.string.search_sort_title), style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PropertySort.entries.size) { index ->
                            val option = PropertySort.entries[index]
                            GeoFilterChip(
                                label = localizedSort(option),
                                selected = option == sort,
                                onClick = { sort = option },
                                showCheckWhenSelected = false
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onApply(
                        selectedTypes,
                        priceMax,
                        beds.takeIf { it > 0 },
                        selectedAreaId,
                        radius.toInt(),
                        sort
                    )
                }
            ) { Text(stringResource(R.string.search_apply)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.search_cancel)) }
        }
    )
}

@Composable
private fun localizedPropertyType(type: String): String = when (type) {
    "apartment" -> stringResource(R.string.search_type_apartment)
    "townhouse" -> stringResource(R.string.search_type_townhouse)
    "condo" -> stringResource(R.string.search_type_condo)
    "loft" -> stringResource(R.string.search_type_loft)
    "penthouse" -> stringResource(R.string.search_type_penthouse)
    "new_project" -> stringResource(R.string.search_type_new_project)
    else -> type.replace('_', ' ').replaceFirstChar { it.uppercase() }
}

@Composable
private fun localizedSort(sort: PropertySort): String = when (sort) {
    PropertySort.BEST_MATCH -> stringResource(R.string.search_sort_best_match)
    PropertySort.DISTANCE -> stringResource(R.string.search_sort_distance)
    PropertySort.PRICE_ASC -> stringResource(R.string.search_sort_price_asc)
    PropertySort.PRICE_DESC -> stringResource(R.string.search_sort_price_desc)
    PropertySort.NEWEST -> stringResource(R.string.search_sort_newest)
}

@Composable
private fun SearchTopBar(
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
private fun SearchHistoryRows(recent: List<String>, savedCount: Int, onSaveSearch: () -> Unit = {}) {
    if (recent.isEmpty() && savedCount == 0) {
        TextButton(onClick = onSaveSearch, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.search_save_current))
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        if (recent.isNotEmpty()) {
            HistoryRow(
                icon = GeoIcons.Refresh,
                label = stringResource(R.string.search_recent_searches),
                value = recent.take(2).joinToString(", ")
            )
        }
        if (savedCount > 0) {
            HistoryRow(
                icon = GeoIcons.FavoriteFilled,
                label = stringResource(R.string.search_saved_searches),
                value = stringResource(R.string.search_saved_searches_count, savedCount)
            )
        }
        TextButton(onClick = onSaveSearch) {
            Text(stringResource(R.string.search_save_current))
        }
    }
}

@Composable
private fun HistoryRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(text = label, style = GeoMeNowType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(text = value, style = GeoMeNowType.Caption, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun SearchFilterRow(
    selectedIndex: Int,
    onFilterSelected: (Int) -> Unit
) {
    val filters = listOf(
        R.string.search_filter_type,
        R.string.search_filter_price,
        R.string.search_filter_beds_baths,
        R.string.search_filter_area
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        items(filters.size) { index ->
            GeoFilterChip(
                label = stringResource(filters[index]),
                selected = selectedIndex == index,
                onClick = { onFilterSelected(index) },
                showCheckWhenSelected = false
            )
        }
    }
}

@Composable
private fun SearchResultsHeader(count: Int, onSort: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.search_results_count, count),
                style = GeoMeNowType.HeadingM,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.search_results_subtitle),
                style = GeoMeNowType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        GeoSecondaryButton(
            text = stringResource(R.string.search_sort),
            onClick = onSort,
            leadingIcon = GeoIcons.Filter,
            fillMaxWidth = false
        )
    }
}

@Composable
private fun SearchLoading() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
        Text(
            text = stringResource(R.string.search_loading),
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SearchError(message: String, onRetry: () -> Unit) {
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
            GeoPrimaryButton(text = stringResource(R.string.search_retry), onClick = onRetry)
        }
    }
}

@Composable
private fun SearchEmpty(onResetFilters: () -> Unit, onExploreNearby: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = GeoMeNowSpacing.Sp5),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
    ) {
        androidx.compose.foundation.Image(
            painter = androidx.compose.ui.res.painterResource(R.drawable.search_empty_art),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(170.dp)
        )
        Text(
            text = stringResource(R.string.search_empty_title),
            style = GeoMeNowType.HeadingM,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.search_empty_body),
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        GeoPrimaryButton(text = stringResource(R.string.search_reset_filters), onClick = onResetFilters)
        GeoSecondaryButton(text = stringResource(R.string.search_explore_nearby), onClick = onExploreNearby)
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun SearchScreenPreview() {
    GeoMeNowTheme {
        SearchScreen(
            state = previewSearchState(),
            onQueryChange = {},
            onFilterSelected = {},
            onOpenProperty = {},
            onOpenArView = {},
            onOpenPropertyAr = {},
            onNavigate = {},
            onToggleSaved = {},
            onOpenFilters = {},
            onRetry = {},
            onLoadMore = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun SearchScreenDarkPreview() {
    GeoMeNowTheme(darkTheme = true) {
        SearchScreen(
            state = previewSearchState(),
            onQueryChange = {},
            onFilterSelected = {},
            onOpenProperty = {},
            onOpenArView = {},
            onOpenPropertyAr = {},
            onNavigate = {},
            onToggleSaved = {},
            onOpenFilters = {},
            onRetry = {},
            onLoadMore = {}
        )
    }
}

private fun previewSearchState() = SearchUiState(
    properties = listOf(
        PropertySummary(
            id = "p_riverside_apartment",
            title = "Riverside Apartment",
            address = "123 Main St, New York, NY",
            distanceMeters = 320.0,
            price = Money(2400.0, "USD", "month"),
            beds = 2,
            baths = 1,
            sqft = 860,
            propertyType = PropertyType.APARTMENT,
            badges = listOf(PropertyBadge.NEW, PropertyBadge.AR_READY),
            aiMatchPercent = 94,
            isSaved = true
        ),
        PropertySummary(
            id = "p_modern_townhouse",
            title = "Modern Townhouse",
            address = "456 Oak Ave, Brooklyn, NY",
            distanceMeters = 1120.0,
            price = Money(3200.0, "USD", "month"),
            beds = 4,
            baths = 3,
            sqft = 860,
            propertyType = PropertyType.TOWNHOUSE,
            badges = listOf(PropertyBadge.OPEN_HOUSE),
            aiMatchPercent = 91
        )
    )
)
