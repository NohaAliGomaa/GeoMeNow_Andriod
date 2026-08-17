package com.noha.geoarlearning.data.di

import android.content.Context
import com.noha.geoar.core.ar.GeoArConfig
import com.noha.geoar.core.navigation.NavigationConfig
import com.noha.geoarlearning.BuildConfig
import com.noha.geoarlearning.config.ARConfig
import com.noha.geoarlearning.data.geomenow.di.GeoMeNowContainer
import com.noha.geoarlearning.data.remote.RoutingService
import com.noha.geoarlearning.data.repository.ARRepository
import com.noha.geoarlearning.data.repository.CompassRepository
import com.noha.geoarlearning.data.repository.LocationRepository
import com.noha.geoarlearning.data.repository.MapNavigationRepository
import com.noha.geoarlearning.data.repository.NavigationRepository
import com.noha.geoarlearning.data.repository.RouteRepository

/**
 * Manual composition root.
 *
 * - GeoMeNow graph: [geoMeNow] (mock JSON today → Retrofit later)
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    val applicationContext: Context get() = appContext

    val locationRepository: LocationRepository =
        LocationRepository(appContext)

    val routeRepository: RouteRepository =
        RouteRepository(RoutingService(openRouteServiceApiKey = BuildConfig.ORS_API_KEY))

    /** Shared turn-by-turn engine used by both map and AR modes. */
    val navigationRepository: NavigationRepository =
        NavigationRepository()

    /** Map live-navigation + off-route detection. */
    val mapNavigationRepository: MapNavigationRepository =
        MapNavigationRepository(navigationRepository)

    val compassRepository: CompassRepository =
        CompassRepository()

    /**
     * GeoMeNow product data layer (auth, properties, AR, messaging, …).
     * Repositories never know whether data comes from JSON mocks or a backend.
     */
    val geoMeNow: GeoMeNowContainer = GeoMeNowContainer(appContext)

    fun createArRepository(): ARRepository = ARRepository(
        context = appContext,
        config = navigationConfigFromArConfig()
    )

    companion object {
        /** Radar discovery radius (meters). Prefer [ARConfig]. */
        val radarRadiusMeters: Double
            get() = ARConfig.RADAR_RADIUS_METERS

        /** @deprecated Use [radarRadiusMeters] / [ARConfig.RADAR_RADIUS_METERS]. */
        val arVisibleRadiusMeters: Double
            get() = ARConfig.RADAR_RADIUS_METERS

        fun navigationConfigFromArConfig(): NavigationConfig = NavigationConfig(
            geoArConfig = GeoArConfig(
                enterRadiusMeters = 5.0,
                exitRadiusMeters = 8.0,
                farClipMeters = (ARConfig.AR_CARD_RADIUS_METERS * 3.0)
                    .coerceAtLeast(300.0)
                    .toFloat(),
                maxHorizontalAccuracyMeters = 50.0,
                maxVerticalAccuracyMeters = 50.0,
                maxYawAccuracyDegrees = 60.0
            ),
            arrowDistanceMinMeters = ARConfig.ARROW_DISTANCE_MIN_METERS,
            arrowDistanceMaxMeters = ARConfig.ARROW_DISTANCE_MAX_METERS,
            arrowAltitudeOffsetMeters = ARConfig.ARROW_ALTITUDE_OFFSET_METERS,
            arrowBaseScaleMeters = ARConfig.ARROW_BASE_SCALE_METERS,
            arCardRadiusMeters = ARConfig.AR_CARD_RADIUS_METERS,
            arrivalThresholdMeters = ARConfig.NAVIGATION_RADIUS_METERS,
            halfFovDegrees = ARConfig.HALF_FOV_DEGREES
        )
    }
}
