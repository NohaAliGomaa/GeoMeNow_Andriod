package com.noha.geomenow.presentation.common

import androidx.annotation.DrawableRes
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType

/**
 * Resolves property photos to bundled drawables.
 * Mock CDN URLs (cdn.geomenow.com) do not resolve at runtime — always prefer local assets.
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
            else -> R.drawable.property_riverside
        }

    @DrawableRes
    fun drawableResFor(property: PropertySummary): Int =
        drawableResFor(property.id, property.propertyType)

    @DrawableRes
    fun drawableResFor(property: Property): Int =
        drawableResFor(property.id, PropertyType.UNKNOWN)

    /**
     * Prefer a real http(s) URL only when it is not the mock CDN host.
     * Otherwise return null so UI/AR uses [drawableResFor].
     */
    fun networkUrlOrNull(thumbnailUrl: String?): String? {
        val url = thumbnailUrl?.takeIf { it.isNotBlank() } ?: return null
        if (url.contains("cdn.geomenow.com", ignoreCase = true)) return null
        if (url.startsWith("http://") || url.startsWith("https://")) return url
        return null
    }
}
