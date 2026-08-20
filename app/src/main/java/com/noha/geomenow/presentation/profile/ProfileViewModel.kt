package com.noha.geomenow.presentation.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoarlearning.domain.geomenow.model.auth.LogoutRequest
import com.noha.geoarlearning.domain.geomenow.model.user.Membership
import com.noha.geoarlearning.domain.geomenow.model.user.PermissionStatus
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.domain.usecase.auth.LogoutUseCase
import com.noha.geomenow.domain.usecase.home.GetCurrentUserUseCase
import com.noha.geomenow.domain.usecase.profile.GetArHistoryParams
import com.noha.geomenow.domain.usecase.profile.GetArHistoryUseCase
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesParams
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesUseCase
import com.noha.geomenow.domain.usecase.profile.GetUserPreferencesUseCase
import com.noha.geomenow.domain.usecase.profile.UpdateUserUseCase
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.user.UpdateUserRequest
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

data class ProfilePermissionUi(
    val cameraStatus: PermissionStatus = PermissionStatus.ALLOWED,
    val locationStatus: PermissionStatus = PermissionStatus.ALWAYS
)

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isLoggingOut: Boolean = false,
    val isSavingProfile: Boolean = false,
    val isGuest: Boolean = false,
    val isCorporatePortal: Boolean = false,
    val user: User? = null,
    val preferences: UserPreferences? = null,
    val savedCount: Int = 0,
    val arSessionsCount: Int = 0,
    val permissions: ProfilePermissionUi = ProfilePermissionUi(),
    val locale: String = "en-US",
    val gpsActive: Boolean = true,
    val errorMessage: String? = null,
    val loggedOut: Boolean = false
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @param:ApplicationContext private val appContext: Context,
    private val getCurrentUser: GetCurrentUserUseCase,
    private val getUserPreferences: GetUserPreferencesUseCase,
    private val getSavedProperties: GetSavedPropertiesUseCase,
    private val getArHistory: GetArHistoryUseCase,
    private val updateUser: UpdateUserUseCase,
    private val logout: LogoutUseCase,
    private val userRepository: UserRepository
) : ViewModel() {

    private val session = GeoMeNowSession(appContext)
    private val _uiState = MutableStateFlow(ProfileUiState(isGuest = session.isGuest))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val guest = session.isGuest
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isGuest = guest, isCorporatePortal = session.isCorporatePortal) }
            if (guest) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        user = User(
                            id = session.userId ?: "u_guest",
                            fullName = session.userName ?: "Guest",
                            email = "",
                            membership = Membership(tier = "guest", memberSince = "")
                        ),
                        preferences = null,
                        savedCount = 0,
                        arSessionsCount = 0,
                        locale = session.locale
                    )
                }
                return@launch
            }

            val userDeferred = async { getCurrentUser() }
            val prefsDeferred = async { getUserPreferences() }
            val savedDeferred = async { getSavedProperties(GetSavedPropertiesParams(limit = 1)) }
            val arDeferred = async { getArHistory(GetArHistoryParams(limit = 1)) }

            val userResult = userDeferred.await()
            val prefsResult = prefsDeferred.await()
            val savedResult = savedDeferred.await()
            val arResult = arDeferred.await()

            val user = (userResult as? DataResult.Success)?.data
            val preferences = (prefsResult as? DataResult.Success)?.data
            // Server-reported counts win; the list queries are only a fallback.
            val savedCount = user?.savedCount
                ?: (savedResult as? DataResult.Success)?.data?.meta?.total
                ?: (savedResult as? DataResult.Success)?.data?.items?.size
                ?: 0
            val arCount = user?.arSessionCount
                ?: (arResult as? DataResult.Success)?.data?.meta?.total
                ?: (arResult as? DataResult.Success)?.data?.items?.size
                ?: 0

            val error = when {
                userResult is DataResult.Error -> userResult.error.userMessage
                else -> null
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isGuest = false,
                    user = user,
                    preferences = preferences,
                    savedCount = savedCount,
                    arSessionsCount = arCount,
                    locale = user?.locale ?: session.locale,
                    errorMessage = error
                )
            }
        }
    }

    fun refreshCounts() {
        if (session.isGuest) {
            _uiState.update { it.copy(isGuest = true, savedCount = 0, arSessionsCount = 0) }
            return
        }
        viewModelScope.launch {
            val userDeferred = async { getCurrentUser() }
            val savedDeferred = async { getSavedProperties(GetSavedPropertiesParams(limit = 1)) }
            val arDeferred = async { getArHistory(GetArHistoryParams(limit = 1)) }
            val user = (userDeferred.await() as? DataResult.Success)?.data
            val savedResult = savedDeferred.await()
            val arResult = arDeferred.await()
            val savedCount = user?.savedCount
                ?: (savedResult as? DataResult.Success)?.data?.meta?.total
                ?: (savedResult as? DataResult.Success)?.data?.items?.size
                ?: _uiState.value.savedCount
            val arCount = user?.arSessionCount
                ?: (arResult as? DataResult.Success)?.data?.meta?.total
                ?: (arResult as? DataResult.Success)?.data?.items?.size
                ?: _uiState.value.arSessionsCount
            _uiState.update {
                it.copy(savedCount = savedCount, arSessionsCount = arCount)
            }
        }
    }

    /**
     * Applies the chosen language immediately (so the UI switches even offline) and
     * mirrors it to the account, keeping the next login from reverting the choice.
     */
    fun onLanguageSelected(languageTag: String) {
        session.setLocale(languageTag)
        _uiState.update { it.copy(locale = languageTag) }
        if (session.isGuest) return
        viewModelScope.launch {
            // A failure leaves the local preference in place; the next profile
            // update or login reconciles it, so it is not surfaced as an error.
            updateUser(UpdateUserRequest(locale = languageTag))
        }
    }

    fun saveDisplayName(fullName: String) {
        val trimmed = fullName.trim()
        val currentUser = _uiState.value.user ?: return
        if (trimmed.isBlank() || trimmed == currentUser.fullName) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true, errorMessage = null) }
            when (
                val result = updateUser(
                    UpdateUserRequest(
                        fullName = trimmed,
                        locale = _uiState.value.locale
                    )
                )
            ) {
                is DataResult.Success -> {
                    session.setAuthenticated(
                        userId = result.data.id,
                        name = result.data.fullName,
                        email = result.data.email,
                        roles = result.data.roles,
                        companyId = result.data.companyId,
                        permissions = result.data.permissions
                    )
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            user = result.data
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }

    fun consumeError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun uploadAvatar(fileName: String, bytes: ByteArray, mimeType: String?) {
        val validation = validateAvatar(fileName, bytes, mimeType)
        if (validation != null) {
            _uiState.update { it.copy(errorMessage = validation) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true, errorMessage = null) }
            when (val result = userRepository.uploadAvatar(fileName, bytes, mimeType)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            user = result.data
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }

    fun removeAvatar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true, errorMessage = null) }
            when (val result = userRepository.removeAvatar()) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            user = result.data
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            errorMessage = result.error.userMessage
                        )
                    }
                }
            }
        }
    }

    fun onLogout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true, errorMessage = null) }
            if (session.isGuest) {
                session.clearAuthentication()
                _uiState.update { it.copy(isLoggingOut = false, loggedOut = true) }
                return@launch
            }
            when (val result = logout(LogoutRequest())) {
                is DataResult.Success -> {
                    session.clearAuthentication()
                    _uiState.update { it.copy(isLoggingOut = false, loggedOut = true) }
                }
                is DataResult.Error -> {
                    session.clearAuthentication()
                    _uiState.update { it.copy(isLoggingOut = false, loggedOut = true) }
                }
            }
        }
    }

    private fun validateAvatar(
        fileName: String,
        bytes: ByteArray,
        mimeType: String?
    ): String? {
        if (bytes.isEmpty()) {
            return appContext.getString(R.string.profile_avatar_required)
        }
        if (bytes.size > AVATAR_MAX_BYTES) {
            return appContext.getString(R.string.profile_avatar_too_large)
        }
        val extension = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        val allowedExt = setOf("jpg", "jpeg", "png", "webp")
        val allowedMime = setOf("image/jpeg", "image/png", "image/webp")
        val mime = mimeType?.lowercase(Locale.US)
        return when {
            extension !in allowedExt && (mime == null || mime !in allowedMime) ->
                appContext.getString(R.string.profile_avatar_invalid_type)
            else -> null
        }
    }

    private companion object {
        const val AVATAR_MAX_BYTES = 5 * 1024 * 1024
    }
}
