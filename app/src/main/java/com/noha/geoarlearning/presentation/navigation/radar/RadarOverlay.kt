package com.noha.geoarlearning.presentation.navigation.radar

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.noha.geoarlearning.ui.theme.BrandAmber
import com.noha.geoarlearning.ui.theme.BrandTeal
import com.noha.geoarlearning.ui.theme.HudGlassBottom
import com.noha.geoarlearning.ui.theme.HudOnGlass
import com.noha.geoarlearning.ui.theme.HudOnGlassMuted
import com.noha.geoarlearning.ui.theme.RadarCafe
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Production-style circular radar overlay.
 *
 * Observes [markers] from the shared AR ViewModel — does not recompute GPS.
 * Top of the circle = camera forward; dots rotate with heading via relative bearings.
 */
@Composable
fun RadarOverlay(
    markers: List<RadarMarker>,
    radiusMeters: Double,
    modifier: Modifier = Modifier,
    size: Dp = 118.dp
) {
    val infinite = rememberInfiniteTransition(label = "radar")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(6.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(HudGlassBottom.copy(alpha = 0.72f), HudGlassBottom.copy(alpha = 0.88f))
                )
            )
            .border(1.dp, HudOnGlass.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val maxR = min(cx, cy) - 2f
            val center = Offset(cx, cy)

            // Soft glass fill
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(BrandTeal.copy(alpha = 0.20f), HudGlassBottom.copy(alpha = 0.07f)),
                    center = center,
                    radius = maxR
                ),
                radius = maxR,
                center = center
            )

            // Concentric rings (distance bands)
            val ringPaint = HudOnGlass.copy(alpha = 0.40f)
            for (i in 1..3) {
                drawCircle(
                    color = ringPaint,
                    radius = maxR * (i / 3f),
                    center = center,
                    style = Stroke(width = 1.2f)
                )
            }

            // Crosshair
            drawLine(ringPaint, Offset(cx, cy - maxR), Offset(cx, cy + maxR), strokeWidth = 1f)
            drawLine(ringPaint, Offset(cx - maxR, cy), Offset(cx + maxR, cy), strokeWidth = 1f)

            // Forward wedge (FOV hint)
            val fovHalf = 35f
            drawArc(
                color = BrandAmber.copy(alpha = 0.20f),
                startAngle = -90f - fovHalf,
                sweepAngle = fovHalf * 2f,
                useCenter = true,
                topLeft = Offset(cx - maxR, cy - maxR),
                size = androidx.compose.ui.geometry.Size(maxR * 2f, maxR * 2f)
            )

            // Animated sweep (wider soft cone)
            rotate(degrees = sweepAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            BrandTeal.copy(alpha = 0f),
                            BrandTeal.copy(alpha = 0.33f),
                            BrandTeal.copy(alpha = 0f)
                        ),
                        center = center
                    ),
                    startAngle = -110f,
                    sweepAngle = 40f,
                    useCenter = true,
                    topLeft = Offset(cx - maxR, cy - maxR),
                    size = androidx.compose.ui.geometry.Size(maxR * 2f, maxR * 2f)
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(HudOnGlass.copy(alpha = 0f), BrandTeal.copy(alpha = 0.80f))
                    ),
                    start = center,
                    end = Offset(cx, cy - maxR),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }

            // User center
            drawCircle(color = RadarCafe, radius = 5.5f, center = center)
            drawCircle(color = HudOnGlass, radius = 2.2f, center = center)

            val safeRadius = radiusMeters.coerceAtLeast(1.0)
            markers.forEach { marker ->
                val t = (marker.distanceMeters / safeRadius).coerceIn(0.0, 1.0).toFloat()
                val r = maxR * t
                // relativeBearing: 0 = forward (up on radar), positive = right
                val radians = Math.toRadians(marker.relativeBearingDegrees)
                val x = cx + (r * sin(radians)).toFloat()
                val y = cy - (r * cos(radians)).toFloat()
                val color = RadarMarker.colorFor(marker)
                val baseRadius = when {
                    marker.isDestination -> 8.2f
                    marker.isSelected -> 7.5f
                    else -> 4.8f
                }
                val drawRadius = if (marker.isSelected || marker.isDestination) {
                    baseRadius * pulse
                } else {
                    baseRadius
                }

                if (marker.isSelected || marker.isDestination) {
                    drawCircle(
                        color = color.copy(alpha = 0.28f * pulse),
                        radius = drawRadius * 2.4f,
                        center = Offset(x, y)
                    )
                }
                drawCircle(color = color.copy(alpha = 0.35f), radius = drawRadius + 2.5f, center = Offset(x, y))
                drawCircle(color = color, radius = drawRadius, center = Offset(x, y))
                drawCircle(color = HudOnGlass.copy(alpha = 0.85f), radius = 1.6f, center = Offset(x, y))
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${radiusMeters.toInt()} m",
                color = HudOnGlassMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
