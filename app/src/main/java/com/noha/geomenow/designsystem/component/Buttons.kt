package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType

enum class GeoButtonSize {
    Large,
    Medium,
    Small
}

private fun GeoButtonSize.height(): Dp = when (this) {
    GeoButtonSize.Large -> GeoMeNowSpacing.ButtonHeight
    GeoButtonSize.Medium -> 48.dp
    GeoButtonSize.Small -> GeoMeNowSpacing.ButtonHeightSmall
}

@Composable
fun GeoButtonContent(
    text: String,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    contentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(GeoMeNowSpacing.IconTextGap))
        }
        Text(
            text = text,
            style = GeoMeNowType.Button,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        if (trailingIcon != null) {
            Spacer(Modifier.width(GeoMeNowSpacing.IconTextGap))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Filled primary CTA — teal pill (Figma Button.png). */
@Composable
fun GeoPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: GeoButtonSize = GeoButtonSize.Large,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    fillMaxWidth: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(size.height()),
        shape = GeoMeNowShapes.Pill,
        contentPadding = PaddingValues(horizontal = GeoMeNowSpacing.Sp6),
        colors = ButtonDefaults.buttonColors(
            containerColor = GeoMeNowColors.Teal500,
            contentColor = GeoMeNowColors.White,
            disabledContainerColor = GeoMeNowColors.Neutral300,
            disabledContentColor = GeoMeNowColors.Neutral500
        )
    ) {
        GeoButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            contentColor = if (enabled) GeoMeNowColors.White else GeoMeNowColors.Neutral500
        )
    }
}

/** Filled inverse — white surface, teal content. */
@Composable
fun GeoInverseButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: GeoButtonSize = GeoButtonSize.Large,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    fillMaxWidth: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(size.height()),
        shape = GeoMeNowShapes.Pill,
        contentPadding = PaddingValues(horizontal = GeoMeNowSpacing.Sp6),
        colors = ButtonDefaults.buttonColors(
            containerColor = GeoMeNowColors.White,
            contentColor = GeoMeNowColors.Teal500,
            disabledContainerColor = GeoMeNowColors.Neutral200,
            disabledContentColor = GeoMeNowColors.Neutral500
        )
    ) {
        GeoButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            contentColor = if (enabled) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral500
        )
    }
}

/** Outlined secondary — Navigate / Create Account. */
@Composable
fun GeoSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: GeoButtonSize = GeoButtonSize.Large,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    fillMaxWidth: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .height(size.height()),
        shape = GeoMeNowShapes.Pill,
        border = BorderStroke(1.dp, if (enabled) GeoMeNowColors.Outline else GeoMeNowColors.Neutral300),
        contentPadding = PaddingValues(horizontal = GeoMeNowSpacing.Sp6),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GeoMeNowColors.White,
            contentColor = GeoMeNowColors.Teal500,
            disabledContentColor = GeoMeNowColors.Neutral500
        )
    ) {
        GeoButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            contentColor = if (enabled) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral500
        )
    }
}

/** Ghost / text button — Forgot Password, View in Messages. */
@Composable
fun GeoGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    TextButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(GeoMeNowSpacing.TouchTarget),
        shape = GeoMeNowShapes.Pill,
        contentPadding = PaddingValues(horizontal = GeoMeNowSpacing.Sp2)
    ) {
        GeoButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            contentColor = if (enabled) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral500
        )
    }
}

/** Social / SSO outlined button (Apple / Google). */
@Composable
fun GeoSocialButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(GeoMeNowSpacing.ButtonHeight),
        shape = GeoMeNowShapes.Pill,
        border = BorderStroke(1.dp, GeoMeNowColors.OutlineSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = GeoMeNowColors.White,
            contentColor = GeoMeNowColors.Neutral900
        )
    ) {
        GeoButtonContent(
            text = text,
            leadingIcon = leadingIcon,
            contentColor = GeoMeNowColors.Neutral900
        )
    }
}
