package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.designsystem.theme.colors

/**
 * Filter chip — unselected white / selected teal (Figma `Filter Chip.png`).
 */
@Composable
fun GeoFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    showCheckWhenSelected: Boolean = true,
    enabled: Boolean = true
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        label = {
            Text(
                text = label,
                style = GeoMeNowType.Label
            )
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        trailingIcon = if (selected && showCheckWhenSelected) {
            {
                Icon(
                    imageVector = Icons.Outlined.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        } else null,
        shape = GeoMeNowShapes.Pill,
        border = BorderStroke(
            1.dp,
            if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.OutlineSubtle
        ),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = GeoMeNowColors.White,
            labelColor = GeoMeNowColors.Neutral600,
            iconColor = GeoMeNowColors.Neutral600,
            selectedContainerColor = GeoMeNowColors.Teal500,
            selectedLabelColor = GeoMeNowColors.White,
            selectedLeadingIconColor = GeoMeNowColors.White,
            selectedTrailingIconColor = GeoMeNowColors.White
        )
    )
}

/**
 * Status / badge chip — tinted semantic surfaces (Figma `Status Chip.png`).
 * Used for AR Ready, Verified, New, AI Match, Notified, etc.
 */
@Composable
fun GeoStatusChip(
    label: String,
    modifier: Modifier = Modifier,
    tone: GeoChipTone = GeoChipTone.Teal,
    leadingIcon: ImageVector? = null
) {
    val toneColors = tone.colors()
    SuggestionChip(
        onClick = {},
        enabled = false,
        modifier = modifier,
        label = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = toneColors.content,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = label,
                    style = GeoMeNowType.Label,
                    color = toneColors.content
                )
            }
        },
        shape = GeoMeNowShapes.Pill,
        border = if (toneColors.border != androidx.compose.ui.graphics.Color.Transparent) {
            BorderStroke(1.dp, toneColors.border)
        } else {
            BorderStroke(0.dp, androidx.compose.ui.graphics.Color.Transparent)
        },
        colors = SuggestionChipDefaults.suggestionChipColors(
            containerColor = toneColors.container,
            labelColor = toneColors.content,
            disabledContainerColor = toneColors.container,
            disabledLabelColor = toneColors.content
        )
    )
}
