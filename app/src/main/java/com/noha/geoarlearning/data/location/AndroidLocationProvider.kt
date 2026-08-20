package com.noha.geoarlearning.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.noha.geoar.core.location.LocationProvider
import com.noha.geoar.core.location.LocationSample
import com.noha.geoar.core.model.GeoPoint
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AndroidLocationProvider(
    context: Context
) : LocationProvider {

    private val applicationContext = context.applicationContext

    private val locationClient =
        LocationServices.getFusedLocationProviderClient(
            applicationContext
        )

    override suspend fun getCurrentLocation(): Result<LocationSample> {
        if (!hasFineLocationPermission()) {
            return Result.failure(
                SecurityException(
                    "Precise location permission is required."
                )
            )
        }

        return requestCurrentLocation()
    }

    @SuppressLint("MissingPermission")
    override fun observeLocationUpdates(): Flow<LocationSample> =
        callbackFlow {
            if (!hasFineLocationPermission()) {
                // Do not throw — callers may subscribe before the user grants permission.
                awaitClose { }
                return@callbackFlow
            }

            val request = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                2_000L
            )
                .setMinUpdateIntervalMillis(1_000L)
                .setMinUpdateDistanceMeters(1f)
                .setWaitForAccurateLocation(false)
                .build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(
                    result: LocationResult
                ) {
                    result.lastLocation?.let { location ->
                        trySend(location.toLocationSample())
                    }
                }
            }

            locationClient.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper()
            ).addOnFailureListener { error ->
                close(error)
            }

            awaitClose {
                locationClient.removeLocationUpdates(callback)
            }
        }

    private fun hasFineLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestCurrentLocation(): Result<LocationSample> =
        suspendCancellableCoroutine { continuation ->

            val cancellationSource = CancellationTokenSource()

            continuation.invokeOnCancellation {
                cancellationSource.cancel()
            }

            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                // Accept a recent fix so cold start does not wait on a brand-new
                // satellite lock when the user already has a good reading.
                .setMaxUpdateAgeMillis(30_000L)
                .setDurationMillis(20_000L)
                .build()

            locationClient.getCurrentLocation(
                request,
                cancellationSource.token
            )
                .addOnSuccessListener { location ->
                    if (!continuation.isActive) {
                        return@addOnSuccessListener
                    }

                    if (location != null) {
                        continuation.resume(
                            Result.success(location.toLocationSample())
                        )
                        return@addOnSuccessListener
                    }

                    // Fresh fix timed out — use the fused provider's last known
                    // reading so we do not fall back to a stale city from prefs.
                    locationClient.lastLocation
                        .addOnSuccessListener { last ->
                            if (!continuation.isActive) return@addOnSuccessListener
                            if (last != null) {
                                continuation.resume(
                                    Result.success(last.toLocationSample())
                                )
                            } else {
                                continuation.resume(
                                    Result.failure(
                                        IllegalStateException(
                                            "Current location is unavailable."
                                        )
                                    )
                                )
                            }
                        }
                        .addOnFailureListener { error ->
                            if (continuation.isActive) {
                                continuation.resume(Result.failure(error))
                            }
                        }
                }
                .addOnFailureListener { error ->
                    if (!continuation.isActive) return@addOnFailureListener
                    locationClient.lastLocation
                        .addOnSuccessListener { last ->
                            if (!continuation.isActive) return@addOnSuccessListener
                            if (last != null) {
                                continuation.resume(
                                    Result.success(last.toLocationSample())
                                )
                            } else {
                                continuation.resume(Result.failure(error))
                            }
                        }
                        .addOnFailureListener {
                            if (continuation.isActive) {
                                continuation.resume(Result.failure(error))
                            }
                        }
                }
        }

    private fun Location.toLocationSample(): LocationSample {
        return LocationSample(
            point = GeoPoint(
                latitude = latitude,
                longitude = longitude,
                altitudeMeters = altitude
                    .takeIf { hasAltitude() }
            ),
            horizontalAccuracyMeters = accuracy.toDouble(),
            capturedAtMillis = time
        )
    }
}
