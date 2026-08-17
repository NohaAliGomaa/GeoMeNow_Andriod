package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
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
import com.noha.geoarlearning.domain.geomenow.repository.AuthRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class AuthRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : AuthRepository {
    override suspend fun register(request: RegisterRequest): DataResult<Authentication> =
        DataResultMapper.safeCall { dataSource.register(request) }

    override suspend fun login(request: LoginRequest): DataResult<Authentication> =
        DataResultMapper.safeCall { dataSource.login(request) }

    override suspend fun oauth(provider: OAuthProvider, request: OAuthRequest): DataResult<Authentication> =
        DataResultMapper.safeCall { dataSource.oauth(provider, request) }

    override suspend fun refreshToken(request: RefreshTokenRequest): DataResult<AuthTokens> =
        DataResultMapper.safeCall { dataSource.refreshToken(request) }

    override suspend fun logout(request: LogoutRequest): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.logout(request) }

    override suspend fun forgotPassword(request: ForgotPasswordRequest): DataResult<MessageResponse> =
        DataResultMapper.safeCall { dataSource.forgotPassword(request) }

    override suspend fun resetPassword(request: ResetPasswordRequest): DataResult<PasswordResetResult> =
        DataResultMapper.safeCall { dataSource.resetPassword(request) }
}
