package com.noha.geomenow.data.session

import android.content.Context
import com.noha.geoarlearning.data.repository.LocationRepository

data class GeoMeNowCoordinates(val latitude: Double, val longitude: Double)

suspend fun resolveGeoMeNowCoordinates(context: Context): GeoMeNowCoordinates? {
    val appContext = context.applicationContext
    val session = GeoMeNowSession(appContext)
    val current = LocationRepository(appContext).getCurrentLocation().getOrNull()
    if (current != null) {
        val coordinates = GeoMeNowCoordinates(current.point.latitude, current.point.longitude)
        session.setLocation(coordinates.latitude, coordinates.longitude)
        return coordinates
    }
    val latitude = session.locationLatitude ?: return null
    val longitude = session.locationLongitude ?: return null
    return GeoMeNowCoordinates(latitude, longitude)
}
