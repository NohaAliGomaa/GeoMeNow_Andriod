package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowElevation
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType

/**
 * Centered confirmation / success dialog shell
 * (Figma `Viewing Confirmation window.png`).
 */
@Composable
fun GeoDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = GeoMeNowSpacing.Sp5),
            shape = GeoMeNowShapes.Dialog,
            color = GeoMeNowColors.White,
            shadowElevation = GeoMeNowElevation.Level4,
            content = {
                Column(
                    modifier = Modifier.padding(GeoMeNowSpacing.Sp6),
                    content = content
                )
            }
        )
    }
}

/**
 * Opinionated success / confirmation dialog with icon, title, body, and actions.
 */
@Composable
fun GeoConfirmDialog(
    title: String,
    body: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconTint: Color = GeoMeNowColors.Teal500,
    iconContainerColor: Color = GeoMeNowColors.Teal50,
    primaryAction: (@Composable () -> Unit)? = null,
    secondaryAction: (@Composable () -> Unit)? = null,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    GeoDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            if (icon != null) {
                Surface(
                    shape = GeoMeNowShapes.Circle,
                    color = iconContainerColor,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier
                            .padding(GeoMeNowSpacing.Sp4)
                            .size(32.dp)
                    )
                }
            }
            Text(text = title, style = GeoMeNowType.HeadingL, color = GeoMeNowColors.Neutral900)
            if (body.isNotBlank()) {
                Text(text = body, style = GeoMeNowType.Body, color = GeoMeNowColors.Neutral600)
            }
            extraContent?.invoke(this)
            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp2))
            primaryAction?.invoke()
            secondaryAction?.invoke()
        }
    }
}

/**
 * Lightweight Material alert styled with GeoMeNow tokens.
 */
@Composable
fun GeoAlertDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = GeoMeNowShapes.Dialog,
        containerColor = GeoMeNowColors.White,
        title = {
            Text(text = title, style = GeoMeNowType.HeadingM, color = GeoMeNowColors.Neutral900)
        },
        text = {
            Text(text = body, style = GeoMeNowType.Body, color = GeoMeNowColors.Neutral600)
        },
        confirmButton = {
            GeoPrimaryButton(
                text = confirmLabel,
                onClick = onConfirm,
                size = GeoButtonSize.Medium
            )
        },
        dismissButton = if (dismissLabel != null && onDismiss != null) {
            {
                GeoGhostButton(text = dismissLabel, onClick = onDismiss)
            }
        } else null
    )
}
