package com.noha.geomenow.domain.usecase.auth

import com.noha.geoarlearning.domain.geomenow.model.auth.ForgotPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.common.MessageResponse
import com.noha.geoarlearning.domain.geomenow.repository.AuthRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

class ForgotPasswordUseCase @Inject constructor(private val repository: AuthRepository) :
    UseCase<ForgotPasswordRequest, DataResult<MessageResponse>> {
    override suspend fun invoke(params: ForgotPasswordRequest): DataResult<MessageResponse> = repository.forgotPassword(params)
}
