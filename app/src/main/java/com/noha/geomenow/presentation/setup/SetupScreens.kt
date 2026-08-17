package com.noha.geomenow.presentation.setup

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.user.BudgetRange
import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.domain.usecase.profile.UpdateUserPreferencesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Composable
fun SetupStepRoute(
    step: Int,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    onSkip: (() -> Unit)? = null,
    onGoHome: (() -> Unit)? = null
) {
    when (step) {
        1 -> PreferencesSetup(onContinue, onSkip)
        2 -> BudgetSetup(onContinue, onBack)
        3 -> LifestyleSetup(onContinue, onBack)
        4 -> CameraPermissionSetup(onContinue, onBack)
        5 -> LocationPermissionSetup(onContinue, onBack)
        6 -> VpsPermissionSetup(onContinue, onBack)
        else -> SetupCompletionRoute(
            onLaunchAr = onContinue,
            onGoHome = onGoHome ?: onContinue,
            onBack = onBack
        )
    }
}

@HiltViewModel
class SetupCompletionViewModel @Inject constructor(
    private val updatePreferences: UpdateUserPreferencesUseCase
) : ViewModel() {
    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()

    fun save(context: android.content.Context, onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (_saving.value) return
        val session = GeoMeNowSession(context)
        val period = if (session.draftTransactionModes.contains("RENT") && !session.draftTransactionModes.contains("BUY")) {
            "month"
        } else {
            null
        }
        val preferences = UserPreferences(
            transactionModes = session.draftTransactionModes.mapNotNull { runCatching { TransactionMode.valueOf(it) }.getOrNull() },
            budget = BudgetRange(session.draftBudgetMin, session.draftBudgetMax, "USD", period),
            preferredAreas = session.draftPreferredAreas,
            propertyTypes = session.draftPropertyTypes,
            interests = session.draftInterests
        )
        viewModelScope.launch {
            _saving.value = true
            when (val result = updatePreferences(preferences)) {
                is DataResult.Success -> {
                    session.markSetupCompleted()
                    _saving.value = false
                    onSuccess()
                }
                is DataResult.Error -> {
                    _saving.value = false
                    onError(result.error.userMessage)
                }
            }
        }
    }
}
