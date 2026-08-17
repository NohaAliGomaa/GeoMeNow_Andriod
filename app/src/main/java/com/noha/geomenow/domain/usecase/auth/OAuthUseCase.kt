package com.noha.geomenow.domain.usecase.auth

import com.noha.geoarlearning.domain.geomenow.model.auth.Authentication
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthRequest
import com.noha.geoarlearning.domain.geomenow.repository.AuthRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

data class OAuthParams(val provider: OAuthProvider, val request: OAuthRequest)

class OAuthUseCase @Inject constructor(private val repository: AuthRepository) :
    UseCase<OAuthParams, DataResult<Authentication>> {
    override suspend fun invoke(params: OAuthParams): DataResult<Authentication> = repository.oauth(params.provider, params.request)
}
