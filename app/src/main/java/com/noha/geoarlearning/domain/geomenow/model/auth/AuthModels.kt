package com.noha.geoarlearning.domain.geomenow.model.auth

import com.noha.geoarlearning.domain.geomenow.model.user.User

enum class OAuthProvider {
    APPLE,
    GOOGLE
}

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val expiresInSeconds: Long
)

/**
 * Authenticated session payload returned by login / register / OAuth.
 */
data class Authentication(
    val user: User,
    val tokens: AuthTokens
)

data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val acceptedTerms: Boolean
)

data class LoginRequest(
    val identifier: String,
    val password: String
)

data class OAuthRequest(
    val idToken: String,
    val nonce: String? = null
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class LogoutRequest(
    val refreshToken: String? = null
)

data class ForgotPasswordRequest(
    val email: String
)

data class ResetPasswordRequest(
    val token: String,
    val newPassword: String
)

data class PasswordResetResult(
    val reset: Boolean
)
