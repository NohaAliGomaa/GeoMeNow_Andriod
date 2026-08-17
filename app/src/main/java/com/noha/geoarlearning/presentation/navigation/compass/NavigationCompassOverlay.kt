package com.noha.geoarlearning.presentation.navigation.compass

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noha.geoarlearning.domain.model.CompassGuidance
import com.noha.geoarlearning.ui.theme.AppDimens
import com.noha.geoarlearning.ui.theme.BrandTeal
import com.noha.geoarlearning.ui.theme.CompassNorth
import com.noha.geoarlearning.ui.theme.HudGlassBottom
import com.noha.geoarlearning.ui.theme.HudGlassTop
import com.noha.geoarlearning.ui.theme.HudOnGlass
import com.noha.geoarlearning.ui.theme.HudOnGlassMuted
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Compact circular navigation compass with full cardinal + intercardinal labels.
 * Rose rotates with heading; destination needle uses relative bearing.
 */
@Composable
fun NavigationCompassOverlay(
    guidance: CompassGuidance?,
    modifier: Modifier = Modifier
) {
    if (guidance == null) return

    val animatedHeading by animateFloatAsState(
        targetValue = guidance.headingDegrees.toFloat(),
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "compassHeading"
    )
    val animatedRelative by animateFloatAsState(
        targetValue = guidance.relativeBearingDegrees.toFloat(),
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "compassRelative"
    )

    Box(
        modifier = modifier
            .shadow(8.dp, CircleShape, clip = false)
            .size(AppDimens.hudCompassSize)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(HudGlassTop, HudGlassBottom)
                )
            )
            .border(1.dp, HudOnGlass.copy(alpha = 0.14f), CircleShape)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(-animatedHeading),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)

                drawCircle(
                    color = HudOnGlass.copy(alpha = 0.14f),
                    radius = radius * 0.98f,
                    style = Stroke(width = 1.8f)
                )
                drawCircle(
                    color = HudOnGlass.copy(alpha = 0.06f),
                    radius = radius * 0.58f,
                    style = Stroke(width = 1.0f)
                )

                for (i in 0 until 8) {
                    val angleDeg = i * 45.0
                    val rad = Math.toRadians(angleDeg - 90.0)
                    val isCardinal = i % 2 == 0
                    val outer = radius * 0.90f
                    val inner = radius * if (isCardinal) 0.76f else 0.82f
                    val start = Offset(
                        center.x + (cos(rad) * inner).toFloat(),
                        center.y + (sin(rad) * inner).toFloat()
                    )
                    val end = Offset(
                        center.x + (cos(rad) * outer).toFloat(),
                        center.y + (sin(rad) * outer).toFloat()
                    )
                    drawLine(
                        color = if (isCardinal) {
                            HudOnGlass.copy(alpha = 0.7f)
                        } else {
                            HudOnGlassMuted.copy(alpha = 0.5f)
                        },
                        start = start,
                        end = end,
                        strokeWidth = if (isCardinal) 2.0f else 1.2f,
                        cap = StrokeCap.Round
                    )
                }

                drawLine(
                    color = CompassNorth,
                    start = Offset(center.x, center.y - radius * 0.10f),
                    end = Offset(center.x, center.y - radius * 0.66f),
                    strokeWidth = 3.2f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = CompassNorth,
                    radius = 2.8f,
                    center = Offset(center.x, center.y - radius * 0.66f)
                )
            }

            CARDINAL_LABELS.forEach { label ->
                CompassDirectionLabel(
                    text = label.text,
                    bearingDegrees = label.bearingDegrees,
                    isNorth = label.isNorth,
                    isCardinal = label.isCardinal
                )
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = HudOnGlass.copy(alpha = 0.92f),
                radius = 3.4f,
                center = center
            )
            drawCircle(
                color = BrandTeal.copy(alpha = 0.35f),
                radius = 6.2f,
                center = center,
                style = Stroke(width = 1.6f)
            )

            val angleRad = Math.toRadians(animatedRelative.toDouble() - 90.0)
            val tip = Offset(
                x = center.x + (cos(angleRad) * radius * 0.64).toFloat(),
                y = center.y + (sin(angleRad) * radius * 0.64).toFloat()
            )
            drawLine(
                color = BrandTeal,
                start = center,
                end = tip,
                strokeWidth = 3.8f,
                cap = StrokeCap.Round
            )
            drawCircle(color = BrandTeal, radius = 3.4f, center = tip)
        }
    }
}

@Composable
private fun BoxScope.CompassDirectionLabel(
    text: String,
    bearingDegrees: Float,
    isNorth: Boolean,
    isCardinal: Boolean
) {
    val density = LocalDensity.current
    val radiusPx = with(density) { 26.dp.toPx() }
    val rad = Math.toRadians(bearingDegrees.toDouble() - 90.0)
    val ox = (cos(rad) * radiusPx).roundToInt()
    val oy = (sin(rad) * radiusPx).roundToInt()

    val color = when {
        isNorth -> CompassNorth
        isCardinal -> HudOnGlass
        else -> HudOnGlassMuted
    }

    Text(
        text = text,
        color = color,
        fontSize = if (isCardinal) 9.sp else 7.sp,
        fontWeight = if (isNorth || isCardinal) FontWeight.Bold else FontWeight.Medium,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .align(Alignment.Center)
            .offset { IntOffset(ox, oy) }
    )
}

private data class CompassLabel(
    val text: String,
    val bearingDegrees: Float,
    val isNorth: Boolean = false,
    val isCardinal: Boolean = false
)

private val CARDINAL_LABELS = listOf(
    CompassLabel("N", 0f, isNorth = true, isCardinal = true),
    CompassLabel("NE", 45f),
    CompassLabel("E", 90f, isCardinal = true),
    CompassLabel("SE", 135f),
    CompassLabel("S", 180f, isCardinal = true),
    CompassLabel("SW", 225f),
    CompassLabel("W", 270f, isCardinal = true),
    CompassLabel("NW", 315f)
)
