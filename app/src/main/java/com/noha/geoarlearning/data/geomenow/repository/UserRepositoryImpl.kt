package com.noha.geoarlearning.data.geomenow.repository

import com.noha.geoarlearning.data.geomenow.datasource.GeoMeNowDataSource
import com.noha.geoarlearning.data.geomenow.mapper.DataResultMapper
import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.auth.DeleteAccountRequest
import com.noha.geoarlearning.domain.geomenow.model.common.MessageResponse
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.home.HistoryEventRequest
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.saved.SavePropertyResult
import com.noha.geoarlearning.domain.geomenow.model.user.DevicePermissions
import com.noha.geoarlearning.domain.geomenow.model.user.UpdateUserRequest
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult

class UserRepositoryImpl(
    private val dataSource: GeoMeNowDataSource
) : UserRepository {
    override suspend fun getMe(): DataResult<User> =
        DataResultMapper.safeCall { dataSource.getMe() }

    override suspend fun updateMe(request: UpdateUserRequest): DataResult<User> =
        DataResultMapper.safeCall { dataSource.updateMe(request) }

    override suspend fun uploadAvatar(
        fileName: String,
        bytes: ByteArray,
        mimeType: String?
    ): DataResult<User> =
        DataResultMapper.safeCall { dataSource.uploadAvatar(fileName, bytes, mimeType) }

    override suspend fun removeAvatar(): DataResult<User> =
        DataResultMapper.safeCall { dataSource.removeAvatar() }

    override suspend fun exportMyData(): DataResult<String> =
        DataResultMapper.safeCall { dataSource.exportMyData() }

    override suspend fun deleteAccount(request: DeleteAccountRequest): DataResult<MessageResponse> =
        DataResultMapper.safeCall { dataSource.deleteAccount(request) }

    override suspend fun getPreferences(): DataResult<UserPreferences> =
        DataResultMapper.safeCall { dataSource.getPreferences() }

    override suspend fun updatePreferences(preferences: UserPreferences): DataResult<UserPreferences> =
        DataResultMapper.safeCall { dataSource.updatePreferences(preferences) }

    override suspend fun syncDevicePermissions(permissions: DevicePermissions): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.postDevicePermissions(permissions) }

    override suspend fun getHistory(cursor: String?, limit: Int): DataResult<PaginatedResponse<PropertySummary>> =
        DataResultMapper.safeCall { dataSource.getHistory(cursor, limit) }

    override suspend fun recordHistory(request: HistoryEventRequest): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.postHistory(request) }

    override suspend fun getArHistory(cursor: String?, limit: Int): DataResult<PaginatedResponse<ArHistoryItem>> =
        DataResultMapper.safeCall { dataSource.getArHistory(cursor, limit) }

    override suspend fun getSavedProperties(cursor: String?, limit: Int): DataResult<PaginatedResponse<PropertySummary>> =
        DataResultMapper.safeCall { dataSource.getSavedProperties(cursor, limit) }

    override suspend fun saveProperty(propertyId: String): DataResult<SavePropertyResult> =
        DataResultMapper.safeCall { dataSource.saveProperty(propertyId) }

    override suspend fun unsaveProperty(propertyId: String): DataResult<Unit> =
        DataResultMapper.safeCall { dataSource.unsaveProperty(propertyId) }
}
