package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowElevation
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType

/**
 * Elevated surface card — property / content containers (Radius L / XL).
 */
@Composable
fun GeoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = GeoMeNowColors.White,
    contentPadding: PaddingValues = PaddingValues(GeoMeNowSpacing.CardPadding),
    elevation: androidx.compose.ui.unit.Dp = GeoMeNowElevation.Level1,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CardDefaults.cardColors(containerColor = containerColor)
    val elevationState = CardDefaults.cardElevation(defaultElevation = elevation)
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = GeoMeNowShapes.PropertyCard,
            colors = colors,
            elevation = elevationState,
            content = {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        )
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = GeoMeNowShapes.PropertyCard,
            colors = colors,
            elevation = elevationState,
            content = {
                Column(modifier = Modifier.padding(contentPadding), content = content)
            }
        )
    }
}

/**
 * Inner info panel — amenities / specs grid (Radius M, tinted surface).
 */
@Composable
fun GeoSurfaceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = GeoMeNowColors.Neutral100,
    contentPadding: PaddingValues = PaddingValues(GeoMeNowSpacing.Sp4),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Medium,
        color = containerColor,
        shadowElevation = GeoMeNowElevation.Level0
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * AI Match / AI Deep Dive card — purple semantic surface.
 */
@Composable
fun GeoAiCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(GeoMeNowSpacing.Sp4),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, GeoMeNowColors.AiBorder, GeoMeNowShapes.Medium),
        shape = GeoMeNowShapes.Medium,
        color = GeoMeNowColors.AiSurface
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Selectable tile from Figma `Selectable card.png` (Walk / duration / viewing type).
 */
@Composable
fun GeoSelectableCard(
    label: String,
    subtitle: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val border = if (selected) {
        BorderStroke(1.5.dp, GeoMeNowColors.Teal500)
    } else {
        BorderStroke(1.dp, GeoMeNowColors.OutlineSubtle)
    }
    val container = if (selected) GeoMeNowColors.Teal50 else GeoMeNowColors.White
    val iconBg = if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral100
    val iconTint = if (selected) GeoMeNowColors.White else GeoMeNowColors.Neutral600

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = GeoMeNowShapes.Large,
        color = container,
        border = border,
        shadowElevation = GeoMeNowElevation.Level0
    ) {
        Column(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp4),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(GeoMeNowShapes.Small)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(text = label, style = GeoMeNowType.HeadingS, color = GeoMeNowColors.Neutral900)
            if (subtitle != null) {
                Text(text = subtitle, style = GeoMeNowType.Caption, color = GeoMeNowColors.Neutral600)
            }
        }
    }
}

/**
 * Empty-state shell (illustration slot + title + body + actions).
 */
@Composable
fun GeoEmptyStateCard(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    illustration: (@Composable () -> Unit)? = null,
    actions: (@Composable ColumnScope.() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(GeoMeNowSpacing.Sp6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
    ) {
        illustration?.invoke()
        Text(text = title, style = GeoMeNowType.HeadingM, color = GeoMeNowColors.Neutral900)
        Text(text = body, style = GeoMeNowType.Body, color = GeoMeNowColors.Neutral600)
        if (actions != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = GeoMeNowSpacing.Sp2),
                verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
                content = actions
            )
        }
    }
}
