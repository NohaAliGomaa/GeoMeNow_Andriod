package com.noha.geoarlearning.data.geomenow.remote.mock

import android.content.Context
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geoarlearning.domain.geomenow.model.user.BudgetRange
import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

internal data class MockCredential(
    val email: String,
    val password: String,
    val userId: String,
    val fullName: String
)

internal class MockCredentialStore(private val context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    init {
        if (!prefs.contains(KEY_EMAIL)) {
            saveCredentials(
                email = DEFAULT_EMAIL,
                password = DEFAULT_PASSWORD,
                userId = DEFAULT_USER_ID,
                fullName = DEFAULT_NAME
            )
        }
        // Seed demo favorites once so Saved Properties / Profile count match Figma demos.
        if (!prefs.contains(KEY_SAVED_PROPERTIES)) {
            prefs.edit()
                .putString(
                    KEY_SAVED_PROPERTIES,
                    JSONArray(
                        listOf(
                            "p_riverside_apartment",
                            "p_marina_tower",
                            "p_modern_townhouse"
                        )
                    ).toString()
                )
                .apply()
        }
    }

    val locationLatitude: Double?
        get() = GeoMeNowSession(context).locationLatitude

    val locationLongitude: Double?
        get() = GeoMeNowSession(context).locationLongitude

    val authenticatedUserId: String?
        get() = prefs.getString(KEY_AUTH_USER_ID, null)

    val authenticatedUserName: String?
        get() = prefs.getString(KEY_AUTH_NAME, null)

    val authenticatedUserEmail: String?
        get() = prefs.getString(KEY_AUTH_EMAIL, null)

    fun credentialsFor(email: String): MockCredential? {
        val savedEmail = prefs.getString(KEY_EMAIL, null) ?: return null
        if (!savedEmail.equals(email.trim(), ignoreCase = true)) return null
        return MockCredential(
            email = savedEmail,
            password = prefs.getString(KEY_PASSWORD, "") ?: "",
            userId = prefs.getString(KEY_USER_ID, DEFAULT_USER_ID) ?: DEFAULT_USER_ID,
            fullName = prefs.getString(KEY_NAME, DEFAULT_NAME) ?: DEFAULT_NAME
        )
    }

    fun credentialsForIdentifier(identifier: String): MockCredential? {
        val normalized = identifier.trim()
        val savedEmail = prefs.getString(KEY_EMAIL, null)
        val savedName = prefs.getString(KEY_NAME, null)
        if (savedEmail != null && (
                savedEmail.equals(normalized, ignoreCase = true) ||
                    savedName.equals(normalized, ignoreCase = true)
            )
        ) {
            return MockCredential(
                email = savedEmail,
                password = prefs.getString(KEY_PASSWORD, "") ?: "",
                userId = prefs.getString(KEY_USER_ID, DEFAULT_USER_ID) ?: DEFAULT_USER_ID,
                fullName = savedName ?: DEFAULT_NAME
            )
        }

        if (DEFAULT_EMAIL.equals(normalized, ignoreCase = true) ||
            DEFAULT_NAME.equals(normalized, ignoreCase = true)
        ) {
            return MockCredential(
                email = DEFAULT_EMAIL,
                password = DEFAULT_PASSWORD,
                userId = DEFAULT_USER_ID,
                fullName = DEFAULT_NAME
            )
        }
        return null
    }

    fun savePreferences(preferences: UserPreferences) {
        prefs.edit()
            .putString(KEY_PREFS, preferences.toJson().toString())
            .apply()
    }

    fun loadPreferences(defaults: UserPreferences): UserPreferences {
        val raw = prefs.getString(KEY_PREFS, null) ?: return defaults
        return runCatching {
            val json = JSONObject(raw)
            MockJsonMappers.parsePreferences(json)
        }.getOrDefault(defaults)
    }

    fun clearUserPreferences() {
        prefs.edit().remove(KEY_PREFS).apply()
    }

    fun saveCredentials(email: String, password: String, userId: String, fullName: String) {
        prefs.edit()
            .putString(KEY_EMAIL, email)
            .putString(KEY_PASSWORD, password)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_NAME, fullName)
            .apply()
    }

    fun setAuthenticated(userId: String, fullName: String, email: String, accessToken: String) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_AUTH_USER_ID, userId)
            .putString(KEY_AUTH_NAME, fullName)
            .putString(KEY_AUTH_EMAIL, email)
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .apply()
        GeoMeNowSession(context).setAuthenticated(userId, fullName, email, accessToken)
    }

    fun clearAuthentication() {
        prefs.edit()
            .remove(KEY_LOGGED_IN)
            .remove(KEY_AUTH_USER_ID)
            .remove(KEY_AUTH_NAME)
            .remove(KEY_AUTH_EMAIL)
            .remove(KEY_ACCESS_TOKEN)
            .apply()
        GeoMeNowSession(context).clearAuthentication()
    }

    fun setLocation(latitude: Double, longitude: Double) {
        GeoMeNowSession(context).setLocation(latitude, longitude)
    }


    private fun UserPreferences.toJson(): JSONObject = JSONObject().apply {
        put("transaction_modes", JSONArray(transactionModes.map { it.name.lowercase(Locale.US) }))
        budget?.let {
            put("budget", JSONObject().apply {
                put("min", it.min)
                put("max", it.max)
                put("currency", it.currency)
                it.period?.let { period -> put("period", period) }
            })
        } ?: put("budget", JSONObject.NULL)
        put("preferred_areas", JSONArray(preferredAreas))
        put("property_types", JSONArray(propertyTypes))
        put("interests", JSONArray(interests))
        bedsMin?.let { put("beds_min", it) } ?: put("beds_min", JSONObject.NULL)
        bathsMin?.let { put("baths_min", it) } ?: put("baths_min", JSONObject.NULL)
    }


    fun savedPropertyIds(): Set<String> {
        val raw = prefs.getString(KEY_SAVED_PROPERTIES, null) ?: return emptySet()
        return runCatching {
            val array = JSONArray(raw)
            buildSet { for (i in 0 until array.length()) add(array.getString(i)) }
        }.getOrDefault(emptySet())
    }

    fun setPropertySaved(propertyId: String, saved: Boolean) {
        val next = savedPropertyIds().toMutableSet()
        if (saved) next.add(propertyId) else next.remove(propertyId)
        prefs.edit().putString(KEY_SAVED_PROPERTIES, JSONArray(next.toList()).toString()).apply()
    }

    fun clearSavedProperties() {
        prefs.edit().remove(KEY_SAVED_PROPERTIES).apply()
    }

    companion object {
        private const val PREFS = "geomenow_mock_backend"
        private const val KEY_EMAIL = "registered_email"
        private const val KEY_PASSWORD = "registered_password"
        private const val KEY_USER_ID = "registered_user_id"
        private const val KEY_NAME = "registered_name"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_AUTH_USER_ID = "auth_user_id"
        private const val KEY_AUTH_NAME = "auth_name"
        private const val KEY_AUTH_EMAIL = "auth_email"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_LAT = "location_lat"
        private const val KEY_LNG = "location_lng"

        const val DEFAULT_NAME = "Noha Ali"
        const val DEFAULT_EMAIL = "nohagomaa@gmail.com"
        const val DEFAULT_PASSWORD = "test@123"
        const val DEFAULT_USER_ID = "u_noha_ali"
        private const val KEY_PREFS = "user_preferences"
        private const val KEY_SAVED_PROPERTIES = "saved_properties"
    }
}
