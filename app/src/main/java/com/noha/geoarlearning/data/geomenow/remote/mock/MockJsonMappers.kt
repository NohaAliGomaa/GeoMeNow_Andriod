package com.noha.geoarlearning.data.geomenow.remote.mock

import com.noha.geoarlearning.data.geomenow.remote.ApiResult
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.ai.AiJobStatus
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatMessage
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatMessageLink
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSendAccepted
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSession
import com.noha.geoarlearning.domain.geomenow.model.ai.GeoChatSummary
import com.noha.geoarlearning.domain.geomenow.model.ai.ViewingNoteSuggestion
import com.noha.geoarlearning.domain.geomenow.model.ar.ArAnchor
import com.noha.geoarlearning.domain.geomenow.model.ar.ArEligibility
import com.noha.geoarlearning.domain.geomenow.model.ar.ArEligibilityReason
import com.noha.geoarlearning.domain.geomenow.model.ar.ArHistoryItem
import com.noha.geoarlearning.domain.geomenow.model.ar.ArMarker
import com.noha.geoarlearning.domain.geomenow.model.ar.ArOverlaysResult
import com.noha.geoarlearning.domain.geomenow.model.ar.ArReadiness
import com.noha.geoarlearning.domain.geomenow.model.ar.ArSession
import com.noha.geoarlearning.domain.geomenow.model.ar.ArSessionMode
import com.noha.geoarlearning.domain.geomenow.model.ar.ArSubsystemStatus
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanProgress
import com.noha.geoarlearning.domain.geomenow.model.ar.VpsScanStatus
import com.noha.geoarlearning.domain.geomenow.model.auth.AuthTokens
import com.noha.geoarlearning.domain.geomenow.model.auth.Authentication
import com.noha.geoarlearning.domain.geomenow.model.auth.PasswordResetResult
import com.noha.geoarlearning.domain.geomenow.model.common.ApiError
import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.common.MessageResponse
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.common.PaginatedResponse
import com.noha.geoarlearning.domain.geomenow.model.common.PaginationMeta
import com.noha.geoarlearning.domain.geomenow.model.content.FaqItem
import com.noha.geoarlearning.domain.geomenow.model.content.LegalDocument
import com.noha.geoarlearning.domain.geomenow.model.content.OnboardingContent
import com.noha.geoarlearning.domain.geomenow.model.content.OnboardingStepContent
import com.noha.geoarlearning.domain.geomenow.model.content.SupportTicket
import com.noha.geoarlearning.domain.geomenow.model.home.HomeAiCard
import com.noha.geoarlearning.domain.geomenow.model.home.HomeArLaunchCard
import com.noha.geoarlearning.domain.geomenow.model.home.HomeFeed
import com.noha.geoarlearning.domain.geomenow.model.home.HomeGreeting
import com.noha.geoarlearning.domain.geomenow.model.home.PreferenceChip
import com.noha.geoarlearning.domain.geomenow.model.messaging.Conversation
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationPropertyRef
import com.noha.geoarlearning.domain.geomenow.model.messaging.ConversationStatusPill
import com.noha.geoarlearning.domain.geomenow.model.messaging.InChatPropertyCard
import com.noha.geoarlearning.domain.geomenow.model.messaging.LastMessagePreview
import com.noha.geoarlearning.domain.geomenow.model.messaging.Message
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageAttachment
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageSender
import com.noha.geoarlearning.domain.geomenow.model.messaging.MessageType
import com.noha.geoarlearning.domain.geomenow.model.messaging.ViewingBanner
import com.noha.geoarlearning.domain.geomenow.model.notification.AppNotification
import com.noha.geoarlearning.domain.geomenow.model.notification.NotificationType
import com.noha.geoarlearning.domain.geomenow.model.property.MapPin
import com.noha.geoarlearning.domain.geomenow.model.property.MatchCount
import com.noha.geoarlearning.domain.geomenow.model.property.NearbyMapSnapshot
import com.noha.geoarlearning.domain.geomenow.model.property.NearbyPropertiesResult
import com.noha.geoarlearning.domain.geomenow.model.property.NeighborhoodPoi
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyAiInsight
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyAiMetric
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyImage
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyMedia
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyPreview
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyShareLink
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geoarlearning.domain.geomenow.model.property.Review
import com.noha.geoarlearning.domain.geomenow.model.routing.NavigationRoute
import com.noha.geoarlearning.domain.geomenow.model.routing.RouteProgress
import com.noha.geoarlearning.domain.geomenow.model.routing.RouteStep
import com.noha.geoarlearning.domain.geomenow.model.routing.TravelEstimate
import com.noha.geoarlearning.domain.geomenow.model.routing.TravelLegEstimate
import com.noha.geoarlearning.domain.geomenow.model.routing.TravelMode
import com.noha.geoarlearning.domain.geomenow.model.saved.SavePropertyResult
import com.noha.geoarlearning.domain.geomenow.model.search.PropertySort
import com.noha.geoarlearning.domain.geomenow.model.search.RecentSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SavedSearch
import com.noha.geoarlearning.domain.geomenow.model.search.SearchFilter
import com.noha.geoarlearning.domain.geomenow.model.user.AvatarUploadResult
import com.noha.geoarlearning.domain.geomenow.model.user.BudgetRange
import com.noha.geoarlearning.domain.geomenow.model.user.Membership
import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.model.viewing.Appointment
import com.noha.geoarlearning.domain.geomenow.model.viewing.CancelAppointmentResult
import com.noha.geoarlearning.domain.geomenow.model.viewing.DayAvailabilityStatus
import com.noha.geoarlearning.domain.geomenow.model.viewing.UpcomingViewingCard
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingAvailability
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingDayAvailability
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingStatus
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingTimeSlot
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingType
import org.json.JSONArray
import org.json.JSONObject

/**
 * Maps mock JSON envelopes (snake_case) into domain models.
 * All values originate from asset files — this class only transforms structure.
 */
internal object MockJsonMappers {

    fun parseEnvelope(raw: String): Envelope {
        val root = JSONObject(raw)
        val httpStatus = root.optInt("_http_status", if (root.has("error")) 400 else 200)
        if (root.has("error") && !root.isNull("error")) {
            val errorObj = root.getJSONObject("error")
            val detailsJson = errorObj.optJSONObject("details")
            val details = detailsJson?.keys()?.asSequence()?.associateWith { detailsJson.getString(it) }
            return Envelope.Error(
                ApiError(
                    code = errorObj.getString("code"),
                    message = errorObj.getString("message"),
                    details = details
                ),
                httpStatus
            )
        }
        val data = if (root.has("data") && !root.isNull("data")) root.get("data") else JSONObject.NULL
        val meta = root.optJSONObject("meta")?.let { parseMeta(it) }
        return Envelope.Data(data, meta, httpStatus)
    }

    fun <T> toResult(raw: String, mapper: (Any?) -> T): ApiResult<T> =
        when (val envelope = parseEnvelope(raw)) {
            is Envelope.Error -> ApiResult.Failure(envelope.error, envelope.httpStatus)
            is Envelope.Data -> ApiResult.Success(
                data = mapper(envelope.data),
                meta = envelope.meta,
                httpStatus = envelope.httpStatus
            )
        }

    fun toUnitResult(raw: String): ApiResult<Unit> =
        when (val envelope = parseEnvelope(raw)) {
            is Envelope.Error -> ApiResult.Failure(envelope.error, envelope.httpStatus)
            is Envelope.Data -> ApiResult.Success(Unit, envelope.meta, envelope.httpStatus)
        }

    fun <T> toPaginatedResult(raw: String, itemMapper: (JSONObject) -> T): ApiResult<PaginatedResponse<T>> =
        when (val envelope = parseEnvelope(raw)) {
            is Envelope.Error -> ApiResult.Failure(envelope.error, envelope.httpStatus)
            is Envelope.Data -> {
                val array = envelope.data as? JSONArray ?: JSONArray()
                val items = buildList {
                    for (i in 0 until array.length()) {
                        add(itemMapper(array.getJSONObject(i)))
                    }
                }
                ApiResult.Success(
                    PaginatedResponse(items, envelope.meta ?: PaginationMeta()),
                    envelope.meta,
                    envelope.httpStatus
                )
            }
        }

    // region primitives

    fun parseMeta(json: JSONObject) = PaginationMeta(
        nextCursor = json.stringOrNull("next_cursor"),
        hasMore = json.optBoolean("has_more", false),
        total = json.intOrNull("total"),
        limit = json.intOrNull("limit"),
        sort = json.stringOrNull("sort")
    )

    fun parseMoney(json: JSONObject) = Money(
        amount = json.getDouble("amount"),
        currency = json.getString("currency"),
        period = json.stringOrNull("period")
    )

    fun parseLocation(json: JSONObject) = GeoLocation(
        latitude = json.optDouble("lat", json.optDouble("latitude", Double.NaN)),
        longitude = json.optDouble("lng", json.optDouble("longitude", Double.NaN)),
        altitudeMeters = json.doubleOrNull("alt_m") ?: json.doubleOrNull("altitude_m"),
        accuracyMeters = json.doubleOrNull("accuracy_m"),
        headingDegrees = json.doubleOrNull("heading_deg")
    )

    fun parseUser(json: JSONObject) = User(
        id = json.getString("id"),
        fullName = json.getString("full_name"),
        email = json.getString("email"),
        avatarUrl = json.stringOrNull("avatar_url"),
        membership = json.optJSONObject("membership")?.let {
            Membership(it.getString("tier"), it.getString("member_since"))
        },
        locale = json.optString("locale", "en-US")
    )

    fun parseTokens(json: JSONObject) = AuthTokens(
        accessToken = json.getString("access_token"),
        refreshToken = json.getString("refresh_token"),
        expiresInSeconds = json.getLong("expires_in")
    )

    fun parseAuthentication(data: Any?): Authentication {
        val json = data as JSONObject
        return Authentication(
            user = parseUser(json.getJSONObject("user")),
            tokens = parseTokens(json.getJSONObject("tokens"))
        )
    }

    fun parsePreferences(data: Any?): UserPreferences {
        val json = data as JSONObject
        val modes = json.optJSONArray("transaction_modes").toStringList()
            .mapNotNull { runCatching { TransactionMode.valueOf(it.uppercase()) }.getOrNull() }
        val budget = json.optJSONObject("budget")?.let {
            BudgetRange(
                min = it.getDouble("min"),
                max = it.getDouble("max"),
                currency = it.getString("currency"),
                period = it.stringOrNull("period")
            )
        }
        return UserPreferences(
            transactionModes = modes,
            budget = budget,
            preferredAreas = json.optJSONArray("preferred_areas").toStringList(),
            propertyTypes = json.optJSONArray("property_types").toStringList(),
            interests = json.optJSONArray("interests").toStringList(),
            bedsMin = json.intOrNull("beds_min"),
            bathsMin = json.intOrNull("baths_min")
        )
    }

    fun parseBadge(raw: String): PropertyBadge = when (raw.lowercase()) {
        "new" -> PropertyBadge.NEW
        "ar_ready" -> PropertyBadge.AR_READY
        "open_house" -> PropertyBadge.OPEN_HOUSE
        "verified" -> PropertyBadge.VERIFIED
        else -> PropertyBadge.NEW
    }

    fun parsePropertyType(raw: String?): PropertyType = when (raw?.lowercase()) {
        "apartment" -> PropertyType.APARTMENT
        "villa" -> PropertyType.VILLA
        "townhouse" -> PropertyType.TOWNHOUSE
        "commercial" -> PropertyType.COMMERCIAL
        "land" -> PropertyType.LAND
        "new_project", "new_projects" -> PropertyType.NEW_PROJECT
        "penthouse" -> PropertyType.PENTHOUSE
        "loft" -> PropertyType.LOFT
        "condo" -> PropertyType.CONDO
        else -> PropertyType.UNKNOWN
    }

    fun parsePropertySummary(json: JSONObject): PropertySummary {
        val id = json.stringOrNull("id") ?: json.stringOrNull("property_id") ?: ""
        val lat = json.doubleOrNull("lat")
        val lng = json.doubleOrNull("lng")
        return PropertySummary(
            id = id,
            title = json.optString("title"),
            address = json.stringOrNull("address"),
            location = if (lat != null && lng != null) GeoLocation(lat, lng) else null,
            distanceMeters = json.doubleOrNull("distance_m"),
            price = json.optJSONObject("price")?.let { parseMoney(it) }
                ?: Money(0.0, "USD"),
            beds = json.intOrNull("beds"),
            baths = json.intOrNull("baths"),
            sqft = json.intOrNull("sqft"),
            floor = json.intOrNull("floor"),
            propertyType = parsePropertyType(json.stringOrNull("property_type")),
            badges = json.optJSONArray("badges").toStringList().map(::parseBadge),
            aiMatchPercent = json.intOrNull("ai_match_percent"),
            thumbnailUrl = json.stringOrNull("thumbnail_url"),
            isSaved = json.optBoolean("is_saved", false),
            viewedInAr = json.optBoolean("viewed_in_ar", false),
            viewedAt = json.stringOrNull("viewed_at")
        )
    }

    fun parseHistoryItem(json: JSONObject): PropertySummary = parsePropertySummary(json)

    fun parseAgent(json: JSONObject) = Agent(
        id = json.getString("id"),
        name = json.getString("name"),
        avatarUrl = json.stringOrNull("avatar_url"),
        title = json.stringOrNull("title"),
        rating = json.doubleOrNull("rating")?.toFloat(),
        reviewCount = json.intOrNull("review_count"),
        verified = json.optBoolean("verified", false),
        online = json.optBoolean("online", false),
        phone = json.stringOrNull("phone"),
        email = json.stringOrNull("email")
    )

    fun parseProperty(data: Any?): Property {
        val json = data as JSONObject
        val mediaJson = json.optJSONObject("media")
        val images = mediaJson?.optJSONArray("images").toObjectList().map {
            PropertyImage(
                id = it.getString("id"),
                url = it.getString("url"),
                label = it.stringOrNull("label"),
                sortOrder = it.optInt("sort_order", 0)
            )
        }
        val aiJson = json.optJSONObject("ai")
        return Property(
            id = json.getString("id"),
            title = json.getString("title"),
            address = json.getString("address"),
            location = GeoLocation(json.getDouble("lat"), json.getDouble("lng")),
            distanceMeters = json.doubleOrNull("distance_m"),
            price = parseMoney(json.getJSONObject("price")),
            priceVsAvgPercent = json.doubleOrNull("price_vs_avg_percent"),
            beds = json.intOrNull("beds"),
            baths = json.intOrNull("baths"),
            sqft = json.intOrNull("sqft"),
            floor = json.intOrNull("floor"),
            verified = json.optBoolean("verified", false),
            arReady = json.optBoolean("ar_ready", false),
            description = json.stringOrNull("description"),
            descriptionFullAvailable = json.optBoolean("description_full_available", false),
            amenities = json.optJSONArray("amenities").toStringList(),
            buildingAmenities = json.optJSONArray("building_amenities").toStringList(),
            media = PropertyMedia(
                images = images,
                imageCount = mediaJson?.optInt("image_count", images.size) ?: images.size,
                tour3dUrl = mediaJson?.stringOrNull("tour_3d_url"),
                floorPlanUrl = mediaJson?.stringOrNull("floor_plan_url")
            ),
            ai = aiJson?.let {
                PropertyAiInsight(
                    matchPercent = it.getInt("match_percent"),
                    summary = it.stringOrNull("summary"),
                    deepDive = it.stringOrNull("deep_dive"),
                    metrics = it.optJSONArray("metrics").toObjectList().map { m ->
                        PropertyAiMetric(m.getString("key"), m.getString("label"))
                    }
                )
            },
            agent = json.optJSONObject("agent")?.let(::parseAgent),
            isSaved = json.optBoolean("is_saved", false),
            badges = json.optJSONArray("badges").toStringList().map(::parseBadge)
        )
    }

    fun parsePropertyPreview(data: Any?): PropertyPreview {
        val json = data as JSONObject
        return PropertyPreview(
            id = json.getString("id"),
            title = json.getString("title"),
            address = json.stringOrNull("address"),
            price = parseMoney(json.getJSONObject("price")),
            beds = json.intOrNull("beds"),
            baths = json.intOrNull("baths"),
            sqft = json.intOrNull("sqft"),
            floor = json.intOrNull("floor"),
            distanceMeters = json.doubleOrNull("distance_m"),
            aiMatchPercent = json.intOrNull("ai_match_percent"),
            thumbnailUrl = json.stringOrNull("thumbnail_url"),
            arReady = json.optBoolean("ar_ready", false),
            verified = json.optBoolean("verified", false),
            amenities = json.optJSONArray("amenities").toStringList(),
            aiSummary = json.stringOrNull("ai_summary")
        )
    }

    fun parseNearby(data: Any?): NearbyPropertiesResult {
        val json = data as JSONObject
        val properties = json.optJSONArray("properties").toObjectList().map(::parsePropertySummary)
        val mapJson = json.optJSONObject("map")
        val map = mapJson?.let {
            NearbyMapSnapshot(
                user = parseLocation(it.getJSONObject("user")),
                pins = it.optJSONArray("pins").toObjectList().map { pin ->
                    MapPin(
                        propertyId = pin.getString("property_id"),
                        location = GeoLocation(pin.getDouble("lat"), pin.getDouble("lng"))
                    )
                }
            )
        }
        return NearbyPropertiesResult(properties, map)
    }

    fun parseHomeFeed(data: Any?): HomeFeed {
        val json = data as JSONObject
        val greeting = json.getJSONObject("greeting")
        val ar = json.optJSONObject("ar_launch")
        val ai = json.optJSONObject("ai_card")
        return HomeFeed(
            greeting = HomeGreeting(
                timeOfDay = greeting.getString("time_of_day"),
                displayName = greeting.getString("display_name")
            ),
            gpsActive = json.optString("gps_status") == "active",
            arLaunch = ar?.let {
                HomeArLaunchCard(
                    nearbyCount = it.getInt("nearby_count"),
                    radiusMeters = it.getInt("radius_m"),
                    scanReady = it.optBoolean("scan_ready", false)
                )
            },
            aiCard = ai?.let {
                HomeAiCard(
                    headline = it.getString("headline"),
                    badges = it.optJSONArray("badges").toStringList(),
                    cta = it.getString("cta")
                )
            },
            preferenceChips = json.optJSONArray("preference_chips").toObjectList().map {
                PreferenceChip(
                    id = it.getString("id"),
                    label = it.getString("label"),
                    matched = it.optBoolean("matched", false)
                )
            },
            activeMode = runCatching {
                TransactionMode.valueOf(json.optString("active_mode", "rent").uppercase())
            }.getOrDefault(TransactionMode.RENT)
        )
    }

    fun parseSearchFilter(json: JSONObject) = SearchFilter(
        query = json.stringOrNull("query"),
        mode = json.stringOrNull("mode")?.let {
            runCatching { TransactionMode.valueOf(it.uppercase()) }.getOrNull()
        },
        priceMax = json.doubleOrNull("price_max"),
        bedsMin = json.intOrNull("beds_min"),
        area = json.stringOrNull("area")
    )

    fun parseRecentSearch(json: JSONObject) = RecentSearch(
        id = json.getString("id"),
        query = json.getString("query"),
        createdAt = json.getString("created_at")
    )

    fun parseSavedSearch(json: JSONObject) = SavedSearch(
        id = json.getString("id"),
        name = json.getString("name"),
        filters = parseSearchFilter(json.optJSONObject("filters") ?: JSONObject()),
        createdAt = json.stringOrNull("created_at")
    )

    fun parseArReadiness(data: Any?): ArReadiness {
        val json = data as JSONObject
        fun status(key: String): ArSubsystemStatus {
            val obj = json.getJSONObject(key)
            return ArSubsystemStatus(obj.getBoolean("ok"), obj.stringOrNull("detail"))
        }
        return ArReadiness(
            camera = status("camera"),
            gps = status("gps"),
            vps = status("vps"),
            arEngine = status("ar_engine"),
            streetView = status("street_view"),
            allSystemsGo = json.getBoolean("all_systems_go"),
            precisionCm = json.intOrNull("precision_cm")
        )
    }

    fun parseArSession(data: Any?): ArSession {
        val json = data as JSONObject
        return ArSession(
            sessionId = json.getString("session_id"),
            expiresAt = json.stringOrNull("expires_at"),
            mode = runCatching {
                ArSessionMode.valueOf(json.optString("mode", "discovery").uppercase())
            }.getOrDefault(ArSessionMode.DISCOVERY)
        )
    }

    fun parseArOverlays(data: Any?): ArOverlaysResult {
        val json = data as JSONObject
        val overlays = json.optJSONArray("overlays").toObjectList().map { o ->
            val anchor = o.optJSONObject("anchor")
            ArMarker(
                propertyId = o.getString("property_id"),
                priceLabel = o.getString("price_label"),
                subtitle = o.stringOrNull("subtitle"),
                location = GeoLocation(o.getDouble("lat"), o.getDouble("lng")),
                distanceMeters = o.getDouble("distance_m"),
                anchor = ArAnchor(
                    type = anchor?.optString("type") ?: "geospatial",
                    location = if (anchor != null) {
                        GeoLocation(
                            latitude = anchor.getDouble("lat"),
                            longitude = anchor.getDouble("lng"),
                            altitudeMeters = anchor.doubleOrNull("alt_m")
                        )
                    } else {
                        GeoLocation(o.getDouble("lat"), o.getDouble("lng"))
                    }
                )
            )
        }
        return ArOverlaysResult(
            detectedCount = json.getInt("detected_count"),
            radiusMeters = json.getInt("radius_m"),
            overlays = overlays
        )
    }

    fun parseArEligibility(data: Any?): ArEligibility {
        val json = data as JSONObject
        val property = json.optJSONObject("property")
        val reasonRaw = json.optString("reason", "unknown")
        return ArEligibility(
            eligible = json.getBoolean("eligible"),
            reason = when (reasonRaw) {
                "eligible" -> ArEligibilityReason.ELIGIBLE
                "outside_range" -> ArEligibilityReason.OUTSIDE_RANGE
                "not_ar_ready" -> ArEligibilityReason.NOT_AR_READY
                "gps_weak" -> ArEligibilityReason.GPS_WEAK
                "session_expired" -> ArEligibilityReason.SESSION_EXPIRED
                else -> ArEligibilityReason.UNKNOWN
            },
            distanceMeters = json.doubleOrNull("distance_m"),
            activationRadiusMeters = json.optInt("activation_radius_m", 50),
            propertyId = property?.stringOrNull("id"),
            propertyTitle = property?.stringOrNull("title")
        )
    }

    fun parseVps(data: Any?): VpsScanProgress {
        val json = data as JSONObject
        return VpsScanProgress(
            status = when (json.optString("status")) {
                "complete" -> VpsScanStatus.COMPLETE
                "failed" -> VpsScanStatus.FAILED
                else -> VpsScanStatus.SCANNING
            },
            progressPercent = json.getInt("progress_percent")
        )
    }

    fun parseArHistoryItem(json: JSONObject) = ArHistoryItem(
        sessionId = json.getString("session_id"),
        property = json.optJSONObject("property")?.let(::parsePropertySummary),
        startedAt = json.getString("started_at"),
        durationSeconds = json.intOrNull("duration_seconds")
    )

    fun parseTravelEstimate(data: Any?): TravelEstimate {
        val json = data as JSONObject
        fun leg(key: String): TravelLegEstimate? = json.optJSONObject(key)?.let {
            TravelLegEstimate(
                durationSeconds = it.getLong("duration_s"),
                distanceMeters = it.getDouble("distance_m"),
                via = it.stringOrNull("via")
            )
        }
        return TravelEstimate(
            distanceMeters = json.getDouble("distance_m"),
            walking = leg("walking"),
            driving = leg("driving"),
            transit = leg("transit")
        )
    }

    fun parseDirections(data: Any?): NavigationRoute {
        val json = data as JSONObject
        return NavigationRoute(
            distanceMeters = json.getDouble("distance_m"),
            durationSeconds = json.getLong("duration_s"),
            polyline = json.getString("polyline"),
            mode = runCatching {
                TravelMode.valueOf(json.optString("mode", "walk").uppercase())
            }.getOrDefault(TravelMode.WALK),
            progress = json.optJSONObject("progress")?.let {
                RouteProgress(it.getInt("percent_complete"))
            },
            steps = json.optJSONArray("steps").toObjectList().map {
                RouteStep(
                    instruction = it.getString("instruction"),
                    distanceMeters = it.getDouble("distance_m"),
                    maneuver = it.stringOrNull("maneuver")
                )
            },
            gpsAccuracyMeters = json.doubleOrNull("gps_accuracy_m")
        )
    }

    fun parseConversation(json: JSONObject): Conversation {
        val property = json.getJSONObject("property")
        val last = json.optJSONObject("last_message")
        val banner = json.optJSONObject("viewing_banner")
        return Conversation(
            id = json.getString("id"),
            property = ConversationPropertyRef(
                id = property.getString("id"),
                title = property.getString("title"),
                priceLabel = property.stringOrNull("price_label"),
                address = property.stringOrNull("address"),
                thumbnailUrl = property.stringOrNull("thumbnail_url")
            ),
            agent = parseAgent(json.getJSONObject("agent")),
            lastMessage = last?.let {
                LastMessagePreview(
                    preview = it.getString("preview"),
                    sentAt = it.getString("sent_at"),
                    unreadCount = it.optInt("unread_count", 0),
                    read = it.optBoolean("read", false)
                )
            },
            statusPill = when (json.optString("status_pill")) {
                "viewing_confirmed" -> ConversationStatusPill.VIEWING_CONFIRMED
                "ar_tour_ready" -> ConversationStatusPill.AR_TOUR_READY
                "offer_pending" -> ConversationStatusPill.OFFER_PENDING
                else -> ConversationStatusPill.NONE
            },
            viewingBanner = banner?.let {
                ViewingBanner(
                    viewingId = it.getString("viewing_id"),
                    statusLabel = it.getString("status_label"),
                    canReschedule = it.optBoolean("can_reschedule", true)
                )
            }
        )
    }

    fun parseMessage(json: JSONObject): Message {
        val attachment = json.optJSONObject("attachment")
        val card = json.optJSONObject("property_card")
        return Message(
            id = json.getString("id"),
            conversationId = json.stringOrNull("conversation_id"),
            sender = when (json.optString("sender")) {
                "agent" -> MessageSender.AGENT
                "system" -> MessageSender.SYSTEM
                else -> MessageSender.USER
            },
            type = when (json.optString("type")) {
                "property_card" -> MessageType.PROPERTY_CARD
                "file" -> MessageType.FILE
                "banner" -> MessageType.BANNER
                else -> MessageType.TEXT
            },
            text = json.stringOrNull("text"),
            attachment = attachment?.let {
                MessageAttachment(
                    id = it.stringOrNull("id"),
                    name = it.getString("name"),
                    sizeBytes = it.getLong("size_bytes"),
                    url = it.getString("url"),
                    mimeType = it.stringOrNull("mime_type")
                )
            },
            propertyCard = card?.let {
                InChatPropertyCard(
                    property = parsePropertySummary(it.getJSONObject("property")),
                    arReady = it.optBoolean("ar_ready", false),
                    exploreInArEnabled = it.optBoolean("explore_in_ar_enabled", true)
                )
            },
            createdAt = json.getString("created_at"),
            clientMessageId = json.stringOrNull("client_message_id")
        )
    }

    fun parseAppointment(json: JSONObject): Appointment {
        val propertyJson = json.optJSONObject("property")
        return Appointment(
            id = json.getString("id"),
            propertyId = json.getString("property_id"),
            property = propertyJson?.let(::parsePropertySummary),
            slotStart = json.getString("slot_start"),
            durationMinutes = json.getInt("duration_minutes"),
            type = when (json.optString("type")) {
                "virtual" -> ViewingType.VIRTUAL
                else -> ViewingType.IN_PERSON
            },
            status = when (json.optString("status")) {
                "pending" -> ViewingStatus.PENDING
                "confirmed" -> ViewingStatus.CONFIRMED
                "cancelled" -> ViewingStatus.CANCELLED
                "completed" -> ViewingStatus.COMPLETED
                else -> ViewingStatus.REQUESTED
            },
            note = json.stringOrNull("note"),
            agent = json.optJSONObject("agent")?.let(::parseAgent),
            agentNotified = json.optBoolean("agent_notified", false),
            cancellationPolicy = json.stringOrNull("cancellation_policy")
        )
    }

    fun parseUpcomingCard(json: JSONObject) = UpcomingViewingCard(
        appointment = parseAppointment(json.getJSONObject("appointment")),
        imageUrl = json.stringOrNull("image_url"),
        statusLabel = json.getString("status_label")
    )

    fun parseViewingAvailability(data: Any?): ViewingAvailability {
        val json = data as JSONObject
        val days = json.optJSONArray("days").toObjectList().map { day ->
            ViewingDayAvailability(
                date = day.getString("date"),
                status = when (day.optString("status")) {
                    "unavailable" -> DayAvailabilityStatus.UNAVAILABLE
                    "selected" -> DayAvailabilityStatus.SELECTED
                    else -> DayAvailabilityStatus.AVAILABLE
                },
                slots = day.optJSONArray("slots").toObjectList().map { slot ->
                    ViewingTimeSlot(
                        start = slot.getString("start"),
                        end = slot.getString("end"),
                        available = slot.optBoolean("available", true)
                    )
                }
            )
        }
        val durations = buildList {
            val arr = json.optJSONArray("durations_minutes")
            if (arr != null) for (i in 0 until arr.length()) add(arr.getInt(i))
        }
        return ViewingAvailability(
            days = days,
            durationsMinutes = durations.ifEmpty { listOf(30, 45, 60) },
            agent = json.optJSONObject("agent")?.let(::parseAgent)
        )
    }

    fun parseGeoChatSummary(data: Any?): GeoChatSummary {
        val json = data as JSONObject
        return GeoChatSummary(
            status = json.getString("status"),
            title = json.getString("title"),
            teaser = json.stringOrNull("teaser"),
            actions = json.optJSONArray("actions").toStringList()
        )
    }

    fun parseGeoChatMessage(json: JSONObject) = GeoChatMessage(
        id = json.getString("id"),
        sender = json.getString("sender"),
        text = json.getString("text"),
        createdAt = json.getString("created_at"),
        links = json.optJSONArray("links").toObjectList().map {
            GeoChatMessageLink(
                type = it.getString("type"),
                label = it.getString("label"),
                targetId = it.stringOrNull("target_id"),
                url = it.stringOrNull("url")
            )
        }
    )

    fun parseGeoChatSendAccepted(data: Any?): GeoChatSendAccepted {
        val json = data as JSONObject
        return GeoChatSendAccepted(
            userMessage = parseGeoChatMessage(json.getJSONObject("user_message")),
            jobId = json.getString("job_id"),
            status = when (json.optString("status")) {
                "complete" -> AiJobStatus.COMPLETE
                "failed" -> AiJobStatus.FAILED
                else -> AiJobStatus.ANALYZING
            },
            analyzingListingsCount = json.intOrNull("analyzing_listings_count")
        )
    }

    fun parseNotification(json: JSONObject) = AppNotification(
        id = json.getString("id"),
        type = when (json.optString("type")) {
            "message" -> NotificationType.MESSAGE
            "viewing_confirmed" -> NotificationType.VIEWING_CONFIRMED
            "viewing_reminder" -> NotificationType.VIEWING_REMINDER
            "offer_update" -> NotificationType.OFFER_UPDATE
            "ar_ready" -> NotificationType.AR_READY
            else -> NotificationType.SYSTEM
        },
        title = json.getString("title"),
        body = json.getString("body"),
        createdAt = json.getString("created_at"),
        read = json.optBoolean("read", false),
        deepLink = json.stringOrNull("deep_link"),
        conversationId = json.stringOrNull("conversation_id"),
        viewingId = json.stringOrNull("viewing_id"),
        propertyId = json.stringOrNull("property_id")
    )

    fun parseReview(json: JSONObject) = Review(
        id = json.getString("id"),
        authorName = json.getString("author_name"),
        authorAvatarUrl = json.stringOrNull("author_avatar_url"),
        rating = json.getDouble("rating").toFloat(),
        title = json.stringOrNull("title"),
        body = json.stringOrNull("body"),
        createdAt = json.getString("created_at"),
        propertyId = json.stringOrNull("property_id"),
        agentId = json.stringOrNull("agent_id")
    )

    fun parseAgentDetail(data: Any?): Agent {
        val json = data as JSONObject
        return parseAgent(json)
    }

    fun parseOnboarding(data: Any?): OnboardingContent {
        val json = data as JSONObject
        val steps = json.getJSONArray("steps").toObjectList().map {
            OnboardingStepContent(
                step = it.getInt("step"),
                title = it.getString("title"),
                body = it.getString("body"),
                imageUrl = it.stringOrNull("image_url")
            )
        }
        return OnboardingContent(steps)
    }

    // endregion

    sealed class Envelope {
        data class Data(
            val data: Any?,
            val meta: PaginationMeta?,
            val httpStatus: Int
        ) : Envelope()

        data class Error(
            val error: ApiError,
            val httpStatus: Int
        ) : Envelope()
    }
}

private fun JSONObject.stringOrNull(key: String): String? =
    if (!has(key) || isNull(key)) null else optString(key).ifBlank { null }

private fun JSONObject.intOrNull(key: String): Int? =
    if (!has(key) || isNull(key)) null else optInt(key)

private fun JSONObject.doubleOrNull(key: String): Double? =
    if (!has(key) || isNull(key)) null else optDouble(key)

private fun JSONArray?.toStringList(): List<String> {
    if (this == null) return emptyList()
    return buildList {
        for (i in 0 until length()) add(getString(i))
    }
}

private fun JSONArray?.toObjectList(): List<JSONObject> {
    if (this == null) return emptyList()
    return buildList {
        for (i in 0 until length()) add(getJSONObject(i))
    }
}
