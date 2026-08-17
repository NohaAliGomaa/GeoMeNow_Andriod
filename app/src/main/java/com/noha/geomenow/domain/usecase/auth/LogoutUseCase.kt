package com.noha.geomenow.domain.usecase.auth

import com.noha.geoarlearning.domain.geomenow.model.auth.LogoutRequest
import com.noha.geoarlearning.domain.geomenow.repository.AuthRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) : UseCase<LogoutRequest, DataResult<Unit>> {
    override suspend fun invoke(params: LogoutRequest): DataResult<Unit> =
        authRepository.logout(params)
}
