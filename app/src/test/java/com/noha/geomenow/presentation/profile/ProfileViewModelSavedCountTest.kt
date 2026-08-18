package com.noha.geomenow.presentation.profile

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.noha.geoarlearning.domain.geomenow.model.auth.AuthTokens
import com.noha.geoarlearning.domain.geomenow.model.auth.Authentication
import com.noha.geoarlearning.domain.geomenow.model.auth.ForgotPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.LoginRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.LogoutRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.PasswordResetResult
import com.noha.geoarlearning.domain.geomenow.model.auth.RefreshTokenRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.RegisterRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.ResetPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.common.MessageResponse
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.repository.AuthRepository
import com.noha.geoarlearning.domain.geomenow.result.DataError
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.auth.LogoutUseCase
import com.noha.geomenow.domain.usecase.home.GetCurrentUserUseCase
import com.noha.geomenow.domain.usecase.profile.GetArHistoryUseCase
import com.noha.geomenow.domain.usecase.profile.GetSavedPropertiesUseCase
import com.noha.geomenow.domain.usecase.profile.GetUserPreferencesUseCase
import com.noha.geomenow.domain.usecase.profile.UpdateUserUseCase
import com.noha.geomenow.testutil.FakeUserRepository
import com.noha.geomenow.testutil.sampleProperty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ProfileViewModelSavedCountTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var repository: FakeUserRepository
    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = object : FakeUserRepository() {
            override suspend fun getMe(): DataResult<User> = DataResult.Success(
                User(
                    id = "u1",
                    fullName = "Noha Ali",
                    email = "noha@example.com",
                    locale = "en-US"
                )
            )

            override suspend fun getPreferences(): DataResult<UserPreferences> =
                DataResult.Success(UserPreferences())
        }.apply {
            savedCatalog = listOf(
                sampleProperty("p_riverside_apartment"),
                sampleProperty("p_marina_tower"),
                sampleProperty("p_modern_townhouse")
            )
            savedIds = linkedSetOf("p_riverside_apartment", "p_marina_tower", "p_modern_townhouse")
        }

        val authRepository = object : AuthRepository {
            override suspend fun register(request: RegisterRequest): DataResult<Authentication> = unsupported()
            override suspend fun login(request: LoginRequest): DataResult<Authentication> = unsupported()
            override suspend fun oauth(provider: OAuthProvider, request: OAuthRequest): DataResult<Authentication> =
                unsupported()
            override suspend fun refreshToken(request: RefreshTokenRequest): DataResult<AuthTokens> = unsupported()
            override suspend fun logout(request: LogoutRequest): DataResult<Unit> = DataResult.Success(Unit)
            override suspend fun forgotPassword(request: ForgotPasswordRequest): DataResult<MessageResponse> =
                unsupported()
            override suspend fun resetPassword(request: ResetPasswordRequest): DataResult<PasswordResetResult> =
                unsupported()

            private fun <T> unsupported(): DataResult<T> = DataResult.Error(DataError.Unknown("n/a"))
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        viewModel = ProfileViewModel(
            context = context,
            getCurrentUser = GetCurrentUserUseCase(repository),
            getUserPreferences = GetUserPreferencesUseCase(repository),
            getSavedProperties = GetSavedPropertiesUseCase(repository),
            getArHistory = GetArHistoryUseCase(repository),
            updateUser = UpdateUserUseCase(repository),
            logout = LogoutUseCase(authRepository),
            userRepository = repository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun savedCount_derivedFromSavedPropertiesTotal() = runTest {
        advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.savedCount)
    }

    @Test
    fun savedCount_updatesAfterRemove() = runTest {
        advanceUntilIdle()
        repository.savedIds.remove("p_modern_townhouse")
        viewModel.refreshCounts()
        advanceUntilIdle()
        assertEquals(2, viewModel.uiState.value.savedCount)
    }

    @Test
    fun savedCount_zeroWhenEmpty() = runTest {
        repository.savedIds.clear()
        viewModel.refreshCounts()
        advanceUntilIdle()
        assertEquals(0, viewModel.uiState.value.savedCount)
    }
}
