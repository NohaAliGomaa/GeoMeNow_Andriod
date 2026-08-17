package com.noha.geoarlearning.presentation.navigation.chrome

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.noha.geoarlearning.R
import com.noha.geoarlearning.ui.theme.AppDimens
import com.noha.geoarlearning.ui.theme.HudOnGlass
import com.noha.geoarlearning.ui.theme.HudOnGlassMuted
import com.noha.geoarlearning.ui.theme.HudWarning
import java.util.Locale

/**
 * Compact destination / metrics card for map + AR navigation HUD.
 */
@Composable
fun NavigationGlassHud(
    destinationName: String,
    remainingDistanceMeters: Double,
    walkMinutes: Int,
    speedMetersPerSecond: Double,
    streetOrRouteLabel: String,
    isRecalculating: Boolean = false,
    imageUrl: String? = null,
    @DrawableRes imageResId: Int? = null,
    modifier: Modifier = Modifier
) {
    val etaLabel = formatEta(walkMinutes)
    val distanceLabel = formatDistance(remainingDistanceMeters)
    val speedLabel = stringResource(
        R.string.nav_speed_mps,
        String.format(Locale.US, "%.1f", speedMetersPerSecond.coerceAtLeast(0.0))
    )
    val hudDescription = stringResource(
        R.string.nav_hud_content_description,
        destinationName,
        distanceLabel,
        etaLabel
    )
    val fallbackRes = imageResId ?: R.drawable.ic_property_placeholder

    Column(
        modifier = modifier
            .fillMaxWidth()
            .hudGlass(elevation = 8.dp)
            .padding(
                horizontal = AppDimens.hudInnerPadding,
                vertical = 12.dp
            )
            .semantics {
                contentDescription = hudDescription
            },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PropertyHudThumbnail(imageUrl = imageUrl, fallbackRes = fallbackRes)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = destinationName,
                    color = HudOnGlass,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = streetOrRouteLabel,
                    color = HudOnGlassMuted,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        AnimatedContent(
            targetState = Triple(distanceLabel, etaLabel, speedLabel),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "hudMetrics"
        ) { (distance, eta, speed) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HudMetric(label = stringResource(R.string.nav_distance), value = distance)
                HudMetric(label = stringResource(R.string.nav_eta), value = eta)
                HudMetric(label = stringResource(R.string.nav_walk), value = stringResource(R.string.nav_walk_minutes, walkMinutes))
                HudMetric(label = stringResource(R.string.nav_speed), value = speed)
            }
        }

        if (isRecalculating) {
            Text(
                text = stringResource(R.string.nav_recalculating),
                color = HudWarning,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun PropertyHudThumbnail(
    imageUrl: String?,
    @DrawableRes fallbackRes: Int
) {
    val shape = RoundedCornerShape(10.dp)
    if (!imageUrl.isNullOrBlank()) {
        AsyncImage(
            model = imageUrl,
            contentDescription = null,
            modifier = Modifier
                .size(56.dp)
                .clip(shape),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(fallbackRes),
            error = painterResource(fallbackRes)
        )
    } else {
        Image(
            painter = painterResource(fallbackRes),
            contentDescription = null,
            modifier = Modifier
                .size(56.dp)
                .clip(shape)
                .background(Color(0xFF123447)),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun HudMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label.uppercase(Locale.getDefault()),
            color = HudOnGlassMuted.copy(alpha = 0.65f),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = HudOnGlass,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun formatDistance(meters: Double): String =
    if (meters >= 1000) {
        stringResource(
            R.string.nav_distance_km,
            String.format(Locale.US, "%.1f", meters / 1000.0)
        )
    } else {
        stringResource(R.string.nav_distance_m, meters.toInt().coerceAtLeast(0))
    }

fun formatEta(walkMinutes: Int): String {
    val safe = walkMinutes.coerceAtLeast(1)
    val now = java.util.Calendar.getInstance()
    now.add(java.util.Calendar.MINUTE, safe)
    val hour = now.get(java.util.Calendar.HOUR_OF_DAY)
    val minute = now.get(java.util.Calendar.MINUTE)
    return String.format(Locale.US, "%02d:%02d", hour, minute)
}
