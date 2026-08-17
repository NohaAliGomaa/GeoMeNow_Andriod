package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing

enum class GeoIconButtonVariant {
    /** Teal fill, white icon. */
    Primary,
    /** White fill, teal icon. */
    Inverse,
    /** Light grey fill, grey icon. */
    Neutral,
    /** White fill on imagery (favorite / share). */
    OnMedia
}

enum class GeoIconButtonSize {
    Large,
    Medium,
    Small
}

private fun GeoIconButtonSize.container(): Dp = when (this) {
    GeoIconButtonSize.Large -> GeoMeNowSpacing.IconButtonLarge
    GeoIconButtonSize.Medium -> GeoMeNowSpacing.IconButtonMedium
    GeoIconButtonSize.Small -> GeoMeNowSpacing.IconButtonSmall
}

private fun GeoIconButtonSize.icon(): Dp = when (this) {
    GeoIconButtonSize.Large -> 24.dp
    GeoIconButtonSize.Medium -> 20.dp
    GeoIconButtonSize.Small -> 16.dp
}

/**
 * Squircle icon button from Figma `Icon Button.png`.
 */
@Composable
fun GeoIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: GeoIconButtonVariant = GeoIconButtonVariant.Neutral,
    size: GeoIconButtonSize = GeoIconButtonSize.Medium,
    enabled: Boolean = true
) {
    val (container, content) = when (variant) {
        GeoIconButtonVariant.Primary -> GeoMeNowColors.Teal500 to GeoMeNowColors.White
        GeoIconButtonVariant.Inverse -> GeoMeNowColors.White to GeoMeNowColors.Teal500
        GeoIconButtonVariant.Neutral -> GeoMeNowColors.Neutral200 to GeoMeNowColors.Neutral700
        GeoIconButtonVariant.OnMedia -> GeoMeNowColors.White to GeoMeNowColors.Teal500
    }
    val boxSize = size.container()
    Box(
        modifier = modifier
            .size(boxSize.coerceAtLeast(GeoMeNowSpacing.TouchTarget))
            .clip(GeoMeNowShapes.IconButton)
            .background(if (enabled) container else GeoMeNowColors.Neutral300)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                indication = ripple(bounded = true),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(boxSize)
                .clip(GeoMeNowShapes.IconButton)
                .background(if (enabled) container else GeoMeNowColors.Neutral300),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) content else GeoMeNowColors.Neutral500,
                modifier = Modifier.size(size.icon())
            )
        }
    }
}

/** Convenience back control used across auth / flows. */
@Composable
fun GeoBackIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: GeoIconButtonVariant = GeoIconButtonVariant.Neutral,
    size: GeoIconButtonSize = GeoIconButtonSize.Medium
) {
    GeoIconButton(
        icon = GeoIcons.Back,
        contentDescription = "Back",
        onClick = onClick,
        modifier = modifier,
        variant = variant,
        size = size
    )
}
