package com.noha.geomenow.data.session

import android.content.Context
import org.json.JSONArray

/**
 * Small persistent session store for onboarding, guest mode, locale, and identity.
 *
 * The Baangol bearer token is not stored here; see
 * [com.noha.geoarlearning.data.geomenow.remote.baangol.BaangolTokenStore].
 */
class GeoMeNowSession(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    val isOnboardingCompleted: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING, false)

    val isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)

    val isGuest: Boolean
        get() = prefs.getBoolean(KEY_GUEST, false)

    /** Signed-in member or guest browse mode. */
    val canAccessMain: Boolean
        get() = isLoggedIn || isGuest

    /** Scheduling requires a real account (not guest). */
    val canSchedule: Boolean
        get() = isLoggedIn && !isGuest

    val isSetupCompleted: Boolean
        get() = prefs.getBoolean(KEY_SETUP, false)

    val userId: String?
        get() = prefs.getString(KEY_USER_ID, null)

    val userName: String?
        get() = prefs.getString(KEY_USER_NAME, null)

    val userEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, null)

    val roles: List<String>
        get() = readList(KEY_ROLES)

    val permissions: List<String>
        get() = readList(KEY_PERMISSIONS)

    val companyId: String?
        get() = prefs.getString(KEY_COMPANY_ID, null)

    val isCorporateCustomer: Boolean
        get() = roles.contains("corporate_customer")

    val isAgent: Boolean
        get() = roles.contains("agent")

    /** Corporate customer or agent — listing management portal. */
    val isCorporatePortal: Boolean
        get() = isCorporateCustomer || isAgent

    fun hasPermission(permission: String): Boolean =
        permissions.contains(permission)

    val locationLatitude: Double?
        get() = if (prefs.contains(KEY_LAT)) prefs.getString(KEY_LAT, null)?.toDoubleOrNull() else null

    val locationLongitude: Double?
        get() = if (prefs.contains(KEY_LNG)) prefs.getString(KEY_LNG, null)?.toDoubleOrNull() else null

    val locale: String
        get() = prefs.getString(KEY_LOCALE, DEFAULT_LOCALE) ?: DEFAULT_LOCALE

    val draftPropertyTypes: List<String>
        get() = readList(KEY_DRAFT_PROPERTY_TYPES)
    val draftTransactionModes: List<String>
        get() = readList(KEY_DRAFT_TRANSACTION_MODES)
    val draftPreferredAreas: List<String>
        get() = readList(KEY_DRAFT_PREFERRED_AREAS)
    val draftInterests: List<String>
        get() = readList(KEY_DRAFT_INTERESTS)
    val draftBudgetMin: Double
        get() = prefs.getFloat(KEY_DRAFT_BUDGET_MIN, 800f).toDouble()
    val draftBudgetMax: Double
        get() = prefs.getFloat(KEY_DRAFT_BUDGET_MAX, 8000f).toDouble()

    fun completeOnboarding() {
        prefs.edit().putBoolean(KEY_ONBOARDING, true).apply()
    }

    fun markSetupCompleted() {
        prefs.edit().putBoolean(KEY_SETUP, true).apply()
    }

    fun resetSetupForNewAccount() {
        prefs.edit()
            .putBoolean(KEY_SETUP, false)
            .remove(KEY_LAT)
            .remove(KEY_LNG)
            .remove(KEY_DRAFT_PROPERTY_TYPES)
            .remove(KEY_DRAFT_TRANSACTION_MODES)
            .remove(KEY_DRAFT_PREFERRED_AREAS)
            .remove(KEY_DRAFT_INTERESTS)
            .remove(KEY_DRAFT_BUDGET_MIN)
            .remove(KEY_DRAFT_BUDGET_MAX)
            .apply()
    }

    fun setLocale(locale: String) {
        prefs.edit().putString(KEY_LOCALE, locale).apply()
    }

    fun saveSetupDraft(
        propertyTypes: List<String>? = null,
        transactionModes: List<String>? = null,
        preferredAreas: List<String>? = null,
        interests: List<String>? = null,
        budgetMin: Double? = null,
        budgetMax: Double? = null
    ) {
        val edit = prefs.edit()
        propertyTypes?.let { edit.putString(KEY_DRAFT_PROPERTY_TYPES, JSONArray(it).toString()) }
        transactionModes?.let { edit.putString(KEY_DRAFT_TRANSACTION_MODES, JSONArray(it).toString()) }
        preferredAreas?.let { edit.putString(KEY_DRAFT_PREFERRED_AREAS, JSONArray(it).toString()) }
        interests?.let { edit.putString(KEY_DRAFT_INTERESTS, JSONArray(it).toString()) }
        budgetMin?.let { edit.putFloat(KEY_DRAFT_BUDGET_MIN, it.toFloat()) }
        budgetMax?.let { edit.putFloat(KEY_DRAFT_BUDGET_MAX, it.toFloat()) }
        edit.apply()
    }

    fun clearStoredLocation() {
        prefs.edit().remove(KEY_LAT).remove(KEY_LNG).apply()
    }

    private fun readList(key: String): List<String> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList { for (i in 0 until array.length()) add(array.getString(i)) }
        }.getOrDefault(emptyList())
    }

    /**
     * Stores identity only. The bearer token belongs to [
     * com.noha.geoarlearning.data.geomenow.remote.baangol.BaangolTokenStore], which
     * keeps it encrypted; it must never be duplicated into these preferences.
     */
    fun setAuthenticated(
        userId: String,
        name: String,
        email: String,
        roles: List<String> = emptyList(),
        companyId: String? = null,
        permissions: List<String> = emptyList()
    ) {
        val edit = prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putBoolean(KEY_GUEST, false)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_ROLES, JSONArray(roles).toString())
            .putString(KEY_PERMISSIONS, JSONArray(permissions).toString())
            // Purge tokens written in the clear by earlier builds.
            .remove(KEY_ACCESS_TOKEN)
        if (companyId.isNullOrBlank()) edit.remove(KEY_COMPANY_ID)
        else edit.putString(KEY_COMPANY_ID, companyId)
        if (roles.contains("corporate_customer") || roles.contains("agent")) {
            edit.putBoolean(KEY_SETUP, true)
        }
        edit.apply()
    }

    /**
     * Browse without an account: Home / Explore / AR / Messages / Profile are open.
     * Scheduling is blocked until the guest signs in.
     */
    fun enterGuestMode() {
        prefs.edit()
            .putBoolean(KEY_GUEST, true)
            .putBoolean(KEY_LOGGED_IN, false)
            .putBoolean(KEY_SETUP, true)
            .putString(KEY_USER_ID, "u_guest")
            .putString(KEY_USER_NAME, "Guest")
            .remove(KEY_USER_EMAIL)
            .remove(KEY_ROLES)
            .remove(KEY_PERMISSIONS)
            .remove(KEY_COMPANY_ID)
            .remove(KEY_ACCESS_TOKEN)
            .apply()
    }

    fun setLocation(latitude: Double, longitude: Double) {
        prefs.edit()
            .putString(KEY_LAT, latitude.toString())
            .putString(KEY_LNG, longitude.toString())
            .apply()
    }

    fun clearAuthentication() {
        prefs.edit()
            .remove(KEY_LOGGED_IN)
            .remove(KEY_GUEST)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NAME)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_ROLES)
            .remove(KEY_PERMISSIONS)
            .remove(KEY_COMPANY_ID)
            .remove(KEY_ACCESS_TOKEN)
            .apply()
    }

    fun clearForLogout() {
        val preservedLocale = locale
        prefs.edit().clear().apply()
        prefs.edit().putString(KEY_LOCALE, preservedLocale).apply()
    }

    /**
     * Useful during development when a tester wants to see onboarding/auth again.
     * Not called by normal app flows.
     */
    fun resetDemoState() {
        prefs.edit().clear().apply()
    }

    fun initialRoute(): String {
        return when {
            !isOnboardingCompleted -> "onboarding"
            !canAccessMain -> "auth"
            isCorporatePortal -> "corporate"
            !isSetupCompleted -> "setup"
            locationLatitude == null || locationLongitude == null || isLegacyDemoLocation() -> "location_gate"
            else -> "main"
        }
    }

    private fun isLegacyDemoLocation(): Boolean {
        val lat = locationLatitude ?: return false
        val lng = locationLongitude ?: return false
        return kotlin.math.abs(lat - 40.7065) < 0.02 && kotlin.math.abs(lng + 74.0095) < 0.02
    }

    companion object {
        /** Exposed so the Compose locale provider can observe language changes. */
        const val PREFS = "geomenow_session"
        const val KEY_LOCALE = "locale"
        const val DEFAULT_LOCALE = "en-US"

        private const val KEY_ONBOARDING = "onboarding_completed"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_GUEST = "guest_mode"
        private const val KEY_SETUP = "setup_completed"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_ROLES = "user_roles"
        private const val KEY_PERMISSIONS = "user_permissions"
        private const val KEY_COMPANY_ID = "company_id"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_LAT = "location_latitude"
        private const val KEY_LNG = "location_longitude"
        private const val KEY_DRAFT_PROPERTY_TYPES = "draft_property_types"
        private const val KEY_DRAFT_TRANSACTION_MODES = "draft_transaction_modes"
        private const val KEY_DRAFT_PREFERRED_AREAS = "draft_preferred_areas"
        private const val KEY_DRAFT_INTERESTS = "draft_interests"
        private const val KEY_DRAFT_BUDGET_MIN = "draft_budget_min"
        private const val KEY_DRAFT_BUDGET_MAX = "draft_budget_max"
    }
}
