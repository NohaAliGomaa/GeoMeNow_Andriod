package com.noha.geomenow.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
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
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedCategoryIndex: Int = 1
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeFeed: GetHomeFeedUseCase,
    private val getNearbyProperties: GetNearbyPropertiesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var lastLat: Double = 30.0131
    private var lastLng: Double = 31.2089

    fun load(lat: Double, lng: Double) {
        lastLat = lat
        lastLng = lng

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val feedResult = getHomeFeed(GetHomeFeedParams(lat, lng))
            val nearbyResult = getNearbyProperties(
                GetNearbyPropertiesParams(lat = lat, lng = lng, radiusMeters = 1609, limit = 10)
            )

            val feed = when (feedResult) {
                is DataResult.Success -> feedResult.data
                is DataResult.Error -> null
            }
            val nearby = when (nearbyResult) {
                is DataResult.Success -> nearbyResult.data.properties
                is DataResult.Error -> emptyList()
            }
            val error = when {
                feedResult is DataResult.Error -> feedResult.error.userMessage
                nearbyResult is DataResult.Error -> nearbyResult.error.userMessage
                else -> null
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    feed = feed,
                    nearbyProperties = nearby,
                    errorMessage = error.takeIf { feed == null && nearby.isEmpty() }
                )
            }
        }
    }

    fun retry() {
        load(lastLat, lastLng)
    }

    fun onSearchQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun onCategorySelected(index: Int) {
        _uiState.update { it.copy(selectedCategoryIndex = index) }
    }
}
