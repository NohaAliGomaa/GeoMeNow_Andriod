package com.noha.geoar.core.ar

import android.content.Context
import android.opengl.GLSurfaceView
import android.view.Surface
import com.noha.geoar.core.model.GeoPoint
import com.noha.geoar.core.render.GeoArRenderer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicReference

class GeoArController(
    context: Context,
    initialTarget: GeoPoint? = null,
    private val config: GeoArConfig = GeoArConfig()
) {
    private val engine = ArCoreGeoEngine(context)
    private val targetReference = AtomicReference(initialTarget)
    private val _state = MutableStateFlow(
        GeoArState(target = initialTarget)
    )
    val state: StateFlow<GeoArState> = _state.asStateFlow()

    @Volatile
    private var running = false
    private var activeSurface: GLSurfaceView? = null
    private var activeRenderer: GeoArRenderer? = null

    fun initialize(): GeoArInitializationResult {
        if (_state.value.status == GeoArStatus.ERROR) {
            resetFailedSession()
        }
        val result = engine.initialize()
        _state.value = when (result) {
            GeoArInitializationResult.Ready -> _state.value.copy(
                status = GeoArStatus.READY,
                message = "ARCore Geospatial session is ready"
            )
            GeoArInitializationResult.CheckingAvailability -> _state.value.copy(
                message = "ARCore is still checking. Try again."
            )
            GeoArInitializationResult.InstallationRequired -> _state.value.copy(
                status = GeoArStatus.ERROR,
                message = "Google Play Services for AR must be installed or updated"
            )
            GeoArInitializationResult.ArCoreUnsupported -> _state.value.copy(
                status = GeoArStatus.ERROR,
                message = "This device does not support ARCore"
            )
            GeoArInitializationResult.GeospatialUnsupported -> _state.value.copy(
                status = GeoArStatus.ERROR,
                message = "Geospatial mode is not supported on this device"
            )
            GeoArInitializationResult.PermissionRequired -> _state.value.copy(
                message = "Camera and precise location permissions are required"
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
        _state.value = GeoArState(target = targetReference.get())
    }

    fun createSurfaceView(context: Context): GLSurfaceView {
        activeRenderer?.release()
        val surface = GLSurfaceView(context).apply {
            setPreserveEGLContextOnPause(true)
            setEGLContextClientVersion(2)
            setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        }
        val renderer = GeoArRenderer(
            sessionProvider = { engine.currentSession },
            isSessionRunning = { running },
            targetReference = targetReference,
            config = config,
            displayRotationProvider = {
                surface.display?.rotation ?: Surface.ROTATION_0
            },
            onStateChanged = { frameState -> _state.value = frameState }
        )
        surface.setRenderer(renderer)
        surface.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        activeSurface = surface
        activeRenderer = renderer
        return surface
    }

    fun resume(surfaceView: GLSurfaceView): Result<Unit> {
        if (running) return Result.success(Unit)
        val result = engine.resume()
        result.onSuccess {
            running = true
            surfaceView.onResume()
            _state.value = _state.value.copy(
                status = GeoArStatus.RUNNING,
                message = "Starting camera and geospatial tracking"
            )
        }.onFailure { error ->
            _state.value = _state.value.copy(
                status = GeoArStatus.ERROR,
                message = error.message ?: error.javaClass.simpleName
            )
        }
        return result
    }

    fun pause(surfaceView: GLSurfaceView? = activeSurface) {
        if (!running) return
        running = false
        surfaceView?.onPause()
        engine.pause()
        if (_state.value.isSessionReady) {
            _state.value = _state.value.copy(
                status = GeoArStatus.PAUSED,
                message = "AR session paused"
            )
        }
    }

    fun updateTarget(target: GeoPoint?) {
        targetReference.set(target)
        _state.value = _state.value.copy(
            target = target,
            distanceToTargetMeters = null,
            isInsideProximityZone = false,
            anchorPlaced = false
        )
    }

    fun useCurrentPoseAsTarget(): Boolean {
        val currentPoint = _state.value.pose?.point ?: return false
        updateTarget(currentPoint)
        return true
    }

    fun close() {
        running = false
        activeSurface?.onPause()
        activeRenderer?.release()
        engine.close()
        activeRenderer = null
        activeSurface = null
        _state.value = GeoArState(target = targetReference.get())
    }
}
