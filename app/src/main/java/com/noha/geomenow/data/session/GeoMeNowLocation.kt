package com.noha.geomenow.data.session

import android.content.Context
import com.noha.geoarlearning.data.repository.LocationRepository

data class GeoMeNowCoordinates(val latitude: Double, val longitude: Double)

/**
 * Resolves the device location for nearby/search/AR.
 *
 * Always prefers a live GPS reading and writes it into [GeoMeNowSession].
 * Session-stored coordinates are only used when the device cannot produce a
 * fix (e.g. permission denied), so opening the app in a new city does not keep
 * showing the previous city's nearby listings.
 */
suspend fun resolveGeoMeNowCoordinates(
    context: Context,
    allowCachedSessionFallback: Boolean = true
): GeoMeNowCoordinates? {
    val appContext = context.applicationContext
    val session = GeoMeNowSession(appContext)
    val current = LocationRepository(appContext).getCurrentLocation().getOrNull()
    if (current != null) {
        val coordinates = GeoMeNowCoordinates(current.point.latitude, current.point.longitude)
        session.setLocation(coordinates.latitude, coordinates.longitude)
        return coordinates
    }
    if (!allowCachedSessionFallback) return null
    val latitude = session.locationLatitude ?: return null
    val longitude = session.locationLongitude ?: return null
    return GeoMeNowCoordinates(latitude, longitude)
}
