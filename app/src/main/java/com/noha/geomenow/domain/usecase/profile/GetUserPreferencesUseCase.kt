package com.noha.geomenow.domain.usecase.profile

import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCaseNoParams
import javax.inject.Inject

class GetUserPreferencesUseCase @Inject constructor(
    private val userRepository: UserRepository
) : UseCaseNoParams<DataResult<UserPreferences>> {
    override suspend fun invoke(): DataResult<UserPreferences> = userRepository.getPreferences()
}
