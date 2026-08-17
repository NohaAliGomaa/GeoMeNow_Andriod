package com.noha.geoar.core.render

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import com.google.ar.core.Anchor
import com.google.ar.core.Earth
import com.google.ar.core.Session
import com.google.ar.core.TrackingFailureReason
import com.google.ar.core.TrackingState
import com.noha.geoar.core.ar.GeoArConfig
import com.noha.geoar.core.ar.GeoArPose
import com.noha.geoar.core.ar.GeoArState
import com.noha.geoar.core.ar.GeoArStatus
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.proximity.ProximityGate
import com.noha.geoar.core.proximity.ProximityTransition
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

internal class GeoArRenderer(
    private val sessionProvider: () -> Session?,
    private val isSessionRunning: () -> Boolean,
    private val targetReference: AtomicReference<GeoPoint?>,
    private val config: GeoArConfig,
    private val displayRotationProvider: () -> Int,
    private val onStateChanged: (GeoArState) -> Unit
) : GLSurfaceView.Renderer {
    private val backgroundRenderer = CameraBackgroundRenderer()
    private val cubeRenderer = SimpleCubeRenderer()
    private val proximityGate = ProximityGate(
        config.enterRadiusMeters,
        config.exitRadiusMeters
    )
    private var viewportWidth = 1
    private var viewportHeight = 1
    private var cameraTextureAttached = false
    private var activeTarget: GeoPoint? = null
    private var anchor: Anchor? = null
    private var lastPublishedState: GeoArState? = null
    private var lastPublishedAtMillis = 0L

    override fun onSurfaceCreated(gl: GL10?, eglConfig: EGLConfig?) {
        GLES20.glClearColor(0f, 0f, 0f, 1f)
        backgroundRenderer.createOnGlThread()
        cubeRenderer.createOnGlThread()
        cameraTextureAttached = false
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
            if (frame.hasDisplayGeometryChanged()) {
                backgroundRenderer.updateDisplayGeometry(frame)
            }
            backgroundRenderer.draw(frame)

            val camera = frame.camera
            if (camera.trackingState != TrackingState.TRACKING) {
                val failureReason = camera.trackingFailureReason
                val isStarting = failureReason == TrackingFailureReason.NONE
                publish(
                    GeoArState(
                        status = if (isStarting) GeoArStatus.RUNNING else GeoArStatus.TRACKING_LOST,
                        message = if (isStarting) {
                            "Starting camera tracking"
                        } else {
                            "Camera tracking lost: $failureReason"
                        },
                        target = targetReference.get(),
                        anchorPlaced = anchor != null
                    )
                )
                return
            }

            val earth = session.earth
            if (earth == null) {
                publish(
                    GeoArState(
                        status = GeoArStatus.ERROR,
                        message = "ARCore Earth is unavailable",
                        target = targetReference.get()
                    ),
                    force = true
                )
                return
            }
            if (earth.earthState != Earth.EarthState.ENABLED) {
                publish(
                    GeoArState(
                        status = GeoArStatus.ERROR,
                        message = earthErrorMessage(earth.earthState),
                        target = targetReference.get(),
                        anchorPlaced = anchor != null
                    ),
                    force = true
                )
                return
            }
            if (earth.trackingState != TrackingState.TRACKING) {
                publish(
                    GeoArState(
                        status = GeoArStatus.LOCALIZING,
                        message = "Move the phone slowly and point at buildings or signs",
                        target = targetReference.get(),
                        anchorPlaced = anchor != null
                    )
                )
                return
            }

            val geospatialPose = earth.cameraGeospatialPose
            val pose = GeoArPose(
                point = GeoPoint(
                    latitude = geospatialPose.latitude,
                    longitude = geospatialPose.longitude,
                    altitudeMeters = geospatialPose.altitude
                ),
                horizontalAccuracyMeters = geospatialPose.horizontalAccuracy,
                verticalAccuracyMeters = geospatialPose.verticalAccuracy,
                yawAccuracyDegrees = geospatialPose.orientationYawAccuracy
            )
            val localized =
                pose.horizontalAccuracyMeters <= config.maxHorizontalAccuracyMeters &&
                    pose.verticalAccuracyMeters <= config.maxVerticalAccuracyMeters &&
                    pose.yawAccuracyDegrees <= config.maxYawAccuracyDegrees

            val target = targetReference.get()
            if (target != activeTarget) {
                anchor?.detach()
                anchor = null
                proximityGate.reset()
                activeTarget = target
            }

            val proximity = target?.let { proximityGate.update(pose.point, it) }
            if (proximity != null && !proximity.isInside && anchor != null) {
                anchor?.detach()
                anchor = null
            }

            if (localized && target != null && proximity?.isInside == true && anchor == null) {
                val anchorAltitude = target.altitudeMeters ?: pose.point.altitudeMeters ?: 0.0
                anchor = earth.createAnchor(
                    target.latitude,
                    target.longitude,
                    anchorAltitude,
                    0f,
                    0f,
                    0f,
                    1f
                )
            }

            anchor?.takeIf { it.trackingState == TrackingState.TRACKING }?.let { activeAnchor ->
                val viewMatrix = FloatArray(16)
                val projectionMatrix = FloatArray(16)
                camera.getViewMatrix(viewMatrix, 0)
                camera.getProjectionMatrix(
                    projectionMatrix,
                    0,
                    config.nearClipMeters,
                    config.farClipMeters
                )
                cubeRenderer.draw(
                    activeAnchor.pose,
                    viewMatrix,
                    projectionMatrix,
                    config.objectScaleMeters
                )
            }

            publish(
                GeoArState(
                    status = if (localized) GeoArStatus.TRACKING else GeoArStatus.LOCALIZING,
                    message = if (localized) {
                        if (proximity?.isInside == true) {
                            "Localized and inside the AR zone"
                        } else {
                            "Localized; move closer to the target"
                        }
                    } else {
                        "Improving GPS and heading accuracy"
                    },
                    pose = pose,
                    target = target,
                    distanceToTargetMeters = proximity?.distanceMeters,
                    isInsideProximityZone = proximity?.isInside == true,
                    proximityTransition = proximity?.transition ?: ProximityTransition.NONE,
                    anchorPlaced = anchor != null
                )
            )
        } catch (exception: Exception) {
            publish(
                GeoArState(
                    status = GeoArStatus.ERROR,
                    message = exception.message ?: exception.javaClass.simpleName,
                    target = targetReference.get(),
                    anchorPlaced = anchor != null
                ),
                force = true
            )
        }
    }

    fun release() {
        anchor?.detach()
        anchor = null
    }

    private fun publish(state: GeoArState, force: Boolean = false) {
        val now = System.currentTimeMillis()
        val importantChange =
            lastPublishedState?.status != state.status ||
                lastPublishedState?.anchorPlaced != state.anchorPlaced ||
                state.proximityTransition != ProximityTransition.NONE
        if (force || importantChange || now - lastPublishedAtMillis >= STATE_INTERVAL_MILLIS) {
            lastPublishedState = state
            lastPublishedAtMillis = now
            onStateChanged(state)
        }
    }

    private fun earthErrorMessage(state: Earth.EarthState): String = when (state) {
        Earth.EarthState.ERROR_NOT_AUTHORIZED ->
            "Google Cloud authorization failed. Check ARCore API, package name, and SHA-1."
        Earth.EarthState.ERROR_RESOURCE_EXHAUSTED ->
            "The Google Cloud ARCore API quota is exhausted."
        else -> "ARCore Earth error: $state"
    }

    private companion object {
        const val STATE_INTERVAL_MILLIS = 250L
    }
}
