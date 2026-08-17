package com.noha.geoarlearning.data.geomenow.remote.mock

import android.content.Context
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random
import kotlinx.coroutines.delay
import com.noha.geoarlearning.data.geomenow.remote.ApiResult
import com.noha.geoarlearning.data.geomenow.remote.map
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geoarlearning.data.geomenow.remote.GeoMeNowApi
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.ai.CreateGeoChatSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatActionRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatMessage
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatMessageLink
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSendAccepted
import com.noha.geoarlearning.domain.geomenow.model.ai.AiJobStatus
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSession
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSummary
import com.noha.geoarlearning.domain.geomenow.model.ai.SendGeoChatMessageRequest
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestion
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.ArEligibility
import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.ar.ArOverlaysResult
import com.noha.geoarlearning.domain.geomenow.model.ar.ArReadiness
import com.noha.geoarlearning.domain.geomenow.model.ar.ArSession
import com.noha.geoarlearning.domain.geomenow.model.ar.CreateArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanProgress
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.AuthTokens
import com.noha.geoarlearning.domain.geomenow.model.auth.Authentication
import com.noha.geoarlearning.domain.geomenow.model.auth.ForgotPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.LoginRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.LogoutRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.PasswordResetResult
import com.noha.geoarlearning.domain.geomenow.model.auth.RefreshTokenRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.RegisterRequest
import com.noha.geoarlearning.domain.geomenow.model.auth.ResetPasswordRequest
import com.noha.geoarlearning.domain.geomenow.model.common.MessageResponse
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.content.FaqItem
import com.noha.geoarlearning.domain.geomenow.model.content.LegalDocument
import com.noha.geoarlearning.domain.geomenow.model.content.OnboardingContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicket
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicketRequest
import com.noha.geoarlearning.domain.geomenow.model.home.HistoryEventRequest
import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.CreateConversationRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.MarkReadRequest
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.SendMessageRequest
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.model.property.MatchCount
import com.noha.geoarlearning.domain.geomenow.model.property.NearbyPropertiesResult
import com.noha.geoarlearning.domain.geomenow.model.property.NeighborhoodPoi
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyPreview
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyShareLink
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.routing.DirectionsRequest
import com.noha.geoarlearning.domain.geomenow.model.routing.NavigationRoute
import com.noha.geoarlearning.domain.geomenow.model.routing.TravelEstimate
import com.noha.geoarlearning.domain.geomenow.model.saved.SavePropertyResult
import com.noha.geoarlearning.domain.geomenow.model.search.CreateSavedSearchRequest
import com.noha.geoarlearning.domain.geomenow.model.search.RecentSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SavedSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SearchFilter
import com.noha.geoarlearning.domain.geomenow.model.user.AvatarUploadResult
import com.noha.geoarlearning.domain.geomenow.model.user.DevicePermissions
import com.noha.geoarlearning.domain.geomenow.model.user.UpdateUserRequest
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentResult
import com.noha.geoarlearning.domain.geomenow.model.viewing.CreateAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.RescheduleAppointmentRequest
import com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingStatus
import org.json.JSONArray
import org.json.JSONObject

/**
 * Asset-backed mock implementation of [GeoMeNowApi].
 *
 * - Reads JSON exclusively from `assets/mock/`
 * - Simulates 500–1500 ms latency
 * - Supports Success / Empty / Error via [MockScenarioConfig.mode]
 * - Supports pagination via cursor → `*.page1.json` / `*.page2.json`
 *
 * Swap for a Retrofit [GeoMeNowApi] later without changing repositories.
 */
class MockApiService(
    private val context: Context,
    val scenario: MockScenarioConfig = MockScenarioConfig(),
    minDelayMs: Long = 500L,
    maxDelayMs: Long = 1500L
) : GeoMeNowApi {

    private val reader = MockAssetReader(
        assets = context.applicationContext.assets,
        minDelayMs = minDelayMs,
        maxDelayMs = maxDelayMs
    )
    private val paths = MockPathResolver(reader, scenario)
    private val session = MockCredentialStore(context.applicationContext)
    private var lastKnownLatitude: Double? = session.locationLatitude
    private var lastKnownLongitude: Double? = session.locationLongitude

    private val fallbackLatitude = 30.0444
    private val fallbackLongitude = 31.2357

    /** In-memory session state makes the mock AI behave like a real chat instead of
     * returning the same static fixture after every message. */
    private val geoChatSessions = ConcurrentHashMap<String, MutableList<GeoChatMessage>>()

    private fun rememberLocation(lat: Double?, lng: Double?) {
        if (lat == null || lng == null) return
        lastKnownLatitude = lat
        lastKnownLongitude = lng
        session.setLocation(lat, lng)
    }

    private fun effectiveLatitude() = lastKnownLatitude ?: fallbackLatitude
    private fun effectiveLongitude() = lastKnownLongitude ?: fallbackLongitude

    // region Auth

    override suspend fun register(request: RegisterRequest): ApiResult<Authentication> {
        val errorSuffix = when (scenario.registerErrorVariant) {
            "validation" -> "validation"
            "terms" -> "terms"
            else -> null
        }
        if (request.fullName.isBlank() || !request.email.contains("@") || request.password.length < 4) {
            return loadMapped("auth/register.error.validation.json", MockJsonMappers::parseAuthentication)
        }

        val result = loadMapped(
            paths.resolve("auth/register", errorSuffix = errorSuffix),
            { data ->
                val json = JSONObject((data as JSONObject).toString())
                val user = json.getJSONObject("user")
                val userId = "u_" + request.email.lowercase(Locale.US)
                    .replace(Regex("[^a-z0-9]+"), "_")
                    .trim('_')
                user.put("id", userId)
                user.put("full_name", request.fullName.trim())
                user.put("email", request.email.trim())
                MockJsonMappers.parseAuthentication(json)
            }
        )
        if (result is ApiResult.Success) {
            session.saveCredentials(
                email = request.email.trim(),
                password = request.password,
                userId = result.data.user.id,
                fullName = result.data.user.fullName
            )
            session.clearUserPreferences()
            session.clearSavedProperties()
            GeoMeNowSession(context.applicationContext).resetSetupForNewAccount()
            session.setAuthenticated(
                userId = result.data.user.id,
                fullName = result.data.user.fullName,
                email = result.data.user.email,
                accessToken = result.data.tokens.accessToken
            )
        }
        return result
    }

    override suspend fun login(request: LoginRequest): ApiResult<Authentication> {
        val identifier = request.identifier.trim()
        val credential = session.credentialsForIdentifier(identifier)
        val email = credential?.email ?: identifier
        val valid = credential != null && credential.password == request.password

        if (!valid) {
            return loadMapped("auth/login.error.json", MockJsonMappers::parseAuthentication)
        }

        val result = loadMapped(paths.resolve("auth/login"), MockJsonMappers::parseAuthentication)
        if (result is ApiResult.Success) {
            val user = result.data.user
            val finalUser = if (user.email.equals(email, ignoreCase = true)) {
                user
            } else {
                user.copy(
                    id = credential.userId,
                    fullName = credential.fullName,
                    email = email
                )
            }
            session.setAuthenticated(
                userId = finalUser.id,
                fullName = finalUser.fullName,
                email = finalUser.email,
                accessToken = result.data.tokens.accessToken
            )
            return ApiResult.Success(
                result.data.copy(user = finalUser),
                result.meta,
                result.httpStatus
            )
        }
        return result
    }

    override suspend fun oauth(provider: OAuthProvider, request: OAuthRequest): ApiResult<Authentication> {
        val file = when {
            scenario.mode == MockResponseMode.ERROR -> "auth/oauth.error.json"
            provider == OAuthProvider.APPLE -> "auth/oauth.apple.success.json"
            else -> "auth/oauth.google.success.json"
        }
        val result = loadMapped(file, MockJsonMappers::parseAuthentication)
        if (result is ApiResult.Success) {
            session.saveCredentials(
                email = result.data.user.email,
                password = "oauth_${provider.name.lowercase(Locale.US)}",
                userId = result.data.user.id,
                fullName = result.data.user.fullName
            )
            session.setAuthenticated(
                userId = result.data.user.id,
                fullName = result.data.user.fullName,
                email = result.data.user.email,
                accessToken = result.data.tokens.accessToken
            )
        }
        return result
    }

    override suspend fun refreshToken(request: RefreshTokenRequest): ApiResult<AuthTokens> =
        loadMapped(paths.resolve("auth/token.refresh")) { data ->
            val json = data as JSONObject
            val tokens = json.optJSONObject("tokens") ?: json
            MockJsonMappers.parseTokens(tokens)
        }

    override suspend fun logout(request: LogoutRequest): ApiResult<Unit> {
        val result = loadUnit(paths.resolve("auth/logout"))
        if (result is ApiResult.Success) session.clearAuthentication()
        return result
    }

    override suspend fun forgotPassword(request: ForgotPasswordRequest): ApiResult<MessageResponse> =
        loadMapped(paths.resolve("auth/password.forgot")) { data ->
            MessageResponse((data as JSONObject).getString("message"))
        }

    override suspend fun resetPassword(request: ResetPasswordRequest): ApiResult<PasswordResetResult> =
        loadMapped(paths.resolve("auth/password.reset")) { data ->
            PasswordResetResult((data as JSONObject).getBoolean("reset"))
        }

    // endregion

    // region Me

    override suspend fun getMe(): ApiResult<User> =
        loadMapped(paths.resolve("me/get")) {
            val user = MockJsonMappers.parseUser(it as JSONObject)
            user.copy(
                id = session.authenticatedUserId ?: user.id,
                fullName = session.authenticatedUserName ?: user.fullName,
                email = session.authenticatedUserEmail ?: user.email,
                locale = sessionLocale()
            )
        }

    override suspend fun updateMe(request: UpdateUserRequest): ApiResult<User> {
        request.locale?.let { GeoMeNowSession(context.applicationContext).setLocale(it) }
        return loadMapped(paths.resolve("me/patch")) {
            val user = MockJsonMappers.parseUser(it as JSONObject)
            user.copy(
                id = session.authenticatedUserId ?: user.id,
                fullName = session.authenticatedUserName ?: user.fullName,
                email = session.authenticatedUserEmail ?: user.email,
                locale = sessionLocale()
            )
        }
    }

    override suspend fun uploadAvatar(fileName: String): ApiResult<AvatarUploadResult> =
        loadMapped(paths.resolve("me/avatar")) { data ->
            val json = data as JSONObject
            AvatarUploadResult(json.getString("avatar_url"), json.getString("media_id"))
        }

    override suspend fun getPreferences(): ApiResult<UserPreferences> {
        val defaults = loadMapped(paths.resolve("me/preferences.get"), MockJsonMappers::parsePreferences)
        return when (defaults) {
            is ApiResult.Success -> ApiResult.Success(session.loadPreferences(defaults.data), defaults.meta, defaults.httpStatus)
            is ApiResult.Failure -> defaults
        }
    }

    override suspend fun updatePreferences(preferences: UserPreferences): ApiResult<UserPreferences> {
        val raw = reader.readText(paths.resolve("me/preferences.put"))
        val result = MockJsonMappers.toResult(raw, MockJsonMappers::parsePreferences)
        return when (result) {
            is ApiResult.Success -> {
                session.savePreferences(preferences)
                ApiResult.Success(preferences, result.meta, result.httpStatus)
            }
            is ApiResult.Failure -> result
        }
    }

    override suspend fun postDevicePermissions(permissions: DevicePermissions): ApiResult<Unit> =
        loadUnit(paths.resolve("devices/permissions"))

    override suspend fun getHistory(cursor: String?, limit: Int): ApiResult<PaginatedResponse<PropertySummary>> =
        loadPaginated(paths.resolve("me/history", cursor), MockJsonMappers::parseHistoryItem)

    override suspend fun postHistory(request: HistoryEventRequest): ApiResult<Unit> =
        loadUnit("me/history.post.success.json")

    override suspend fun getArHistory(cursor: String?, limit: Int): ApiResult<PaginatedResponse<ArHistoryItem>> =
        loadPaginated(paths.resolve("me/ar-history", cursor), MockJsonMappers::parseArHistoryItem)

    override suspend fun getSavedProperties(cursor: String?, limit: Int): ApiResult<PaginatedResponse<PropertySummary>> {
        when (scenario.mode) {
            MockResponseMode.ERROR -> {
                return loadPaginated(paths.resolve("me/saved-properties"), MockJsonMappers::parsePropertySummary)
            }
            MockResponseMode.EMPTY -> {
                return ApiResult.Success(
                    PaginatedResponse(
                        items = emptyList(),
                        meta = com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta(total = 0, limit = limit)
                    ),
                    httpStatus = 200
                )
            }
            MockResponseMode.SUCCESS -> Unit
        }

        val savedIds = session.savedPropertyIds()
        if (savedIds.isEmpty()) {
            return ApiResult.Success(
                PaginatedResponse(items = emptyList(), meta = com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta(total = 0, limit = limit)),
                httpStatus = 200
            )
        }

        // The old implementation filtered only saved-properties.page1. That
        // meant saving Maple/Garden/etc. could succeed but Profile > Saved
        // Properties stayed empty because those IDs live in other fixtures.
        // Build the saved catalog from all local property fixtures.
        val candidates = mutableListOf<PropertySummary>()
        // Nearby is a nested result; search/saved fixtures are paginated.
        try {
            val nearby = loadMappedAtLocation(paths.resolve("properties/nearby"), MockJsonMappers::parseNearby)
            if (nearby is ApiResult.Success) candidates += nearby.data.properties
        } catch (_: Throwable) {
            // Continue with the remaining catalog fixtures.
        }

        for (path in listOf(
            "properties/search.success.page1.json",
            "properties/search.success.page2.json",
            paths.resolve("me/saved-properties"),
            paths.resolve("me/saved-properties", "saved_p2")
        )) {
            // loadPaginatedAtLocation is suspend, so use a regular loop.
            try {
                val page = loadPaginatedAtLocation(path, MockJsonMappers::parsePropertySummary)
                if (page is ApiResult.Success) candidates += page.data.items
            } catch (_: Throwable) {
                // Ignore an unavailable fixture and keep the catalog intact.
            }
        }

        val unique = candidates
            .filter { it.id in savedIds }
            .distinctBy { it.id }
            .map { it.copy(isSaved = true) }

        return ApiResult.Success(
            PaginatedResponse(
                items = unique.take(limit),
                meta = com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta(
                    nextCursor = null,
                    hasMore = unique.size > limit,
                    total = unique.size,
                    limit = limit
                )
            ),
            httpStatus = 200
        )
    }

    override suspend fun saveProperty(propertyId: String): ApiResult<SavePropertyResult> {
        val result = loadMapped(paths.resolve("me/saved-properties.put")) { data ->
            SavePropertyResult((data as JSONObject).getBoolean("saved"))
        }
        if (result is ApiResult.Success) session.setPropertySaved(propertyId, true)
        return result
    }

    override suspend fun unsaveProperty(propertyId: String): ApiResult<Unit> {
        val result = loadUnit("me/saved-properties.delete.success.json")
        if (result is ApiResult.Success) session.setPropertySaved(propertyId, false)
        return result
    }

    // endregion

    // region Home / properties

    override suspend fun getHomeFeed(lat: Double, lng: Double, mode: String?): ApiResult<HomeFeed> {
        rememberLocation(lat, lng)
        return loadMappedAtLocation(paths.resolve("home/feed"), MockJsonMappers::parseHomeFeed)
    }

    override suspend fun searchProperties(
        filter: SearchFilter,
        cursor: String?,
        limit: Int
    ): ApiResult<PaginatedResponse<PropertySummary>> {
        rememberLocation(filter.latitude, filter.longitude)
        val raw = reader.readText(paths.resolve("properties/search", cursor))
        val rebased = rebasePropertyLocations(raw, effectiveLatitude(), effectiveLongitude())
        return when (val result = MockJsonMappers.toPaginatedResult(rebased, MockJsonMappers::parsePropertySummary)) {
            is ApiResult.Failure -> result
            is ApiResult.Success -> {
                val query = filter.query?.trim()?.lowercase(Locale.US).orEmpty()
                val filtered = result.data.items.filter { property ->
                    val queryMatches = query.isBlank() ||
                        property.title.lowercase(Locale.US).contains(query) ||
                        property.address.orEmpty().lowercase(Locale.US).contains(query) ||
                        query in setOf("near me", "giza", "cairo", "الجيزة", "القاهرة")
                    val typeMatches = filter.types.isEmpty() || filter.types.any { requested ->
                        property.propertyType.name.lowercase(Locale.US).contains(requested.lowercase(Locale.US).removeSuffix("s"))
                    }
                    val priceMatches = filter.priceMax == null || property.price.amount <= filter.priceMax
                    val bedsMatches = filter.bedsMin == null || (property.beds ?: 0) >= filter.bedsMin
                    val radiusMatches = filter.radiusMeters == null || (property.distanceMeters ?: Double.MAX_VALUE) <= filter.radiusMeters
                    queryMatches && typeMatches && priceMatches && bedsMatches && radiusMatches
                }.let { list ->
                    when (filter.sort) {
                        com.noha.geoarlearning.domain.geomenow.model.search.PropertySort.PRICE_ASC -> list.sortedBy { it.price.amount }
                        com.noha.geoarlearning.domain.geomenow.model.search.PropertySort.PRICE_DESC -> list.sortedByDescending { it.price.amount }
                        com.noha.geoarlearning.domain.geomenow.model.search.PropertySort.DISTANCE -> list.sortedBy { it.distanceMeters ?: Double.MAX_VALUE }
                        else -> list.sortedByDescending { it.aiMatchPercent ?: 0 }
                    }
                }
                ApiResult.Success(
                    PaginatedResponse(
                        items = filtered.take(limit).map { it.copy(isSaved = it.id in session.savedPropertyIds()) },
                        meta = com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta(
                            nextCursor = null,
                            hasMore = false,
                            total = filtered.size,
                            limit = limit,
                            sort = filter.sort.name.lowercase(Locale.US)
                        )
                    ),
                    result.meta,
                    result.httpStatus
                )
            }
        }
    }

    override suspend fun getNearbyProperties(
        lat: Double,
        lng: Double,
        radiusMeters: Int,
        limit: Int
    ): ApiResult<NearbyPropertiesResult> {
        rememberLocation(lat, lng)
        return loadMappedAtLocation(paths.resolve("properties/nearby"), MockJsonMappers::parseNearby)
    }

    override suspend fun getMatchCount(lat: Double?, lng: Double?): ApiResult<MatchCount> =
        loadMapped(paths.resolve("properties/match-count")) { data ->
            MatchCount((data as JSONObject).getInt("count"))
        }

    override suspend fun getProperty(propertyId: String, lat: Double?, lng: Double?): ApiResult<Property> {
        rememberLocation(lat, lng)
        val userLat = lat ?: effectiveLatitude()
        val userLng = lng ?: effectiveLongitude()
        return loadMappedAtLocation(paths.resolve("properties/detail"), MockJsonMappers::parseProperty)
            .map { property ->
                val coordinate = MockPropertyLocation.coordinateFor(propertyId, userLat, userLng)
                property.copy(
                    id = propertyId,
                    location = property.location.copy(
                        latitude = coordinate.first,
                        longitude = coordinate.second
                    ),
                    distanceMeters = MockPropertyLocation.distanceMeters(
                        coordinate.first,
                        coordinate.second,
                        userLat,
                        userLng
                    ),
                    isSaved = propertyId in session.savedPropertyIds()
                )
            }
    }

    override suspend fun getPropertyPreview(
        propertyId: String,
        lat: Double?,
        lng: Double?
    ): ApiResult<PropertyPreview> =
        loadMapped(paths.resolve("properties/preview"), MockJsonMappers::parsePropertyPreview)

    override suspend fun getNearbyPois(propertyId: String): ApiResult<List<NeighborhoodPoi>> =
        loadMapped(paths.resolve("properties/nearby-pois")) { data ->
            (data as JSONArray).toObjectList().map {
                NeighborhoodPoi(it.getString("category"), it.getString("label"))
            }
        }

    override suspend fun getRelatedProperties(
        propertyId: String,
        cursor: String?,
        limit: Int
    ): ApiResult<PaginatedResponse<PropertySummary>> =
        loadPaginated(paths.resolve("properties/related", cursor), MockJsonMappers::parsePropertySummary)

    override suspend fun createShareLink(propertyId: String): ApiResult<PropertyShareLink> =
        loadMapped(paths.resolve("properties/share-link")) { data ->
            PropertyShareLink((data as JSONObject).getString("url"))
        }

    override suspend fun getViewingAvailability(
        propertyId: String,
        from: String?,
        to: String?
    ): ApiResult<ViewingAvailability> =
        loadMapped(paths.resolve("properties/viewing-availability")) { data ->
            val json = data as JSONObject
            val firstFixtureDate = json.optJSONArray("days")
                ?.optJSONObject(0)
                ?.optString("date")
                ?.let { runCatching { java.time.LocalDate.parse(it) }.getOrNull() }
            if (firstFixtureDate != null) {
                val shift = java.time.temporal.ChronoUnit.DAYS.between(
                    firstFixtureDate,
                    java.time.LocalDate.now()
                )
                if (shift != 0L) {
                    val days = json.optJSONArray("days")
                    if (days != null) {
                        for (i in 0 until days.length()) {
                            val day = days.getJSONObject(i)
                            val oldDate = java.time.LocalDate.parse(day.getString("date"))
                            val newDate = oldDate.plusDays(shift)
                            day.put("date", newDate.toString())
                            val slots = day.optJSONArray("slots")
                            if (slots != null) {
                                for (j in 0 until slots.length()) {
                                    val slot = slots.getJSONObject(j)
                                    listOf("start", "end").forEach { key ->
                                        val raw = slot.optString(key, "")
                                        if (raw.isNotBlank()) {
                                            runCatching {
                                                val odt = java.time.OffsetDateTime.parse(raw)
                                                slot.put(key, odt.plusDays(shift).toString())
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            MockJsonMappers.parseViewingAvailability(json)
        }

    // endregion

    // region Searches

    override suspend fun getRecentSearches(): ApiResult<List<RecentSearch>> =
        loadMapped(paths.resolve("searches/recent")) { data ->
            (data as JSONArray).toObjectList().map(MockJsonMappers::parseRecentSearch)
        }

    override suspend fun getSavedSearches(): ApiResult<List<SavedSearch>> =
        loadMapped(paths.resolve("searches/saved")) { data ->
            (data as JSONArray).toObjectList().map(MockJsonMappers::parseSavedSearch)
        }

    override suspend fun createSavedSearch(request: CreateSavedSearchRequest): ApiResult<SavedSearch> =
        loadMapped("searches/saved.post.success.json") { data ->
            MockJsonMappers.parseSavedSearch(data as JSONObject)
        }

    override suspend fun deleteSavedSearch(searchId: String): ApiResult<Unit> =
        loadUnit("searches/saved.delete.success.json")

    // endregion

    // region AR

    override suspend fun getArReadiness(lat: Double, lng: Double): ApiResult<ArReadiness> {
        val path = when {
            scenario.mode == MockResponseMode.ERROR -> "ar/readiness.error.json"
            scenario.arReadinessPartial -> "ar/readiness.error.partial.json"
            else -> paths.resolve("ar/readiness")
        }
        return loadMapped(path, MockJsonMappers::parseArReadiness)
    }

    override suspend fun createArSession(request: CreateArSessionRequest): ApiResult<ArSession> =
        loadMapped(paths.resolve("ar/sessions"), MockJsonMappers::parseArSession)

    override suspend fun getArProperties(
        sessionId: String,
        lat: Double,
        lng: Double,
        radiusMeters: Int
    ): ApiResult<ArOverlaysResult> {
        rememberLocation(lat, lng)
        return loadMappedAtLocation(paths.resolve("ar/properties"), MockJsonMappers::parseArOverlays)
    }

    override suspend fun getArEligibility(
        propertyId: String,
        lat: Double,
        lng: Double
    ): ApiResult<ArEligibility> {
        val suffix = when {
            scenario.mode == MockResponseMode.ERROR -> null
            scenario.arOutOfRange -> "out_of_range"
            else -> "in_range"
        }
        val path = if (scenario.mode == MockResponseMode.ERROR) {
            "ar/eligibility.error.json"
        } else {
            paths.resolve("ar/eligibility", successSuffix = suffix)
        }
        return loadMapped(path, MockJsonMappers::parseArEligibility)
    }

    override suspend fun postVpsScan(request: VpsScanRequest): ApiResult<VpsScanProgress> {
        val path = when {
            scenario.mode == MockResponseMode.ERROR -> "ar/vps.scans.error.json"
            scenario.vpsScanComplete || request.clientProgressPercent >= 100 ->
                "ar/vps.scans.success.complete.json"
            else -> "ar/vps.scans.success.scanning.json"
        }
        return loadMapped(path, MockJsonMappers::parseVps)
    }

    // endregion

    // region Routing

    override suspend fun getTravelEstimate(
        originLat: Double,
        originLng: Double,
        propertyId: String
    ): ApiResult<TravelEstimate> =
        loadMapped(paths.resolve("routing/estimate"), MockJsonMappers::parseTravelEstimate)

    override suspend fun getDirections(request: DirectionsRequest): ApiResult<NavigationRoute> =
        loadMapped(paths.resolve("routing/directions"), MockJsonMappers::parseDirections)

    // endregion

    // region Messaging

    override suspend fun getConversations(
        cursor: String?,
        query: String?
    ): ApiResult<PaginatedResponse<Conversation>> =
        loadPaginated(paths.resolve("conversations/list", cursor), MockJsonMappers::parseConversation)

    override suspend fun getConversation(conversationId: String): ApiResult<Conversation> =
        loadMapped(paths.resolve("conversations/get")) {
            MockJsonMappers.parseConversation(it as JSONObject)
        }

    override suspend fun createConversation(request: CreateConversationRequest): ApiResult<Conversation> =
        loadMapped(paths.resolve("conversations/create")) {
            MockJsonMappers.parseConversation(it as JSONObject)
        }

    override suspend fun getMessages(
        conversationId: String,
        cursor: String?
    ): ApiResult<PaginatedResponse<Message>> =
        loadPaginated(paths.resolve("conversations/messages", cursor), MockJsonMappers::parseMessage)

    override suspend fun sendMessage(
        conversationId: String,
        request: SendMessageRequest
    ): ApiResult<Message> =
        loadMapped(paths.resolve("conversations/messages.post")) {
            MockJsonMappers.parseMessage(it as JSONObject)
        }

    override suspend fun uploadAttachment(
        conversationId: String,
        fileName: String
    ): ApiResult<MessageAttachment> =
        loadMapped(paths.resolve("conversations/attachments")) { data ->
            val json = data as JSONObject
            MessageAttachment(
                id = json.stringOrNull("attachment_id") ?: json.stringOrNull("id"),
                name = json.getString("name"),
                sizeBytes = json.getLong("size_bytes"),
                url = json.getString("url"),
                mimeType = json.stringOrNull("mime_type")
            )
        }

    override suspend fun markConversationRead(
        conversationId: String,
        request: MarkReadRequest
    ): ApiResult<Unit> = loadUnit("conversations/read.success.json")

    // endregion

    // region AI

    override suspend fun getGeoChatSummary(): ApiResult<GeoChatSummary> =
        loadMapped(paths.resolve("ai/geochat.summary"), MockJsonMappers::parseGeoChatSummary)

    override suspend fun createGeoChatSession(
        request: CreateGeoChatSessionRequest
    ): ApiResult<GeoChatSession> {
        val fixture = loadMapped(paths.resolve("ai/geochat.sessions")) { data ->
            GeoChatSession((data as JSONObject).getString("session_id"))
        }
        return when (fixture) {
            is ApiResult.Success -> {
                val id = "${fixture.data.sessionId}_${System.currentTimeMillis()}"
                val initial = loadPaginated(
                    paths.resolve("ai/geochat.messages.get", null),
                    MockJsonMappers::parseGeoChatMessage
                )
                geoChatSessions[id] = when (initial) {
                    is ApiResult.Success -> initial.data.items.toMutableList()
                    is ApiResult.Failure -> mutableListOf()
                }
                ApiResult.Success(GeoChatSession(id), fixture.meta, fixture.httpStatus)
            }
            is ApiResult.Failure -> fixture
        }
    }

    override suspend fun sendGeoChatMessage(
        sessionId: String,
        request: SendGeoChatMessageRequest
    ): ApiResult<GeoChatSendAccepted> {
        if (scenario.mode == MockResponseMode.ERROR) {
            return loadMapped(paths.resolve("ai/geochat.messages.post"), MockJsonMappers::parseGeoChatSendAccepted)
        }

        delay(Random.nextLong(650L, 1150L))
        val text = request.text.trim()
        if (text.isBlank()) {
            return ApiResult.Failure(
                com.noha.geoarlearning.domain.geomenow.model.common.ApiError(
                    code = "validation_error",
                    message = "Message cannot be empty."
                ), 400
            )
        }

        val userMessage = GeoChatMessage(
            id = "user_${System.currentTimeMillis()}",
            sender = "user",
            text = text,
            createdAt = nowIso(),
            links = emptyList()
        )
        val conversation = geoChatSessions.getOrPut(sessionId) { mutableListOf() }
        conversation += userMessage

        val assistant = generateGeoChatReply(text, conversation.dropLast(1))
        conversation += assistant

        return ApiResult.Success(
            GeoChatSendAccepted(
                userMessage = userMessage,
                jobId = "job_${System.currentTimeMillis()}",
                status = AiJobStatus.COMPLETE,
                analyzingListingsCount = 6
            ),
            httpStatus = 200
        )
    }

    override suspend fun getGeoChatMessages(
        sessionId: String,
        cursor: String?
    ): ApiResult<PaginatedResponse<GeoChatMessage>> {
        delay(Random.nextLong(250L, 500L))
        val messages = geoChatSessions[sessionId]
            ?: return ApiResult.Failure(
                com.noha.geoarlearning.domain.geomenow.model.common.ApiError(
                    code = "not_found",
                    message = "AI session not found."
                ), 404
            )
        return ApiResult.Success(
            PaginatedResponse(
                items = messages.toList(),
                meta = com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta(
                    nextCursor = null, hasMore = false, total = messages.size, limit = messages.size, sort = null
                )
            )
        )
    }

    private fun nowIso(): String = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date())

    private suspend fun generateGeoChatReply(text: String, previous: List<GeoChatMessage>): GeoChatMessage {
        val q = text.lowercase(Locale.US)
        val userLat = effectiveLatitude()
        val userLng = effectiveLongitude()
        val properties = runCatching {
            val raw = reader.readText(paths.resolve("properties/search", null))
            val rebased = rebasePropertyLocations(raw, userLat, userLng)
            MockJsonMappers.toPaginatedResult(rebased, MockJsonMappers::parsePropertySummary)
        }.getOrNull()?.let { result ->
            when (result) {
                is ApiResult.Success -> result.data.items
                is ApiResult.Failure -> emptyList()
            }
        }.orEmpty()

        val requestedBeds = Regex("(\\d+)\\s*(?:bed|beds|bedroom|bedrooms|غرف)").find(q)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val requestedBudget = parseBudget(q)
        val matching = properties.filter { p ->
            val typeMatches = when {
                q.contains("penthouse") -> p.propertyType.name.contains("PENTHOUSE") || p.title.contains("Penthouse", true)
                q.contains("villa") -> p.propertyType.name.contains("VILLA")
                q.contains("townhouse") -> p.propertyType.name.contains("TOWNHOUSE")
                q.contains("apartment") || q.contains("flat") -> p.propertyType.name.contains("APARTMENT") || p.propertyType.name.contains("CONDO")
                else -> true
            }
            val bedsMatch = requestedBeds == null || (p.beds ?: 0) >= requestedBeds
            val budgetMatch = requestedBudget == null || p.price.amount <= requestedBudget
            typeMatches && bedsMatch && budgetMatch
        }.sortedBy { it.distanceMeters ?: Double.MAX_VALUE }.take(3)

        val isArabic = q.any { it in '\u0600'..'\u06FF' }
        val previousUser = previous.lastOrNull { it.sender.equals("user", true) }?.text.orEmpty().lowercase(Locale.US)

        val (reply, links) = when {
            isArabic && (q.contains("مرحبا") || q.contains("اهلا") || q.contains("أهلا")) ->
                "أهلاً Noha 👋 أنا GeoChat. أقدر أساعدك في البحث عن العقارات، مقارنة المناطق والأسعار، حجز المعاينات، والملاحة وميزة AR. ما الذي تبحثين عنه؟" to emptyList()
            isArabic && (q.contains("قريب") || q.contains("موقع") || q.contains("خريطة")) ->
                "أكيد. سأستخدم موقعك الحالي كنقطة بحث وأرتب العقارات القريبة منك. أستطيع أيضاً توسيع النطاق إذا لم نجد تطابقاً مناسباً." to emptyList()
            isArabic && (q.contains("إيجار") || q.contains("ايجار")) -> {
                val names = matching.take(2).joinToString(" و ") { it.title }
                "للبحث عن الإيجار، أفضل تطابقات قريبة حالياً هي ${if (names.isBlank()) "غير متاحة بعد" else names}. أرسلي الميزانية وعدد الغرف وسأضيق النتائج أكثر." to matching.take(2).map { GeoChatMessageLink("listing", "عرض ${it.title}", it.id) }
            }
            isArabic && (q.contains("شراء") || q.contains("اشتر")) -> {
                val names = matching.take(2).joinToString(" و ") { it.title }
                "لشراء منزل، أستطيع ترتيب الخيارات حسب السعر والمسافة وعدد الغرف. ${if (names.isNotBlank()) "أقترح أن تبدئي بـ $names." else "أعطني الميزانية والمنطقة المفضلة لأجد تطابقاً أدق."}" to matching.take(2).map { GeoChatMessageLink("listing", "عرض ${it.title}", it.id) }
            }
            isArabic && (q.contains("غرف") || q.contains("ميزانية") || q.contains("سعر")) -> {
                val names = matching.take(3).joinToString("، ") { "${it.title} (${it.beds ?: "؟"} غرف)" }
                "فهمت طلبك. ${if (names.isNotBlank()) "هذه أقرب الخيارات المطابقة حالياً: $names." else "لم أجد تطابقاً دقيقاً بهذه الشروط في البيانات التجريبية."} إذا أردتِ، غيّري الميزانية أو عدد الغرف وسأبحث مرة أخرى." to matching.take(3).map { GeoChatMessageLink("listing", "عرض ${it.title}", it.id) }
            }
            q == "yes" || q == "ok" || q == "okay" || q.contains("more") || q.contains("show me more") -> {
                val names = properties.take(3).joinToString(", ") { it.title }
                "Sure. I can show you more nearby options. The current mock catalog includes $names. Tell me whether you want cheaper, larger, closer, or a different property type." to properties.take(3).map { GeoChatMessageLink("listing", "View ${it.title}", it.id) }
            }
            q.matches(Regex("(hi|hello|hey|مرحبا|اهلا|أهلا).*")) ->
                "Hi Noha 👋 I can help you find homes, compare areas, check prices, plan a viewing, or guide you to a property. What are you looking for?" to emptyList()
            q.contains("budget") || q.contains("price") || q.contains("afford") || q.contains("under") || q.contains("ميزانية") || q.contains("سعر") -> {
                val cheapest = properties.minByOrNull { it.price.amount }
                val priceText = cheapest?.let { moneyText(it.price.amount, it.price.currency) } ?: "the available listings"
                "Absolutely. Tell me your maximum budget and whether you're buying or renting. I can then narrow the nearby homes for you. Right now, the lowest-priced nearby listing in the mock catalog is $priceText." to emptyList()
            }
            q.contains("near") || q.contains("nearby") || q.contains("location") || q.contains("where") || q.contains("قريب") || q.contains("موقع") ->
                "You're currently being searched around your saved device location. I can keep recommendations within 500 m, or widen the area if you prefer." to emptyList()
            q.contains("rent") || q.contains("rental") || q.contains("إيجار") -> {
                val names = matching.take(2).joinToString(" and ") { it.title }
                "For renting, I'd start with $names. I can also filter by bedrooms, price, and distance if you give me your target range." to matching.take(2).map { GeoChatMessageLink("listing", "View ${it.title}", it.id) }
            }
            q.contains("buy") || q.contains("purchase") || q.contains("شراء") -> {
                val names = matching.take(2).joinToString(" and ") { it.title }
                "For buying, I found ${if (names.isBlank()) "several nearby matches" else names}. If you share your budget and preferred area, I can make the shortlist more precise." to matching.take(2).map { GeoChatMessageLink("listing", "View ${it.title}", it.id) }
            }
            q.contains("bed") || q.contains("bedroom") || q.contains("غرف") -> {
                val names = matching.take(3).joinToString(", ") { p -> "${p.title} (${p.beds ?: "?"} beds)" }
                "I can filter by bedrooms. Nearby matches include ${if (names.isBlank()) "no exact matches yet" else names}. Tell me something like ‘3 bedrooms under $200k’." to matching.take(3).map { GeoChatMessageLink("listing", "View ${it.title}", it.id) }
            }
            q.contains("ar") || q.contains("augmented") || q.contains("3d") ->
                "Yes — I can help with AR-ready homes. Pick a nearby property and choose AR View to see its direction and location in context. I can also start walking navigation to it." to emptyList()
            q.contains("map") || q.contains("direction") || q.contains("navigate") || q.contains("way") || q.contains("خريطة") || q.contains("اتجاه") ->
                "I can route you to a selected property using walking directions. Open a listing from my recommendations, then choose Navigate and the app will use your current GPS location." to emptyList()
            q.contains("viewing") || q.contains("appointment") || q.contains("visit") || q.contains("معاينة") ->
                "Sure. Open the property you like and choose Schedule Viewing. You'll see the available time slots and can confirm one without leaving the app." to emptyList()
            q.contains("area") || q.contains("neighborhood") || q.contains("district") || q.contains("منطقة") || q.contains("حي") ->
                "For area recommendations, I can compare commute, lifestyle, budget, and nearby amenities. Tell me whether you prefer beach lifestyle, city centre, quiet residential, or easy commuting." to emptyList()
            q.contains("thanks") || q.contains("thank you") || q.contains("شكرا") ->
                "You're welcome, Noha 😊 Whenever you're ready, tell me your budget, preferred area, and the type of home you want." to emptyList()
            else -> {
                val names = matching.take(3).joinToString(", ") { it.title }
                "Got it. Based on what you've told me, I can narrow the nearby listings${if (names.isNotBlank()) ". A few I would check first are $names" else ""}. You can refine the search with a budget, number of bedrooms, property type, or preferred area." to matching.take(3).map { GeoChatMessageLink("listing", "View ${it.title}", it.id) }
            }
        }

        return GeoChatMessage(
            id = "assistant_${System.currentTimeMillis()}",
            sender = "assistant",
            text = reply,
            createdAt = nowIso(),
            links = links
        )
    }

    private fun parseBudget(text: String): Double? {
        val match = Regex("(?:under|below|max|budget|less than|أقل من|ميزانية)\\s*[$€£]?\\s*(\\d+(?:[.,]\\d+)?)\\s*(k|m|million|thousand)?", RegexOption.IGNORE_CASE)
            .find(text) ?: return null
        val value = match.groupValues.getOrNull(1)?.replace(",", "")?.toDoubleOrNull() ?: return null
        return when (match.groupValues.getOrNull(2)?.lowercase(Locale.US)) {
            "k", "thousand" -> value * 1_000
            "m", "million" -> value * 1_000_000
            else -> value
        }
    }

    private fun moneyText(amount: Double, currency: String): String =
        "${currency.ifBlank { "USD" }} ${String.format(Locale.US, "%,.0f", amount)}"

    override suspend fun postGeoChatAction(
        sessionId: String,
        request: GeoChatActionRequest
    ): ApiResult<Map<String, Any?>> =
        loadMapped(paths.resolve("ai/geochat.actions")) { data ->
            (data as JSONObject).toMap()
        }

    override suspend fun getViewingNoteSuggestion(
        request: ViewingNoteSuggestionRequest
    ): ApiResult<ViewingNoteSuggestion> =
        loadMapped(paths.resolve("ai/suggestions.viewing-notes")) { data ->
            val json = data as JSONObject
            ViewingNoteSuggestion(
                suggestionText = json.getString("suggestion_text"),
                highlightTerms = json.optJSONArray("highlight_terms").toStringList(),
                personalized = json.optBoolean("personalized", true)
            )
        }

    // endregion

    // region Viewings

    override suspend fun createViewing(request: CreateAppointmentRequest): ApiResult<Appointment> {
        val errorSuffix = if (scenario.registerErrorVariant == "slot") "slot" else null
        return loadMapped(
            paths.resolve("viewings/create", errorSuffix = errorSuffix)
        ) { MockJsonMappers.parseAppointment(it as JSONObject) }
    }

    override suspend fun getUpcomingViewings(limit: Int): ApiResult<List<UpcomingViewingCard>> =
        loadMapped(paths.resolve("viewings/upcoming")) { data ->
            (data as JSONArray).toObjectList().map(MockJsonMappers::parseUpcomingCard)
        }

    override suspend fun getViewing(viewingId: String): ApiResult<Appointment> =
        loadMapped(paths.resolve("viewings/get")) {
            MockJsonMappers.parseAppointment(it as JSONObject)
        }

    override suspend fun rescheduleViewing(
        viewingId: String,
        request: RescheduleAppointmentRequest
    ): ApiResult<Appointment> =
        loadMapped(paths.resolve("viewings/reschedule")) {
            MockJsonMappers.parseAppointment(it as JSONObject)
        }

    override suspend fun cancelViewing(
        viewingId: String,
        request: CancelAppointmentRequest
    ): ApiResult<CancelAppointmentResult> =
        loadMapped(paths.resolve("viewings/cancel")) { data ->
            val status = when ((data as JSONObject).optString("status")) {
                "cancelled" -> ViewingStatus.CANCELLED
                else -> ViewingStatus.CANCELLED
            }
            CancelAppointmentResult(status)
        }

    // endregion

    // region Agents / content / support / notifications

    override suspend fun getAgent(agentId: String): ApiResult<Agent> =
        loadMapped(paths.resolve("agents/get"), MockJsonMappers::parseAgentDetail)

    override suspend fun getFaqs(): ApiResult<List<FaqItem>> =
        loadMapped(paths.resolve("content/faqs")) { data ->
            (data as JSONArray).toObjectList().map {
                FaqItem(
                    id = it.getString("id"),
                    question = it.getString("question"),
                    answer = it.getString("answer"),
                    category = it.stringOrNull("category")
                )
            }
        }

    override suspend fun getLegalDocument(doc: String): ApiResult<LegalDocument> {
        val path = when {
            scenario.mode == MockResponseMode.ERROR -> "content/legal.error.json"
            doc.equals("privacy", ignoreCase = true) -> "content/legal.privacy.success.json"
            else -> "content/legal.terms.success.json"
        }
        return loadMapped(path) { data ->
            val json = data as JSONObject
            LegalDocument(
                doc = json.optString("doc", doc),
                title = json.getString("title"),
                html = json.getString("html")
            )
        }
    }

    override suspend fun getOnboardingContent(): ApiResult<OnboardingContent> =
        loadMapped(paths.resolve("content/onboarding"), MockJsonMappers::parseOnboarding)

    override suspend fun createSupportTicket(request: SupportTicketRequest): ApiResult<SupportTicket> =
        loadMapped(paths.resolve("support/tickets")) { data ->
            val json = data as JSONObject
            SupportTicket(
                ticketId = json.getString("ticket_id"),
                avgResponseHint = json.stringOrNull("avg_response_hint")
            )
        }

    override suspend fun getNotifications(cursor: String?): ApiResult<PaginatedResponse<AppNotification>> =
        loadPaginated(paths.resolve("notifications/list", cursor), MockJsonMappers::parseNotification)

    // endregion

    private fun sessionLocale(): String = GeoMeNowSession(context.applicationContext).locale

    // region loaders

    private suspend fun <T> loadMapped(
        relativePath: String,
        mapper: (Any?) -> T
    ): ApiResult<T> {
        val raw = reader.readText(relativePath)
        return MockJsonMappers.toResult(raw, mapper)
    }

    private suspend fun <T> loadMappedAtLocation(
        relativePath: String,
        mapper: (Any?) -> T
    ): ApiResult<T> {
        val raw = reader.readText(relativePath)
        return MockJsonMappers.toResult(
            rebasePropertyLocations(raw, effectiveLatitude(), effectiveLongitude()),
            mapper
        )
    }

    private suspend fun <T> loadPaginated(
        relativePath: String,
        itemMapper: (JSONObject) -> T
    ): ApiResult<PaginatedResponse<T>> {
        val raw = reader.readText(relativePath)
        return MockJsonMappers.toPaginatedResult(raw, itemMapper)
    }

    private suspend fun <T> loadPaginatedAtLocation(
        relativePath: String,
        itemMapper: (JSONObject) -> T
    ): ApiResult<PaginatedResponse<T>> {
        val raw = reader.readText(relativePath)
        return MockJsonMappers.toPaginatedResult(
            rebasePropertyLocations(raw, effectiveLatitude(), effectiveLongitude()),
            itemMapper
        )
    }

    private fun rebasePropertyLocations(raw: String, userLat: Double, userLng: Double): String {
        val root = JSONObject(raw)
        val data = root.opt("data")
        transformLocationTree(data, userLat, userLng)
        return root.toString()
    }

    private fun transformLocationTree(value: Any?, userLat: Double, userLng: Double, parentKey: String? = null) {
        when (value) {
            is JSONObject -> {
                val propertyId = when {
                    value.has("property_id") -> value.optString("property_id")
                    value.has("id") && value.optString("id").startsWith("p_") -> value.optString("id")
                    else -> null
                }

                if (!propertyId.isNullOrBlank() && value.has("lat") && value.has("lng")) {
                    val coordinate = MockPropertyLocation.coordinateFor(propertyId, userLat, userLng)
                    value.put("lat", coordinate.first)
                    value.put("lng", coordinate.second)
                    value.put(
                        "distance_m",
                        MockPropertyLocation.distanceMeters(
                            coordinate.first,
                            coordinate.second,
                            userLat,
                            userLng
                        )
                    )
                } else if (value.has("lat") && value.has("lng") && parentKey.equals("user", ignoreCase = true)) {
                    value.put("lat", userLat)
                    value.put("lng", userLng)
                }

                val keys = value.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    transformLocationTree(value.opt(key), userLat, userLng, key)
                }
            }
            is JSONArray -> {
                for (i in 0 until value.length()) {
                    transformLocationTree(value.opt(i), userLat, userLng, parentKey)
                }
            }
        }
    }

    private suspend fun loadUnit(relativePath: String): ApiResult<Unit> {
        val raw = reader.readText(relativePath)
        return MockJsonMappers.toUnitResult(raw)
    }

    // endregion
}

private fun JSONObject.stringOrNull(key: String): String? =
    if (!has(key) || isNull(key)) null else optString(key).ifBlank { null }

private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return buildList { for (i in 0 until length()) add(getString(i)) }
}

private fun JSONArray?.toObjectList(): List<JSONObject> {
    if (this == null) return emptyList()
    return buildList { for (i in 0 until length()) add(getJSONObject(i)) }
}

private fun JSONObject.toMap(): Map<String, Any?> {
    val map = linkedMapOf<String, Any?>()
    val keys = keys()
    while (keys.hasNext()) {
        val key = keys.next()
        map[key] = when (val value = get(key)) {
            JSONObject.NULL -> null
            is JSONObject -> value.toMap()
            is JSONArray -> value.toList()
            else -> value
        }
    }
    return map
}

private fun JSONArray.toList(): List<Any?> = buildList {
    for (i in 0 until length()) {
        add(
            when (val value = get(i)) {
                JSONObject.NULL -> null
                is JSONObject -> value.toMap()
                is JSONArray -> value.toList()
                else -> value
            }
        )
    }
}
