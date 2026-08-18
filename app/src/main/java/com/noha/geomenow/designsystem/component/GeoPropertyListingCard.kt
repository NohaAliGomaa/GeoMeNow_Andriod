package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.presentation.common.PropertyPhoto
import java.text.NumberFormat
import java.util.Locale

/**
 * Shared property listing card used by Explore and Saved Properties (Figma property card).
 */
@Composable
fun GeoPropertyListingCard(
    property: PropertySummary,
    onOpenProperty: () -> Unit,
    onOpenArView: () -> Unit,
    onNavigate: () -> Unit,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onOpenProperty,
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = property.title
            },
        shape = GeoMeNowShapes.Large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
            ) {
                PropertyPhoto(
                    property = property,
                    contentDescription = stringResource(
                        R.string.search_open_property_content_description,
                        property.title
                    ),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x33000000), Color.Transparent, Color(0x66000000))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(GeoMeNowSpacing.Sp3),
                    horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
                ) {
                    property.badges.take(2).forEach { badge ->
                        PropertyBadgeChip(badge = badge)
                    }
                }
                GeoIconButton(
                    icon = if (property.isSaved) GeoIcons.FavoriteFilled else GeoIcons.Favorite,
                    contentDescription = stringResource(
                        if (property.isSaved) {
                            R.string.saved_unsave_content_description
                        } else {
                            R.string.search_favorite_content_description
                        }
                    ),
                    onClick = onToggleSaved,
                    variant = GeoIconButtonVariant.OnMedia,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(GeoMeNowSpacing.Sp3)
                )
                property.distanceMeters?.let {
                    GeoStatusChip(
                        label = stringResource(R.string.home_distance_miles, oneDecimal(it / 1609.34)),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(GeoMeNowSpacing.Sp3),
                        tone = GeoChipTone.Teal
                    )
                }
                property.aiMatchPercent?.let {
                    GeoStatusChip(
                        label = stringResource(R.string.search_ai_match, it),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(GeoMeNowSpacing.Sp3),
                        tone = GeoChipTone.Ai
                    )
                }
            }
            Column(
                modifier = Modifier.padding(GeoMeNowSpacing.Sp4),
                verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
            ) {
                Text(
                    text = property.title,
                    style = GeoMeNowType.HeadingS,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatPriceLabel(property.price),
                    style = GeoMeNowType.HeadingM,
                    color = MaterialTheme.colorScheme.primary
                )
                property.address?.let { address ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = GeoIcons.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = address,
                            style = GeoMeNowType.Caption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                PropertySpecsRow(property = property)
                GeoPrimaryButton(
                    text = stringResource(R.string.search_explore_ar),
                    onClick = onOpenArView,
                    leadingIcon = GeoIcons.ArView,
                    trailingIcon = GeoIcons.Forward
                )
                GeoSecondaryButton(
                    text = stringResource(R.string.search_navigate),
                    onClick = onNavigate,
                    leadingIcon = GeoIcons.Navigate,
                    trailingIcon = GeoIcons.Forward
                )
            }
        }
    }
}

@Composable
fun PropertyBadgeChip(badge: PropertyBadge) {
    val (label, tone) = when (badge) {
        PropertyBadge.NEW -> stringResource(R.string.search_badge_new) to GeoChipTone.Teal
        PropertyBadge.AR_READY -> stringResource(R.string.property_details_ar_ready) to GeoChipTone.Teal
        PropertyBadge.OPEN_HOUSE -> stringResource(R.string.search_badge_open_house) to GeoChipTone.Warning
        PropertyBadge.VERIFIED -> stringResource(R.string.property_details_verified) to GeoChipTone.Success
    }
    GeoStatusChip(label = label, tone = tone)
}

@Composable
fun PropertySpecsRow(property: PropertySummary) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        property.beds?.let { SpecItem(GeoIcons.Bed, stringResource(R.string.home_beds, it)) }
        property.baths?.let { SpecItem(GeoIcons.Bath, stringResource(R.string.home_baths, it)) }
        property.sqft?.let { SpecItem(GeoIcons.Sqft, stringResource(R.string.home_sqft, it)) }
        val typeLabel = property.propertyTypeName?.takeIf { it.isNotBlank() }
            ?: propertyTypeLabel(property.propertyType)
        if (typeLabel != null) {
            Surface(shape = GeoMeNowShapes.Pill, color = GeoMeNowColors.Teal50) {
                Text(
                    text = typeLabel,
                    modifier = Modifier.padding(horizontal = GeoMeNowSpacing.Sp2, vertical = GeoMeNowSpacing.Sp1),
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Teal700
                )
            }
        }
    }
}

@Composable
private fun SpecItem(icon: ImageVector, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp)
        )
        Text(text = text, style = GeoMeNowType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun formatPriceLabel(price: Money): String {
    val amount = NumberFormat.getIntegerInstance(Locale.US).format(price.amount.toLong())
    return if (price.period.equals("month", ignoreCase = true)) {
        stringResource(R.string.home_price_per_month, amount)
    } else {
        stringResource(R.string.saved_price_sale, amount)
    }
}

private fun oneDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)

private fun propertyTypeLabel(type: PropertyType): String? =
    type.name.lowercase(Locale.getDefault())
        .replaceFirstChar { it.titlecase(Locale.getDefault()) }
        .takeIf { type != PropertyType.UNKNOWN }
