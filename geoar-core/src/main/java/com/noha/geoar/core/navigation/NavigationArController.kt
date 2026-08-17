package com.noha.geoar.core.navigation

import android.content.Context
import android.graphics.PixelFormat
import android.opengl.GLSurfaceView
import android.util.Log
import android.view.MotionEvent
import android.view.Surface
import com.noha.geoar.core.ar.ArCoreGeoEngine
import com.noha.geoar.core.ar.GeoArInitializationResult
import com.noha.geoar.core.ar.GeoArStatus
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.render.NavigationArRenderer
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicReference

/**
 * Controller for AR discovery + navigation mode.
 * Mirrors [com.noha.geoar.core.ar.GeoArController] but drives [NavigationArRenderer].
 */
class NavigationArController(
    context: Context,
    private val config: NavigationConfig = NavigationConfig()
) {
    private val appContext = context.applicationContext
    private val engine = ArCoreGeoEngine(appContext)
    private val commandReference = AtomicReference(NavigationCommand())
    private val _state = MutableStateFlow(NavigationState())
    val state: StateFlow<NavigationState> = _state.asStateFlow()

    private val _cardTaps = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val cardTaps: SharedFlow<String> = _cardTaps.asSharedFlow()

    @Volatile
    private var running = false
    private var activeSurface: GLSurfaceView? = null
    private var activeRenderer: NavigationArRenderer? = null

    fun initialize(): GeoArInitializationResult {
        Log.i(TAG, "initialize() called, running=$running")
        if (_state.value.status == GeoArStatus.ERROR) {
            resetFailedSession()
        }
        val result = engine.initialize()
        _state.value = when (result) {
            GeoArInitializationResult.Ready -> _state.value.copy(
                status = GeoArStatus.READY,
                message = "Navigation AR session ready"
            )
            GeoArInitializationResult.CheckingAvailability -> _state.value.copy(
                message = "Checking ARCore availability…"
            )
            GeoArInitializationResult.InstallationRequired -> _state.value.copy(
                status = GeoArStatus.ERROR,
                message = "Install Google Play Services for AR"
            )
            GeoArInitializationResult.ArCoreUnsupported -> _state.value.copy(
                status = GeoArStatus.ERROR,
                message = "ARCore not supported on this device"
            )
            GeoArInitializationResult.GeospatialUnsupported -> _state.value.copy(
                status = GeoArStatus.ERROR,
                message = "Geospatial mode not supported"
            )
            GeoArInitializationResult.PermissionRequired -> _state.value.copy(
                message = "Camera and location permissions required"
            )
            is GeoArInitializationResult.Failed -> _state.value.copy(
                status = GeoArStatus.ERROR,
                message = "ARCore error: ${result.message}"
            )
        }
        return result
    }

    private fun resetFailedSession() {
        running = false
        activeSurface?.onPause()
        activeRenderer?.release()
        activeRenderer = null
        activeSurface = null
        engine.close()
        _state.value = NavigationState()
    }

    fun createSurfaceView(context: Context): GLSurfaceView {
        activeRenderer?.release()
        val surface = GLSurfaceView(context).apply {
            holder.setFormat(PixelFormat.OPAQUE)
            setPreserveEGLContextOnPause(true)
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
            setZOrderOnTop(false)
        }
        val renderer = NavigationArRenderer(
            context = appContext,
            sessionProvider = { engine.currentSession },
            isSessionRunning = { running },
            commandReference = commandReference,
            config = config,
            displayRotationProvider = {
                surface.display?.rotation ?: Surface.ROTATION_0
            },
            onStateChanged = { frameState -> _state.value = frameState },
            onCardTapped = { id -> _cardTaps.tryEmit(id) }
        )
        surface.setRenderer(renderer)
        surface.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        surface.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                renderer.queueTap(event.x, event.y)
            }
            true
        }
        activeSurface = surface
        activeRenderer = renderer
        return surface
    }

    fun resume(surfaceView: GLSurfaceView): Result<Unit> {
        if (running) return Result.success(Unit)

        val initResult = when {
            engine.currentSession != null -> GeoArInitializationResult.Ready
            else -> initialize()
        }
        if (initResult != GeoArInitializationResult.Ready) {
            val message = _state.value.message ?: "AR session not ready ($initResult)"
            return Result.failure(IllegalStateException(message))
        }

        return engine.resume().onSuccess {
            running = true
            surfaceView.onResume()
            _state.value = _state.value.copy(
                status = GeoArStatus.RUNNING,
                message = "Starting navigation AR"
            )
        }.onFailure { error ->
            _state.value = _state.value.copy(
                status = GeoArStatus.ERROR,
                message = error.message ?: "Resume failed"
            )
        }
    }

    fun pause(surfaceView: GLSurfaceView? = activeSurface) {
        if (!running) return
        running = false
        surfaceView?.onPause()
        engine.pause()
        if (_state.value.isSessionReady) {
            _state.value = _state.value.copy(
                status = GeoArStatus.PAUSED,
                message = "Navigation paused"
            )
        }
    }

    /**
     * Updates discovery POI cards.
     * Safe during navigation: only refreshes [nearbyCards] and never clears the arrow.
     */
    fun setNearbyCards(cards: List<NearbyRestaurantCard>) {
        val current = commandReference.get()
        if (current.mode == ArExperienceMode.NAVIGATING ||
            current.mode == ArExperienceMode.ARRIVED
        ) {
            // Keep NAVIGATING / ARRIVED + arrow intact; radar may still refresh.
            commandReference.set(current.copy(nearbyCards = cards))
            return
        }
        returnToDiscovery(cards)
    }

    /** Explicitly leave navigation and restore AR discovery cards. */
    fun returnToDiscovery(cards: List<NearbyRestaurantCard> = commandReference.get().nearbyCards) {
        commandReference.set(
            NavigationCommand(
                nearbyCards = cards,
                mode = ArExperienceMode.DISCOVERY,
                showArrow = false,
                hasArrived = false,
                destination = null,
                nextWaypoint = null,
                selectedRestaurantId = null,
                cardData = null,
                distanceRemainingMeters = Double.MAX_VALUE,
                distanceToWaypointMeters = Double.MAX_VALUE,
                bearingToWaypointDegrees = 0.0
            )
        )
    }

    fun startNavigation(
        destination: GeoPoint,
        bearingToWaypoint: Double,
        showArrow: Boolean = true,
        nextWaypoint: GeoPoint? = null,
        distanceToWaypointMeters: Double = Double.MAX_VALUE,
        selectedRestaurantId: String? = null,
        cardData: NavigationCardData? = null,
        nearbyCards: List<NearbyRestaurantCard> = commandReference.get().nearbyCards,
        deviceHeadingDegrees: Double? = null
    ) {
        val remaining = distanceToWaypointMeters
            .takeIf { it.isFinite() && it > 0.0 }
            ?: Double.MAX_VALUE
        commandReference.set(
            commandReference.get().copy(
                destination = destination,
                nextWaypoint = nextWaypoint ?: destination,
                bearingToWaypointDegrees = bearingToWaypoint,
                deviceHeadingDegrees = deviceHeadingDegrees
                    ?: commandReference.get().deviceHeadingDegrees,
                distanceToWaypointMeters = remaining,
                // CRITICAL: must reset remaining distance or a prior arrival (≤10 m)
                // keeps hasArrived true and the animated arrow never draws.
                distanceRemainingMeters = remaining,
                showArrow = showArrow,
                hasArrived = false,
                mode = ArExperienceMode.NAVIGATING,
                selectedRestaurantId = selectedRestaurantId,
                cardData = cardData,
                nearbyCards = nearbyCards
            )
        )
        Log.i(
            TAG,
            "startNavigation dest=$selectedRestaurantId remaining=${remaining.toInt()}m " +
                "showArrow=$showArrow bearings=$bearingToWaypoint"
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
        val current = commandReference.get()
        commandReference.set(
            current.copy(
                bearingToWaypointDegrees = bearingToWaypoint,
                deviceHeadingDegrees = deviceHeadingDegrees ?: current.deviceHeadingDegrees,
                distanceRemainingMeters = distanceRemainingMeters,
                distanceToWaypointMeters = distanceToWaypointMeters,
                nextWaypoint = nextWaypoint ?: current.nextWaypoint,
                hasArrived = hasArrived,
                showArrow = !hasArrived,
                mode = if (hasArrived) ArExperienceMode.ARRIVED else ArExperienceMode.NAVIGATING
            )
        )
    }

    fun setDestinationCard(cardData: NavigationCardData?) {
        commandReference.set(
            commandReference.get().copy(cardData = cardData)
        )
    }

    fun close() {
        running = false
        activeSurface?.onPause()
        activeRenderer?.release()
        engine.close()
        activeRenderer = null
        activeSurface = null
        commandReference.set(NavigationCommand())
        _state.value = NavigationState()
    }

    private companion object {
        const val TAG = "NavigationArCtrl"
    }
}
