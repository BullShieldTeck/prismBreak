package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.engine.PowerUpType

@Composable
fun PowerUpBadge(
    type: PowerUpType,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp
) {
    Canvas(modifier = modifier.size(size)) {
        drawPowerUpCapsule(
            type = type,
            center = Offset(this.size.width * 0.5f, this.size.height * 0.5f),
            radius = this.size.minDimension * 0.46f
        )
    }
}

fun DrawScope.drawPowerUpCapsule(
    type: PowerUpType,
    center: Offset,
    radius: Float
) {
    // Outer soft halo
    drawCircle(
        color = type.badgeColor.copy(alpha = if (type.isMalus) 0.42f else 0.28f),
        radius = radius * 1.24f,
        center = center
    )

    // Capsule body (dark glass center + colored gradient rim for high icon contrast)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                type.badgeColor.copy(alpha = if (type.isMalus) 0.72f else 0.35f),
                if (type.isMalus) Color(0xFF4C0519) else Color(0xFF0A1020)
            ),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )

    drawCircle(
        color = type.badgeColor,
        radius = radius,
        center = center,
        style = Stroke(width = (radius * if (type.isMalus) 0.18f else 0.14f).coerceAtLeast(2f))
    )

    val iconColor = Color.White
    val accent = type.badgeColor
    val s = radius * 0.62f
    val strokeW = (radius * 0.14f).coerceAtLeast(2f)

    when (type) {
        PowerUpType.MULTI_BALL -> {
            val r = s * 0.32f
            drawCircle(iconColor, r, Offset(center.x, center.y - s * 0.42f))
            drawCircle(iconColor, r, Offset(center.x - s * 0.44f, center.y + s * 0.34f))
            drawCircle(iconColor, r, Offset(center.x + s * 0.44f, center.y + s * 0.34f))
        }

        PowerUpType.FIREBALL -> {
            val flame = Path().apply {
                moveTo(center.x, center.y - s * 0.95f)
                cubicTo(
                    center.x + s * 0.85f, center.y - s * 0.25f,
                    center.x + s * 0.8f, center.y + s * 0.85f,
                    center.x, center.y + s * 0.9f
                )
                cubicTo(
                    center.x - s * 0.8f, center.y + s * 0.85f,
                    center.x - s * 0.85f, center.y - s * 0.25f,
                    center.x, center.y - s * 0.95f
                )
                close()
            }
            drawPath(flame, color = accent)
            val inner = Path().apply {
                moveTo(center.x, center.y - s * 0.25f)
                cubicTo(
                    center.x + s * 0.4f, center.y + s * 0.15f,
                    center.x + s * 0.35f, center.y + s * 0.72f,
                    center.x, center.y + s * 0.75f
                )
                cubicTo(
                    center.x - s * 0.35f, center.y + s * 0.72f,
                    center.x - s * 0.4f, center.y + s * 0.15f,
                    center.x, center.y - s * 0.25f
                )
                close()
            }
            drawPath(inner, color = Color(0xFFFFFFFF))
        }

        PowerUpType.WIDE_PADDLE -> {
            // Horizontal bar + outward arrows <-->
            drawLine(
                color = iconColor,
                start = Offset(center.x - s * 0.85f, center.y),
                end = Offset(center.x + s * 0.85f, center.y),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            val leftArrow = Path().apply {
                moveTo(center.x - s * 0.55f, center.y - s * 0.4f)
                lineTo(center.x - s * 0.95f, center.y)
                lineTo(center.x - s * 0.55f, center.y + s * 0.4f)
            }
            val rightArrow = Path().apply {
                moveTo(center.x + s * 0.55f, center.y - s * 0.4f)
                lineTo(center.x + s * 0.95f, center.y)
                lineTo(center.x + s * 0.55f, center.y + s * 0.4f)
            }
            drawPath(leftArrow, iconColor, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightArrow, iconColor, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        PowerUpType.MAGNET -> {
            // Horseshoe U-magnet
            val uPath = Path().apply {
                moveTo(center.x - s * 0.58f, center.y - s * 0.65f)
                lineTo(center.x - s * 0.58f, center.y + s * 0.05f)
                arcTo(
                    rect = Rect(
                        center.x - s * 0.58f,
                        center.y - s * 0.52f,
                        center.x + s * 0.58f,
                        center.y + s * 0.68f
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = -180f,
                    forceMoveTo = false
                )
                lineTo(center.x + s * 0.58f, center.y - s * 0.65f)
            }
            drawPath(uPath, iconColor, style = Stroke(strokeW * 1.25f, cap = StrokeCap.Butt, join = StrokeJoin.Round))
            // Pole tips
            drawLine(accent, Offset(center.x - s * 0.58f, center.y - s * 0.68f), Offset(center.x - s * 0.58f, center.y - s * 0.38f), strokeW * 1.35f)
            drawLine(accent, Offset(center.x + s * 0.58f, center.y - s * 0.68f), Offset(center.x + s * 0.58f, center.y - s * 0.38f), strokeW * 1.35f)
        }

        PowerUpType.LASER -> {
            // Twin upward laser beams with tips
            listOf(-s * 0.42f, s * 0.42f).forEach { dx ->
                drawLine(
                    color = accent,
                    start = Offset(center.x + dx, center.y + s * 0.78f),
                    end = Offset(center.x + dx, center.y - s * 0.72f),
                    strokeWidth = strokeW * 1.15f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = iconColor,
                    start = Offset(center.x + dx, center.y + s * 0.45f),
                    end = Offset(center.x + dx, center.y - s * 0.75f),
                    strokeWidth = strokeW * 0.55f,
                    cap = StrokeCap.Round
                )
            }
        }

        PowerUpType.CHAIN_BOMB -> {
            // Bomb sphere + spark fuse
            drawCircle(iconColor, s * 0.58f, Offset(center.x - s * 0.08f, center.y + s * 0.14f))
            drawLine(
                color = Color(0xFFFFD166),
                start = Offset(center.x + s * 0.25f, center.y - s * 0.28f),
                end = Offset(center.x + s * 0.62f, center.y - s * 0.68f),
                strokeWidth = strokeW * 0.85f,
                cap = StrokeCap.Round
            )
            drawCircle(Color(0xFFFFD166), s * 0.2f, Offset(center.x + s * 0.68f, center.y - s * 0.72f))
        }

        PowerUpType.SHIELD -> {
            val shield = Path().apply {
                moveTo(center.x, center.y - s * 0.82f)
                lineTo(center.x + s * 0.72f, center.y - s * 0.52f)
                lineTo(center.x + s * 0.62f, center.y + s * 0.24f)
                lineTo(center.x, center.y + s * 0.86f)
                lineTo(center.x - s * 0.62f, center.y + s * 0.24f)
                lineTo(center.x - s * 0.72f, center.y - s * 0.52f)
                close()
            }
            drawPath(shield, color = accent.copy(alpha = 0.45f))
            drawPath(shield, color = iconColor, style = Stroke(strokeW, join = StrokeJoin.Round))
        }

        PowerUpType.SLOW_BALL -> {
            // Hourglass icon
            val glass = Path().apply {
                moveTo(center.x - s * 0.56f, center.y - s * 0.74f)
                lineTo(center.x + s * 0.56f, center.y - s * 0.74f)
                lineTo(center.x, center.y)
                lineTo(center.x + s * 0.56f, center.y + s * 0.74f)
                lineTo(center.x - s * 0.56f, center.y + s * 0.74f)
                lineTo(center.x, center.y)
                close()
            }
            drawPath(glass, iconColor, style = Stroke(strokeW * 0.9f, join = StrokeJoin.Round))
        }

        PowerUpType.EXTRA_LIFE -> {
            // Heart icon
            val heart = Path().apply {
                moveTo(center.x, center.y + s * 0.76f)
                cubicTo(
                    center.x - s * 1.15f, center.y + s * 0.05f,
                    center.x - s * 0.85f, center.y - s * 0.85f,
                    center.x, center.y - s * 0.3f
                )
                cubicTo(
                    center.x + s * 0.85f, center.y - s * 0.85f,
                    center.x + s * 1.15f, center.y + s * 0.05f,
                    center.x, center.y + s * 0.76f
                )
                close()
            }
            drawPath(heart, color = accent)
            drawPath(heart, color = iconColor, style = Stroke(strokeW * 0.65f))
        }

        PowerUpType.SHRINK_PADDLE -> {
            // Inward compressing arrows >--<
            val leftArrow = Path().apply {
                moveTo(center.x - s * 0.78f, center.y - s * 0.42f)
                lineTo(center.x - s * 0.35f, center.y)
                lineTo(center.x - s * 0.78f, center.y + s * 0.42f)
            }
            val rightArrow = Path().apply {
                moveTo(center.x + s * 0.78f, center.y - s * 0.42f)
                lineTo(center.x + s * 0.35f, center.y)
                lineTo(center.x + s * 0.78f, center.y + s * 0.42f)
            }
            drawPath(leftArrow, iconColor, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(rightArrow, iconColor, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(iconColor, Offset(center.x, center.y - s * 0.45f), Offset(center.x, center.y + s * 0.45f), strokeW * 0.85f, cap = StrokeCap.Round)
        }

        PowerUpType.SPEED_SURGE -> {
            // Crisp lightning bolt
            val bolt = Path().apply {
                moveTo(center.x + s * 0.22f, center.y - s * 0.85f)
                lineTo(center.x - s * 0.48f, center.y + s * 0.08f)
                lineTo(center.x + s * 0.05f, center.y + s * 0.08f)
                lineTo(center.x - s * 0.24f, center.y + s * 0.85f)
                lineTo(center.x + s * 0.52f, center.y - s * 0.1f)
                lineTo(center.x - s * 0.02f, center.y - s * 0.1f)
                close()
            }
            drawPath(bolt, color = Color(0xFFFFF3B0))
        }
    }
}
