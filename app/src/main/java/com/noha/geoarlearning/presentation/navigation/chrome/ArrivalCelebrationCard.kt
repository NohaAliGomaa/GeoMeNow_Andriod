package com.noha.geoarlearning.presentation.navigation.chrome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.res.stringResource
import com.noha.geoarlearning.R
import com.noha.geoarlearning.ui.theme.BrandTeal
import com.noha.geoarlearning.ui.theme.HudOnGlass
import com.noha.geoarlearning.ui.theme.HudOnGlassMuted
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Premium arrival card shown when navigation completes.
 */
@Composable
fun ArrivalCelebrationCard(
    destinationName: String,
    visible: Boolean,
    onFinish: () -> Unit,
    onViewProperty: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            initialOffsetY = { it / 3 },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ) + scaleIn(
            initialScale = 0.94f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ),
        modifier = modifier
    ) {
        val shape = RoundedCornerShape(24.dp)
        val arrivedDescription = stringResource(R.string.nav_arrived_content_description, destinationName)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, shape, clip = false)
                .clip(shape)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xF01B3A2F), Color(0xE6101828))
                    )
                )
                .border(1.dp, BrandTeal.copy(alpha = 0.4f), shape)
                .padding(22.dp)
                .semantics {
                    contentDescription = arrivedDescription
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "🎉", style = MaterialTheme.typography.displaySmall)
            Text(
                text = stringResource(R.string.nav_you_arrived),
                color = HudOnGlass,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = destinationName,
                color = BrandTeal,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.nav_arrival_body),
                color = HudOnGlassMuted,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (onViewProperty != null) {
                    OutlinedButton(
                        onClick = onViewProperty,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.nav_view), color = HudOnGlass, maxLines = 1)
                    }
                }
                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.nav_finish), maxLines = 1)
                }
            }
        }
    }
}
