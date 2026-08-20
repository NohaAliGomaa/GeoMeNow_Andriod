package com.noha.geomenow.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.config.ARConfig
import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.home.GetHomeFeedParams
import com.noha.geomenow.domain.usecase.home.GetHomeFeedUseCase
import com.noha.geomenow.domain.usecase.property.GetNearbyPropertiesParams
import com.noha.geomenow.domain.usecase.property.GetNearbyPropertiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val feed: HomeFeed? = null,
    val nearbyProperties: List<PropertySummary> = emptyList(),
    val recentlyViewed: List<PropertySummary> = emptyList(),

    /** Radius the server actually applied, in km. Null or 0 means unlimited. */
    val nearbyRadiusKm: Double? = null,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedCategoryIndex: Int = 1
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeFeed: GetHomeFeedUseCase,
    private val getNearbyProperties: GetNearbyPropertiesUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var lastLat: Double? = null
    private var lastLng: Double? = null

    fun load(lat: Double, lng: Double) {
        lastLat = lat
        lastLng = lng

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val feedResult = getHomeFeed(GetHomeFeedParams(lat, lng))
            val nearbyResult = getNearbyProperties(
                GetNearbyPropertiesParams(lat = lat, lng = lng, radiusMeters = 1609, limit = 10)
            )
            val historyResult = userRepository.getHistory(limit = 20)

            val feed = when (feedResult) {
                is DataResult.Success -> feedResult.data
                is DataResult.Error -> null
            }
            val nearby = when (nearbyResult) {
                is DataResult.Success -> nearbyResult.data.properties
                is DataResult.Error -> emptyList()
            }
            val recentlyViewed = when (historyResult) {
                is DataResult.Success -> historyResult.data.items.filter {
                    it.id.isNotBlank() && it.title.isNotBlank()
                }
                is DataResult.Error -> emptyList()
            }
            val radiusKm = when (nearbyResult) {
                is DataResult.Success -> nearbyResult.data.discoveryRadiusKm
                is DataResult.Error -> null
            }
            val error = when {
                nearbyResult is DataResult.Error && nearby.isEmpty() -> nearbyResult.error.userMessage
                feedResult is DataResult.Error && feed == null && nearby.isEmpty() ->
                    feedResult.error.userMessage
                else -> null
            }

            allNearbyProperties = nearby
            _uiState.update {
                it.copy(
                    isLoading = false,
                    feed = feed?.withLiveArLaunchCard(nearby),
                    nearbyProperties = nearby,
                    recentlyViewed = recentlyViewed,
                    nearbyRadiusKm = radiusKm,
                    errorMessage = error
                )
            }
            applyFilters()
        }
    }

    fun retry() {
        val lat = lastLat ?: return
        val lng = lastLng ?: return
        load(lat, lng)
    }

    fun onSearchQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
        applyFilters()
    }

    fun onCategorySelected(index: Int) {
        _uiState.update { it.copy(selectedCategoryIndex = index) }
        applyFilters()
    }

    private var allNearbyProperties: List<PropertySummary> = emptyList()

    private fun applyFilters() {
        val state = _uiState.value
        val query = state.searchQuery.trim()
        val categoryListingType: String? = when (state.selectedCategoryIndex) {
            0 -> "buy"
            1 -> "rent"
            2 -> "commercial"
            3 -> "new_project"
            else -> null
        }

        val filtered = allNearbyProperties.filter { p ->
            val listing = p.listingType.orEmpty()
            val matchesCategory = categoryListingType == null ||
                listing.equals(categoryListingType, ignoreCase = true) ||
                (categoryListingType == "buy" && listing.equals("sale", ignoreCase = true)) ||
                (categoryListingType == "commercial" && p.propertyTypeName.equals("commercial", ignoreCase = true))
            val matchesSearch = p.matchesQuery(query)
            matchesCategory && matchesSearch
        }
        _uiState.update { it.copy(nearbyProperties = filtered) }
    }

    /**
     * The AR card count is taken from the live nearby result measured against the
     * radius AR discovery actually uses, so the card matches the radar.
     */
    private fun HomeFeed.withLiveArLaunchCard(nearby: List<PropertySummary>): HomeFeed {
        val card = arLaunch ?: return this
        val inArRange = nearby.count {
            (it.distanceMeters ?: Double.MAX_VALUE) <= ARConfig.RADAR_RADIUS_METERS
        }
        return copy(
            arLaunch = card.copy(
                nearbyCount = inArRange,
                radiusMeters = ARConfig.RADAR_RADIUS_METERS.toInt(),
                scanReady = inArRange > 0
            )
        )
    }
}
