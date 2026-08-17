package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.noha.geomenow.designsystem.theme.GeoMeNowColors

/**
 * Progress bar from Figma `Progress Bar` — onboarding / permissions / schedule steps.
 */
@Composable
fun GeoProgressBar(
    progress: Float,
    modifier: Modifier = Modifier
) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp),
        color = GeoMeNowColors.Teal500,
        trackColor = GeoMeNowColors.Neutral200,
        strokeCap = StrokeCap.Round
    )
}
