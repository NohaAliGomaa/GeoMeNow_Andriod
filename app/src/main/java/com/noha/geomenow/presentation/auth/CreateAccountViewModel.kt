package com.noha.geomenow.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.RegisterRequest
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.auth.OAuthParams
import com.noha.geomenow.domain.usecase.auth.OAuthUseCase
import com.noha.geomenow.domain.usecase.auth.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateAccountUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val registered: Boolean = false,
    val oauthProvider: OAuthProvider? = null
)

@HiltViewModel
class CreateAccountViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val oauthUseCase: OAuthUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreateAccountUiState())
    val uiState: StateFlow<CreateAccountUiState> = _uiState.asStateFlow()

    fun onFullNameChange(v: String) = _uiState.update { it.copy(fullName = v, errorMessage = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, errorMessage = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, errorMessage = null) }
    fun onConfirmPasswordChange(v: String) = _uiState.update { it.copy(confirmPassword = v, errorMessage = null) }
    fun onTermsChanged(v: Boolean) = _uiState.update { it.copy(acceptedTerms = v, errorMessage = null) }

    fun register() {
        val s = _uiState.value
        if (s.fullName.isBlank() || s.email.isBlank() || s.password.isBlank() || s.confirmPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.auth_complete_fields)) }
            return
        }
        if (s.password != s.confirmPassword) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.auth_passwords_mismatch)) }
            return
        }
        if (!s.acceptedTerms) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.auth_must_agree)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (
                val result = registerUseCase(
                    RegisterRequest(s.fullName.trim(), s.email.trim(), s.password, s.acceptedTerms)
                )
            ) {
                is DataResult.Success -> _uiState.update { it.copy(isLoading = false, registered = true) }
                is DataResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.error.userMessage) }
            }
        }
    }

    fun setOAuthError(message: String) {
        _uiState.update {
            it.copy(isLoading = false, oauthProvider = null, errorMessage = message)
        }
    }

    fun onAppleSignInClicked() {
        _uiState.update {
            it.copy(errorMessage = context.getString(R.string.auth_oauth_apple_android))
        }
    }

    fun onGoogleSignInClicked() {
        _uiState.update {
            it.copy(errorMessage = context.getString(R.string.auth_oauth_need_sdk))
        }
    }

    /** Call after Google/Apple SDK returns an ID token. */
    fun completeOAuth(provider: OAuthProvider, idToken: String, fullName: String? = null) {
        if (idToken.isBlank()) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.auth_oauth_no_token)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, oauthProvider = provider, errorMessage = null) }
            when (
                val result = oauthUseCase(
                    OAuthParams(
                        provider = provider,
                        request = OAuthRequest(idToken = idToken, fullName = fullName)
                    )
                )
            ) {
                is DataResult.Success -> _uiState.update {
                    it.copy(isLoading = false, oauthProvider = null, registered = true)
                }
                is DataResult.Error -> _uiState.update {
                    it.copy(isLoading = false, oauthProvider = null, errorMessage = result.error.userMessage)
                }
            }
        }
    }
}
