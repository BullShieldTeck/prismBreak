package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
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
import com.example.data.BadgeIconKind
import com.example.data.BadgeTier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GamingBadgeEmblem(
    iconKind: BadgeIconKind,
    tier: BadgeTier,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = minOf(this.size.width, this.size.height) * 0.46f

        val baseAccent = if (unlocked) tier.borderColor else Color(0xFF64748B)
        val innerFillTop = if (unlocked) baseAccent.copy(alpha = 0.28f) else Color(0xFF1E293B).copy(alpha = 0.55f)
        val innerFillBot = if (unlocked) Color(0xFF0A1022) else Color(0xFF090D16)

        // Outer hexagonal gaming crest
        val outerHex = buildHexagonPath(cx, cy, r)
        val innerHex = buildHexagonPath(cx, cy, r * 0.84f)

        if (unlocked) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(baseAccent.copy(alpha = 0.35f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = r * 1.25f
                ),
                radius = r * 1.25f,
                center = Offset(cx, cy)
            )
        }

        drawPath(
            path = outerHex,
            brush = Brush.verticalGradient(listOf(innerFillTop, innerFillBot))
        )
        drawPath(
            path = outerHex,
            color = if (unlocked) baseAccent else Color.White.copy(alpha = 0.22f),
            style = Stroke(width = if (unlocked) 2.6f else 1.6f, join = StrokeJoin.Round)
        )
        drawPath(
            path = innerHex,
            color = if (unlocked) baseAccent.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f),
            style = Stroke(width = 1.1f, join = StrokeJoin.Round)
        )

        val iconColor = if (unlocked) Color.White else Color.White.copy(alpha = 0.35f)
        val highlight = if (unlocked) baseAccent else Color.White.copy(alpha = 0.2f)
        drawEmblemGlyph(iconKind, cx, cy, r * 0.52f, iconColor, highlight)
    }
}

private fun buildHexagonPath(cx: Float, cy: Float, radius: Float): Path {
    val path = Path()
    for (i in 0 until 6) {
        val angle = (-90.0 + i * 60.0) * PI / 180.0
        val x = cx + (cos(angle) * radius).toFloat()
        val y = cy + (sin(angle) * radius).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun DrawScope.drawEmblemGlyph(
    kind: BadgeIconKind,
    cx: Float,
    cy: Float,
    s: Float,
    fg: Color,
    accent: Color
) {
    val strokeW = (s * 0.2f).coerceAtLeast(1.8f)
    when (kind) {
        BadgeIconKind.SHARD_IMPACT -> {
            val crystal = Path().apply {
                moveTo(cx, cy - s)
                lineTo(cx + s * 0.72f, cy - s * 0.1f)
                lineTo(cx + s * 0.25f, cy + s)
                lineTo(cx - s * 0.72f, cy + s * 0.15f)
                close()
            }
            drawPath(crystal, color = accent.copy(alpha = 0.5f))
            drawPath(crystal, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawLine(fg, Offset(cx - s * 0.3f, cy - s * 0.2f), Offset(cx + s * 0.4f, cy + s * 0.25f), strokeWidth = strokeW * 0.8f)
        }

        BadgeIconKind.TARGET_CROSSHAIR -> {
            drawCircle(fg, radius = s * 0.72f, center = Offset(cx, cy), style = Stroke(strokeW))
            drawCircle(accent, radius = s * 0.26f, center = Offset(cx, cy))
            drawLine(fg, Offset(cx - s * 1.05f, cy), Offset(cx - s * 0.45f, cy), strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(fg, Offset(cx + s * 0.45f, cy), Offset(cx + s * 1.05f, cy), strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(fg, Offset(cx, cy - s * 1.05f), Offset(cx, cy - s * 0.45f), strokeWidth = strokeW, cap = StrokeCap.Round)
            drawLine(fg, Offset(cx, cy + s * 0.45f), Offset(cx, cy + s * 1.05f), strokeWidth = strokeW, cap = StrokeCap.Round)
        }

        BadgeIconKind.HAMMER_BLAST -> {
            drawRoundRect(
                color = fg,
                topLeft = Offset(cx - s * 0.75f, cy - s * 0.78f),
                size = Size(s * 1.5f, s * 0.62f),
                cornerRadius = CornerRadius(s * 0.15f, s * 0.15f)
            )
            drawLine(
                color = accent,
                start = Offset(cx, cy - s * 0.16f),
                end = Offset(cx, cy + s * 0.95f),
                strokeWidth = strokeW * 1.3f,
                cap = StrokeCap.Round
            )
            drawLine(fg, Offset(cx - s * 0.85f, cy + s * 0.45f), Offset(cx - s * 0.4f, cy + s * 0.2f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
            drawLine(fg, Offset(cx + s * 0.85f, cy + s * 0.45f), Offset(cx + s * 0.4f, cy + s * 0.2f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
        }

        BadgeIconKind.FLAME_CHEVRON -> {
            for (i in 0..2) {
                val yOff = (i - 1) * s * 0.48f
                val chev = Path().apply {
                    moveTo(cx - s * 0.68f, cy + yOff + s * 0.24f)
                    lineTo(cx, cy + yOff - s * 0.34f)
                    lineTo(cx + s * 0.68f, cy + yOff + s * 0.24f)
                }
                drawPath(
                    path = chev,
                    color = if (i == 0) accent else fg,
                    style = Stroke(strokeW * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        BadgeIconKind.LIGHTNING_TWIN -> {
            val bolt = Path().apply {
                moveTo(cx + s * 0.22f, cy - s * 0.95f)
                lineTo(cx - s * 0.55f, cy + s * 0.06f)
                lineTo(cx + s * 0.05f, cy + s * 0.06f)
                lineTo(cx - s * 0.24f, cy + s * 0.95f)
                lineTo(cx + s * 0.58f, cy - s * 0.12f)
                lineTo(cx - s * 0.02f, cy - s * 0.12f)
                close()
            }
            drawPath(bolt, color = accent)
            drawPath(bolt, color = fg, style = Stroke(strokeW * 0.7f, join = StrokeJoin.Round))
        }

        BadgeIconKind.ROYAL_CROWN -> {
            val crown = Path().apply {
                moveTo(cx - s * 0.82f, cy + s * 0.62f)
                lineTo(cx - s * 0.92f, cy - s * 0.38f)
                lineTo(cx - s * 0.35f, cy + s * 0.08f)
                lineTo(cx, cy - s * 0.78f)
                lineTo(cx + s * 0.35f, cy + s * 0.08f)
                lineTo(cx + s * 0.92f, cy - s * 0.38f)
                lineTo(cx + s * 0.82f, cy + s * 0.62f)
                close()
            }
            drawPath(crown, color = accent.copy(alpha = 0.55f))
            drawPath(crown, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawCircle(accent, radius = s * 0.16f, center = Offset(cx, cy - s * 0.78f))
        }

        BadgeIconKind.COMBO_ORBIT -> {
            drawCircle(accent, radius = s * 0.82f, center = Offset(cx, cy), style = Stroke(strokeW * 0.85f))
            val star = buildStarPath(cx, cy, s * 0.52f, s * 0.24f, 4)
            drawPath(star, color = fg)
            drawCircle(accent, radius = s * 0.16f, center = Offset(cx + s * 0.66f, cy - s * 0.48f))
            drawCircle(accent, radius = s * 0.16f, center = Offset(cx - s * 0.66f, cy + s * 0.48f))
        }

        BadgeIconKind.CROSSED_BLADES -> {
            drawLine(fg, Offset(cx - s * 0.78f, cy + s * 0.78f), Offset(cx + s * 0.78f, cy - s * 0.78f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round)
            drawLine(fg, Offset(cx + s * 0.78f, cy + s * 0.78f), Offset(cx - s * 0.78f, cy - s * 0.78f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round)
            drawCircle(accent, radius = s * 0.32f, center = Offset(cx, cy))
            drawCircle(fg, radius = s * 0.32f, center = Offset(cx, cy), style = Stroke(strokeW * 0.75f))
        }

        BadgeIconKind.STAR_TRIAD -> {
            drawPath(buildStarPath(cx, cy - s * 0.35f, s * 0.46f, s * 0.21f, 5), color = fg)
            drawPath(buildStarPath(cx - s * 0.55f, cy + s * 0.42f, s * 0.32f, s * 0.15f, 5), color = accent)
            drawPath(buildStarPath(cx + s * 0.55f, cy + s * 0.42f, s * 0.32f, s * 0.15f, 5), color = accent)
        }

        BadgeIconKind.PRISM_DIAMOND -> {
            val diamond = Path().apply {
                moveTo(cx, cy - s * 0.95f)
                lineTo(cx + s * 0.76f, cy)
                lineTo(cx, cy + s * 0.95f)
                lineTo(cx - s * 0.76f, cy)
                close()
            }
            drawPath(diamond, color = accent.copy(alpha = 0.48f))
            drawPath(diamond, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawLine(fg, Offset(cx - s * 0.76f, cy), Offset(cx + s * 0.76f, cy), strokeWidth = strokeW * 0.8f)
            drawLine(fg, Offset(cx, cy - s * 0.95f), Offset(cx, cy + s * 0.95f), strokeWidth = strokeW * 0.8f)
        }

        BadgeIconKind.INFINITY_CORE -> {
            drawCircle(fg, radius = s * 0.42f, center = Offset(cx - s * 0.42f, cy), style = Stroke(strokeW * 1.1f))
            drawCircle(fg, radius = s * 0.42f, center = Offset(cx + s * 0.42f, cy), style = Stroke(strokeW * 1.1f))
            drawCircle(accent, radius = s * 0.18f, center = Offset(cx, cy))
        }

        BadgeIconKind.ARCHITECT_PRISM -> {
            val tri = Path().apply {
                moveTo(cx, cy - s * 0.82f)
                lineTo(cx + s * 0.82f, cy + s * 0.66f)
                lineTo(cx - s * 0.82f, cy + s * 0.66f)
                close()
            }
            drawPath(tri, color = accent.copy(alpha = 0.42f))
            drawPath(tri, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawCircle(accent, radius = s * 0.22f, center = Offset(cx, cy + s * 0.2f))
        }

        BadgeIconKind.NOVA_BURST -> {
            drawPath(buildStarPath(cx, cy, s * 0.96f, s * 0.34f, 8), color = accent.copy(alpha = 0.45f))
            drawPath(buildStarPath(cx, cy, s * 0.72f, s * 0.28f, 8), color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawCircle(accent, radius = s * 0.22f, center = Offset(cx, cy))
        }

        BadgeIconKind.CHAPTER_GATE -> {
            val arch = Path().apply {
                moveTo(cx - s * 0.7f, cy + s * 0.82f)
                lineTo(cx - s * 0.7f, cy - s * 0.3f)
                lineTo(cx, cy - s * 0.88f)
                lineTo(cx + s * 0.7f, cy - s * 0.3f)
                lineTo(cx + s * 0.7f, cy + s * 0.82f)
            }
            drawPath(arch, color = fg, style = Stroke(strokeW * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(accent, radius = s * 0.26f, center = Offset(cx, cy + s * 0.12f))
        }

        BadgeIconKind.GALAXY_MEDAL -> {
            drawCircle(fg, radius = s * 0.68f, center = Offset(cx, cy), style = Stroke(strokeW))
            drawCircle(accent, radius = s * 0.32f, center = Offset(cx, cy))
            drawLine(accent, Offset(cx - s * 0.96f, cy + s * 0.42f), Offset(cx + s * 0.96f, cy - s * 0.42f), strokeWidth = strokeW, cap = StrokeCap.Round)
        }

        BadgeIconKind.SOLAR_HALO -> {
            drawCircle(accent, radius = s * 0.85f, center = Offset(cx, cy), style = Stroke(strokeW * 0.85f))
            drawPath(buildStarPath(cx, cy, s * 0.56f, s * 0.24f, 6), color = fg)
        }

        BadgeIconKind.TITAN_SHIELD -> {
            val shield = Path().apply {
                moveTo(cx, cy - s * 0.88f)
                lineTo(cx + s * 0.78f, cy - s * 0.48f)
                lineTo(cx + s * 0.62f, cy + s * 0.45f)
                lineTo(cx, cy + s * 0.94f)
                lineTo(cx - s * 0.62f, cy + s * 0.45f)
                lineTo(cx - s * 0.78f, cy - s * 0.48f)
                close()
            }
            drawPath(shield, color = accent.copy(alpha = 0.4f))
            drawPath(shield, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawLine(accent, Offset(cx, cy - s * 0.42f), Offset(cx, cy + s * 0.52f), strokeWidth = strokeW * 1.1f, cap = StrokeCap.Round)
            drawLine(accent, Offset(cx - s * 0.35f, cy), Offset(cx + s * 0.35f, cy), strokeWidth = strokeW * 1.1f, cap = StrokeCap.Round)
        }

        BadgeIconKind.CAPSULE_CORE -> {
            drawRoundRect(
                color = accent.copy(alpha = 0.45f),
                topLeft = Offset(cx - s * 0.78f, cy - s * 0.4f),
                size = Size(s * 1.56f, s * 0.8f),
                cornerRadius = CornerRadius(s * 0.4f, s * 0.4f)
            )
            drawRoundRect(
                color = fg,
                topLeft = Offset(cx - s * 0.78f, cy - s * 0.4f),
                size = Size(s * 1.56f, s * 0.8f),
                cornerRadius = CornerRadius(s * 0.4f, s * 0.4f),
                style = Stroke(strokeW)
            )
            drawCircle(accent, radius = s * 0.2f, center = Offset(cx, cy))
        }

        BadgeIconKind.CRYSTAL_HEX -> {
            val hex = buildHexagonPath(cx, cy, s * 0.85f)
            drawPath(hex, color = accent.copy(alpha = 0.42f))
            drawPath(hex, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawPath(buildHexagonPath(cx, cy, s * 0.42f), color = accent)
        }

        BadgeIconKind.CENTURY_CREST -> {
            drawCircle(fg, radius = s * 0.86f, center = Offset(cx, cy), style = Stroke(strokeW))
            drawPath(buildStarPath(cx, cy, s * 0.62f, s * 0.25f, 4), color = accent)
            drawCircle(fg, radius = s * 0.22f, center = Offset(cx, cy))
        }

        BadgeIconKind.APOTHEOSIS_CROWN -> {
            val crown = Path().apply {
                moveTo(cx - s * 0.88f, cy + s * 0.58f)
                lineTo(cx - s * 0.94f, cy - s * 0.35f)
                lineTo(cx - s * 0.42f, cy + s * 0.05f)
                lineTo(cx, cy - s * 0.85f)
                lineTo(cx + s * 0.42f, cy + s * 0.05f)
                lineTo(cx + s * 0.94f, cy - s * 0.35f)
                lineTo(cx + s * 0.88f, cy + s * 0.58f)
                close()
            }
            drawPath(crown, color = accent.copy(alpha = 0.6f))
            drawPath(crown, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawPath(buildStarPath(cx, cy - s * 0.85f, s * 0.22f, s * 0.1f, 4), color = fg)
        }

        BadgeIconKind.STAR_CONSTELLATION -> {
            drawLine(accent, Offset(cx - s * 0.65f, cy + s * 0.35f), Offset(cx, cy - s * 0.55f), strokeWidth = strokeW * 0.8f)
            drawLine(accent, Offset(cx, cy - s * 0.55f), Offset(cx + s * 0.65f, cy + s * 0.25f), strokeWidth = strokeW * 0.8f)
            drawPath(buildStarPath(cx, cy - s * 0.55f, s * 0.32f, s * 0.14f, 5), color = fg)
            drawPath(buildStarPath(cx - s * 0.65f, cy + s * 0.35f, s * 0.26f, s * 0.12f, 5), color = fg)
            drawPath(buildStarPath(cx + s * 0.65f, cy + s * 0.25f, s * 0.26f, s * 0.12f, 5), color = accent)
        }

        BadgeIconKind.PRISM_ECLIPSE -> {
            drawCircle(accent, radius = s * 0.86f, center = Offset(cx, cy), style = Stroke(strokeW * 1.1f))
            drawCircle(fg.copy(alpha = 0.25f), radius = s * 0.62f, center = Offset(cx, cy))
            drawPath(buildStarPath(cx, cy, s * 0.72f, s * 0.28f, 6), color = fg, style = Stroke(strokeW * 0.9f, join = StrokeJoin.Round))
            drawCircle(accent, radius = s * 0.22f, center = Offset(cx, cy))
        }

        BadgeIconKind.DUAL_HALBERDS -> {
            drawLine(fg, Offset(cx - s * 0.75f, cy + s * 0.82f), Offset(cx + s * 0.75f, cy - s * 0.78f), strokeWidth = strokeW * 1.15f, cap = StrokeCap.Round)
            drawLine(fg, Offset(cx + s * 0.75f, cy + s * 0.82f), Offset(cx - s * 0.75f, cy - s * 0.78f), strokeWidth = strokeW * 1.15f, cap = StrokeCap.Round)
            drawPath(buildHexagonPath(cx, cy, s * 0.38f), color = accent)
            drawPath(buildHexagonPath(cx, cy, s * 0.38f), color = fg, style = Stroke(strokeW * 0.8f))
        }

        BadgeIconKind.PALETTE_PRISM -> {
            val tri = Path().apply {
                moveTo(cx, cy - s * 0.86f)
                lineTo(cx + s * 0.84f, cy + s * 0.62f)
                lineTo(cx - s * 0.84f, cy + s * 0.62f)
                close()
            }
            drawPath(tri, color = accent.copy(alpha = 0.38f))
            drawPath(tri, color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawCircle(accent, radius = s * 0.18f, center = Offset(cx, cy + s * 0.15f))
            drawCircle(fg, radius = s * 0.14f, center = Offset(cx - s * 0.32f, cy + s * 0.32f))
            drawCircle(fg, radius = s * 0.14f, center = Offset(cx + s * 0.32f, cy + s * 0.32f))
        }

        BadgeIconKind.THEME_CROWN -> {
            drawPath(buildHexagonPath(cx, cy + s * 0.1f, s * 0.78f), color = accent.copy(alpha = 0.35f))
            drawPath(buildHexagonPath(cx, cy + s * 0.1f, s * 0.78f), color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawPath(buildStarPath(cx, cy - s * 0.12f, s * 0.44f, s * 0.2f, 5), color = accent)
            drawCircle(fg, radius = s * 0.14f, center = Offset(cx, cy + s * 0.42f))
        }

        BadgeIconKind.SPECTRAL_SEAL -> {
            drawCircle(fg, radius = s * 0.86f, center = Offset(cx, cy), style = Stroke(strokeW))
            val diamond = Path().apply {
                moveTo(cx, cy - s * 0.72f)
                lineTo(cx + s * 0.56f, cy)
                lineTo(cx, cy + s * 0.72f)
                lineTo(cx - s * 0.56f, cy)
                close()
            }
            drawPath(diamond, color = accent.copy(alpha = 0.55f))
            drawPath(diamond, color = fg, style = Stroke(strokeW * 0.85f, join = StrokeJoin.Round))
        }

        BadgeIconKind.ETERNAL_PRISM -> {
            drawPath(buildStarPath(cx, cy, s * 0.96f, s * 0.42f, 6), color = accent.copy(alpha = 0.48f))
            drawPath(buildStarPath(cx, cy, s * 0.88f, s * 0.38f, 6), color = fg, style = Stroke(strokeW, join = StrokeJoin.Round))
            drawPath(buildHexagonPath(cx, cy, s * 0.36f), color = accent)
            drawCircle(fg, radius = s * 0.16f, center = Offset(cx, cy))
        }
    }
}

private fun buildStarPath(cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int): Path {
    val path = Path()
    val total = points * 2
    for (i in 0 until total) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (-90.0 + i * (360.0 / total)) * PI / 180.0
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}
