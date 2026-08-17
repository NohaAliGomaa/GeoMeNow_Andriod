package com.noha.geoarlearning.presentation.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.model.CompassGuidance
import com.noha.geoarlearning.presentation.navigation.chrome.hudGlass
import com.noha.geoarlearning.ui.theme.AppDimens
import com.noha.geoarlearning.ui.theme.BrandBlue
import com.noha.geoarlearning.ui.theme.HudOnGlass
import com.noha.geoarlearning.ui.theme.HudOnGlassMuted
import kotlin.math.abs

/**
 * Primary turn-instruction card for the AR navigation HUD.
 */
@Composable
fun NavigationInstructionBanner(
    guidance: CompassGuidance?,
    distanceRemainingMeters: Double?,
    hasArrived: Boolean,
    modifier: Modifier = Modifier
) {
    val instruction = when {
        hasArrived -> stringResource(R.string.nav_arrived)
        guidance != null -> localizedTurnInstruction(guidance.relativeBearingDegrees)
        else -> stringResource(R.string.nav_go_straight)
    }
    val icon = turnIcon(guidance?.relativeBearingDegrees, hasArrived)
    val distanceLabel = when {
        hasArrived -> stringResource(R.string.nav_at_destination)
        distanceRemainingMeters != null && distanceRemainingMeters.isFinite() ->
            stringResource(R.string.nav_ahead, distanceRemainingMeters.toInt().coerceAtLeast(0))
        else -> null
    }

    AnimatedContent(
        targetState = Triple(icon, instruction, distanceLabel),
        transitionSpec = {
            (fadeIn() + slideInVertically { it / 4 }) togetherWith
                (fadeOut() + slideOutVertically { -it / 4 })
        },
        label = "navBanner",
        modifier = modifier
    ) { (glyph, title, subtitle) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hudGlass(elevation = 10.dp)
                .padding(
                    horizontal = AppDimens.hudInnerPadding,
                    vertical = 14.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = glyph,
                color = HudOnGlass,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(end = 2.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title.removePrefix("↑ ").removePrefix("← ").removePrefix("→ ")
                        .removePrefix("↺ ").trim()
                        .ifBlank { title },
                    color = HudOnGlass,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        color = HudOnGlassMuted,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun localizedTurnInstruction(relativeBearingDegrees: Double): String {
    val abs = abs(relativeBearingDegrees)
    return when {
        abs <= 20.0 -> stringResource(R.string.nav_go_straight)
        abs >= 150.0 -> stringResource(R.string.nav_turn_around)
        relativeBearingDegrees < 0.0 -> stringResource(R.string.nav_turn_left)
        else -> stringResource(R.string.nav_turn_right)
    }
}

private fun turnIcon(relativeBearingDegrees: Double?, hasArrived: Boolean): String {
    if (hasArrived) return "✓"
    val relative = relativeBearingDegrees ?: return "↑"
    val abs = abs(relative)
    return when {
        abs >= 150.0 -> "↺"
        abs <= 20.0 -> "↑"
        relative < 0.0 -> "←"
        else -> "→"
    }
}

/**
 * Large edge cue when the destination is outside the camera FOV.
 * Keeps guidance visible even when the 3D arrow is behind the camera.
 * Instruction wording uses the same thresholds as [NavigationInstructionBanner].
 */
@Composable
fun DestinationEdgeIndicator(
    guidance: CompassGuidance?,
    halfFovDegrees: Double,
    modifier: Modifier = Modifier
) {
    if (guidance == null) return
    val relative = guidance.relativeBearingDegrees
    // Only cue when destination is outside the camera FOV — never a "go straight"
    // banner that can disagree with the on-screen arrow / main instruction card.
    if (abs(relative) <= halfFovDegrees) return

    Box(modifier = modifier) {
        val instruction = localizedTurnInstruction(relative)
        val icon = turnIcon(relative, hasArrived = false)
        val alignment = when {
            abs(relative) >= 150.0 -> Alignment.TopCenter
            relative < 0.0 -> Alignment.CenterStart
            else -> Alignment.CenterEnd
        }
        Text(
            text = "$icon $instruction",
            color = HudOnGlass,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .align(alignment)
                .padding(horizontal = AppDimens.hudScreenMargin, vertical = 28.dp)
                .background(BrandBlue.copy(alpha = 0.88f), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

/** True when destination bearing is inside the configured half-FOV. */
fun CompassGuidance.isDestinationInFov(halfFovDegrees: Double): Boolean =
    abs(relativeBearingDegrees) <= halfFovDegrees
