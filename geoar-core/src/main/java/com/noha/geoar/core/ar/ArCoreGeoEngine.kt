package com.noha.geoar.core.ar

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Session

internal class ArCoreGeoEngine(context: Context) : GeoArEngine {
    private val applicationContext = context.applicationContext
    private var session: Session? = null

    internal val currentSession: Session?
        get() = session

    override fun initialize(): GeoArInitializationResult {
        if (session != null) {
            Log.i(TAG, "initialize: session already exists")
            return GeoArInitializationResult.Ready
        }
        if (!hasRequiredPermissions()) {
            Log.w(TAG, "initialize: camera/location permission missing")
            return GeoArInitializationResult.PermissionRequired
        }

        // ARCore queries camera characteristics during its availability check and
        // crashes on its own internal thread when the camera service cannot resolve
        // a camera (emulators without a configured camera, privacy-blocked cameras).
        // Verify the camera subsystem is usable before handing control to ARCore.
        if (!hasUsableCamera()) {
            Log.w(TAG, "initialize: no usable camera reported by CameraManager")
            return GeoArInitializationResult.ArCoreUnsupported
        }

        val availability = try {
            ArCoreApk.getInstance().checkAvailability(applicationContext)
        } catch (exception: Exception) {
            Log.e(TAG, "initialize: checkAvailability threw", exception)
            return GeoArInitializationResult.Failed(
                exception.message ?: exception.javaClass.simpleName
            )
        }

        when (availability) {
            ArCoreApk.Availability.UNKNOWN_CHECKING ->
                return GeoArInitializationResult.CheckingAvailability

            ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED,
            ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD ->
                return GeoArInitializationResult.InstallationRequired

            ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE ->
                return GeoArInitializationResult.ArCoreUnsupported

            ArCoreApk.Availability.UNKNOWN_ERROR,
            ArCoreApk.Availability.UNKNOWN_TIMED_OUT ->
                return GeoArInitializationResult.Failed("Could not check ARCore availability")

            ArCoreApk.Availability.SUPPORTED_INSTALLED -> Unit
        }

        var newSession: Session? = null
        return try {
            Log.i(TAG, "initialize: creating Session")
            newSession = Session(applicationContext)
            if (!newSession.isGeospatialModeSupported(Config.GeospatialMode.ENABLED)) {
                newSession.close()
                Log.e(TAG, "initialize: GeospatialMode not supported")
                return GeoArInitializationResult.GeospatialUnsupported
            }

            newSession.configure(newSession.config.apply {
                geospatialMode = Config.GeospatialMode.ENABLED
                planeFindingMode = Config.PlaneFindingMode.DISABLED
                depthMode = Config.DepthMode.DISABLED
            })
            session = newSession
            Log.i(
                TAG,
                "initialize: Session ready, geospatialMode=${newSession.config.geospatialMode}"
            )
            GeoArInitializationResult.Ready
        } catch (exception: Exception) {
            Log.e(TAG, "initialize: failed", exception)
            newSession?.close()
            GeoArInitializationResult.Failed(
                exception.message ?: exception.javaClass.simpleName
            )
        }
    }

    override fun resume(): Result<Unit> {
        val activeSession = session
        if (activeSession == null) {
            Log.e(TAG, "resume: session is null (initialize was not called or failed)")
            return Result.failure(IllegalStateException("ARCore session is not initialized"))
        }
        return runCatching {
            Log.i(TAG, "resume: calling Session.resume()")
            activeSession.resume()
            Log.i(TAG, "resume: Session.resume() OK")
            Unit
        }.onFailure { error ->
            Log.e(TAG, "resume: Session.resume() failed", error)
        }
    }

    override fun pause() {
        Log.i(TAG, "pause: Session.pause()")
        runCatching { session?.pause() }
            .onFailure { Log.e(TAG, "pause failed", it) }
    }

    override fun close() {
        Log.i(TAG, "close: releasing Session")
        pause()
        session?.close()
        session = null
    }

    /**
     * True when the camera service can enumerate at least one camera whose
     * characteristics are readable. Any failure here means ARCore would hit the
     * same broken camera service and abort on an uncatchable internal thread.
     */
    private fun hasUsableCamera(): Boolean {
        if (!applicationContext.packageManager
                .hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        ) {
            return false
        }

        val manager = applicationContext
            .getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: return false

        return try {
            manager.cameraIdList.any { cameraId ->
                runCatching { manager.getCameraCharacteristics(cameraId) }.isSuccess
            }
        } catch (exception: Exception) {
            Log.e(TAG, "hasUsableCamera: camera service query failed", exception)
            false
        }
    }

    private fun hasRequiredPermissions(): Boolean {
        val cameraGranted = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        val locationGranted = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return cameraGranted && locationGranted
    }

    private companion object {
        const val TAG = "ArCoreGeoEngine"
    }
}
