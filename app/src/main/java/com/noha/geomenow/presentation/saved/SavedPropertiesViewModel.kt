package com.noha.geomenow.presentation.saved

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesParams
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SavedPropertiesUiState(
    val isLoading: Boolean = false,
    val isMutating: Boolean = false,
    val properties: List<PropertySummary> = emptyList(),
    val totalCount: Int = 0,
    val searchQuery: String = "",
    val errorMessage: String? = null
) {
    val filteredProperties: List<PropertySummary>
        get() {
            val query = searchQuery.trim().lowercase()
            if (query.isEmpty()) return properties
            return properties.filter {
                it.title.lowercase().contains(query) ||
                    it.address.orEmpty().lowercase().contains(query)
            }
        }
    val isEmpty: Boolean get() = !isLoading && errorMessage == null && properties.isEmpty()
}

@HiltViewModel
class SavedPropertiesViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val getSavedProperties: GetSavedPropertiesUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val session = GeoMeNowSession(context)
    private val _uiState = MutableStateFlow(SavedPropertiesUiState(isLoading = true))
    val uiState: StateFlow<SavedPropertiesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun load() {
        viewModelScope.launch {
            if (session.isGuest) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        properties = emptyList(),
                        totalCount = 0,
                        errorMessage = null
                    )
                }
                return@launch
            }
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = getSavedProperties(GetSavedPropertiesParams(limit = 50))) {
                is DataResult.Success -> {
                    val items = result.data.items
                    val total = result.data.meta.total ?: items.size
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            properties = items,
                            totalCount = total,
                            errorMessage = null
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            properties = emptyList(),
                            totalCount = 0,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }

    fun toggleSaved(propertyId: String) {
        if (session.isGuest) return
        viewModelScope.launch {
            val current = _uiState.value.properties.find { it.id == propertyId } ?: return@launch
            _uiState.update { it.copy(isMutating = true) }
            val result = if (current.isSaved) {
                userRepository.unsaveProperty(propertyId)
            } else {
                when (val saveResult = userRepository.saveProperty(propertyId)) {
                    is DataResult.Success -> DataResult.Success(Unit)
                    is DataResult.Error -> saveResult
                }
            }
            when (result) {
                is DataResult.Success -> {
                    load()
                    _uiState.update { it.copy(isMutating = false) }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }

    fun removeProperty(propertyId: String) {
        if (session.isGuest) return
        viewModelScope.launch {
            _uiState.update { it.copy(isMutating = true) }
            when (val result = userRepository.unsaveProperty(propertyId)) {
                is DataResult.Success -> {
                    load()
                    _uiState.update { it.copy(isMutating = false) }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isMutating = false,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }
}
