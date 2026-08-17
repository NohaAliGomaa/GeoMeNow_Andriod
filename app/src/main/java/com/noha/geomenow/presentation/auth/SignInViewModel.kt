package com.noha.geomenow.presentation.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.auth.ForgotPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.LoginRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthRequest
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.auth.ForgotPasswordUseCase
import com.noha.geomenow.domain.usecase.auth.LoginUseCase
import com.noha.geomenow.domain.usecase.auth.OAuthParams
import com.noha.geomenow.domain.usecase.auth.OAuthUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SignInUiState(
    val identifier: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val signedIn: Boolean = false,
    val forgotPasswordSent: Boolean = false,
    val oauthProvider: OAuthProvider? = null
)

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    private val oauthUseCase: OAuthUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onIdentifierChange(value: String) = _uiState.update {
        it.copy(identifier = value, errorMessage = null, forgotPasswordSent = false)
    }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, errorMessage = null) }

    fun signIn() {
        val state = _uiState.value
        if (state.identifier.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.auth_enter_name_password)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = loginUseCase(LoginRequest(state.identifier.trim(), state.password))) {
                is DataResult.Success -> _uiState.update { it.copy(isLoading = false, signedIn = true) }
                is DataResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.error.userMessage) }
            }
        }
    }

    fun forgotPassword() {
        val email = _uiState.value.identifier.trim()
        if (!email.contains("@")) {
            _uiState.update { it.copy(errorMessage = context.getString(R.string.forgot_password_enter_email)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = forgotPasswordUseCase(ForgotPasswordRequest(email))) {
                is DataResult.Success -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.data.message, forgotPasswordSent = true)
                }
                is DataResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.error.userMessage) }
            }
        }
    }

    fun signInWithGoogle() = oauth(OAuthProvider.GOOGLE)
    fun signInWithApple() = oauth(OAuthProvider.APPLE)

    private fun oauth(provider: OAuthProvider) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, oauthProvider = provider, errorMessage = null) }
            try {
                val result = oauthUseCase(
                    OAuthParams(
                        provider = provider,
                        request = OAuthRequest(idToken = "mock_${provider.name.lowercase()}_token")
                    )
                )
                when (result) {
                    is DataResult.Success -> _uiState.update {
                        it.copy(isLoading = false, oauthProvider = null, signedIn = true)
                    }
                    is DataResult.Error -> _uiState.update {
                        it.copy(isLoading = false, oauthProvider = null, errorMessage = result.error.userMessage)
                    }
                }
            } catch (error: Exception) {
                val label = provider.name.lowercase().replaceFirstChar { it.uppercase() }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        oauthProvider = null,
                        errorMessage = error.message ?: context.getString(R.string.auth_oauth_failed, label)
                    )
                }
            }
        }
    }
}
