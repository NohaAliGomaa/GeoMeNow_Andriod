package com.noha.geomenow.presentation.navigation

import com.noha.geoarlearning.R

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.noha.geoar.core.model.AngleMath
import com.noha.geoarlearning.data.di.AppContainer
import com.noha.geoarlearning.data.repository.LocationRepository
import com.noha.geoarlearning.data.repository.MapNavigationRepository
import com.noha.geoarlearning.data.repository.RouteRepository
import com.noha.geoarlearning.domain.model.CompassGuidance
import com.noha.geoarlearning.domain.model.NavigationRoute
import com.noha.geoarlearning.domain.model.Restaurant
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.repository.PropertyRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.presentation.common.PropertyImageResolver
import com.noha.geoarlearning.presentation.navigation.NavigationInstructionBanner
import com.noha.geoarlearning.presentation.navigation.chrome.ArrivalCelebrationCard
import com.noha.geoarlearning.presentation.navigation.chrome.EndNavigationButton
import com.noha.geoarlearning.presentation.navigation.chrome.NavigationGlassHud
import com.noha.geoarlearning.presentation.navigation.compass.NavigationCompassOverlay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PropertyNavigationUiState(
    val property: Property? = null,
    val loading: Boolean = true,
    val route: NavigationRoute? = null,
    val loadingRoute: Boolean = false,
    val navigating: Boolean = false,
    val userLat: Double? = null,
    val userLng: Double? = null,
    val error: String? = null,
    val arrived: Boolean = false,
    val distanceRemaining: Double? = null,
    val headingDegrees: Double = 0.0,
    val bearingToWaypoint: Double? = null,
    val speedMetersPerSecond: Double = 0.0
)

class PropertyNavigationViewModel(
    private val appContext: android.content.Context,
    private val propertyRepository: PropertyRepository,
    private val locationRepository: LocationRepository,
    private val routeRepository: RouteRepository,
    private val mapNavigationRepository: MapNavigationRepository
) : ViewModel() {
    private val _state = MutableStateFlow(PropertyNavigationUiState())
    val state: StateFlow<PropertyNavigationUiState> = _state.asStateFlow()

    private var propertyId: String? = null
    private var trackingStarted = false

    fun load(id: String) {
        if (propertyId == id && _state.value.property != null) return
        propertyId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val session = GeoMeNowSession(appContext)
            val current = locationRepository.getCurrentLocation().getOrNull()
            val lat = current?.point?.latitude ?: session.locationLatitude
            val lng = current?.point?.longitude ?: session.locationLongitude
            if (lat == null || lng == null) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = appContext.getString(R.string.map_location_required)
                    )
                }
                return@launch
            }
            if (current != null) session.setLocation(lat, lng)

            when (val result = propertyRepository.getProperty(id, lat, lng)) {
                is DataResult.Success -> {
                    _state.update {
                        it.copy(
                            property = result.data,
                            loading = false,
                            userLat = lat,
                            userLng = lng
                        )
                    }
                    startLocationTracking()
                    buildRoute()
                }
                is DataResult.Error -> _state.update {
                    it.copy(loading = false, error = result.error.userMessage)
                }
            }
        }
    }

    private fun startLocationTracking() {
        if (trackingStarted) return
        trackingStarted = true
        viewModelScope.launch {
            try {
                locationRepository.observeFilteredLocation().collect { filtered ->
                    val point = filtered.sample.point
                    GeoMeNowSession(appContext).setLocation(point.latitude, point.longitude)
                    val snapshot = if (_state.value.navigating) {
                        mapNavigationRepository.updateLocation(filtered)
                    } else {
                        null
                    }
                    _state.update { current ->
                        current.copy(
                            userLat = point.latitude,
                            userLng = point.longitude,
                            headingDegrees = filtered.fusedHeadingDegrees,
                            speedMetersPerSecond = filtered.speedMetersPerSecond,
                            distanceRemaining = snapshot?.distanceRemainingMeters
                                ?: current.distanceRemaining,
                            arrived = snapshot?.hasArrived ?: current.arrived,
                            navigating = snapshot?.isNavigating ?: current.navigating,
                            bearingToWaypoint = snapshot?.bearingToWaypointDegrees
                                ?: current.bearingToWaypoint
                        )
                    }
                }
            } catch (_: SecurityException) {
                // Keep last known location.
            }
        }
    }

    fun buildRoute() {
        val property = _state.value.property ?: return
        val lat = _state.value.userLat ?: return
        val lng = _state.value.userLng ?: return
        viewModelScope.launch {
            _state.update { it.copy(loadingRoute = true, error = null) }
            routeRepository.fetchRoute(lat, lng, property.toRestaurant())
                .onSuccess { route ->
                    _state.update {
                        it.copy(
                            route = route,
                            loadingRoute = false,
                            distanceRemaining = route.totalDistanceMeters
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            loadingRoute = false,
                            error = error.message
                                ?: appContext.getString(R.string.map_route_error)
                        )
                    }
                }
        }
    }

    /** Start turn-by-turn guidance on the Google Map (not AR). */
    fun startMapNavigation() {
        val property = _state.value.property ?: return
        val route = _state.value.route ?: return
        mapNavigationRepository.startNavigation(property.toRestaurant(), route)
        _state.update {
            it.copy(
                navigating = true,
                arrived = false,
                distanceRemaining = route.totalDistanceMeters
            )
        }
    }

    fun stopNavigation() {
        mapNavigationRepository.stopNavigation()
        _state.update { it.copy(navigating = false, arrived = false) }
    }

    override fun onCleared() {
        mapNavigationRepository.stopNavigation()
        super.onCleared()
    }

    private fun Property.toRestaurant() = Restaurant(
        id = id,
        name = title,
        description = description.orEmpty(),
        address = address,
        latitude = location.latitude,
        longitude = location.longitude,
        altitudeMeters = location.altitudeMeters,
        rating = ((ai?.matchPercent ?: 80) / 20f).coerceIn(1f, 5f),
        category = appContext.getString(R.string.map_property),
        imageUri = media.images.firstOrNull()?.url
    )
}

class PropertyNavigationViewModelFactory(
    private val appContext: android.content.Context,
    private val appContainer: AppContainer
) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return PropertyNavigationViewModel(
            appContext = appContext,
            propertyRepository = appContainer.geoMeNow.propertyRepository,
            locationRepository = appContainer.locationRepository,
            routeRepository = appContainer.routeRepository,
            mapNavigationRepository = appContainer.mapNavigationRepository
        ) as T
    }
}

@Composable
fun PropertyNavigationRoute(
    propertyId: String,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    onOpenArNavigation: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val appContainer = remember { AppContainer(context.applicationContext) }
    val factory = remember(appContainer) {
        PropertyNavigationViewModelFactory(context.applicationContext, appContainer)
    }
    val viewModel: PropertyNavigationViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    var hasLocationPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasLocationPermission =
            grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(propertyId) {
        viewModel.load(propertyId)
        hasLocationPermission =
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        if (!hasLocationPermission) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )
        }
    }
    DisposableEffect(Unit) { onDispose { viewModel.stopNavigation() } }

    val propertyLocation = state.property?.location
    val destination = propertyLocation?.let { LatLng(it.latitude, it.longitude) }
    val userLat = state.userLat
    val userLng = state.userLng
    val user = if (userLat != null && userLng != null) LatLng(userLat, userLng) else null
    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(user ?: LatLng(0.0, 0.0), 16f)
    }
    val photoRes = state.property?.let { PropertyImageResolver.drawableResFor(it) }
        ?: R.drawable.ic_property_placeholder
    val photoUrl = state.property?.media?.images?.firstOrNull()?.url?.let {
        PropertyImageResolver.networkUrlOrNull(it)
    }

    LaunchedEffect(user, destination, state.navigating, state.route, state.headingDegrees) {
        val currentUser = user ?: return@LaunchedEffect
        if (state.navigating) {
            camera.animate(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(currentUser)
                        .zoom(17.5f)
                        .tilt(52f)
                        .bearing(state.headingDegrees.toFloat())
                        .build()
                ),
                durationMs = 500
            )
        } else if (destination != null) {
            runCatching {
                val bounds = com.google.android.gms.maps.model.LatLngBounds.builder()
                    .include(currentUser)
                    .include(destination)
                state.route?.mapPolyline?.forEach { bounds.include(LatLng(it.latitude, it.longitude)) }
                camera.animate(CameraUpdateFactory.newLatLngBounds(bounds.build(), 120))
            }
        } else {
            camera.animate(CameraUpdateFactory.newLatLngZoom(currentUser, 16f))
        }
    }

    val navigationGuidance = if (state.navigating) {
        val bearing = state.bearingToWaypoint
        if (bearing != null) {
            val relative = AngleMath.shortestDeltaDegrees(state.headingDegrees, bearing)
            CompassGuidance(
                headingDegrees = state.headingDegrees,
                destinationBearingDegrees = bearing,
                relativeBearingDegrees = relative,
                turnInstruction = CompassGuidance.instructionFor(relative),
                usedGpsFallback = false
            )
        } else {
            null
        }
    } else {
        null
    }

    Box(Modifier.fillMaxSize().background(Color.White)) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            properties = MapProperties(isMyLocationEnabled = hasLocationPermission && user != null),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = hasLocationPermission,
                compassEnabled = true
            )
        ) {
            destination?.let {
                Marker(
                    state = MarkerState(it),
                    title = state.property?.title,
                    snippet = state.property?.address
                )
            }
            user?.let { Marker(state = MarkerState(it), title = "You") }
            state.route?.mapPolyline?.takeIf { it.size >= 2 }?.let { points ->
                Polyline(
                    points.map { LatLng(it.latitude, it.longitude) },
                    color = Color(0xFF008CA0),
                    width = 12f
                )
            }
        }

        if (com.noha.geoarlearning.BuildConfig.MAPS_API_KEY.isBlank()) {
            Surface(
                Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.94f),
                shadowElevation = 6.dp
            ) {
                Column(
                    Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.map_missing_api_key_title),
                        fontWeight = FontWeight.Bold,
                        color = GeoMeNowColors.Neutral900
                    )
                    Text(
                        text = stringResource(R.string.map_missing_api_key_body),
                        color = GeoMeNowColors.Neutral600
                    )
                }
            }
        }

        Surface(
            Modifier.fillMaxWidth().statusBarsPadding().padding(12.dp),
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                }
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop,
                        error = painterResource(photoRes),
                        placeholder = painterResource(photoRes)
                    )
                } else {
                    Image(
                        painter = painterResource(photoRes),
                        contentDescription = null,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(
                        state.property?.title ?: stringResource(R.string.map_property),
                        color = GeoMeNowColors.Neutral900,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        state.property?.address ?: stringResource(R.string.map_loading),
                        color = GeoMeNowColors.Neutral600,
                        maxLines = 1
                    )
                }
                if (user != null) {
                    IconButton(onClick = { camera.move(CameraUpdateFactory.newLatLngZoom(user, 17f)) }) {
                        Icon(Icons.Default.MyLocation, "My location", tint = GeoMeNowColors.Teal500)
                    }
                }
            }
        }

        if (state.loading) {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = GeoMeNowColors.Teal500)
        }

        state.error?.let { error ->
            Surface(
                Modifier.align(Alignment.Center).padding(24.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error, color = GeoMeNowColors.Neutral900)
                    Button(
                        onClick = viewModel::buildRoute,
                        modifier = Modifier.padding(top = 12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GeoMeNowColors.Teal500)
                    ) { Text(stringResource(R.string.map_try_again)) }
                }
            }
        }

        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when {
                state.arrived -> {
                    ArrivalCelebrationCard(
                        destinationName = state.property?.title ?: "Destination",
                        visible = true,
                        onFinish = { viewModel.stopNavigation(); onBack() },
                        onViewProperty = onPreview
                    )
                }
                state.navigating -> {
                    val distance = state.distanceRemaining
                        ?: state.route?.totalDistanceMeters
                        ?: 0.0
                    NavigationInstructionBanner(
                        guidance = navigationGuidance,
                        distanceRemainingMeters = distance,
                        hasArrived = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    NavigationGlassHud(
                        destinationName = state.property?.title ?: stringResource(R.string.ar_navigating_fallback),
                        remainingDistanceMeters = distance,
                        walkMinutes = state.route?.walkMinutes
                            ?: kotlin.math.ceil(distance / 1.4 / 60.0).toInt().coerceAtLeast(1),
                        speedMetersPerSecond = state.speedMetersPerSecond,
                        streetOrRouteLabel = state.property?.address ?: stringResource(R.string.ar_walking_route),
                        imageUrl = photoUrl,
                        imageResId = photoRes,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        NavigationCompassOverlay(guidance = navigationGuidance)
                        EndNavigationButton(
                            onClick = viewModel::stopNavigation,
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.map_end_navigation)
                        )
                    }
                }
                else -> {
                    MapJourneySheet(
                        state = state,
                        photoUrl = photoUrl,
                        photoRes = photoRes,
                        onStart = {
                            if (state.route == null) viewModel.buildRoute()
                            else viewModel.startMapNavigation()
                        },
                        onOpenAr = { onOpenArNavigation(propertyId) },
                        formatDistance = { formatDistance(it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MapJourneySheet(
    state: PropertyNavigationUiState,
    photoUrl: String?,
    photoRes: Int,
    onStart: () -> Unit,
    onOpenAr: () -> Unit,
    formatDistance: @Composable (Double) -> String
) {
    var mode by remember { mutableStateOf(0) }
    val route = state.route
    val remaining = route?.totalDistanceMeters ?: state.distanceRemaining ?: 480.0
    val walkMin = route?.walkMinutes ?: 6
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = Color.White,
        shadowElevation = 12.dp
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = photoUrl,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                        error = painterResource(photoRes),
                        placeholder = painterResource(photoRes)
                    )
                } else {
                    Image(
                        painter = painterResource(photoRes),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(state.property?.title ?: stringResource(R.string.map_property), fontWeight = FontWeight.Bold)
                    Text(state.property?.address.orEmpty(), color = GeoMeNowColors.Neutral600)
                    Text(
                        formatArNavPrice(state),
                        color = GeoMeNowColors.Teal500,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                journeyStat(stringResource(R.string.map_remaining), formatDistance(remaining))
                journeyStat(stringResource(R.string.map_mode_walk), stringResource(R.string.nav_walk_minutes, walkMin))
                journeyStat(stringResource(R.string.nav_eta), etaLabel(walkMin))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    0 to R.string.map_mode_walk,
                    1 to R.string.map_mode_drive,
                    2 to R.string.map_mode_transit
                ).forEach { (index, label) ->
                    Surface(
                        onClick = { mode = index },
                        shape = RoundedCornerShape(14.dp),
                        color = if (mode == index) GeoMeNowColors.Teal50 else GeoMeNowColors.Neutral100,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            stringResource(label),
                            modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(),
                            color = if (mode == index) GeoMeNowColors.Teal700 else GeoMeNowColors.Neutral700,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFF2EAFE), modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenAr)) {
                Column(Modifier.padding(14.dp)) {
                    Text(stringResource(R.string.map_ar_nearby_title), color = Color(0xFF6729B8), fontWeight = FontWeight.ExtraBold)
                    Text(stringResource(R.string.map_ar_nearby_body), color = Color(0xFF7B4BB0), modifier = Modifier.padding(top = 4.dp))
                    Text(stringResource(R.string.map_ar_distance_left, formatDistance(200.0)), color = Color(0xFF6729B8), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                }
            }
            Button(
                onClick = onStart,
                enabled = !state.loadingRoute && state.userLat != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GeoMeNowColors.Teal500)
            ) {
                if (state.loadingRoute) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.map_start_navigation), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun journeyStat(label: String, value: String) {
    Column {
        Text(label.uppercase(), color = GeoMeNowColors.Neutral500, fontWeight = FontWeight.Bold)
        Text(value, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun etaLabel(walkMinutes: Int): String {
    val cal = java.util.Calendar.getInstance()
    cal.add(java.util.Calendar.MINUTE, walkMinutes)
    return java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(cal.time)
}

@Composable
private fun formatArNavPrice(state: PropertyNavigationUiState): String {
    val price = state.property?.price ?: return ""
    val amount = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format(price.amount.toLong())
    return if (price.period != null) stringResource(R.string.property_details_price_per_month, amount) else amount
}

@Composable
private fun formatDistance(meters: Double): String =
    if (meters < 1000) {
        stringResource(R.string.nav_distance_m, meters.toInt())
    } else {
        stringResource(R.string.nav_distance_km, String.format(java.util.Locale.US, "%.1f", meters / 1000.0))
    }
