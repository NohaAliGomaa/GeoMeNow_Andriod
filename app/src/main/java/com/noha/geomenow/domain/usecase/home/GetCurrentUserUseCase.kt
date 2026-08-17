package com.noha.geomenow.domain.usecase.home

import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCaseNoParams
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) : UseCaseNoParams<DataResult<User>> {
    override suspend fun invoke(): DataResult<User> = userRepository.getMe()
}
