package com.noha.geoarlearning.presentation.navigation.chrome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import com.noha.geoarlearning.R
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noha.geoarlearning.ui.theme.AppDimens
import com.noha.geoarlearning.ui.theme.BrandTeal
import com.noha.geoarlearning.ui.theme.HudOnGlass
import com.noha.geoarlearning.ui.theme.HudOnGlassMuted
import java.util.Locale

/**
 * Compact GPS status chip for the AR HUD. Tap toggles developer details.
 */
@Composable
fun GpsStatusCard(
    destinationName: String?,
    remainingDistanceMeters: Double?,
    accuracyMeters: Double?,
    speedMetersPerSecond: Double,
    headingDegrees: Double,
    showDeveloperMode: Boolean,
    onToggleDeveloperMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val quality = gpsQualityLabel(accuracyMeters)
    val gpsDescription = stringResource(R.string.gps_status_content_description, quality)

    Column(
        modifier = modifier
            .widthIn(max = 168.dp)
            .hudGlass(elevation = 6.dp)
            .clickable(onClick = onToggleDeveloperMode)
            .padding(
                horizontal = AppDimens.hudInnerPadding,
                vertical = 10.dp
            )
            .semantics {
                contentDescription = gpsDescription
            },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        StatusMetric(label = stringResource(R.string.gps), value = quality)
        accuracyMeters?.let {
            StatusMetric(
                label = stringResource(R.string.gps_signal),
                value = stringResource(R.string.gps_accuracy_m, "%.0f".format(Locale.US, it))
            )
        }
        StatusMetric(
            label = stringResource(R.string.nav_speed),
            value = stringResource(
                R.string.nav_speed_mps,
                String.format(Locale.US, "%.1f", speedMetersPerSecond.coerceAtLeast(0.0))
            )
        )

        AnimatedVisibility(
            visible = showDeveloperMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.gps_developer),
                    color = BrandTeal,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
                StatusMetric(
                    titleCompact = true,
                    label = stringResource(R.string.gps_heading),
                    value = if (headingDegrees.isFinite()) {
                        "${"%.0f".format(Locale.US, headingDegrees)}°"
                    } else {
                        "—"
                    }
                )
                destinationName?.let {
                    Text(
                        text = it,
                        color = HudOnGlassMuted,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                remainingDistanceMeters?.let {
                    StatusMetric(
                        titleCompact = true,
                        label = stringResource(R.string.gps_dest),
                        value = formatDistance(it)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusMetric(
    label: String,
    value: String,
    titleCompact: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label.uppercase(Locale.getDefault()),
            color = HudOnGlassMuted.copy(alpha = 0.7f),
            style = if (titleCompact) {
                MaterialTheme.typography.labelSmall
            } else {
                MaterialTheme.typography.labelSmall
            },
            fontWeight = FontWeight.Medium,
            modifier = Modifier.widthIn(min = 44.dp)
        )
        Text(
            text = value,
            color = HudOnGlass,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun gpsQualityLabel(accuracyMeters: Double?): String = when {
    accuracyMeters == null -> stringResource(R.string.gps_searching)
    accuracyMeters <= 5.0 -> stringResource(R.string.gps_excellent)
    accuracyMeters <= 12.0 -> stringResource(R.string.gps_good)
    accuracyMeters <= 25.0 -> stringResource(R.string.gps_fair)
    else -> stringResource(R.string.gps_weak)
}
