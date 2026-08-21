package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurquoisePrimary
import com.example.ui.theme.TurquoiseSecondary
import com.example.ui.theme.WaterGlowEnd
import com.example.ui.theme.WaterGlowMid
import com.example.ui.theme.WaterGlowStart
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ProgressCircle(
    currentIntakeMl: Int,
    goalMl: Int = 2000,
    modifier: Modifier = Modifier
) {
    val progressFraction = if (goalMl > 0) (currentIntakeMl.toFloat() / goalMl.toFloat()).coerceAtLeast(0f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "progress_sweep"
    )

    val percentage = (progressFraction * 100).toInt()
    val isGoalReached = currentIntakeMl >= goalMl
    val numberFormatter = NumberFormat.getNumberInstance(Locale.FRENCH)

    Box(
        modifier = modifier
            .size(260.dp)
            .testTag("hydration_progress_circle"),
        contentAlignment = Alignment.Center
    ) {
        // Background Ambient Glow
        Box(
            modifier = Modifier
                .size(230.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            TurquoisePrimary.copy(alpha = if (isGoalReached) 0.22f else 0.10f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        // Circular Gauge Canvas
        Canvas(modifier = Modifier.size(240.dp)) {
            val strokeWidth = 20.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val arcSize = Size(diameter, diameter)

            // Background Track
            drawArc(
                color = DarkOutline.copy(alpha = 0.5f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active Progress Arc with Turquoise Gradient
            if (animatedProgress > 0.001f) {
                val gradientBrush = Brush.sweepGradient(
                    0.0f to WaterGlowStart,
                    0.5f to WaterGlowMid,
                    1.0f to WaterGlowEnd,
                    center = Offset(size.width / 2f, size.height / 2f)
                )

                drawArc(
                    brush = gradientBrush,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Central Information Content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            // Droplet Icon
            Surface(
                shape = CircleShape,
                color = if (isGoalReached) TurquoisePrimary.copy(alpha = 0.25f) else DarkSurfaceVariant,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = "Goutte d'eau",
                        tint = if (isGoalReached) TurquoisePrimary else TurquoiseSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main ML value
            Text(
                text = "${numberFormatter.format(currentIntakeMl)} mL",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = TextPrimary
                )
            )

            // Subtitle Goal
            Text(
                text = "sur ${numberFormatter.format(goalMl)} mL (2L)",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Percentage Badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isGoalReached) TurquoisePrimary.copy(alpha = 0.2f) else DarkSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(
                    width = 1.dp,
                    color = if (isGoalReached) TurquoisePrimary else DarkOutline
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isGoalReached) "100% • Atteint !" else "$percentage%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (isGoalReached) TurquoisePrimary else TextMuted
                        )
                    )
                }
            }
        }
    }
}
