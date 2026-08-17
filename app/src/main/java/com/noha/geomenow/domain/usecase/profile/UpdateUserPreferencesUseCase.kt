package com.noha.geomenow.domain.usecase.profile

import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.domain.usecase.UseCase
import javax.inject.Inject

class UpdateUserPreferencesUseCase @Inject constructor(
    private val userRepository: UserRepository
) : UseCase<UserPreferences, DataResult<UserPreferences>> {
    override suspend fun invoke(params: UserPreferences): DataResult<UserPreferences> =
        userRepository.updatePreferences(params)
}
