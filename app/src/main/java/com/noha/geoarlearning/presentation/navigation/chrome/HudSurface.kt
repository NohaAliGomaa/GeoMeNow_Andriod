package com.noha.geoarlearning.presentation.navigation.chrome

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noha.geoarlearning.ui.theme.AppDimens
import com.noha.geoarlearning.ui.theme.HudBorder
import com.noha.geoarlearning.ui.theme.HudGlassBottom
import com.noha.geoarlearning.ui.theme.HudGlassTop

/**
 * Shared glass surface for AR / map navigation HUD panels.
 * Keeps corner radius, elevation, and translucency consistent.
 */
fun Modifier.hudGlass(
    elevation: Dp = 8.dp,
    cornerRadius: Dp = AppDimens.hudCardRadius
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.28f),
            spotColor = Color.Black.copy(alpha = 0.22f)
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(HudGlassTop, HudGlassBottom)
            )
        )
        .border(1.dp, HudBorder, shape)
}
