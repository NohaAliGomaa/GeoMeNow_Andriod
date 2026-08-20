package com.noha.geomenow.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.AreaOption
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyTypeOption
import com.noha.geoarlearning.domain.geomenow.model.search.SearchFilter
import com.noha.geoarlearning.domain.geomenow.model.search.PropertySort
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.repository.SearchRepository
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.property.SearchPropertiesParams
import com.noha.geomenow.domain.usecase.property.SearchPropertiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.data.session.resolveGeoMeNowCoordinates
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val selectedFilterIndex: Int = -1,
    val propertyTypes: Set<String> = emptySet(),
    val priceMax: Double? = null,
    val bedsMin: Int? = null,
    val selectedAreaId: String? = null,
    val radiusMeters: Int = 500,
    val sort: PropertySort = PropertySort.BEST_MATCH,
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val properties: List<PropertySummary> = emptyList(),
    val propertyTypeOptions: List<PropertyTypeOption> = emptyList(),
    val areaOptions: List<AreaOption> = emptyList(),
    val meta: PaginationMeta = PaginationMeta(),
    val errorMessage: String? = null,
    val recentSearches: List<String> = emptyList(),
    val savedSearchCount: Int = 0
) {
    val totalResults: Int get() = meta.total ?: properties.size
    val canLoadMore: Boolean get() = meta.hasMore && meta.nextCursor != null
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchProperties: SearchPropertiesUseCase,
    private val propertyRepository: PropertyRepository,
    private val userRepository: UserRepository,
    private val searchRepository: SearchRepository,
    @param:ApplicationContext private val appContext: Context
) : ViewModel() {

    private val session = GeoMeNowSession(appContext)

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadHistory()
        loadFilterOptions()
        search(reset = true)
    }

    private fun loadFilterOptions() {
        viewModelScope.launch {
            val types = propertyRepository.getPropertyTypes()
            val areas = propertyRepository.getAreas()
            _uiState.update {
                it.copy(
                    propertyTypeOptions =
                        (types as? DataResult.Success)?.data ?: it.propertyTypeOptions,
                    areaOptions = (areas as? DataResult.Success)?.data ?: it.areaOptions
                )
            }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            val recent = searchRepository.getRecentSearches()
            val saved = searchRepository.getSavedSearches()
            _uiState.update {
                it.copy(
                    recentSearches = (recent as? DataResult.Success)?.data?.map { item -> item.query } ?: emptyList(),
                    savedSearchCount = (saved as? DataResult.Success)?.data?.size ?: 0
                )
            }
        }
    }

    fun onQueryChange(value: String) {
        _uiState.update { it.copy(query = value) }
        search(reset = true, debounceMs = 300)
    }

    fun onFilterSelected(index: Int) {
        _uiState.update { it.copy(selectedFilterIndex = index) }
    }

    fun applyFilters(
        propertyTypes: Set<String>,
        priceMax: Double?,
        bedsMin: Int?,
        areaId: String?,
        radiusMeters: Int,
        sort: PropertySort
    ) {
        _uiState.update {
            it.copy(
                propertyTypes = propertyTypes,
                priceMax = priceMax,
                bedsMin = bedsMin,
                selectedAreaId = areaId,
                radiusMeters = radiusMeters,
                sort = sort
            )
        }
        search(reset = true)
    }


    fun toggleSaved(propertyId: String) {
        if (session.isGuest) return
        viewModelScope.launch {
            val current = _uiState.value.properties.find { it.id == propertyId } ?: return@launch
            val result = if (current.isSaved) {
                userRepository.unsaveProperty(propertyId)
            } else {
                when (val saveResult = userRepository.saveProperty(propertyId)) {
                    is DataResult.Success -> DataResult.Success(Unit)
                    is DataResult.Error -> saveResult
                }
            }
            if (result is DataResult.Success) {
                _uiState.update { state ->
                    state.copy(
                        properties = state.properties.map {
                            if (it.id == propertyId) it.copy(isSaved = !current.isSaved) else it
                        }
                    )
                }
            }
        }
    }

    fun resetFilters() {
        _uiState.update {
            it.copy(
                query = "",
                selectedFilterIndex = -1,
                propertyTypes = emptySet(),
                priceMax = null,
                bedsMin = null,
                selectedAreaId = null,
                radiusMeters = 500,
                sort = PropertySort.BEST_MATCH
            )
        }
        search(reset = true)
    }

    fun saveCurrentSearch() {
        if (session.isGuest) return
        val state = _uiState.value
        val name = state.query.trim().ifBlank { "Saved search" }
        viewModelScope.launch {
            when (
                val result = searchRepository.createSavedSearch(
                    com.noha.geoarlearning.domain.geomenow.model.search.CreateSavedSearchRequest(
                        name = name,
                        filters = SearchFilter(
                            query = state.query.trim().ifBlank { null },
                            types = state.propertyTypes.toList(),
                            priceMax = state.priceMax,
                            bedsMin = state.bedsMin,
                            area = state.selectedAreaId
                        )
                    )
                )
            ) {
                is DataResult.Success -> loadHistory()
                is DataResult.Error -> _uiState.update { it.copy(errorMessage = result.error.userMessage) }
            }
        }
    }

    fun retry() {
        search(reset = true)
    }

    fun loadMore() {
        if (!_uiState.value.canLoadMore || _uiState.value.isLoadingMore) return
        search(reset = false)
    }

    private fun search(reset: Boolean, debounceMs: Long = 0) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            val current = _uiState.value
            _uiState.update {
                if (reset) {
                    it.copy(isLoading = true, errorMessage = null)
                } else {
                    it.copy(isLoadingMore = true, errorMessage = null)
                }
            }

            val coordinates = resolveGeoMeNowCoordinates(appContext)
            if (coordinates == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        errorMessage = "Current location is unavailable."
                    )
                }
                return@launch
            }
            val result = searchProperties(
                SearchPropertiesParams(
                    filter = SearchFilter(
                        query = current.query.trim().ifBlank { null },
                        latitude = coordinates.latitude,
                        longitude = coordinates.longitude,
                        types = current.propertyTypes.toList(),
                        priceMax = current.priceMax,
                        bedsMin = current.bedsMin,
                        area = current.selectedAreaId,
                        radiusMeters = current.radiusMeters,
                        sort = current.sort
                    ),
                    cursor = if (reset) null else current.meta.nextCursor,
                    limit = 20
                )
            )

            when (result) {
                is DataResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        properties = if (reset) {
                            result.data.items
                        } else {
                            it.properties + result.data.items
                        },
                        meta = result.data.meta,
                        errorMessage = null
                    )
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        errorMessage = result.error.userMessage
                    )
                }
            }
        }
    }
}
