package com.noha.geomenow.presentation.common

import androidx.annotation.DrawableRes
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType

/**
 * Resolves a local placeholder photo when a listing has no usable image URL.
 * Live Baangol image URLs are preferred via [networkUrlOrNull].
 */
object PropertyImageResolver {

    @DrawableRes
    fun drawableResFor(propertyId: String, propertyType: PropertyType = PropertyType.UNKNOWN): Int =
        when {
            propertyId.contains("riverside", ignoreCase = true) -> R.drawable.property_riverside
            propertyId.contains("garden", ignoreCase = true) -> R.drawable.property_garden_loft
            propertyId.contains("maple", ignoreCase = true) -> R.drawable.property_maple
            propertyId.contains("marina", ignoreCase = true) -> R.drawable.property_maple
            propertyId.contains("loft", ignoreCase = true) || propertyType == PropertyType.LOFT ->
                R.drawable.property_garden_loft
            propertyType == PropertyType.CONDO || propertyType == PropertyType.TOWNHOUSE ->
                R.drawable.property_maple
            else -> {
                val pool = intArrayOf(
                    R.drawable.property_riverside,
                    R.drawable.property_garden_loft,
                    R.drawable.property_maple
                )
                pool[kotlin.math.abs(propertyId.hashCode()) % pool.size]
            }
        }

    @DrawableRes
    fun drawableResFor(property: PropertySummary): Int =
        drawableResFor(property.id, property.propertyType)

    @DrawableRes
    fun drawableResFor(property: Property): Int =
        drawableResFor(property.id, PropertyType.UNKNOWN)

    /**
     * Prefer a real http(s) URL. Relative Baangol media paths are expanded to
     * absolute URLs. Skip the retired demo CDN host so Coil does not request a
     * host that no longer exists.
     */
    fun networkUrlOrNull(thumbnailUrl: String?): String? {
        val raw = thumbnailUrl?.trim()?.takeIf { it.isNotBlank() } ?: return null
        if (raw.contains("cdn.geomenow.com", ignoreCase = true)) return null
        val url = when {
            raw.startsWith("http://", ignoreCase = true) ||
                raw.startsWith("https://", ignoreCase = true) -> raw
            raw.startsWith("/") -> "https://baangol.itcorner.qzz.io$raw"
            else -> "https://baangol.itcorner.qzz.io/$raw"
        }
        return url
    }
}
