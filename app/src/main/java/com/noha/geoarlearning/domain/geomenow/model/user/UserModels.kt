package com.noha.geoarlearning.domain.geomenow.model.user

import com.noha.geoarlearning.domain.geomenow.model.common.Money

enum class TransactionMode {
    BUY,
    RENT,
    COMMERCIAL,
    NEW_PROJECTS
}

enum class PermissionStatus {
    ALLOWED,
    DENIED,
    ALWAYS,
    WHILE_USING,
    NOT_DETERMINED
}

data class Membership(
    val tier: String,
    val memberSince: String
)

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    val avatarUrl: String? = null,
    val membership: Membership? = null,
    val locale: String = "en-US",
    val phone: String? = null,
    /** Server-reported counts. Null when the backend does not supply them. */
    val savedCount: Int? = null,
    val arSessionCount: Int? = null,
    val roles: List<String> = emptyList(),
    val permissions: List<String> = emptyList(),
    val companyId: String? = null
) {
    val isCorporateCustomer: Boolean get() = roles.contains("corporate_customer")
    val isAgent: Boolean get() = roles.contains("agent")
    val isCorporatePortal: Boolean get() = isCorporateCustomer || isAgent
}

/**
 * Profile screen aggregate (user + presentation helpers).
 */
data class Profile(
    val user: User,
    val isPremium: Boolean = false,
    val savedPropertiesCount: Int = 0,
    val arSessionsCount: Int = 0
)

data class UserPreferences(
    val transactionModes: List<TransactionMode> = emptyList(),
    val budget: BudgetRange? = null,
    val preferredAreas: List<String> = emptyList(),
    val propertyTypes: List<String> = emptyList(),
    val interests: List<String> = emptyList(),
    val bedsMin: Int? = null,
    val bathsMin: Int? = null
)

data class BudgetRange(
    val min: Double,
    val max: Double,
    val currency: String,
    val period: String? = "month"
)

data class UpdateUserRequest(
    val fullName: String? = null,
    val avatarMediaId: String? = null,
    val locale: String? = null
)

data class AvatarUploadResult(
    val avatarUrl: String,
    val mediaId: String
)

/**
 * App-level settings shown on Profile → App Settings.
 */
data class AppSettings(
    val language: String = "en-US",
    val languageDisplayName: String = "English (US)",
    val privacyDataManaged: Boolean = true
)

/**
 * Device permission snapshot synced to the backend.
 */
data class DevicePermissions(
    val deviceId: String,
    val camera: PermissionStatus,
    val location: PermissionStatus,
    val notifications: PermissionStatus = PermissionStatus.NOT_DETERMINED
)

/**
 * Profile → App Permissions row presentation.
 */
data class PermissionRow(
    val type: String,
    val title: String,
    val subtitle: String,
    val status: PermissionStatus,
    val statusLabel: String
)
