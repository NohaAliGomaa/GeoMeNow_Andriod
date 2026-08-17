package com.noha.geoarlearning.data.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Reverse-geocodes a lat/lng into a human-readable address using the platform [Geocoder].
 */
class ReverseGeocodingService(
    context: Context
) {
    private val appContext = context.applicationContext

    suspend fun resolveAddress(latitude: Double, longitude: Double): String? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            runCatching {
                val geocoder = Geocoder(appContext, Locale.getDefault())
                val address = lookupAddress(geocoder, latitude, longitude)
                    ?: return@runCatching null
                formatAddress(address)
            }.getOrNull()
        }

    private suspend fun lookupAddress(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double
    ): Address? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(
                    latitude,
                    longitude,
                    1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                )
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
        }
    }

    private fun formatAddress(address: Address): String {
        return buildString {
            val street = listOfNotNull(
                address.thoroughfare,
                address.subThoroughfare
            ).joinToString(" ").ifBlank {
                address.featureName.orEmpty()
            }
            street.takeIf { it.isNotBlank() }?.let { append(it) }

            address.subLocality?.takeIf { it.isNotBlank() }?.let {
                if (isNotEmpty()) append(", ")
                append(it)
            }
            address.locality?.takeIf { it.isNotBlank() }?.let {
                if (isNotEmpty()) append(", ")
                append(it)
            }
            address.adminArea?.takeIf { it.isNotBlank() && it != address.locality }?.let {
                if (isNotEmpty()) append(", ")
                append(it)
            }
            address.countryName?.takeIf { it.isNotBlank() }?.let {
                if (isNotEmpty()) append(", ")
                append(it)
            }
        }.ifBlank {
            address.getAddressLine(0).orEmpty()
        }.ifBlank { null } ?: "Selected location"
    }
}
