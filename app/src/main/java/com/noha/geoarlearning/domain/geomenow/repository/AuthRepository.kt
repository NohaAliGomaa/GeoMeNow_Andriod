package com.noha.geoarlearning.domain.geomenow.repository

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
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface AuthRepository {
    suspend fun register(request: RegisterRequest): DataResult<Authentication>
    suspend fun login(request: LoginRequest): DataResult<Authentication>
    suspend fun oauth(provider: OAuthProvider, request: OAuthRequest): DataResult<Authentication>
    suspend fun refreshToken(request: RefreshTokenRequest): DataResult<AuthTokens>
    suspend fun logout(request: LogoutRequest): DataResult<Unit>
    suspend fun forgotPassword(request: ForgotPasswordRequest): DataResult<MessageResponse>
    suspend fun resetPassword(request: ResetPasswordRequest): DataResult<PasswordResetResult>
}
