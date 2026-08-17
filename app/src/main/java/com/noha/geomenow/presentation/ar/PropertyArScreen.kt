package com.noha.geomenow.presentation.ar

import com.noha.geoarlearning.R

import android.Manifest
import android.content.pm.PackageManager
import android.opengl.GLSurfaceView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoSearchField
import com.noha.geomenow.designsystem.component.GeoSecondaryButton
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.noha.geoar.core.ar.GeoArInitializationResult
import com.noha.geoarlearning.data.di.AppContainer
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geoarlearning.presentation.navigation.DestinationEdgeIndicator
import com.noha.geoarlearning.presentation.navigation.NavigationInstructionBanner
import com.noha.geoarlearning.presentation.navigation.chrome.ArrivalCelebrationCard
import com.noha.geoarlearning.presentation.navigation.chrome.EndNavigationButton
import com.noha.geoarlearning.presentation.navigation.chrome.GpsStatusCard
import com.noha.geoarlearning.presentation.navigation.chrome.NavigationGlassHud
import com.noha.geoarlearning.presentation.navigation.chrome.hudGlass
import com.noha.geoarlearning.presentation.navigation.compass.NavigationCompassOverlay
import com.noha.geoarlearning.presentation.navigation.radar.RadarOverlay
import com.noha.geoarlearning.ui.theme.AppDimens
import com.noha.geoarlearning.ui.theme.BrandAmber
import com.noha.geoarlearning.ui.theme.DarkSurface
import com.noha.geoarlearning.ui.theme.HudOnGlass
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.ceil

/**
 * GeoMeNow AR route — reuses GeoLearning [NavigationArController] via [PropertyArViewModel].
 */
@Composable
fun PropertyArRoute(
    propertyId: String?,
    onBack: () -> Unit,
    onPropertyTapped: (String) -> Unit,
    onMapNavigation: (String) -> Unit = {},
    onOpenMapMode: () -> Unit = {},
    onContactAgent: (String) -> Unit = {},
    appContainer: AppContainer? = null
) {
    val context = LocalContext.current
    val actualAppContainer = appContainer ?: remember { AppContainer(context) }
    val factory = remember { PropertyArViewModelFactory.create(actualAppContainer) }
    val viewModel: PropertyArViewModel = viewModel(factory = factory)

    LaunchedEffect(propertyId) {
        viewModel.setPendingNavigationPropertyId(propertyId)
    }

    PropertyArScreen(
        viewModel = viewModel,
        onBack = onBack,
        onPropertyTapped = onPropertyTapped,
        onMapNavigation = onMapNavigation,
        onOpenMapMode = onOpenMapMode,
        onContactAgent = onContactAgent
    )
}

@Composable
private fun PropertyArScreen(
    viewModel: PropertyArViewModel,
    onBack: () -> Unit,
    onPropertyTapped: (String) -> Unit,
    onMapNavigation: (String) -> Unit,
    onOpenMapMode: () -> Unit,
    onContactAgent: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val arState by viewModel.arState.collectAsStateWithLifecycle()

    var surfaceView by remember { mutableStateOf<GLSurfaceView?>(null) }
    var hasPermissions by remember { mutableStateOf(false) }
    var arInitialized by remember { mutableStateOf(false) }
    var arInitError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasPermissions = permissions.getOrDefault(Manifest.permission.CAMERA, false) &&
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false)
    }

    LaunchedEffect(Unit) {
        val cameraPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        val locationPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        hasPermissions = cameraPermission && locationPermission
        if (!hasPermissions) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    BackHandler {
        when {
            uiState.showEndNavigationConfirm -> viewModel.dismissEndNavigationConfirm()
            uiState.showDetailsOverlay -> viewModel.dismissDetailsOverlay()
            uiState.isNavigating || uiState.hasArrived -> viewModel.requestEndNavigation()
            else -> {
                viewModel.closeAr()
                onBack()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (!hasPermissions) {
            PermissionDeniedPane(onBack = onBack)
            return@Box
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val view = viewModel.createSurfaceView(ctx)
                surfaceView = view
                view
            }
        )

        LaunchedEffect(surfaceView, hasPermissions) {
            val surface = surfaceView ?: return@LaunchedEffect
            if (!hasPermissions || arInitialized) return@LaunchedEffect
            when (val initResult = viewModel.initializeAr()) {
                is GeoArInitializationResult.Ready -> {
                    arInitialized = true
                    arInitError = null
                    val result = viewModel.resumeAr(surface)
                    if (result.isSuccess) {
                        viewModel.startDiscovery()
                    } else {
                        arInitError = result.exceptionOrNull()?.message
                            ?: context.getString(R.string.ar_init_resume_failed)
                    }
                }
                else -> {
                    arInitError = when (initResult) {
                        GeoArInitializationResult.InstallationRequired ->
                            context.getString(R.string.ar_init_install_play_services)
                        GeoArInitializationResult.ArCoreUnsupported ->
                            context.getString(R.string.ar_init_unsupported)
                        GeoArInitializationResult.GeospatialUnsupported ->
                            context.getString(R.string.ar_init_geospatial_unsupported)
                        GeoArInitializationResult.PermissionRequired ->
                            context.getString(R.string.ar_init_permission)
                        is GeoArInitializationResult.Failed ->
                            initResult.message
                        else -> context.getString(R.string.ar_init_not_ready)
                    }
                }
            }
        }

        DisposableEffect(lifecycle, surfaceView) {
            val observer = LifecycleEventObserver { _, event ->
                val surface = surfaceView
                when (event) {
                    Lifecycle.Event.ON_RESUME -> {
                        if (arInitialized && surface != null) {
                            viewModel.initializeAr()
                            viewModel.resumeAr(surface)
                        }
                    }
                    Lifecycle.Event.ON_PAUSE -> viewModel.pauseAr(surface)
                    Lifecycle.Event.ON_DESTROY -> viewModel.closeAr()
                    else -> Unit
                }
            }
            lifecycle.addObserver(observer)
            onDispose {
                lifecycle.removeObserver(observer)
                viewModel.pauseAr(surfaceView)
            }
        }

        val isLandscape =
            LocalConfiguration.current.orientation ==
                android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val hudMaxWidth = if (isLandscape) 520.dp else Dp.Unspecified

        if (!uiState.isNavigating && !uiState.hasArrived) {
            ArDiscoveryChrome(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                onOpenMapMode = onOpenMapMode
            )
        }

        // Top: GPS + Radar (GeoLearning chrome)
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = AppDimens.hudScreenMargin, vertical = AppDimens.hudGap)
                .padding(top = if (!uiState.isNavigating && !uiState.hasArrived) 108.dp else 0.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            GpsStatusCard(
                destinationName = uiState.destination?.title,
                remainingDistanceMeters = uiState.snapshot?.distanceRemainingMeters
                    ?: uiState.distanceRemainingMeters
                    ?: uiState.destination?.distanceMeters,
                accuracyMeters = uiState.horizontalAccuracyMeters,
                speedMetersPerSecond = uiState.speedMetersPerSecond,
                headingDegrees = uiState.headingDegrees,
                showDeveloperMode = uiState.showDeveloperMode,
                onToggleDeveloperMode = viewModel::toggleDeveloperMode
            )
            RadarOverlay(
                markers = uiState.radarMarkers,
                radiusMeters = uiState.visibleRadiusMeters,
                size = AppDimens.hudRadarSize
            )
        }

        AnimatedVisibility(
            visible = !uiState.isNavigating && !uiState.hasArrived && uiState.isActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 132.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.ar_nearby_in_view,
                    uiState.nearbyProperties.size,
                    uiState.radarMarkers.count { it.inCameraFov }
                ),
                color = HudOnGlass,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .hudGlass(elevation = 4.dp, cornerRadius = 12.dp)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        if (uiState.isNavigating && !uiState.hasArrived) {
            DestinationEdgeIndicator(
                guidance = uiState.compassGuidance,
                halfFovDegrees = uiState.halfFovDegrees,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 200.dp)
            )
        }

        // Bottom HUD — same GeoLearning navigation chrome (NOT map HUD)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .then(
                    if (hudMaxWidth != Dp.Unspecified) Modifier.widthIn(max = hudMaxWidth)
                    else Modifier
                )
                .navigationBarsPadding()
                .padding(
                    horizontal = AppDimens.hudScreenMargin,
                    vertical = AppDimens.hudGap
                ),
            verticalArrangement = Arrangement.spacedBy(AppDimens.hudGap)
        ) {
            when {
                uiState.hasArrived -> {
                    ArrivalCelebrationCard(
                        destinationName = uiState.destination?.title ?: stringResource(R.string.ar_destination_fallback),
                        visible = true,
                        onFinish = { viewModel.stopNavigation() },
                        onViewProperty = uiState.destination?.let { dest ->
                            { onPropertyTapped(dest.id) }
                        }
                    )
                }
                uiState.isNavigating -> {
                    val distance = uiState.snapshot?.distanceRemainingMeters
                        ?: uiState.distanceRemainingMeters
                        ?: uiState.destination?.distanceMeters
                        ?: 0.0
                    val walkMinutes = ceil(distance / 1.4 / 60.0).toInt().coerceAtLeast(1)

                    if (!arState.arrowVisible) {
                        Text(
                            text = stringResource(R.string.ar_waiting_arrow),
                            color = HudOnGlass,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .hudGlass(elevation = 4.dp, cornerRadius = 12.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    NavigationInstructionBanner(
                        guidance = uiState.compassGuidance,
                        distanceRemainingMeters = distance,
                        hasArrived = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    NavigationGlassHud(
                        destinationName = uiState.destination?.title ?: stringResource(R.string.ar_navigating_fallback),
                        remainingDistanceMeters = distance,
                        walkMinutes = walkMinutes,
                        speedMetersPerSecond = uiState.speedMetersPerSecond,
                        streetOrRouteLabel = uiState.destination?.address
                            ?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.ar_walking_route),
                        imageUrl = uiState.destination?.let {
                            com.noha.geomenow.presentation.common.PropertyImageResolver
                                .networkUrlOrNull(it.thumbnailUrl)
                        },
                        imageResId = uiState.destination?.let {
                            com.noha.geomenow.presentation.common.PropertyImageResolver
                                .drawableResFor(it)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppDimens.hudGap)
                    ) {
                        NavigationCompassOverlay(guidance = uiState.compassGuidance)
                        EndNavigationButton(
                            onClick = viewModel::requestEndNavigation,
                            modifier = Modifier.weight(1f),
                            text = stringResource(R.string.ar_end_navigation)
                        )
                    }
                }
                else -> {
                    arState.message?.let { message ->
                        Text(
                            text = message,
                            color = HudOnGlass,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .hudGlass(elevation = 4.dp, cornerRadius = 12.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        EndNavigationButton(
                            onClick = {
                                viewModel.closeAr()
                                onBack()
                            },
                            text = stringResource(R.string.ar_exit)
                        )
                    }
                }
            }
        }

        if (uiState.showDetailsOverlay && uiState.selectedProperty != null && !uiState.isNavigating) {
            ArPropertyDetailsOverlay(
                property = uiState.selectedProperty!!,
                isCalculatingRoute = uiState.isCalculatingRoute,
                routeError = uiState.routeError,
                onDismiss = viewModel::dismissDetailsOverlay,
                onStartArNavigation = viewModel::startNavigationFromSelection,
                onMapNavigation = { id -> onMapNavigation(id) },
                onContactAgent = { onContactAgent(uiState.selectedProperty?.id.orEmpty()) },
                onOpenFullDetails = {
                    val id = uiState.selectedProperty?.id ?: return@ArPropertyDetailsOverlay
                    viewModel.dismissDetailsOverlay()
                    onPropertyTapped(id)
                }
            )
        }

        if (uiState.isCalculatingRoute) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = HudOnGlass)
            }
        }

        arInitError?.let { error ->
            ErrorPane(
                message = error,
                onRetry = {
                    arInitError = null
                    arInitialized = false
                },
                onExit = onBack
            )
        }

        uiState.loadError?.let { error ->
            ErrorPane(message = error, onRetry = viewModel::startDiscovery, onExit = onBack)
        }

        if (uiState.showEndNavigationConfirm) {
            AlertDialog(
                onDismissRequest = viewModel::dismissEndNavigationConfirm,
                title = { Text(stringResource(R.string.ar_end_navigation_title)) },
                text = { Text(stringResource(R.string.ar_end_navigation_body)) },
                confirmButton = {
                    TextButton(onClick = viewModel::stopNavigation) {
                        Text(stringResource(R.string.ar_end))
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissEndNavigationConfirm) {
                        Text(stringResource(R.string.ar_continue))
                    }
                }
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ArDiscoveryChrome(modifier: Modifier = Modifier, onOpenMapMode: () -> Unit) {
    var query by remember { mutableStateOf("") }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GeoSearchField(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.ar_explore_area),
                trailingIcon = GeoIcons.Mic,
                modifier = Modifier.weight(1f)
            )
            Surface(shape = RoundedCornerShape(12.dp), color = GeoMeNowColors.Teal500, modifier = Modifier.size(46.dp)) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(GeoIcons.Filter, null, tint = Color.White)
                }
            }
        }
        Row(
            Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.28f))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(18.dp), color = GeoMeNowColors.Teal700) {
                Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(GeoIcons.ArView, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.ar_view), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
                }
            }
            Text(
                stringResource(R.string.map_view),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable(onClick = onOpenMapMode).padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ArPropertyDetailsOverlay(
    property: PropertySummary,
    isCalculatingRoute: Boolean,
    routeError: String?,
    onDismiss: () -> Unit,
    onStartArNavigation: () -> Unit,
    onMapNavigation: (String) -> Unit,
    onContactAgent: () -> Unit,
    onOpenFullDetails: () -> Unit
) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }
    val imageRes = com.noha.geomenow.presentation.common.PropertyImageResolver.drawableResFor(property)
    val imageUrl = com.noha.geomenow.presentation.common.PropertyImageResolver.networkUrlOrNull(property.thumbnailUrl)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val miles = property.distanceMeters?.let { String.format(Locale.US, "%.1f", it / 1609.34) }
    val amenityKeys = listOf("gym", "pool", "pet_friendly", "parking", "high_speed_internet")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = {
            Box(Modifier.clickable { expanded = !expanded }.padding(vertical = 10.dp).size(width = 42.dp, height = 5.dp).clip(RoundedCornerShape(10.dp)).background(Color.LightGray))
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Box(Modifier.fillMaxWidth().height(if (expanded) 210.dp else 168.dp)) {
                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = property.title,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop,
                        error = painterResource(imageRes),
                        placeholder = painterResource(imageRes)
                    )
                } else {
                    Image(
                        painter = painterResource(imageRes),
                        contentDescription = property.title,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(20.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                if (expanded) {
                    Row(Modifier.align(Alignment.TopStart).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = .95f)) {
                            Text(stringResource(R.string.property_details_ar_ready), color = Color(0xFF087F95), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                        }
                        if (property.badges.contains(PropertyBadge.VERIFIED)) {
                            Surface(shape = RoundedCornerShape(22.dp), color = Color.White.copy(alpha = .95f)) {
                                Text(stringResource(R.string.property_details_verified), color = Color(0xFF6729B8), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }
                }
                Row(Modifier.align(Alignment.TopEnd).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color.White, modifier = Modifier.size(36.dp)) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(if (property.isSaved) GeoIcons.FavoriteFilled else GeoIcons.Favorite, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (expanded) {
                        Surface(shape = RoundedCornerShape(12.dp), color = Color.White, modifier = Modifier.size(36.dp)) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(GeoIcons.Share, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                if (expanded) {
                    Surface(shape = RoundedCornerShape(10.dp), color = Color.Black.copy(alpha = 0.55f), modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)) {
                        Text(stringResource(R.string.property_details_gallery_count, 1, 12), color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }

            if (expanded) {
                Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.Top) {
                    Text(property.title, color = Color(0xFF0D1728), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    Text(formatArPrice(property), color = Color(0xFF087F95), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                    Icon(GeoIcons.Place, null, tint = Color(0xFF737B8A), modifier = Modifier.size(14.dp))
                    Text(
                        listOfNotNull(property.address, miles?.let { context.getString(R.string.property_details_distance, it) }).joinToString(" • "),
                        color = Color(0xFF737B8A),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFF4F6F8), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        property.beds?.let { SpecCell(GeoIcons.Bed, context.getString(R.string.ar_sheet_beds, it)) }
                        property.baths?.let { SpecCell(GeoIcons.Bath, context.getString(R.string.ar_sheet_baths, it)) }
                        property.sqft?.let { SpecCell(GeoIcons.Sqft, context.getString(R.string.ar_sheet_sqft, it)) }
                        property.floor?.let { SpecCell(GeoIcons.Apartment, context.getString(R.string.ar_sheet_floor, it)) }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GeoSecondaryButton(
                        text = stringResource(R.string.property_details_navigate),
                        onClick = { onMapNavigation(property.id) },
                        leadingIcon = GeoIcons.Navigate,
                        fillMaxWidth = false,
                        modifier = Modifier.weight(1f)
                    )
                    GeoSecondaryButton(
                        text = stringResource(R.string.property_details_contact_agent),
                        onClick = onContactAgent,
                        leadingIcon = GeoIcons.Chat,
                        fillMaxWidth = false,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (property.aiMatchPercent != null) {
                    Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFF2EAFE), modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(GeoMeNowColors.AiPurple), contentAlignment = Alignment.Center) {
                                Icon(GeoIcons.Chat, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Column(Modifier.padding(start = 10.dp)) {
                                Text(stringResource(R.string.ar_sheet_ai_match, property.aiMatchPercent), color = Color(0xFF6729B8), fontWeight = FontWeight.ExtraBold)
                                Text(stringResource(R.string.ar_sheet_ai_fit), color = Color(0xFF7B4BB0), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    amenityKeys.forEach { key ->
                        Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFF4F6F8)) {
                            Text(amenityChipLabel(key), color = Color(0xFF4A5160), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                    }
                }
                GeoPrimaryButton(
                    text = stringResource(R.string.property_details_view_full_details),
                    onClick = onOpenFullDetails,
                    modifier = Modifier.padding(top = 16.dp, bottom = 12.dp)
                )
            } else {
                Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(property.title, color = Color(0xFF0D1728), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                    property.aiMatchPercent?.let {
                        Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFF2EAFE)) {
                            Text(stringResource(R.string.ar_sheet_ai_match, it), color = Color(0xFF6729B8), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp))
                        }
                    }
                }
                Text(formatArPrice(property), color = Color(0xFF087F95), fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text(
                    buildString {
                        property.beds?.let { append(context.getString(R.string.ar_sheet_beds, it)) }
                        property.baths?.let { if (isNotEmpty()) append("  •  "); append(context.getString(R.string.ar_sheet_baths, it)) }
                        property.sqft?.let { if (isNotEmpty()) append("  •  "); append(context.getString(R.string.ar_sheet_sqft, it)) }
                        miles?.let { if (isNotEmpty()) append("  •  "); append(context.getString(R.string.property_details_distance, it)) }
                    },
                    color = Color(0xFF8B93A1),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
                GeoPrimaryButton(
                    text = stringResource(R.string.property_details_view_details),
                    onClick = { expanded = true },
                    modifier = Modifier.padding(top = 14.dp, bottom = 8.dp)
                )
            }
            routeError?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
            if (isCalculatingRoute) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp), color = Color(0xFF087F95))
            }
        }
    }
}

@Composable
private fun SpecCell(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(18.dp))
        Text(label, color = Color(0xFF4A5160), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun amenityChipLabel(key: String): String = when (key) {
    "gym" -> stringResource(R.string.amenity_gym)
    "pool" -> stringResource(R.string.amenity_pool)
    "pet_friendly" -> stringResource(R.string.amenity_pet_friendly)
    "parking" -> stringResource(R.string.amenity_parking)
    else -> stringResource(R.string.amenity_high_speed_internet)
}

@Composable
private fun PermissionDeniedPane(onBack: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.ar_permission_required),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium
            )
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.ar_exit), color = Color.White)
            }
        }
    }
}

@Composable
private fun ErrorPane(
    message: String,
    onRetry: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = message, color = Color.White, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRetry) {
                    Text(stringResource(R.string.ar_retry), color = Color.White)
                }
                TextButton(onClick = onExit) {
                    Text(stringResource(R.string.ar_exit), color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun formatArPrice(property: PropertySummary): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
        maximumFractionDigits = 0
    }
    val amount = formatter.format(property.price.amount)
    return if (property.price.period != null) {
        stringResource(R.string.ar_price_per_month, amount)
    } else {
        amount
    }
}
