package com.mayak.radar.ui.components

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mayak.radar.model.RadarSignal
import com.mayak.radar.model.SignalCategory
import com.mayak.radar.ui.theme.LocalMayakColors
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadarView(
    signals: List<RadarSignal>,
    isMeshMode: Boolean,
    rangeLabel: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalMayakColors.current
    val beamColor = if (isMeshMode) ext.meshAmber else ext.radarAccent

    val transition = rememberInfiniteTransition(label = "radar")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(192.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ext.radarBg)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(20.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = (minOf(size.width, size.height) / 2f) - 14.dp.toPx()

            listOf(0.33f, 0.66f, 1.0f).forEach { frac ->
                drawCircle(
                    color = ext.radarRing,
                    radius = maxR * frac,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }
            drawLine(ext.radarRing.copy(alpha = 0.6f), Offset(cx - maxR, cy), Offset(cx + maxR, cy), 1.dp.toPx())
            drawLine(ext.radarRing.copy(alpha = 0.6f), Offset(cx, cy - maxR), Offset(cx, cy + maxR), 1.dp.toPx())

            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(beamColor.copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = maxR
                ),
                startAngle = sweepAngle - 50f,
                sweepAngle = 50f,
                useCenter = true,
                topLeft = Offset(cx - maxR, cy - maxR),
                size = Size(maxR * 2f, maxR * 2f)
            )

            signals.take(12).forEach { sig ->
                val normDist = (sig.distanceMeters / 160f).coerceIn(0.18f, 0.92f)
                val rad = Math.toRadians(sig.angleDeg.toDouble())
                val px = cx + (maxR * normDist * cos(rad)).toFloat()
                val py = cy + (maxR * normDist * sin(rad)).toFloat()
                val dotColor = when (sig.category) {
                    SignalCategory.HELP -> ext.catHelp
                    SignalCategory.TAXI -> ext.catTaxi
                    SignalCategory.AUTO -> ext.catAuto
                    SignalCategory.FOUND -> ext.catFound
                }
                drawCircle(
                    color = dotColor.copy(alpha = 0.25f),
                    radius = 9.dp.toPx() * pulse,
                    center = Offset(px, py)
                )
                drawCircle(
                    color = dotColor,
                    radius = 4.5.dp.toPx(),
                    center = Offset(px, py)
                )
            }

            drawCircle(color = beamColor.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = Offset(cx, cy))
            drawCircle(color = beamColor, radius = 5.dp.toPx(), center = Offset(cx, cy))
        }

        Text(
            text = rangeLabel,
            color = ext.textMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}
