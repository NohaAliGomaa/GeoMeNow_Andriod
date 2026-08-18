package com.noha.geomenow.presentation.ar

import android.content.Context
import android.opengl.GLSurfaceView
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noha.geoar.core.ar.GeoArInitializationResult
import com.noha.geoar.core.model.AngleMath
import com.noha.geoar.core.model.GeoMath
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.navigation.NearbyRestaurantCard
import com.noha.geoarlearning.config.ARConfig
import com.noha.geoarlearning.data.repository.ARRepository
import com.noha.geoarlearning.data.repository.CompassRepository
import com.noha.geoarlearning.data.repository.LocationRepository
import com.noha.geoarlearning.data.repository.MapNavigationRepository
import com.noha.geoarlearning.data.repository.RouteRepository
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.ar.CreateArSessionRequest
import com.noha.geoarlearning.domain.geomenow.model.ar.EndArSessionRequest
import com.noha.geoarlearning.domain.geomenow.repository.ArExperienceRepository
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geoarlearning.domain.geomenow.result.onError
import com.noha.geoarlearning.domain.geomenow.result.onSuccess
import com.noha.geoarlearning.domain.model.FilteredLocation
import com.noha.geoarlearning.domain.model.Restaurant
import com.noha.geoarlearning.presentation.ar.mapper.PropertyToArCardMapper
import com.noha.geoarlearning.presentation.navigation.radar.RadarCategory
import com.noha.geoarlearning.presentation.navigation.radar.RadarMarker
import java.time.OffsetDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * GeoMeNow AR discovery + navigation ViewModel.
 *
 * Reuses the working GeoLearning stack:
 * [ARRepository] → [NavigationArController] → [NavigationArRenderer] → [NavigationArrowRenderer]
 * with [RouteRepository] / [MapNavigationRepository] for walking waypoints.
 */
class PropertyArViewModel(
    private val appContext: Context,
    private val locationRepository: LocationRepository,
    private val propertyRepository: PropertyRepository,
    private val arExperienceRepository: ArExperienceRepository,
    private val arRepository: ARRepository,
    private val routeRepository: RouteRepository,
    private val mapNavigationRepository: MapNavigationRepository,
    private val compassRepository: CompassRepository,
    private val radarRadiusMeters: Double = ARConfig.RADAR_RADIUS_METERS,
    private val arCardRadiusMeters: Double = ARConfig.AR_CARD_RADIUS_METERS,
    private val halfFovDegrees: Double = ARConfig.HALF_FOV_DEGREES
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PropertyArUiState(
            visibleRadiusMeters = radarRadiusMeters,
            arCardRadiusMeters = arCardRadiusMeters,
            halfFovDegrees = halfFovDegrees
        )
    )
    val uiState: StateFlow<PropertyArUiState> = _uiState.asStateFlow()

    val arState = arRepository.state

    fun initializeAr(): GeoArInitializationResult = arRepository.initialize()

    fun createSurfaceView(context: Context): GLSurfaceView = arRepository.createSurfaceView(context)

    fun resumeAr(surfaceView: GLSurfaceView): Result<Unit> = arRepository.resume(surfaceView)

    fun pauseAr(surfaceView: GLSurfaceView?) = arRepository.pause(surfaceView)

    fun closeAr() {
        endBaangolArSession(arrived = _uiState.value.hasArrived)
        arRepository.close()
    }

    private var locationTrackingStarted = false
    private var cachedNearbyCards: List<NearbyRestaurantCard> = emptyList()
    private var latestNearbyProperties: List<PropertySummary> = emptyList()

    /** Last catalog received from the API, unfiltered by radar radius. */
    private var latestNearbyCatalog: List<PropertySummary> = emptyList()
    private var lastNearbyFetchLat: Double? = null
    private var lastNearbyFetchLng: Double? = null
    private var lastNearbyFetchAtMillis = 0L
    private val visitedPropertyIds = mutableSetOf<String>()
    private var latestUserLat: Double? = null
    private var latestUserLng: Double? = null
    private var autoNavTriggered = false
    private var activeArSessionId: String? = null
    private var arSessionStartedAtMillis: Long = 0L
    private var arSessionPropertyId: String? = null

    init {
        viewModelScope.launch {
            arRepository.state.collect { arState ->
                val cameraHeading = arState.cameraHeadingDegrees
                    ?.takeIf { AngleMath.isValidDegrees(it) }
                _uiState.update { state ->
                    val heading = cameraHeading
                        ?: state.headingDegrees.takeIf { AngleMath.isValidDegrees(it) }
                        ?: 0.0
                    val markers = rebuildRadarMarkers(
                        properties = latestNearbyProperties.ifEmpty { state.nearbyProperties },
                        headingDegrees = heading,
                        selectedId = state.selectedProperty?.id ?: state.destination?.id,
                        visibleCardIds = arState.visibleCardIds
                    )
                    val destination = state.destination ?: state.selectedProperty
                    val lat = latestUserLat
                    val lng = latestUserLng
                    val arrowRelative = arState.arrowRelativeBearingDegrees
                        ?.takeIf { it.isFinite() }
                    val compass = if (state.isNavigating && destination != null) {
                        // Prefer the exact relative bearing used to draw the 3D arrow
                        // when the renderer has a real camera/sensor heading.
                        val waypointBearing = state.snapshot?.bearingToWaypointDegrees
                        val liveHeading = cameraHeading
                            ?: heading.takeIf { AngleMath.isValidDegrees(it) }
                        val hasArCameraHeading = cameraHeading != null
                        val relative = when {
                            arrowRelative != null && hasArCameraHeading -> arrowRelative
                            waypointBearing != null && liveHeading != null ->
                                AngleMath.shortestDeltaDegrees(liveHeading, waypointBearing)
                            arrowRelative != null -> arrowRelative
                            state.snapshot?.requiredRotationDegrees != null ->
                                state.snapshot!!.requiredRotationDegrees
                            else -> null
                        }
                        if (relative != null) {
                            com.noha.geoarlearning.domain.model.CompassGuidance(
                                headingDegrees = liveHeading
                                    ?: state.snapshot?.fusedHeadingDegrees
                                    ?: 0.0,
                                destinationBearingDegrees = waypointBearing
                                    ?: 0.0,
                                relativeBearingDegrees = relative,
                                turnInstruction = com.noha.geoarlearning.domain.model.CompassGuidance
                                    .instructionFor(relative),
                                usedGpsFallback = arrowRelative == null && liveHeading == null
                            )
                        } else if (lat != null && lng != null) {
                            compassRepository.guidance(
                                deviceHeadingDegrees = cameraHeading ?: heading,
                                userLat = lat,
                                userLng = lng,
                                destination = destination.toRestaurant()
                            )
                        } else {
                            null
                        }
                    } else {
                        null
                    }
                    state.copy(
                        arMessage = arState.message,
                        cameraHeadingDegrees = cameraHeading,
                        headingDegrees = heading,
                        visibleCardIds = arState.visibleCardIds,
                        radarMarkers = markers,
                        compassGuidance = compass
                    )
                }
            }
        }
        viewModelScope.launch {
            arRepository.cardTaps.collect { propertyId ->
                onArCardTapped(propertyId)
            }
        }
    }

    fun setPendingNavigationPropertyId(propertyId: String?) {
        if (propertyId.isNullOrBlank()) return
        autoNavTriggered = false
        _uiState.update { it.copy(pendingNavigationPropertyId = propertyId) }
        // Kick off navigation as soon as GPS is ready — don't wait for nearby scan.
        tryStartPendingNavigation()
    }

    fun startDiscovery() {
        _uiState.update {
            it.copy(
                isActive = true,
                isNavigating = false,
                hasArrived = false,
                selectedProperty = null,
                showDetailsOverlay = false,
                showEndNavigationConfirm = false,
                destination = null,
                mode = PropertyArMode.AR_DISCOVERY,
                snapshot = null,
                distanceRemainingMeters = null,
                routeError = null
            )
        }
        if (cachedNearbyCards.isNotEmpty()) {
            arRepository.setNearbyCards(cachedNearbyCards)
        }
        startLocationTrackingForDiscovery()
        tryStartPendingNavigation()
    }

    fun onArCardTapped(propertyId: String) {
        if (_uiState.value.isNavigating || _uiState.value.isCalculatingRoute) return
        val property = _uiState.value.nearbyProperties.find { it.id == propertyId }
            ?: _uiState.value.destination?.takeIf { it.id == propertyId }
            ?: return

        // Selecting a property opens the compact AR property sheet first.
        // Navigation is an explicit action from that sheet; dragging the sheet
        // to the expanded state opens the full property details screen.
        visitedPropertyIds.add(propertyId)
        _uiState.update {
            it.copy(
                selectedProperty = property,
                showDetailsOverlay = true,
                mode = PropertyArMode.AR_PROPERTY_SELECTED,
                routeError = null,
                radarMarkers = it.radarMarkers.map { marker ->
                    marker.copy(
                        isSelected = marker.id == propertyId,
                        isVisited = marker.id in visitedPropertyIds
                    )
                }
            )
        }
    }

    fun dismissDetailsOverlay() {
        _uiState.update {
            it.copy(
                showDetailsOverlay = false,
                selectedProperty = if (it.isNavigating) it.selectedProperty else null,
                routeError = null,
                mode = when {
                    it.isNavigating -> PropertyArMode.AR_NAVIGATING
                    it.hasArrived -> PropertyArMode.AR_ARRIVED
                    else -> PropertyArMode.AR_DISCOVERY
                },
                radarMarkers = it.radarMarkers.map { marker ->
                    marker.copy(isSelected = marker.id == it.destination?.id)
                }
            )
        }
    }

    /** Starts AR navigation for the currently selected property. */
    fun startNavigationFromSelection() {
        val property = _uiState.value.selectedProperty ?: return
        startNavigation(property)
    }

    fun startNavigation(property: PropertySummary) {
        val location = property.location ?: run {
            _uiState.update {
                it.copy(
                    mode = PropertyArMode.AR_ERROR,
                    loadError = appContext.getString(com.noha.geoarlearning.R.string.ar_error_no_coordinates)
                )
            }
            return
        }
        val originLat = latestUserLat
        val originLng = latestUserLng
        if (originLat == null || originLng == null) {
            _uiState.update {
                it.copy(
                    mode = PropertyArMode.AR_ERROR,
                    routeError = appContext.getString(com.noha.geoarlearning.R.string.ar_error_waiting_gps),
                    isCalculatingRoute = false
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isCalculatingRoute = true,
                showDetailsOverlay = false,
                showEndNavigationConfirm = false,
                loadError = null,
                routeError = null,
                mode = PropertyArMode.AR_LOADING_ROUTE,
                selectedProperty = property
            )
        }

        viewModelScope.launch {
            val restaurant = property.toRestaurant()
            routeRepository.fetchRoute(originLat, originLng, restaurant)
                .onSuccess { route -> beginGuidedNavigation(property, restaurant, route) }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isCalculatingRoute = false,
                            mode = PropertyArMode.AR_ERROR,
                            routeError = error.message
                                ?: appContext.getString(com.noha.geoarlearning.R.string.ar_error_route)
                        )
                    }
                }
        }
    }

    private fun beginGuidedNavigation(
        property: PropertySummary,
        restaurant: Restaurant,
        route: com.noha.geoarlearning.domain.model.NavigationRoute
    ) {
        val location = property.location ?: return
        val card = PropertyToArCardMapper.toNearbyCard(property)
        // Keep full nearby set for radar; AR renderer hides non-selected cards in NAVIGATING.
        if (cachedNearbyCards.none { it.id == property.id }) {
            cachedNearbyCards = cachedNearbyCards + card
        }
        val userPoint = GeoPoint(latestUserLat ?: location.latitude, latestUserLng ?: location.longitude)
        val firstWaypoint = route.waypoints.firstOrNull()
            ?: GeoPoint(location.latitude, location.longitude, location.altitudeMeters)
        val bearing = GeoMath.bearingDegrees(userPoint, firstWaypoint)

        mapNavigationRepository.startNavigation(restaurant, route)
        arRepository.setDestinationCard(card.cardData)
        arRepository.startNavigation(
            destination = GeoPoint(location.latitude, location.longitude, location.altitudeMeters),
            bearingToWaypoint = bearing,
            showArrow = true,
            nextWaypoint = firstWaypoint,
            distanceToWaypointMeters = route.totalDistanceMeters,
            selectedRestaurantId = property.id,
            cardData = card.cardData,
            nearbyCards = cachedNearbyCards,
            deviceHeadingDegrees = _uiState.value.cameraHeadingDegrees
                ?: _uiState.value.headingDegrees.takeIf { AngleMath.isValidDegrees(it) }
        )
        startBaangolArSession(
            propertyId = property.id,
            detectedCount = cachedNearbyCards.size
        )
        // Seed live arrow state immediately (don't wait for the next GPS tick).
        arRepository.updateNavigation(
            bearingToWaypoint = bearing,
            distanceRemainingMeters = route.totalDistanceMeters,
            hasArrived = false,
            nextWaypoint = firstWaypoint,
            distanceToWaypointMeters = route.totalDistanceMeters,
            deviceHeadingDegrees = _uiState.value.cameraHeadingDegrees
                ?: _uiState.value.headingDegrees.takeIf { AngleMath.isValidDegrees(it) }
        )

        _uiState.update { state ->
            val heading = state.cameraHeadingDegrees ?: state.headingDegrees
            state.copy(
                destination = property,
                selectedProperty = property,
                showDetailsOverlay = false,
                isCalculatingRoute = false,
                isNavigating = true,
                hasArrived = false,
                mode = PropertyArMode.AR_NAVIGATING,
                routeError = null,
                pendingNavigationPropertyId = null,
                distanceRemainingMeters = route.totalDistanceMeters,
                radarMarkers = rebuildRadarMarkers(
                    properties = latestNearbyProperties.ifEmpty { listOf(property) },
                    headingDegrees = heading,
                    selectedId = property.id,
                    visibleCardIds = emptySet()
                )
            )
        }
        // Discovery collector already owns the location loop; navigating branch updates arrow.
        if (!locationTrackingStarted) {
            startLocationTrackingForDiscovery()
        }
    }

    fun requestEndNavigation() {
        if (_uiState.value.isNavigating || _uiState.value.hasArrived) {
            _uiState.update { it.copy(showEndNavigationConfirm = true) }
        }
    }

    fun dismissEndNavigationConfirm() {
        _uiState.update { it.copy(showEndNavigationConfirm = false) }
    }

    /** Ends AR navigation and restores discovery without destroying the AR session. */
    fun stopNavigation() {
        endBaangolArSession(arrived = _uiState.value.hasArrived)
        mapNavigationRepository.stopNavigation()
        arRepository.setDestinationCard(null)
        arRepository.returnToDiscovery(cachedNearbyCards)
        _uiState.update {
            it.copy(
                isNavigating = false,
                hasArrived = false,
                distanceRemainingMeters = null,
                isCalculatingRoute = false,
                destination = null,
                selectedProperty = null,
                showDetailsOverlay = false,
                showEndNavigationConfirm = false,
                snapshot = null,
                compassGuidance = null,
                mode = PropertyArMode.AR_DISCOVERY,
                pendingNavigationPropertyId = null
            )
        }
        if (!locationTrackingStarted) {
            startDiscovery()
        }
    }

    fun toggleFovDebug() {
        _uiState.update { it.copy(showFovDebug = !it.showFovDebug) }
    }

    fun toggleDeveloperMode() {
        _uiState.update { it.copy(showDeveloperMode = !it.showDeveloperMode) }
    }

    /**
     * Filtered location emits on every fused-heading sample, which is orders of
     * magnitude faster than the API's per-minute request budget. Nearby refreshes are
     * therefore limited to meaningful movement or a periodic refresh; without this a
     * single AR session exhausts the budget and every later call fails with HTTP 429.
     */
    private fun shouldFetchNearby(lat: Double, lng: Double): Boolean {
        val now = SystemClock.elapsedRealtime()
        val lastLat = lastNearbyFetchLat
        val lastLng = lastNearbyFetchLng
        val due = lastLat == null || lastLng == null ||
            now - lastNearbyFetchAtMillis >= NEARBY_REFRESH_INTERVAL_MILLIS ||
            GeoMath.horizontalDistanceMeters(
                GeoPoint(lastLat, lastLng),
                GeoPoint(lat, lng)
            ) >= NEARBY_REFRESH_DISTANCE_METERS
        if (due) {
            lastNearbyFetchLat = lat
            lastNearbyFetchLng = lng
            lastNearbyFetchAtMillis = now
        }
        return due
    }

    private fun List<PropertySummary>.withDistancesFrom(point: GeoPoint): List<PropertySummary> =
        map { property ->
            val location = property.location ?: return@map property
            property.copy(
                distanceMeters = GeoMath.horizontalDistanceMeters(
                    GeoPoint(point.latitude, point.longitude),
                    GeoPoint(location.latitude, location.longitude, location.altitudeMeters)
                )
            )
        }

    private fun applyDiscoveryProperties(
        properties: List<PropertySummary>,
        filtered: FilteredLocation,
        sensorHeading: Double
    ) {
        latestNearbyCatalog = properties
        val nearby = properties.filter {
            (it.distanceMeters ?: Double.MAX_VALUE) <= radarRadiusMeters
        }
        latestNearbyProperties = nearby

        val arCards = nearby
            .filter { (it.distanceMeters ?: Double.MAX_VALUE) <= arCardRadiusMeters }
            .mapNotNull { property ->
                runCatching { PropertyToArCardMapper.toNearbyCard(property) }.getOrNull()
            }
        val previousIds = cachedNearbyCards.map { it.id }.toSet()
        val nextIds = arCards.map { it.id }.toSet()
        cachedNearbyCards = arCards
        // Always push cards to the renderer so discovery never stays stuck
        // on "No properties within range" after GPS / catalog updates.
        if (!_uiState.value.isNavigating) {
            arRepository.setNearbyCards(arCards)
        } else if (previousIds != nextIds) {
            arRepository.setNearbyCards(arCards)
        }

        val heading = _uiState.value.cameraHeadingDegrees ?: sensorHeading
        val markers = rebuildRadarMarkers(
            properties = nearby,
            headingDegrees = heading,
            selectedId = _uiState.value.selectedProperty?.id
                ?: _uiState.value.destination?.id
                ?: _uiState.value.pendingNavigationPropertyId,
            visibleCardIds = _uiState.value.visibleCardIds
        )
        _uiState.update {
            it.copy(
                nearbyProperties = nearby,
                radarMarkers = markers,
                horizontalAccuracyMeters = filtered.sample.horizontalAccuracyMeters,
                headingDegrees = heading,
                speedMetersPerSecond = filtered.speedMetersPerSecond,
                loadError = null,
                mode = when {
                    it.isNavigating -> PropertyArMode.AR_NAVIGATING
                    it.hasArrived -> PropertyArMode.AR_ARRIVED
                    it.showDetailsOverlay -> PropertyArMode.AR_PROPERTY_SELECTED
                    it.mode == PropertyArMode.AR_ERROR && it.routeError != null -> it.mode
                    it.mode == PropertyArMode.AR_IDLE -> PropertyArMode.AR_DISCOVERY
                    else -> it.mode
                }
            )
        }
    }

    private fun startLocationTrackingForDiscovery() {
        if (locationTrackingStarted) return
        locationTrackingStarted = true
        viewModelScope.launch {
            locationRepository.observeFilteredLocation().collect { filtered ->
                val point = filtered.sample.point
                latestUserLat = point.latitude
                latestUserLng = point.longitude
                val sensorHeading = filtered.fusedHeadingDegrees
                    .takeIf { AngleMath.isValidDegrees(it) } ?: 0.0

                if (!_uiState.value.isNavigating) {
                    if (shouldFetchNearby(point.latitude, point.longitude)) {
                        propertyRepository.getNearby(
                            lat = point.latitude,
                            lng = point.longitude,
                            radiusMeters = radarRadiusMeters.toInt(),
                            limit = 50
                        ).onSuccess { result ->
                            applyDiscoveryProperties(result.properties, filtered, sensorHeading)
                            tryStartPendingNavigation()
                        }.onError { error ->
                            if (latestNearbyCatalog.isNotEmpty()) {
                                applyDiscoveryProperties(
                                    latestNearbyCatalog.withDistancesFrom(point),
                                    filtered,
                                    sensorHeading
                                )
                            } else {
                                _uiState.update {
                                    it.copy(
                                        mode = PropertyArMode.AR_ERROR,
                                        loadError = error.userMessage
                                    )
                                }
                            }
                        }
                    } else {
                        // Between network refreshes the cached catalog is re-measured
                        // locally so the radar and AR cards keep tracking the user.
                        applyDiscoveryProperties(
                            latestNearbyCatalog.withDistancesFrom(point),
                            filtered,
                            sensorHeading
                        )
                    }
                } else {
                    // LIVE navigation updates — same path as GeoLearning ArNavigationViewModel.
                    if (latestNearbyProperties.isEmpty() &&
                        shouldFetchNearby(point.latitude, point.longitude)
                    ) {
                        propertyRepository.getNearby(
                            lat = point.latitude,
                            lng = point.longitude,
                            radiusMeters = radarRadiusMeters.toInt(),
                            limit = 50
                        ).onSuccess { result ->
                            latestNearbyCatalog = result.properties
                            latestNearbyProperties = result.properties
                            cachedNearbyCards = result.properties
                                .filter { (it.distanceMeters ?: Double.MAX_VALUE) <= arCardRadiusMeters }
                                .mapNotNull { runCatching { PropertyToArCardMapper.toNearbyCard(it) }.getOrNull() }
                        }
                    } else {
                        latestNearbyProperties = latestNearbyProperties.withDistancesFrom(point)
                    }

                    val snapshot = mapNavigationRepository.updateLocation(filtered)
                    if (snapshot != null) {
                        arRepository.updateNavigation(
                            bearingToWaypoint = snapshot.bearingToWaypointDegrees,
                            distanceRemainingMeters = snapshot.distanceRemainingMeters,
                            hasArrived = snapshot.hasArrived,
                            nextWaypoint = snapshot.currentWaypoint,
                            distanceToWaypointMeters = snapshot.distanceToWaypointMeters,
                            deviceHeadingDegrees = sensorHeading
                        )
                    }

                    val heading = _uiState.value.cameraHeadingDegrees
                        ?: snapshot?.fusedHeadingDegrees?.takeIf { AngleMath.isValidDegrees(it) }
                        ?: sensorHeading
                    val destination = _uiState.value.destination
                    val compass = if (destination != null && snapshot != null) {
                        val arrowRelative = arRepository.state.value.arrowRelativeBearingDegrees
                            ?.takeIf { it.isFinite() }
                        val liveHeading = heading.takeIf { AngleMath.isValidDegrees(it) }
                            ?: snapshot.fusedHeadingDegrees.takeIf { AngleMath.isValidDegrees(it) }
                        // Prefer sensor/live relative when AR has no real camera heading yet;
                        // otherwise a stale 0° arrowRelative locks the HUD on "go straight".
                        val hasArCameraHeading = arRepository.state.value.cameraHeadingDegrees
                            ?.takeIf { AngleMath.isValidDegrees(it) } != null
                        val relative = when {
                            arrowRelative != null && hasArCameraHeading -> arrowRelative
                            liveHeading != null -> AngleMath.shortestDeltaDegrees(
                                liveHeading,
                                snapshot.bearingToWaypointDegrees
                            )
                            arrowRelative != null -> arrowRelative
                            else -> snapshot.requiredRotationDegrees
                        }
                        com.noha.geoarlearning.domain.model.CompassGuidance(
                            headingDegrees = liveHeading ?: snapshot.fusedHeadingDegrees,
                            destinationBearingDegrees = snapshot.bearingToWaypointDegrees,
                            relativeBearingDegrees = relative,
                            turnInstruction = com.noha.geoarlearning.domain.model.CompassGuidance
                                .instructionFor(relative),
                            usedGpsFallback = arrowRelative == null && liveHeading == null
                        )
                    } else if (destination != null) {
                        compassRepository.guidance(
                            deviceHeadingDegrees = heading,
                            userLat = point.latitude,
                            userLng = point.longitude,
                            destination = destination.toRestaurant()
                        )
                    } else {
                        null
                    }

                    _uiState.update { state ->
                        val arrived = snapshot?.hasArrived == true
                        state.copy(
                            snapshot = snapshot,
                            nearbyProperties = latestNearbyProperties,
                            radarMarkers = rebuildRadarMarkers(
                                properties = latestNearbyProperties,
                                headingDegrees = heading,
                                selectedId = state.destination?.id ?: state.selectedProperty?.id,
                                visibleCardIds = state.visibleCardIds
                            ),
                            horizontalAccuracyMeters = snapshot?.horizontalAccuracyMeters
                                ?: filtered.sample.horizontalAccuracyMeters,
                            headingDegrees = heading,
                            speedMetersPerSecond = snapshot?.speedMetersPerSecond
                                ?: filtered.speedMetersPerSecond,
                            hasArrived = arrived,
                            isNavigating = snapshot?.let { !it.hasArrived } ?: state.isNavigating,
                            distanceRemainingMeters = snapshot?.distanceRemainingMeters
                                ?: state.distanceRemainingMeters,
                            compassGuidance = compass,
                            mode = when {
                                arrived -> PropertyArMode.AR_ARRIVED
                                else -> PropertyArMode.AR_NAVIGATING
                            }
                        )
                    }
                }
            }
        }
    }

    /**
     * Starts AR navigation for a property opened from Home / Explore / Details / Map.
     * Loads the property by id when it is not already in the nearby discovery set.
     */
    private fun tryStartPendingNavigation() {
        val pendingId = _uiState.value.pendingNavigationPropertyId ?: return
        if (autoNavTriggered || _uiState.value.isNavigating || _uiState.value.isCalculatingRoute) return
        if (latestUserLat == null || latestUserLng == null) return

        val fromNearby = latestNearbyProperties.find { it.id == pendingId }
            ?: _uiState.value.nearbyProperties.find { it.id == pendingId }
        if (fromNearby != null) {
            autoNavTriggered = true
            startNavigation(fromNearby)
            return
        }

        autoNavTriggered = true
        viewModelScope.launch {
            propertyRepository.getProperty(
                propertyId = pendingId,
                lat = latestUserLat,
                lng = latestUserLng
            ).onSuccess { property ->
                val summary = property.toSummary()
                if (cachedNearbyCards.none { it.id == summary.id }) {
                    runCatching { PropertyToArCardMapper.toNearbyCard(summary) }.getOrNull()?.let { card ->
                        cachedNearbyCards = cachedNearbyCards + card
                        arRepository.setNearbyCards(cachedNearbyCards)
                    }
                }
                startNavigation(summary)
            }.onError { error ->
                autoNavTriggered = false
                _uiState.update {
                    it.copy(
                        mode = PropertyArMode.AR_ERROR,
                        routeError = error.userMessage,
                        isCalculatingRoute = false
                    )
                }
            }
        }
    }

    private fun Property.toSummary(): PropertySummary = PropertySummary(
        id = id,
        title = title,
        address = address,
        location = location,
        distanceMeters = distanceMeters,
        price = price,
        beds = beds,
        baths = baths,
        sqft = sqft,
        floor = floor,
        badges = badges,
        aiMatchPercent = ai?.matchPercent,
        thumbnailUrl = media.images.firstOrNull()?.url,
        isSaved = isSaved,
        viewedInAr = true
    )

    override fun onCleared() {
        endBaangolArSession(arrived = _uiState.value.hasArrived)
        mapNavigationRepository.stopNavigation()
        arRepository.close()
        locationTrackingStarted = false
        super.onCleared()
    }

    private fun startBaangolArSession(propertyId: String, detectedCount: Int) {
        viewModelScope.launch {
            endBaangolArSession(arrived = false)
            when (
                val result = arExperienceRepository.createSession(
                    CreateArSessionRequest(
                        propertyId = propertyId,
                        mode = "ar",
                        detectedCount = detectedCount
                    )
                )
            ) {
                is DataResult.Success -> {
                    activeArSessionId = result.data.sessionId
                    arSessionStartedAtMillis = SystemClock.elapsedRealtime()
                    arSessionPropertyId = propertyId
                }
                is DataResult.Error -> {
                    activeArSessionId = null
                    arSessionStartedAtMillis = 0L
                    arSessionPropertyId = null
                }
            }
        }
    }

    private fun endBaangolArSession(arrived: Boolean) {
        val sessionId = activeArSessionId ?: return
        activeArSessionId = null
        val startedAt = arSessionStartedAtMillis
        arSessionStartedAtMillis = 0L
        arSessionPropertyId = null
        val durationSeconds = if (startedAt > 0L) {
            ((SystemClock.elapsedRealtime() - startedAt) / 1000L).toInt().coerceAtLeast(0)
        } else {
            null
        }
        viewModelScope.launch {
            arExperienceRepository.endSession(
                sessionId,
                EndArSessionRequest(
                    endedAt = OffsetDateTime.now(ZoneOffset.UTC).toString(),
                    durationSeconds = durationSeconds,
                    arrived = arrived
                )
            )
        }
    }

    private fun rebuildRadarMarkers(
        properties: List<PropertySummary>,
        headingDegrees: Double,
        selectedId: String? = null,
        visibleCardIds: Set<String> = emptySet()
    ): List<RadarMarker> {
        val userLat = latestUserLat ?: return emptyList()
        val userLng = latestUserLng ?: return emptyList()
        val userPoint = GeoPoint(userLat, userLng)

        return properties.mapNotNull { property ->
            val location = property.location ?: return@mapNotNull null
            val propPoint = GeoPoint(location.latitude, location.longitude, location.altitudeMeters)
            val distance = property.distanceMeters
                ?: GeoMath.horizontalDistanceMeters(userPoint, propPoint)

            val gpsBearing = GeoMath.bearingDegrees(userPoint, propPoint)
            val relativeBearing = AngleMath.shortestDeltaDegrees(headingDegrees, gpsBearing)
            val inFov = AngleMath.isWithinFieldOfView(
                cameraHeadingDegrees = headingDegrees,
                targetBearingDegrees = gpsBearing,
                halfFovDegrees = halfFovDegrees
            )

            RadarMarker(
                id = property.id,
                name = property.title,
                category = RadarCategory.PROPERTY,
                latitude = location.latitude,
                longitude = location.longitude,
                distanceMeters = distance,
                gpsBearingDegrees = gpsBearing,
                relativeBearingDegrees = relativeBearing,
                insideRadarRadius = distance <= radarRadiusMeters,
                insideArCardRadius = distance <= arCardRadiusMeters,
                inCameraFov = inFov,
                arCardVisible = property.id in visibleCardIds,
                isSelected = property.id == selectedId,
                isDestination = property.id == _uiState.value.destination?.id,
                isVisited = property.id in visitedPropertyIds
            )
        }
    }

    private fun PropertySummary.toRestaurant() = Restaurant(
        id = id,
        name = title,
        description = address.orEmpty(),
        address = address.orEmpty(),
        latitude = location?.latitude ?: 0.0,
        longitude = location?.longitude ?: 0.0,
        altitudeMeters = location?.altitudeMeters,
        rating = ((aiMatchPercent ?: 80) / 20f).coerceIn(1f, 5f),
        category = "Property",
        imageUri = thumbnailUrl?.takeIf { it.isNotBlank() }
    )

    private companion object {
        const val NEARBY_REFRESH_DISTANCE_METERS = 50.0
        const val NEARBY_REFRESH_INTERVAL_MILLIS = 30_000L
    }
}
