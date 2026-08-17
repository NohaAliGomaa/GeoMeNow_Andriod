package com.noha.geomenow.domain.usecase.auth

import com.noha.geoarlearning.domain.geomenow.model.auth.Authentication
import com.noha.geoarlearning.domain.geomenow.model.auth.RegisterRequest
import com.noha.geoarlearning.domain.geomenow.repository.AuthRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) : UseCase<RegisterRequest, DataResult<Authentication>> {
    override suspend fun invoke(params: RegisterRequest): DataResult<Authentication> =
        authRepository.register(params)
}
