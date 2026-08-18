package com.noha.geomenow.presentation.property

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.property.GetPropertyDetailParams
import com.noha.geomenow.domain.usecase.property.GetPropertyDetailUseCase
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geomenow.navigation.GeoMeNowRoutes
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import com.noha.geomenow.data.session.GeoMeNowSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PropertyDetailsUiState(
    val propertyId: String = "",
    val isLoading: Boolean = false,
    val property: Property? = null,
    val similarProperties: List<PropertySummary> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class PropertyDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPropertyDetail: GetPropertyDetailUseCase,
    private val propertyRepository: PropertyRepository,
    private val userRepository: UserRepository,
    @ApplicationContext context: Context
) : ViewModel() {
    private val session = GeoMeNowSession(context)


    private val propertyId: String =
        savedStateHandle.get<String>(GeoMeNowRoutes.Args.PROPERTY_ID).orEmpty()

    private val _uiState = MutableStateFlow(PropertyDetailsUiState(propertyId = propertyId))
    val uiState: StateFlow<PropertyDetailsUiState> = _uiState.asStateFlow()

    init {
        load()
    }


    fun toggleSaved() {
        val property = _uiState.value.property ?: return
        val wasSaved = property.isSaved

        // Optimistic state makes the button visibly toggle immediately. A
        // failed live request rolls the UI back.
        _uiState.update {
            it.copy(
                property = property.copy(isSaved = !wasSaved),
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val result = if (wasSaved) {
                userRepository.unsaveProperty(property.id)
            } else {
                when (val save = userRepository.saveProperty(property.id)) {
                    is DataResult.Success -> DataResult.Success(Unit)
                    is DataResult.Error -> save
                }
            }
            if (result is DataResult.Error) {
                _uiState.update {
                    it.copy(
                        property = it.property?.copy(isSaved = wasSaved),
                        errorMessage = result.error.userMessage
                    )
                }
            }
        }
    }

    fun load() {
        if (propertyId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = null,
                    property = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = getPropertyDetail(
                    GetPropertyDetailParams(
                        propertyId = propertyId,
                        lat = session.locationLatitude,
                        lng = session.locationLongitude
                    )
                )
            ) {
                is DataResult.Success -> _uiState.update {
                    it.copy(isLoading = false, property = result.data)
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.error.userMessage)
                }
            }
            if (_uiState.value.property != null) {
                when (val similar = propertyRepository.getRelated(propertyId, limit = 6)) {
                    is DataResult.Success -> _uiState.update {
                        it.copy(similarProperties = similar.data.items)
                    }
                    is DataResult.Error -> Unit
                }
            }
        }
    }
}
