package com.noha.geoarlearning.presentation.ar.mapper

import com.noha.geoar.core.navigation.NavigationCardData
import com.noha.geoar.core.navigation.NearbyRestaurantCard
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geomenow.presentation.common.PropertyImageResolver
import java.text.NumberFormat
import java.util.Locale

/**
 * Converts Property models to AR-compatible card formats.
 * Enables rendering of real estate properties in AR experience.
 */
object PropertyToArCardMapper {

    fun toNearbyCard(
        property: PropertySummary,
        distanceOverrideMeters: Double? = null
    ): NearbyRestaurantCard {
        val location = property.location
            ?: throw IllegalArgumentException("PropertySummary must have a location for AR rendering")

        val distance = distanceOverrideMeters ?: property.distanceMeters ?: 0.0

        return NearbyRestaurantCard(
            id = property.id,
            latitude = location.latitude,
            longitude = location.longitude,
            altitudeMeters = location.altitudeMeters,
            cardData = toCardData(property),
            distanceMeters = distance
        )
    }

    fun toNearbyCard(
        property: Property,
        distanceOverrideMeters: Double? = null
    ): NearbyRestaurantCard {
        val distance = distanceOverrideMeters ?: property.distanceMeters ?: 0.0

        return NearbyRestaurantCard(
            id = property.id,
            latitude = property.location.latitude,
            longitude = property.location.longitude,
            altitudeMeters = property.location.altitudeMeters,
            cardData = toCardData(property),
            distanceMeters = distance
        )
    }

    fun toCardData(property: PropertySummary): NavigationCardData {
        val networkUrl = PropertyImageResolver.networkUrlOrNull(property.thumbnailUrl)
        val fallbackRes = PropertyImageResolver.drawableResFor(property)
        return NavigationCardData(
            id = property.id,
            title = property.title,
            description = buildPropertyDescription(
                address = property.address,
                beds = property.beds,
                baths = property.baths,
                price = formatMoney(property.price)
            ),
            rating = calculatePropertyRating(property),
            imageUrl = networkUrl,
            // Always provide a local drawable so AR never shows a blank image region.
            imageResId = fallbackRes,
            distanceMeters = property.distanceMeters
        )
    }

    fun toCardData(property: Property): NavigationCardData {
        val networkUrl = PropertyImageResolver.networkUrlOrNull(
            property.media.images.firstOrNull()?.url
        )
        val fallbackRes = PropertyImageResolver.drawableResFor(property)
        return NavigationCardData(
            id = property.id,
            title = property.title,
            description = buildPropertyDescription(
                address = property.address,
                beds = property.beds,
                baths = property.baths,
                sqft = property.sqft,
                price = formatMoney(property.price)
            ),
            rating = calculatePropertyRating(property),
            imageUrl = networkUrl,
            imageResId = fallbackRes,
            distanceMeters = property.distanceMeters
        )
    }

    private fun buildPropertyDescription(
        address: String? = null,
        beds: Int? = null,
        baths: Int? = null,
        sqft: Int? = null,
        price: String
    ): String {
        val parts = mutableListOf<String>()
        address?.takeIf { it.isNotBlank() }?.let { parts.add(it) }
        if (beds != null && beds > 0) {
            parts.add("$beds bed${if (beds > 1) "s" else ""}")
        }
        if (baths != null && baths > 0) {
            parts.add("$baths bath${if (baths > 1) "s" else ""}")
        }
        if (sqft != null && sqft > 0) {
            parts.add("${sqft} sqft")
        }
        parts.add(price)
        return parts.joinToString(" • ")
    }

    private fun calculatePropertyRating(property: PropertySummary): Float {
        return when {
            property.aiMatchPercent != null -> (property.aiMatchPercent / 100f) * 5f
            property.beds != null && property.baths != null -> {
                val score = (property.beds.coerceIn(1, 5) + property.baths.coerceIn(1, 5)) / 2f
                score.coerceIn(1f, 5f)
            }
            else -> 3.5f
        }
    }

    private fun calculatePropertyRating(property: Property): Float {
        return when {
            property.ai?.matchPercent != null -> (property.ai.matchPercent / 100f) * 5f
            property.beds != null && property.baths != null -> {
                val score = (property.beds.coerceIn(1, 5) + property.baths.coerceIn(1, 5)) / 2f
                score.coerceIn(1f, 5f)
            }
            property.verified -> 4.5f
            else -> 3.5f
        }
    }

    private fun formatMoney(money: Money): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale.US)
        formatter.maximumFractionDigits = 0
        val amount = formatter.format(money.amount)
        return money.period?.let { "$amount / $it" } ?: amount
    }
}
