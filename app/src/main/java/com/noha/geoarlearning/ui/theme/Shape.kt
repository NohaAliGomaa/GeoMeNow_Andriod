package com.noha.geoarlearning.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object AppDimens {
    val screenPadding = 16.dp
    val sectionSpacing = 12.dp
    val cardRadius = 22.dp
    val chipRadius = 14.dp
    val touchTarget = 48.dp
    val iconDefault = 24.dp
    val fabSpacing = 12.dp
    val searchBarRadius = 28.dp

    /** Unified AR / map navigation HUD spacing. */
    val hudScreenMargin = 16.dp
    val hudGap = 12.dp
    val hudCardRadius = 18.dp
    val hudInnerPadding = 14.dp
    val hudCompassSize = 92.dp
    val hudRadarSize = 118.dp
}
