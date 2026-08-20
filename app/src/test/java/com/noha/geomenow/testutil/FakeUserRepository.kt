package com.noha.geomenow.testutil

import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta
import com.noha.geoarlearning.domain.geomenow.model.home.HistoryEventRequest
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geoarlearning.domain.geomenow.model.saved.SavePropertyResult
import com.noha.geoarlearning.domain.geomenow.model.user.DevicePermissions
import com.noha.geoarlearning.domain.geomenow.model.user.UpdateUserRequest
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataError
import com.noha.geoarlearning.domain.geomenow.result.DataResult

import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.auth.DeleteAccountRequest
import com.noha.geoarlearning.domain.geomenow.model.common.MessageResponse
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta
import com.noha.geoarlearning.domain.geomenow.model.home.HistoryEventRequest
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geoarlearning.domain.geomenow.model.saved.SavePropertyResult
import com.noha.geoarlearning.domain.geomenow.model.user.DevicePermissions
import com.noha.geoarlearning.domain.geomenow.model.user.UpdateUserRequest
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataError
import com.noha.geoarlearning.domain.geomenow.result.DataResult

open class FakeUserRepository : UserRepository {
    var savedIds: MutableSet<String> = linkedSetOf()
    var savedCatalog: List<PropertySummary> = emptyList()
    var savedMode: Mode = Mode.Success
    var saveShouldFail: Boolean = false
    var unsaveShouldFail: Boolean = false

    enum class Mode { Success, Empty, Error }

    open override suspend fun getMe(): DataResult<User> = unsupported()
    open override suspend fun updateMe(request: UpdateUserRequest): DataResult<User> = unsupported()
    open override suspend fun uploadAvatar(
        fileName: String,
        bytes: ByteArray,
        mimeType: String?
    ): DataResult<User> = unsupported()
    open override suspend fun removeAvatar(): DataResult<User> = unsupported()
    open override suspend fun exportMyData(): DataResult<String> = unsupported()
    open override suspend fun deleteAccount(request: DeleteAccountRequest): DataResult<MessageResponse> = unsupported()
    open override suspend fun getPreferences(): DataResult<UserPreferences> = unsupported()
    open override suspend fun updatePreferences(preferences: UserPreferences): DataResult<UserPreferences> = unsupported()
    open override suspend fun syncDevicePermissions(permissions: DevicePermissions): DataResult<Unit> = unsupported()
    open override suspend fun getHistory(cursor: String?, limit: Int): DataResult<PaginatedResponse<PropertySummary>> = unsupported()
    open override suspend fun recordHistory(request: HistoryEventRequest): DataResult<Unit> = unsupported()
    open override suspend fun getArHistory(cursor: String?, limit: Int): DataResult<PaginatedResponse<ArHistoryItem>> =
        DataResult.Success(PaginatedResponse(emptyList(), PaginationMeta(total = 0)))

    open override suspend fun getSavedProperties(cursor: String?, limit: Int): DataResult<PaginatedResponse<PropertySummary>> {
        return when (savedMode) {
            Mode.Error -> DataResult.Error(DataError.Unknown("Failed to load saved properties"))
            Mode.Empty -> DataResult.Success(
                PaginatedResponse(items = emptyList(), meta = PaginationMeta(total = 0, limit = limit))
            )
            Mode.Success -> {
                val items = savedCatalog.filter { it.id in savedIds }.map { it.copy(isSaved = true) }
                DataResult.Success(
                    PaginatedResponse(
                        items = items.take(limit),
                        meta = PaginationMeta(total = items.size, limit = limit)
                    )
                )
            }
        }
    }

    open override suspend fun saveProperty(propertyId: String): DataResult<SavePropertyResult> {
        if (saveShouldFail) return DataResult.Error(DataError.Unknown("Save failed"))
        savedIds.add(propertyId)
        return DataResult.Success(SavePropertyResult(saved = true))
    }

    open override suspend fun unsaveProperty(propertyId: String): DataResult<Unit> {
        if (unsaveShouldFail) return DataResult.Error(DataError.Unknown("Unsave failed"))
        savedIds.remove(propertyId)
        return DataResult.Success(Unit)
    }

    private fun <T> unsupported(): DataResult<T> =
        DataResult.Error(DataError.Unknown("Not implemented in fake"))
}

fun sampleProperty(
    id: String,
    title: String = id,
    saved: Boolean = false
): PropertySummary = PropertySummary(
    id = id,
    title = title,
    address = "123 Main St, New York, NY",
    distanceMeters = 480.0,
    price = Money(2400.0, "USD", "month"),
    beds = 2,
    baths = 1,
    sqft = 860,
    propertyType = PropertyType.APARTMENT,
    aiMatchPercent = 94,
    isSaved = saved
)
