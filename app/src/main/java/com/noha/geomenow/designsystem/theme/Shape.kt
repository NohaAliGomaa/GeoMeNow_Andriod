package com.noha.geomenow.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Border radius scale from Figma Design System Atoms.
 *
 * - XS 4 — badges / tags
 * - S 8 — inputs, chips, small buttons
 * - M 12 — inner cards, info panels
 * - L 20 — main cards, bottom sheets
 * - XL 28–32 — primary buttons, hero containers, dialogs
 */
@Immutable
object GeoMeNowShapes {
    val RadiusXs = 4.dp
    val RadiusS = 8.dp
    val RadiusM = 12.dp
    val RadiusL = 20.dp
    val RadiusXl = 28.dp
    val RadiusXxl = 32.dp

    val ExtraSmall: Shape = RoundedCornerShape(RadiusXs)
    val Small: Shape = RoundedCornerShape(RadiusS)
    val Medium: Shape = RoundedCornerShape(RadiusM)
    val Large: Shape = RoundedCornerShape(RadiusL)
    val ExtraLarge: Shape = RoundedCornerShape(RadiusXl)
    val Hero: Shape = RoundedCornerShape(RadiusXxl)

    /** Primary / secondary CTA — stadium (pill). */
    val Pill: Shape = RoundedCornerShape(percent = 50)

    /** Icon button squircle. */
    val IconButton: Shape = RoundedCornerShape(RadiusS)

    /** Text field container. */
    val TextField: Shape = RoundedCornerShape(RadiusM)

    /** Search field — fully pill. */
    val SearchField: Shape = Pill

    /** Bottom sheet top corners only. */
    val BottomSheet: Shape = RoundedCornerShape(
        topStart = RadiusL,
        topEnd = RadiusL
    )

    /** Centered dialog / confirmation modal. */
    val Dialog: Shape = RoundedCornerShape(RadiusXl)

    /** Property listing card. */
    val PropertyCard: Shape = RoundedCornerShape(RadiusXl)

    val Circle: Shape = CircleShape
}

val GeoMeNowMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(GeoMeNowShapes.RadiusXs),
    small = RoundedCornerShape(GeoMeNowShapes.RadiusS),
    medium = RoundedCornerShape(GeoMeNowShapes.RadiusM),
    large = RoundedCornerShape(GeoMeNowShapes.RadiusL),
    extraLarge = RoundedCornerShape(GeoMeNowShapes.RadiusXl)
)
