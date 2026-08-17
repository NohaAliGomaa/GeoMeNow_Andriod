package com.noha.geoarlearning.data.repository

import android.content.Context
import android.opengl.GLSurfaceView
import com.noha.geoar.core.ar.GeoArInitializationResult
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.navigation.NavigationArController
import com.noha.geoar.core.navigation.NavigationCardData
import com.noha.geoar.core.navigation.NavigationConfig
import com.noha.geoar.core.navigation.NavigationState
import com.noha.geoar.core.navigation.NearbyRestaurantCard
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Repository facade over [NavigationArController] for AR discovery + navigation.
 */
class ARRepository(
    context: Context,
    config: NavigationConfig = NavigationConfig()
) {
    private val controller = NavigationArController(
        context = context.applicationContext,
        config = config
    )

    val state: StateFlow<NavigationState> = controller.state
    val cardTaps: SharedFlow<String> = controller.cardTaps

    fun initialize(): GeoArInitializationResult = controller.initialize()

    fun createSurfaceView(context: Context): GLSurfaceView =
        controller.createSurfaceView(context)

    fun resume(surfaceView: GLSurfaceView): Result<Unit> =
        controller.resume(surfaceView)

    fun pause(surfaceView: GLSurfaceView? = null) =
        controller.pause(surfaceView)

    fun setNearbyCards(cards: List<NearbyRestaurantCard>) {
        controller.setNearbyCards(cards)
    }

    fun returnToDiscovery(cards: List<NearbyRestaurantCard>) {
        controller.returnToDiscovery(cards)
    }

    fun startNavigation(
        destination: GeoPoint,
        bearingToWaypoint: Double,
        showArrow: Boolean = true,
        nextWaypoint: GeoPoint? = null,
        distanceToWaypointMeters: Double = Double.MAX_VALUE,
        selectedRestaurantId: String? = null,
        cardData: NavigationCardData? = null,
        nearbyCards: List<NearbyRestaurantCard> = emptyList(),
        deviceHeadingDegrees: Double? = null
    ) {
        controller.startNavigation(
            destination = destination,
            bearingToWaypoint = bearingToWaypoint,
            showArrow = showArrow,
            nextWaypoint = nextWaypoint,
            distanceToWaypointMeters = distanceToWaypointMeters,
            selectedRestaurantId = selectedRestaurantId,
            cardData = cardData,
            nearbyCards = nearbyCards,
            deviceHeadingDegrees = deviceHeadingDegrees
        )
    }

    fun updateNavigation(
        bearingToWaypoint: Double,
        distanceRemainingMeters: Double,
        hasArrived: Boolean,
        nextWaypoint: GeoPoint? = null,
        distanceToWaypointMeters: Double = Double.MAX_VALUE,
        deviceHeadingDegrees: Double? = null
    ) {
        controller.updateNavigation(
            bearingToWaypoint = bearingToWaypoint,
            distanceRemainingMeters = distanceRemainingMeters,
            hasArrived = hasArrived,
            nextWaypoint = nextWaypoint,
            distanceToWaypointMeters = distanceToWaypointMeters,
            deviceHeadingDegrees = deviceHeadingDegrees
        )
    }

    fun setDestinationCard(cardData: NavigationCardData?) {
        controller.setDestinationCard(cardData)
    }

    fun close() = controller.close()
}
