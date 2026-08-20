package com.noha.geoarlearning.domain.geomenow.repository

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
import com.noha.geoarlearning.domain.geomenow.result.DataResult

interface UserRepository {
    suspend fun getMe(): DataResult<User>
    suspend fun updateMe(request: UpdateUserRequest): DataResult<User>
    suspend fun uploadAvatar(fileName: String, bytes: ByteArray, mimeType: String?): DataResult<User>
    suspend fun removeAvatar(): DataResult<User>
    suspend fun exportMyData(): DataResult<String>
    suspend fun deleteAccount(request: DeleteAccountRequest): DataResult<MessageResponse>
    suspend fun getPreferences(): DataResult<UserPreferences>
    suspend fun updatePreferences(preferences: UserPreferences): DataResult<UserPreferences>
    suspend fun syncDevicePermissions(permissions: DevicePermissions): DataResult<Unit>
    suspend fun getHistory(cursor: String? = null, limit: Int = 20): DataResult<PaginatedResponse<PropertySummary>>
    suspend fun recordHistory(request: HistoryEventRequest): DataResult<Unit>
    suspend fun getArHistory(cursor: String? = null, limit: Int = 20): DataResult<PaginatedResponse<ArHistoryItem>>
    suspend fun getSavedProperties(cursor: String? = null, limit: Int = 20): DataResult<PaginatedResponse<PropertySummary>>
    suspend fun saveProperty(propertyId: String): DataResult<SavePropertyResult>
    suspend fun unsaveProperty(propertyId: String): DataResult<Unit>
}
