package com.noha.geoar.core.render

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.util.Log
import com.google.ar.core.Anchor
import com.google.ar.core.Earth
import com.google.ar.core.Session
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import com.noha.geoar.core.R
import com.noha.geoar.core.ar.GeoArPose
import com.noha.geoar.core.ar.GeoArStatus
import com.noha.geoar.core.model.AngleMath
import com.noha.geoar.core.model.GeoMath
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.navigation.ArExperienceMode
import com.noha.geoar.core.navigation.NavigationCommand
import com.noha.geoar.core.navigation.NavigationConfig
import com.noha.geoar.core.navigation.NavigationState
import com.noha.geoar.core.navigation.NearbyRestaurantCard
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.hypot

/**
 * Geospatial AR renderer for property discovery + turn-by-turn navigation.
 *
 * Discovery cards are geospatial anchors at each property, scaled by distance
 * so they remain readable within [NavigationConfig.arCardRadiusMeters].
 */
internal class NavigationArRenderer(
    private val context: Context,
    private val sessionProvider: () -> Session?,
    private val isSessionRunning: () -> Boolean,
    private val commandReference: AtomicReference<NavigationCommand>,
    private val config: NavigationConfig,
    private val displayRotationProvider: () -> Int,
    private val onStateChanged: (NavigationState) -> Unit,
    private val onCardTapped: ((String) -> Unit)? = null
) : GLSurfaceView.Renderer {

    private val backgroundRenderer = CameraBackgroundRenderer()
    private val arrowRenderer = NavigationArrowRenderer()
    private val cardRenderer = RestaurantCardRenderer(context)
    private var viewportWidth = 1
    private var viewportHeight = 1
    private var cameraTextureAttached = false
    private var displayGeometryInitialized = false
    private var destinationAnchor: Anchor? = null
    private var arrowAnchor: Anchor? = null
    private var activeDestination: GeoPoint? = null
    private var smoothedArrowHeading = 0.0
    private var smoothedArrowLat: Double? = null
    private var smoothedArrowLng: Double? = null
    private var smoothedArrowAlt: Double? = null
    private var lastPublishedState: NavigationState? = null
    private var lastPublishedAtMillis = 0L
    private var frameLogCounter = 0
    private var lastAnchoredLat: Double? = null
    private var lastAnchoredLng: Double? = null
    private var lastAnchoredAlt: Double? = null

    private val restaurantAnchors = ConcurrentHashMap<String, Anchor>()
    private val restaurantAnchorAlts = ConcurrentHashMap<String, Double>()
    /** Locked geospatial position used when the Earth anchor was created. */
    private val restaurantAnchorGeo = ConcurrentHashMap<String, Pair<Double, Double>>()
    private val cardVisuals = ConcurrentHashMap<String, CardVisualState>()
    private val radiusGateInside = ConcurrentHashMap<String, Boolean>()
    private val fovGateInside = ConcurrentHashMap<String, Boolean>()
    private val screenHits = ConcurrentHashMap<String, Pair<Float, Float>>()
    private val pendingTap = AtomicReference<Pair<Float, Float>?>(null)
    private val pipelineLogged = ConcurrentHashMap.newKeySet<String>()

    /** Smoothed geospatial camera used for FOV / distance gates (not for anchors). */
    private var smoothedUserLat: Double? = null
    private var smoothedUserLng: Double? = null
    private var smoothedFovHeading: Double? = null
    private var earthNotTrackingFrames = 0

    /** Per-card fade / scale / size smoothing — never recreate just to animate. */
    private class CardVisualState {
        var alpha: Float = 0f
        var appearScale: Float = APPEAR_SCALE_START
        var smoothedWidth: Float? = null
        var smoothedHeight: Float? = null
        var lockedSizeDistanceMeters: Double? = null
        var framesWithoutTracking: Int = 0
        var framesStopped: Int = 0
        /** Last known world translation while TRACKING — used during brief dips. */
        var lastTx: Float? = null
        var lastTy: Float? = null
        var lastTz: Float? = null
        var lastCard: NearbyRestaurantCard? = null
    }

    override fun onSurfaceCreated(gl: GL10?, eglConfig: EGLConfig?) {
        Log.i(TAG, "STEP renderable: onSurfaceCreated — building GL renderers")
        GLES20.glClearColor(0f, 0f, 0f, 1f)
        backgroundRenderer.createOnGlThread()
        arrowRenderer.createOnGlThread()
        cardRenderer.createOnGlThread()
        cameraTextureAttached = false
        displayGeometryInitialized = false
        Log.i(TAG, "STEP renderable: SUCCESS — RestaurantCardRenderer ready")
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
        sessionProvider()?.setDisplayGeometry(
            displayRotationProvider(),
            viewportWidth,
            viewportHeight
        )
    }

    fun queueTap(x: Float, y: Float) {
        pendingTap.set(x to y)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        val session = sessionProvider() ?: return
        if (!isSessionRunning()) return

        try {
            session.setDisplayGeometry(
                displayRotationProvider(),
                viewportWidth,
                viewportHeight
            )
            if (!cameraTextureAttached) {
                session.setCameraTextureName(backgroundRenderer.textureId)
                cameraTextureAttached = true
            }

            val frame = session.update()
            if (frame.hasDisplayGeometryChanged() || !displayGeometryInitialized) {
                backgroundRenderer.updateDisplayGeometry(frame)
                displayGeometryInitialized = true
            }
            backgroundRenderer.draw(frame)

            // Provide the current background quad center (in NDC) to the arrow
            // renderer so camera-space arrows can be visually centered over the
            // visible camera image even when the texture is cropped.
            val (bgNdcX, bgNdcY) = backgroundRenderer.getBackgroundCenterNdc()
            arrowRenderer.backgroundCenterNdcX = bgNdcX
            arrowRenderer.backgroundCenterNdcY = bgNdcY

            val camera = frame.camera
            val command = commandReference.get()

            if (camera.trackingState != TrackingState.TRACKING) {
                val isStarting = camera.trackingFailureReason == TrackingFailureReason.NONE
                publish(
                    NavigationState(
                        status = if (isStarting) GeoArStatus.RUNNING else GeoArStatus.TRACKING_LOST,
                        message = if (isStarting) {
                            "Starting camera"
                        } else {
                            "Camera lost: ${camera.trackingFailureReason}"
                        },
                        destination = command.destination,
                        trackingStateName = camera.trackingState.name
                    )
                )
                return
            }

            val earth = session.earth ?: run {
                Log.e(TAG, "STEP FAILED: Earth unavailable")
                // Keep the navigation arrow visible while Earth is still becoming
                // available. This matches the GeoLearning reference: the user
                // gets an immediate animated directional cue instead of an empty
                // camera screen.
                if (command.mode == ArExperienceMode.NAVIGATING &&
                    command.showArrow && !command.hasArrived
                ) {
                    val projection = FloatArray(16)
                    camera.getProjectionMatrix(
                        projection, 0,
                        config.geoArConfig.nearClipMeters,
                        config.geoArConfig.farClipMeters
                    )
                    val relative = relativeBearingForArrow(cameraHeading = null, command = command)
                    arrowRenderer.drawCameraSpace(
                        cameraProjection = projection,
                        relativeBearingDegrees = relative,
                        distanceRemainingMeters = command.distanceRemainingMeters,
                        baseScaleMeters = 0.85f
                    )
                    publish(
                        errorState("Earth unavailable", command).copy(
                            arrowVisible = true,
                            arrowRelativeBearingDegrees = relative,
                            cameraHeadingDegrees = resolveDeviceHeading(null, command)
                        )
                    )
                    return
                }
                publish(errorState("Earth unavailable", command))
                return
            }

            if (earth.earthState != Earth.EarthState.ENABLED) {
                Log.e(TAG, "STEP FAILED: Earth not ENABLED (${earth.earthState})")
                if (command.mode == ArExperienceMode.NAVIGATING &&
                    command.showArrow && !command.hasArrived
                ) {
                    val projection = FloatArray(16)
                    camera.getProjectionMatrix(
                        projection, 0,
                        config.geoArConfig.nearClipMeters,
                        config.geoArConfig.farClipMeters
                    )
                    val relative = relativeBearingForArrow(cameraHeading = null, command = command)
                    arrowRenderer.drawCameraSpace(
                        cameraProjection = projection,
                        relativeBearingDegrees = relative,
                        distanceRemainingMeters = command.distanceRemainingMeters,
                        baseScaleMeters = 0.85f
                    )
                    publish(
                        NavigationState(
                            status = GeoArStatus.ERROR,
                            message = earthErrorMessage(earth.earthState),
                            destination = command.destination,
                            earthStateName = earth.earthState.name,
                            arrowVisible = true,
                            arrowRelativeBearingDegrees = relative,
                            cameraHeadingDegrees = resolveDeviceHeading(null, command)
                        ),
                        force = true
                    )
                    return
                }
                publish(
                    NavigationState(
                        status = GeoArStatus.ERROR,
                        message = earthErrorMessage(earth.earthState),
                        destination = command.destination,
                        earthStateName = earth.earthState.name
                    ),
                    force = true
                )
                return
            }

            if (earth.trackingState != TrackingState.TRACKING) {
                earthNotTrackingFrames++
                if (frameLogCounter++ % 60 == 0) {
                    Log.w(
                        TAG,
                        "STEP WAIT: Earth localizing tracking=${earth.trackingState} " +
                            "frames=$earthNotTrackingFrames anchors=${restaurantAnchors.size}"
                    )
                }
                // Keep drawing already-placed cards/arrow during brief Earth dips.
                if (
                    (restaurantAnchors.isNotEmpty() || arrowAnchor != null ||
                        command.mode == ArExperienceMode.NAVIGATING) &&
                    earthNotTrackingFrames <= EARTH_GRACE_FRAMES
                ) {
                    val viewMatrix = FloatArray(16)
                    val projectionMatrix = FloatArray(16)
                    camera.getViewMatrix(viewMatrix, 0)
                    camera.getProjectionMatrix(
                        projectionMatrix, 0,
                        config.geoArConfig.nearClipMeters,
                        config.geoArConfig.farClipMeters
                    )
                    screenHits.clear()
                    val holdCards = cardVisuals.mapNotNull { (id, visual) ->
                        visual.lastCard?.takeIf {
                            visual.alpha > 0.02f && restaurantAnchors.containsKey(id)
                        }
                    }
                    if (holdCards.isNotEmpty()) {
                        val holdPoint = GeoPoint(
                            latitude = smoothedUserLat ?: 0.0,
                            longitude = smoothedUserLng ?: 0.0
                        )
                        drawRestaurantCards(
                            cards = holdCards,
                            cameraPose = camera.displayOrientedPose,
                            cameraView = viewMatrix,
                            cameraProjection = projectionMatrix,
                            cameraAltitude = 0.0,
                            userPoint = holdPoint
                        )
                    }
                    val navigating = command.mode == ArExperienceMode.NAVIGATING &&
                        command.showArrow &&
                        !command.hasArrived
                    var arrowVisible = false
                    val holdArrow = arrowAnchor
                    if (navigating) {
                        // Keep the turn arrow in the user's visual center instead of
                        // placing it at a geospatial anchor. A world-space anchor can
                        // drift toward the edge of the camera when the destination is
                        // off-axis, which makes the turn cue hard to see. The arrow is
                        // therefore rendered on a camera ray ~4 m in front of the user
                        // and rotates in place to communicate the turn direction.
                        val relative = relativeBearingForArrow(cameraHeading = null, command = command)
                        arrowRenderer.drawCameraSpace(
                            cameraProjection = projectionMatrix,
                            relativeBearingDegrees = relative,
                            distanceRemainingMeters = command.distanceRemainingMeters,
                            baseScaleMeters = 2.45f,
                            ndcCenterX = 0.0,
                            ndcCenterY = 0.0
                        )
                        arrowVisible = true
                        publish(
                            NavigationState(
                                status = GeoArStatus.LOCALIZING,
                                message = if (navigating && arrowVisible) {
                                    "Follow the arrow to ${command.distanceRemainingMeters.toInt()} m"
                                } else {
                                    "Localizing with VPS and GPS…"
                                },
                                destination = command.destination,
                                arrowVisible = arrowVisible,
                                arrowRelativeBearingDegrees = relative,
                                cameraHeadingDegrees = resolveDeviceHeading(null, command),
                                cardVisible = screenHits.isNotEmpty(),
                                visibleCardIds = screenHits.keys.toSet(),
                                earthStateName = earth.earthState.name,
                                trackingStateName = earth.trackingState.name
                            )
                        )
                        return
                    }
                    publish(
                        NavigationState(
                            status = GeoArStatus.LOCALIZING,
                            message = if (navigating && arrowVisible) {
                                "Follow the arrow to ${command.distanceRemainingMeters.toInt()} m"
                            } else {
                                "Localizing with VPS and GPS…"
                            },
                            destination = command.destination,
                            arrowVisible = arrowVisible,
                            cardVisible = screenHits.isNotEmpty(),
                            visibleCardIds = screenHits.keys.toSet(),
                            earthStateName = earth.earthState.name,
                            trackingStateName = earth.trackingState.name
                        )
                    )
                    return
                }
                publish(
                    NavigationState(
                        status = GeoArStatus.LOCALIZING,
                        message = "Localizing with VPS and GPS…",
                        destination = command.destination,
                        earthStateName = earth.earthState.name,
                        trackingStateName = earth.trackingState.name
                    )
                )
                // Even while Earth is still localizing, show the animated camera-space arrow.
                if (command.mode == ArExperienceMode.NAVIGATING &&
                    command.showArrow &&
                    !command.hasArrived
                ) {
                    val viewMatrix = FloatArray(16)
                    val projectionMatrix = FloatArray(16)
                    camera.getViewMatrix(viewMatrix, 0)
                    camera.getProjectionMatrix(
                        projectionMatrix, 0,
                        config.geoArConfig.nearClipMeters,
                        config.geoArConfig.farClipMeters
                    )
                    val relative = relativeBearingForArrow(cameraHeading = null, command = command)
                    arrowRenderer.drawCameraSpace(
                        cameraProjection = projectionMatrix,
                        relativeBearingDegrees = relative,
                        distanceRemainingMeters = command.distanceRemainingMeters,
                        baseScaleMeters = 0.85f
                    )
                    publish(
                        NavigationState(
                            status = GeoArStatus.LOCALIZING,
                            message = "Follow the arrow to ${command.distanceRemainingMeters.toInt()} m",
                            destination = command.destination,
                            arrowVisible = true,
                            arrowRelativeBearingDegrees = relative,
                            cameraHeadingDegrees = resolveDeviceHeading(null, command),
                            earthStateName = earth.earthState.name,
                            trackingStateName = earth.trackingState.name
                        )
                    )
                }
                return
            }
            earthNotTrackingFrames = 0

            val geospatialPose = earth.cameraGeospatialPose
            val cameraAltitude = geospatialPose.altitude
            val rawHeading = cameraHeadingFromGeospatial(geospatialPose)
            val smoothedHeading = smoothFovHeading(rawHeading)
            val smoothedPoint = smoothUserPoint(
                latitude = geospatialPose.latitude,
                longitude = geospatialPose.longitude
            )
            val cameraHeading = smoothedHeading
            val pose = GeoArPose(
                point = GeoPoint(
                    latitude = geospatialPose.latitude,
                    longitude = geospatialPose.longitude,
                    altitudeMeters = cameraAltitude
                ),
                horizontalAccuracyMeters = geospatialPose.horizontalAccuracy,
                verticalAccuracyMeters = geospatialPose.verticalAccuracy,
                yawAccuracyDegrees = geospatialPose.orientationYawAccuracy,
                headingDegrees = cameraHeading
            )

            val accuracyGood =
                pose.horizontalAccuracyMeters <= config.geoArConfig.maxHorizontalAccuracyMeters &&
                    pose.verticalAccuracyMeters <= config.geoArConfig.maxVerticalAccuracyMeters &&
                    pose.yawAccuracyDegrees <= config.geoArConfig.maxYawAccuracyDegrees

            val destination = command.destination
            if (destination != activeDestination) {
                destinationAnchor?.detach()
                destinationAnchor = null
                arrowAnchor?.detach()
                arrowAnchor = null
                activeDestination = destination
                smoothedArrowLat = null
                smoothedArrowLng = null
                smoothedArrowAlt = null
                lastAnchoredLat = null
                lastAnchoredLng = null
                lastAnchoredAlt = null
                smoothedArrowHeading = command.bearingToWaypointDegrees
                    .takeIf { it.isFinite() } ?: 0.0
            }

            val hasArrived = command.mode == ArExperienceMode.ARRIVED ||
                command.hasArrived ||
                command.distanceRemainingMeters <= config.arrivalThresholdMeters

            val wantArrow = command.mode == ArExperienceMode.NAVIGATING &&
                command.showArrow &&
                !hasArrived

            val viewMatrix = FloatArray(16)
            val projectionMatrix = FloatArray(16)
            camera.getViewMatrix(viewMatrix, 0)
            camera.getProjectionMatrix(
                projectionMatrix, 0,
                config.geoArConfig.nearClipMeters,
                config.geoArConfig.farClipMeters
            )

            var arrowDrawn = false
            var arrowRelative: Double? = null
            if (wantArrow) {
                val relative = relativeBearingForArrow(
                    cameraHeading = cameraHeading ?: pose.headingDegrees,
                    command = command
                )
                // Always draw the GeoLearning OpenGL arrow in camera space so it
                // stays visible indoors / without VPS. World anchors are unreliable
                // for phone demos and previously left the user with no arrow.
                arrowRenderer.drawCameraSpace(
                    cameraProjection = projectionMatrix,
                    relativeBearingDegrees = relative,
                    distanceRemainingMeters = command.distanceRemainingMeters,
                    // Keep the marker stable and readable; its size is internally bounded.
                    baseScaleMeters = config.arrowBaseScaleMeters,
                    ndcCenterX = 0.0,
                    ndcCenterY = 0.0
                )
                arrowDrawn = true
                arrowRelative = relative
                arrowAnchor?.detach()
                arrowAnchor = null
            }

            val showArrow = arrowDrawn

            if (wantArrow && !showArrow && frameLogCounter % 60 == 0) {
                Log.w(
                    TAG,
                    "Arrow hidden: show=${command.showArrow} arrived=$hasArrived " +
                        "hAcc=${pose.horizontalAccuracyMeters} yaw=${pose.yawAccuracyDegrees}"
                )
            }

            screenHits.clear()
            val gateUserPoint = smoothedPoint
            val cardsInRadius = cardsWithinArRadius(
                command = command,
                hasArrived = hasArrived,
                userPoint = gateUserPoint
            )
            val cardsWantedVisible = if (
                command.mode == ArExperienceMode.NAVIGATING ||
                command.mode == ArExperienceMode.ARRIVED ||
                hasArrived
            ) {
                // Destination property stays visible during navigation guidance.
                cardsInRadius
            } else {
                cardsInsideCameraFov(
                    cards = cardsInRadius,
                    userPoint = gateUserPoint,
                    cameraHeadingDegrees = cameraHeading
                )
            }
            val wantedVisibleIds = cardsWantedVisible.map { it.id }.toSet()
            val cardById = cardsInRadius.associateBy { it.id }

            // Keep fading cards alive so they never pop out.
            cardsInRadius.forEach { card ->
                cardVisuals.getOrPut(card.id) { CardVisualState() }.lastCard = card
            }
            updateCardVisuals(
                inRadiusIds = cardById.keys,
                wantedVisibleIds = wantedVisibleIds
            )

            val cardsToAnchor = buildList {
                // Anchors stay for every in-radius restaurant — FOV only drives fade, not attach.
                addAll(cardsInRadius)
                // Hold anchors while fading out after leaving the radius gate.
                cardVisuals.forEach { (id, visual) ->
                    if (visual.alpha > 0.01f && id !in cardById) {
                        visual.lastCard?.let { add(it) }
                    }
                }
            }.distinctBy { it.id }

            if (VERBOSE_FRAME_LOGS && frameLogCounter++ % 90 == 0) {
                Log.i(
                    TAG,
                    "pipeline: visibleWanted=${cardsWantedVisible.size} " +
                        "fading=${cardVisuals.count { it.value.alpha > 0.02f }} " +
                        "anchored=${cardsToAnchor.size}/" +
                        "${command.nearbyCards.size} mode=${command.mode} " +
                        "arCardRadius=${config.arCardRadiusMeters}m " +
                        "camHeading=${cameraHeading ?: "n/a"} " +
                        "halfFov=${config.halfFovDegrees} " +
                        "hAcc=${"%.1f".format(pose.horizontalAccuracyMeters)}m " +
                        "camAlt=${"%.1f".format(cameraAltitude)} " +
                        "farClip=${config.geoArConfig.farClipMeters}"
                )
                logVisibilityDebug(
                    command = command,
                    userPoint = gateUserPoint,
                    cameraHeadingDegrees = cameraHeading,
                    drawnIds = wantedVisibleIds
                )
            }
            syncRestaurantAnchors(
                earth = earth,
                cards = cardsToAnchor,
                cameraAltitude = cameraAltitude
            )
            drawRestaurantCards(
                cards = cardsToAnchor,
                cameraPose = camera.displayOrientedPose,
                cameraView = viewMatrix,
                cameraProjection = projectionMatrix,
                cameraAltitude = cameraAltitude,
                userPoint = gateUserPoint
            )

            // Destination property card during navigation / arrival when not in nearby list.
            if ((hasArrived || command.mode == ArExperienceMode.NAVIGATING) &&
                destination != null &&
                cardsToAnchor.none { it.id == command.selectedRestaurantId } &&
                command.cardData != null
            ) {
                if (destinationAnchor == null) {
                    val alt = destination.altitudeMeters
                        ?: (cameraAltitude + config.cardAltitudeOffsetMeters)
                    Log.i(
                        TAG,
                        "STEP anchor: creating destination property anchor " +
                            "lat=${destination.latitude} lng=${destination.longitude} alt=$alt"
                    )
                    destinationAnchor = earth.createAnchor(
                        destination.latitude,
                        destination.longitude,
                        alt,
                        0f, 0f, 0f, 1f
                    )
                }
                destinationAnchor
                    ?.takeIf {
                        it.trackingState == TrackingState.TRACKING ||
                            it.trackingState == TrackingState.PAUSED
                    }
                    ?.let { anchor ->
                        val cardId = command.cardData.id.ifBlank { "destination" }
                        cardRenderer.draw(
                            cardId = cardId,
                            cardData = command.cardData,
                            distanceBucket = 0,
                            anchorPose = anchor.pose,
                            cameraPose = camera.displayOrientedPose,
                            cameraView = viewMatrix,
                            cameraProjection = projectionMatrix,
                            widthMeters = config.cardWidthMeters,
                            heightMeters = config.cardHeightMeters,
                            alpha = 1f,
                            scaleMultiplier = 1f
                        )
                    }
            } else if (!hasArrived && command.mode != ArExperienceMode.NAVIGATING) {
                destinationAnchor?.detach()
                destinationAnchor = null
            }

            processPendingTap()

            val drawnCount = screenHits.size
            val cardVisible = drawnCount > 0 ||
                ((hasArrived || command.mode == ArExperienceMode.NAVIGATING) &&
                    destinationAnchor != null)

            publish(
                NavigationState(
                    status = if (accuracyGood) GeoArStatus.TRACKING else GeoArStatus.LOCALIZING,
                    message = when {
                        command.mode == ArExperienceMode.DISCOVERY && drawnCount > 0 ->
                            context.getString(R.string.ar_in_view, drawnCount)
                        command.mode == ArExperienceMode.DISCOVERY &&
                            cardsInRadius.isNotEmpty() ->
                            context.getString(R.string.ar_in_radius, cardsInRadius.size, config.arCardRadiusMeters.toInt())
                        command.mode == ArExperienceMode.DISCOVERY &&
                            command.nearbyCards.isNotEmpty() ->
                            context.getString(R.string.ar_on_radar, command.nearbyCards.size)
                        command.mode == ArExperienceMode.DISCOVERY ->
                            context.getString(R.string.ar_no_properties_in_range)
                        hasArrived && cardVisible ->
                            context.getString(R.string.ar_arrived_anchored)
                        hasArrived -> context.getString(R.string.ar_arrived_improving)
                        showArrow -> context.getString(R.string.ar_follow_arrow, command.distanceRemainingMeters.toInt())
                        else -> context.getString(R.string.ar_improving_gps)
                    },
                    pose = pose,
                    destination = destination,
                    distanceRemainingMeters = command.distanceRemainingMeters,
                    arrowVisible = showArrow,
                    cardVisible = cardVisible,
                    arrowRotationDegrees = smoothedArrowHeading,
                    arrowRelativeBearingDegrees = arrowRelative,
                    anchorPlaced = restaurantAnchors.isNotEmpty() || destinationAnchor != null,
                    horizontalAccuracyMeters = pose.horizontalAccuracyMeters,
                    verticalAccuracyMeters = pose.verticalAccuracyMeters,
                    headingAccuracyDegrees = pose.yawAccuracyDegrees,
                    cameraHeadingDegrees = cameraHeading
                        ?: resolveDeviceHeading(null, command),
                    visibleCardIds = screenHits.keys.toSet(),
                    earthStateName = earth.earthState.name,
                    trackingStateName = earth.trackingState.name
                )
            )
        } catch (exception: Exception) {
            Log.e(TAG, "STEP FAILED: onDrawFrame exception", exception)
            publish(
                NavigationState(
                    status = GeoArStatus.ERROR,
                    message = exception.message ?: exception.javaClass.simpleName,
                    destination = commandReference.get().destination
                ),
                force = true
            )
        }
    }

    /**
     * Restaurants eligible for AR anchors: inside [NavigationConfig.arCardRadiusMeters]
     * with enter/exit hysteresis so GPS noise does not flap anchors.
     */
    private fun cardsWithinArRadius(
        command: NavigationCommand,
        hasArrived: Boolean,
        userPoint: GeoPoint
    ): List<NearbyRestaurantCard> {
        val enter = config.arCardRadiusMeters
        val exit = config.arCardRadiusMeters + RADIUS_EXIT_PADDING_METERS
        return when {
            command.mode == ArExperienceMode.DISCOVERY -> {
                command.nearbyCards.filter { card ->
                    val distance = liveDistanceMeters(userPoint, card)
                    updateHysteresisGate(
                        map = radiusGateInside,
                        id = card.id,
                        shouldEnter = distance <= enter,
                        shouldExit = distance >= exit
                    )
                }
            }
            command.mode == ArExperienceMode.NAVIGATING -> {
                // Keep the selected destination property card visible while guiding.
                val selectedId = command.selectedRestaurantId
                if (selectedId.isNullOrBlank()) {
                    radiusGateInside.keys.toList().forEach { radiusGateInside[it] = false }
                    emptyList()
                } else {
                    command.nearbyCards.filter { card ->
                        val keep = card.id == selectedId
                        radiusGateInside[card.id] = keep
                        keep
                    }.ifEmpty {
                        // Fallback when nearby list was empty but destination card data exists.
                        emptyList()
                    }
                }
            }
            command.mode == ArExperienceMode.ARRIVED || hasArrived -> {
                val selectedId = command.selectedRestaurantId
                command.nearbyCards.filter { it.id == selectedId }
            }
            else -> emptyList()
        }
    }

    /** Of the in-radius set, only those inside the camera FOV (with hysteresis). */
    private fun cardsInsideCameraFov(
        cards: List<NearbyRestaurantCard>,
        userPoint: GeoPoint,
        cameraHeadingDegrees: Double?
    ): List<NearbyRestaurantCard> {
        val heading = cameraHeadingDegrees
        if (heading == null) {
            return cards
        }
        val enterHalf = config.halfFovDegrees
        val exitHalf = config.halfFovDegrees + FOV_EXIT_PADDING_DEGREES
        return cards.filter { card ->
            val bearing = GeoMath.bearingDegrees(
                userPoint,
                GeoPoint(card.latitude, card.longitude)
            )
            val delta = kotlin.math.abs(
                AngleMath.shortestDeltaDegrees(heading, bearing)
            )
            updateHysteresisGate(
                map = fovGateInside,
                id = card.id,
                shouldEnter = delta <= enterHalf,
                shouldExit = delta >= exitHalf
            )
        }
    }

    private fun updateHysteresisGate(
        map: ConcurrentHashMap<String, Boolean>,
        id: String,
        shouldEnter: Boolean,
        shouldExit: Boolean
    ): Boolean {
        val wasInside = map[id] == true
        val nowInside = when {
            !wasInside && shouldEnter -> true
            wasInside && shouldExit -> false
            else -> wasInside
        }
        map[id] = nowInside
        return nowInside
    }

    private fun updateCardVisuals(
        inRadiusIds: Set<String>,
        wantedVisibleIds: Set<String>
    ) {
        val ids = (cardVisuals.keys + inRadiusIds + wantedVisibleIds).toSet()
        ids.forEach { id ->
            val visual = cardVisuals.getOrPut(id) { CardVisualState() }
            val wantVisible = id in wantedVisibleIds && id in inRadiusIds
            val targetAlpha = if (wantVisible) 1f else 0f
            val targetScale = if (wantVisible) 1f else APPEAR_SCALE_START
            visual.alpha += (targetAlpha - visual.alpha) * FADE_LERP
            visual.appearScale += (targetScale - visual.appearScale) * SCALE_LERP
            if (visual.alpha < 0.01f && !wantVisible) {
                visual.alpha = 0f
                visual.appearScale = APPEAR_SCALE_START
                if (id !in inRadiusIds) {
                    cardVisuals.remove(id)
                    fovGateInside.remove(id)
                    radiusGateInside.remove(id)
                }
            }
        }
    }

    private fun liveDistanceMeters(userPoint: GeoPoint, card: NearbyRestaurantCard): Double {
        val live = GeoMath.horizontalDistanceMeters(
            userPoint,
            GeoPoint(card.latitude, card.longitude)
        )
        return if (live.isFinite() && live >= 0.0) live else card.distanceMeters
    }

    private fun logVisibilityDebug(
        command: NavigationCommand,
        userPoint: GeoPoint,
        cameraHeadingDegrees: Double?,
        drawnIds: Set<String>
    ) {
        val heading = cameraHeadingDegrees
        command.nearbyCards.forEach { card ->
            val distance = liveDistanceMeters(userPoint, card)
            val inArRadius = radiusGateInside[card.id] == true ||
                distance <= config.arCardRadiusMeters
            val bearing = GeoMath.bearingDegrees(
                userPoint,
                GeoPoint(card.latitude, card.longitude)
            )
            val inFov = heading != null && (
                fovGateInside[card.id] == true ||
                    AngleMath.isWithinFieldOfView(
                        cameraHeadingDegrees = heading,
                        targetBearingDegrees = bearing,
                        halfFovDegrees = config.halfFovDegrees
                    )
                )
            Log.i(
                TAG,
                "VISIBILITY name=${card.cardData.title} " +
                    "distance=${"%.0f".format(distance)}m " +
                    "insideArCardRadius=$inArRadius " +
                    "insideCameraFov=$inFov " +
                    "arCardRendered=${card.id in drawnIds} " +
                    "alpha=${"%.2f".format(cardVisuals[card.id]?.alpha ?: 0f)}"
            )
        }
    }

    private fun syncRestaurantAnchors(
        earth: Earth,
        cards: List<NearbyRestaurantCard>,
        cameraAltitude: Double
    ) {
        val desiredIds = cards.map { it.id }.toSet()
        restaurantAnchors.keys.toList().forEach { id ->
            val stillFading = (cardVisuals[id]?.alpha ?: 0f) > 0.01f
            if (id !in desiredIds && !stillFading) {
                restaurantAnchors.remove(id)?.detach()
                restaurantAnchorAlts.remove(id)
                restaurantAnchorGeo.remove(id)
                cardRenderer.forgetCard(id)
                pipelineLogged.removeAll { it.startsWith("$id::") }
            }
        }

        cards.forEach { card ->
            logOnce(card.id, "loaded") {
                Log.i(
                    TAG,
                    "STEP 1 loaded: id=${card.id} name=${card.cardData.title} " +
                        "lat=${card.latitude} lng=${card.longitude} " +
                        "distance=${"%.1f".format(card.distanceMeters)}m"
                )
            }

            val existing = restaurantAnchors[card.id]
            val lockedAlt = restaurantAnchorAlts[card.id]
            val lockedGeo = restaurantAnchorGeo[card.id]
            val desiredAlt = resolveCardAltitude(card, cameraAltitude, lockedAlt)
            val visual = cardVisuals.getOrPut(card.id) { CardVisualState() }

            val tracking = existing?.trackingState
            if (tracking == TrackingState.STOPPED) {
                visual.framesStopped++
            } else {
                visual.framesStopped = 0
            }

            // Anchors are world-locked. Recreate only when missing, sustained STOPPED,
            // the restaurant genuinely moved, or altitude changed significantly.
            val movedMeters = lockedGeo?.let { (lat, lng) ->
                GeoMath.horizontalDistanceMeters(
                    GeoPoint(lat, lng),
                    GeoPoint(card.latitude, card.longitude)
                )
            } ?: 0.0
            val needsRecreate = existing == null ||
                (tracking == TrackingState.STOPPED &&
                    visual.framesStopped > ANCHOR_STOPPED_RECREATE_FRAMES) ||
                movedMeters >= ANCHOR_MOVE_RECREATE_METERS ||
                (lockedAlt != null &&
                    card.altitudeMeters != null &&
                    kotlin.math.abs(lockedAlt - card.altitudeMeters) > ALTITUDE_RECREATE_METERS)

            if (needsRecreate) {
                existing?.detach()
                visual.framesStopped = 0
                visual.lastTx = null
                visual.lastTy = null
                visual.lastTz = null
                try {
                    // Prefer the first locked geo so GPS noise never slides the card;
                    // only jump when the restaurant itself moved far enough.
                    val anchorLat: Double
                    val anchorLng: Double
                    if (lockedGeo != null && movedMeters < ANCHOR_MOVE_RECREATE_METERS) {
                        anchorLat = lockedGeo.first
                        anchorLng = lockedGeo.second
                    } else {
                        anchorLat = card.latitude
                        anchorLng = card.longitude
                    }
                    val anchor = earth.createAnchor(
                        anchorLat,
                        anchorLng,
                        desiredAlt,
                        0f, 0f, 0f, 1f
                    )
                    restaurantAnchors[card.id] = anchor
                    restaurantAnchorAlts[card.id] = desiredAlt
                    restaurantAnchorGeo[card.id] = anchorLat to anchorLng
                    logOnce(card.id, "anchor") {
                        Log.i(TAG, "STEP 3 SUCCESS: geospatial anchor attached for id=${card.id}")
                    }
                } catch (error: Exception) {
                    Log.e(
                        TAG,
                        "STEP 3 FAILED: createAnchor for id=${card.id} " +
                            "lat=${card.latitude} lng=${card.longitude} alt=$desiredAlt",
                        error
                    )
                    throw error
                }
            }
        }
    }

    private fun resolveCardAltitude(
        card: NearbyRestaurantCard,
        cameraAltitude: Double,
        lockedAltitude: Double?
    ): Double {
        // Prefer locked altitude so cards stay fixed in the world.
        if (lockedAltitude != null) return lockedAltitude
        return card.altitudeMeters
            ?: (cameraAltitude + config.cardAltitudeOffsetMeters)
    }

    private fun drawRestaurantCards(
        cards: List<NearbyRestaurantCard>,
        cameraPose: com.google.ar.core.Pose,
        cameraView: FloatArray,
        cameraProjection: FloatArray,
        cameraAltitude: Double,
        userPoint: GeoPoint
    ) {
        cards.forEach { card ->
            val visual = cardVisuals[card.id] ?: return@forEach
            if (visual.alpha <= 0.01f) return@forEach

            val anchor = restaurantAnchors[card.id]
            if (anchor == null) {
                return@forEach
            }

            val tracking = anchor.trackingState
            val anchorPose: com.google.ar.core.Pose
            if (tracking == TrackingState.TRACKING) {
                visual.framesWithoutTracking = 0
                val pose = anchor.pose
                val tx = pose.tx()
                val ty = pose.ty()
                val tz = pose.tz()
                if (!AngleMath.isValidPosition(tx, ty, tz)) {
                    return@forEach
                }
                visual.lastTx = tx
                visual.lastTy = ty
                visual.lastTz = tz
                anchorPose = pose
            } else {
                visual.framesWithoutTracking++
                // Tolerate brief tracking dips — reuse last stable translation so cards
                // don't blink off. Billboard ignores anchor rotation anyway.
                if (visual.framesWithoutTracking > TRACKING_GRACE_FRAMES) {
                    return@forEach
                }
                val lx = visual.lastTx
                val ly = visual.lastTy
                val lz = visual.lastTz
                if (lx == null || ly == null || lz == null) {
                    return@forEach
                }
                anchorPose = com.google.ar.core.Pose.makeTranslation(lx, ly, lz)
            }

            val tx = anchorPose.tx()
            val ty = anchorPose.ty()
            val tz = anchorPose.tz()

            val distance = liveDistanceMeters(userPoint, card)
            // Lock card world size until distance moves significantly — stops scale shake.
            val sizeDistance = visual.lockedSizeDistanceMeters?.let { locked ->
                if (kotlin.math.abs(distance - locked) >= SIZE_LOCK_METERS) {
                    visual.lockedSizeDistanceMeters = distance
                    distance
                } else {
                    locked
                }
            } ?: distance.also { visual.lockedSizeDistanceMeters = it }

            val (targetWidth, targetHeight) = cardWorldSize(sizeDistance)
            val sizeLerp = 0.06f
            val width = visual.smoothedWidth?.let { it + (targetWidth - it) * sizeLerp }
                ?: targetWidth
            val height = visual.smoothedHeight?.let { it + (targetHeight - it) * sizeLerp }
                ?: targetHeight
            visual.smoothedWidth = width
            visual.smoothedHeight = height

            if (!width.isFinite() || !height.isFinite() || width <= 0f || height <= 0f) {
                return@forEach
            }

            val bucket = RestaurantCardRenderer.distanceBucket(sizeDistance)
            val liveCardData = card.cardData.copy(
                distanceMeters = (bucket * RestaurantCardRenderer.DISTANCE_BUCKET_METERS).toDouble()
            )
            cardRenderer.draw(
                cardId = card.id,
                cardData = liveCardData,
                distanceBucket = bucket,
                anchorPose = anchorPose,
                cameraPose = cameraPose,
                cameraView = cameraView,
                cameraProjection = cameraProjection,
                widthMeters = width,
                heightMeters = height,
                alpha = visual.alpha,
                scaleMultiplier = visual.appearScale,
                billboardSmoothing = 0.14f
            )

            val screen = cardRenderer.projectCenterToScreen(
                anchorPose = anchorPose,
                cameraView = cameraView,
                cameraProjection = cameraProjection,
                viewportWidth = viewportWidth,
                viewportHeight = viewportHeight
            )
            if (screen != null &&
                screen.first.isFinite() &&
                screen.second.isFinite() &&
                visual.alpha > 0.35f
            ) {
                screenHits[card.id] = screen
                logOnce(card.id, "visible") {
                    Log.i(
                        TAG,
                        "STEP 7 VISIBLE: id=${card.id} " +
                            "screen=(${"%.0f".format(screen.first)}, ${"%.0f".format(screen.second)}) " +
                            "worldPos=[$tx, $ty, $tz] distance=${"%.0f".format(distance)}m"
                    )
                }
            }
        }
    }

    /**
     * Keeps apparent card size readable at discovery distances (up to ~200 m).
     * At [NavigationConfig.cardReferenceDistanceMeters] uses base width/height;
     * farther restaurants scale up proportionally (capped).
     */
    private fun cardWorldSize(distanceMeters: Double): Pair<Float, Float> {
        val ref = config.cardReferenceDistanceMeters.coerceAtLeast(1.0)
        // Coarse quantization — size should not track every GPS wobble.
        val quantized = (distanceMeters / 8.0).toInt() * 8.0
        val distance = quantized.coerceAtLeast(ref)
        val factor = (distance / ref).coerceIn(1.0, 30.0).toFloat()
        val width = (config.cardWidthMeters * factor).coerceIn(0.8f, 40f)
        val height = (config.cardHeightMeters * factor).coerceIn(0.6f, 30f)
        return width to height
    }

    private fun smoothUserPoint(latitude: Double, longitude: Double): GeoPoint {
        val lat = smoothedUserLat
        val lng = smoothedUserLng
        if (lat == null || lng == null) {
            smoothedUserLat = latitude
            smoothedUserLng = longitude
            return GeoPoint(latitude, longitude)
        }
        val movedMeters = GeoMath.horizontalDistanceMeters(
            GeoPoint(lat, lng),
            GeoPoint(latitude, longitude)
        )
        // Ignore sub-meter GPS noise while standing still.
        if (movedMeters < USER_POS_DEADZONE_METERS) {
            return GeoPoint(lat, lng)
        }
        val factor = config.positionSmoothingFactor.toDouble().coerceIn(0.05, 0.25)
        smoothedUserLat = GeoMath.lerp(lat, latitude, factor)
        smoothedUserLng = GeoMath.lerp(lng, longitude, factor)
        return GeoPoint(smoothedUserLat!!, smoothedUserLng!!)
    }

    private fun smoothFovHeading(rawHeading: Double?): Double? {
        if (rawHeading == null || !AngleMath.isValidDegrees(rawHeading)) {
            return smoothedFovHeading
        }
        val prev = smoothedFovHeading
        if (prev == null) {
            smoothedFovHeading = rawHeading
            return rawHeading
        }
        val delta = kotlin.math.abs(AngleMath.shortestDeltaDegrees(prev, rawHeading))
        if (delta < HEADING_DEADZONE_DEGREES) {
            return prev
        }
        val factor = config.rotationSmoothingFactor.toDouble().coerceIn(0.05, 0.2)
        smoothedFovHeading = GeoMath.lerpAngleDegrees(prev, rawHeading, factor)
        return smoothedFovHeading
    }

    /**
     * Phone orientation for arrow rotation.
     * Prefer Geospatial / smoothed camera heading, then the sensor heading from
     * [NavigationCommand.deviceHeadingDegrees]. Never invent a heading from the
     * waypoint bearing — that collapses relative bearing to 0° ("go straight").
     */
    private fun resolveDeviceHeading(
        cameraHeading: Double?,
        command: NavigationCommand
    ): Double? {
        cameraHeading?.takeIf { AngleMath.isValidDegrees(it) }?.let { return it }
        smoothedFovHeading?.takeIf { AngleMath.isValidDegrees(it) }?.let { return it }
        return command.deviceHeadingDegrees?.takeIf { AngleMath.isValidDegrees(it) }
    }

    private fun relativeBearingForArrow(
        cameraHeading: Double?,
        command: NavigationCommand
    ): Double {
        val heading = resolveDeviceHeading(cameraHeading, command) ?: return 0.0
        return AngleMath.shortestDeltaDegrees(heading, command.bearingToWaypointDegrees)
    }

    private fun logOnce(restaurantId: String, step: String, block: () -> Unit) {
        val key = "$restaurantId::$step"
        if (pipelineLogged.add(key)) {
            block()
        }
    }

    private fun processPendingTap() {
        val tap = pendingTap.getAndSet(null) ?: return
        val hitRadius = hypot(viewportWidth.toDouble(), viewportHeight.toDouble()) * 0.08
        var bestId: String? = null
        var bestDist = Double.MAX_VALUE
        screenHits.forEach { (id, point) ->
            val d = hypot((point.first - tap.first).toDouble(), (point.second - tap.second).toDouble())
            if (d < hitRadius && d < bestDist) {
                bestDist = d
                bestId = id
            }
        }
        bestId?.let { onCardTapped?.invoke(it) }
    }

    fun release() {
        destinationAnchor?.detach()
        destinationAnchor = null
        arrowAnchor?.detach()
        arrowAnchor = null
        restaurantAnchors.values.forEach { it.detach() }
        restaurantAnchors.clear()
        restaurantAnchorAlts.clear()
        restaurantAnchorGeo.clear()
        cardVisuals.clear()
        radiusGateInside.clear()
        fovGateInside.clear()
        pipelineLogged.clear()
        cardRenderer.release()
    }

    private fun updateWorldSpaceArrow(
        earth: Earth,
        userPose: GeoArPose,
        command: NavigationCommand,
        cameraView: FloatArray,
        cameraProjection: FloatArray
    ): Boolean {
        val waypoint = command.nextWaypoint ?: command.destination ?: return false
        val userPoint = userPose.point
        val bearing = AngleMath.sanitizeDegrees(
            if (command.bearingToWaypointDegrees.isFinite()) {
                command.bearingToWaypointDegrees
            } else {
                GeoMath.bearingDegrees(userPoint, waypoint)
            },
            fallback = GeoMath.bearingDegrees(userPoint, waypoint)
        )
        if (!command.bearingToWaypointDegrees.isFinite()) {
            Log.w(
                TAG,
                "Arrow bearing from command was ${command.bearingToWaypointDegrees} — " +
                    "using GPS bearing=$bearing"
            )
        }
        val distanceToWaypoint = command.distanceToWaypointMeters
            .takeIf { it.isFinite() && it > 0.0 }
            ?: GeoMath.horizontalDistanceMeters(userPoint, waypoint)

        val minAhead = config.arrowDistanceMinMeters.toDouble()
        val maxAhead = config.arrowDistanceMaxMeters.toDouble()
        val aheadMeters = when {
            distanceToWaypoint <= minAhead -> (distanceToWaypoint * 0.75).coerceAtLeast(1.5)
            else -> distanceToWaypoint.coerceIn(minAhead, maxAhead)
        }

        val targetPoint = GeoMath.offsetPoint(userPoint, bearing, aheadMeters)
            .copy(
                altitudeMeters = (userPoint.altitudeMeters ?: 0.0) +
                    config.arrowAltitudeOffsetMeters
            )

        val posFactor = config.positionSmoothingFactor.toDouble()
        if (smoothedArrowLat == null) {
            smoothedArrowLat = targetPoint.latitude
            smoothedArrowLng = targetPoint.longitude
            smoothedArrowAlt = targetPoint.altitudeMeters
            smoothedArrowHeading = bearing
        } else {
            smoothedArrowLat = GeoMath.lerp(smoothedArrowLat!!, targetPoint.latitude, posFactor)
            smoothedArrowLng = GeoMath.lerp(smoothedArrowLng!!, targetPoint.longitude, posFactor)
            smoothedArrowAlt = GeoMath.lerp(
                smoothedArrowAlt ?: targetPoint.altitudeMeters ?: 0.0,
                targetPoint.altitudeMeters ?: smoothedArrowAlt ?: 0.0,
                posFactor
            )
            smoothedArrowHeading = GeoMath.lerpAngleDegrees(
                smoothedArrowHeading,
                bearing,
                config.rotationSmoothingFactor.toDouble()
            )
        }

        val arrowLat = smoothedArrowLat!!
        val arrowLng = smoothedArrowLng!!
        val arrowAlt = smoothedArrowAlt ?: userPoint.altitudeMeters ?: 0.0

        val moved = lastAnchoredLat?.let { lat ->
            GeoMath.horizontalDistanceMeters(
                GeoPoint(lat, lastAnchoredLng ?: arrowLng, lastAnchoredAlt),
                GeoPoint(arrowLat, arrowLng, arrowAlt)
            )
        } ?: Double.MAX_VALUE

        if (arrowAnchor == null ||
            arrowAnchor?.trackingState != TrackingState.TRACKING ||
            moved >= 0.35
        ) {
            arrowAnchor?.detach()
            arrowAnchor = earth.createAnchor(
                arrowLat,
                arrowLng,
                arrowAlt,
                0f, 0f, 0f, 1f
            )
            lastAnchoredLat = arrowLat
            lastAnchoredLng = arrowLng
            lastAnchoredAlt = arrowAlt
        }

        val anchor = arrowAnchor ?: return false
        // PAUSED anchors can still yield a usable pose; only STOPPED is unusable.
        if (anchor.trackingState == TrackingState.STOPPED) {
            Log.w(TAG, "Arrow SKIP — anchor STOPPED")
            return false
        }

        arrowRenderer.drawWorldSpace(
            arrowPose = anchor.pose,
            cameraView = cameraView,
            cameraProjection = cameraProjection,
            headingDegrees = smoothedArrowHeading,
            distanceRemainingMeters = command.distanceRemainingMeters,
            baseScaleMeters = 0.85f
        )
        return true
    }

    private fun cameraHeadingFromGeospatial(geospatialPose: com.google.ar.core.GeospatialPose): Double? {
        // Prefer the Geospatial heading API (degrees clockwise from north).
        // Quaternion yaw is only a fallback — a wrong EUS conversion previously
        // caused FOV gating to hide cards until the user was very close.
        @Suppress("DEPRECATION")
        val fromApi = runCatching { geospatialPose.heading.toDouble() }
            .getOrNull()
            ?.let { AngleMath.normalizeDegrees(it) }
        if (fromApi != null) return fromApi

        return runCatching {
            val q = geospatialPose.eastUpSouthQuaternion
            // Match ARCore's historical heading extraction from EUS quaternion.
            val siny = 2.0 * (q[1] * q[3] - q[0] * q[2])
            val cosy = 1.0 - 2.0 * (q[1] * q[1] + q[2] * q[2])
            val degrees = Math.toDegrees(kotlin.math.atan2(siny, cosy))
            AngleMath.normalizeDegrees(degrees)
        }.getOrNull()
    }

    private fun errorState(message: String, command: NavigationCommand) = NavigationState(
        status = GeoArStatus.ERROR,
        message = message,
        destination = command.destination
    )

    private fun publish(state: NavigationState, force: Boolean = false) {
        val now = System.currentTimeMillis()
        val importantChange =
            lastPublishedState?.status != state.status ||
                lastPublishedState?.anchorPlaced != state.anchorPlaced ||
                lastPublishedState?.cardVisible != state.cardVisible ||
                instructionBucket(lastPublishedState?.arrowRelativeBearingDegrees) !=
                instructionBucket(state.arrowRelativeBearingDegrees)
        if (force || importantChange || now - lastPublishedAtMillis >= STATE_INTERVAL_MILLIS) {
            lastPublishedState = state
            lastPublishedAtMillis = now
            onStateChanged(state)
        }
    }

    /** Matches HUD turn thresholds so instruction text updates as soon as the arrow cue changes. */
    private fun instructionBucket(relativeBearingDegrees: Double?): Int {
        val relative = relativeBearingDegrees ?: return 0
        val abs = kotlin.math.abs(relative)
        return when {
            abs <= 20.0 -> 1
            abs >= 150.0 -> 2
            relative < 0.0 -> 3
            else -> 4
        }
    }

    private fun earthErrorMessage(state: Earth.EarthState): String = when (state) {
        Earth.EarthState.ERROR_NOT_AUTHORIZED ->
            "Google Cloud authorization failed. Enable ARCore API and register SHA-1."
        Earth.EarthState.ERROR_RESOURCE_EXHAUSTED ->
            "ARCore API quota exhausted."
        else -> "Earth error: $state"
    }

    private companion object {
        private const val VERBOSE_FRAME_LOGS = false
        const val TAG = "ArCardPipeline"
        const val STATE_INTERVAL_MILLIS = 250L
        /** Extra meters beyond enter radius before a card is considered out of range. */
        const val RADIUS_EXIT_PADDING_METERS = 35.0
        /** Extra degrees beyond half-FOV before a card exits visibility (fade out). */
        const val FOV_EXIT_PADDING_DEGREES = 32.0
        /** Only recreate when POI altitude truly changes by this much. */
        const val ALTITUDE_RECREATE_METERS = 15.0
        /** Only recreate when the restaurant itself moved this far in the world. */
        const val ANCHOR_MOVE_RECREATE_METERS = 8.0
        /** Brief PAUSED/tracking dips should not blink cards. */
        const val TRACKING_GRACE_FRAMES = 90
        /** Earth LOCALIZING dips — keep drawing existing anchors. */
        const val EARTH_GRACE_FRAMES = 120
        /** Sustained STOPPED before recreating a geospatial anchor. */
        const val ANCHOR_STOPPED_RECREATE_FRAMES = 120
        /** Distance must move this far before card world-size retargets. */
        const val SIZE_LOCK_METERS = 12.0
        const val USER_POS_DEADZONE_METERS = 1.75
        const val HEADING_DEADZONE_DEGREES = 4.5
        /** Slow fade avoids pop-in / pop-out flicker at FOV edges. */
        const val FADE_LERP = 0.07f
        const val SCALE_LERP = 0.09f
        const val APPEAR_SCALE_START = 0.92f
    }
}
