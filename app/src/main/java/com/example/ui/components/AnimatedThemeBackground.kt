package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.GameTheme
import com.example.ui.theme.ThemeBgStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnimatedThemeBackground(
    theme: GameTheme,
    modifier: Modifier = Modifier,
    intensity: Float = 1f
) {
    val transition = rememberInfiniteTransition(label = "bg_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawThemeBackground(theme = theme, phase = phase, intensity = intensity)
    }
}

fun DrawScope.drawThemeBackground(
    theme: GameTheme,
    phase: Float,
    intensity: Float = 1f
) {
    if (theme.bgStyle == ThemeBgStyle.AMOLED_PURE) {
        drawAmoledPure(theme, phase, intensity)
        return
    }
    if (theme.bgStyle == ThemeBgStyle.PURE_LIGHT) {
        drawPureLight(theme, phase, intensity)
        return
    }

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(theme.bgTop, theme.bgBottom)
        )
    )

    when (theme.bgStyle) {
        ThemeBgStyle.CYBER_GRID -> drawCyberGrid(theme, phase, intensity)
        ThemeBgStyle.OBSIDIAN_SHARDS -> drawObsidianShards(theme, phase, intensity)
        ThemeBgStyle.MATERIAL_DYNAMIC -> drawMaterialDynamic(theme, phase, intensity)
        ThemeBgStyle.SYNTHWAVE_HORIZON -> drawSynthwaveHorizon(theme, phase, intensity)
        ThemeBgStyle.JUNGLE_CANOPY -> drawJungleCanopy(theme, phase, intensity)
        ThemeBgStyle.MAGMA_EMBERS -> drawMagmaEmbers(theme, phase, intensity)
        ThemeBgStyle.AURORA_RIBBONS -> drawAuroraRibbons(theme, phase, intensity)
        ThemeBgStyle.SAKURA_PETALS -> drawSakuraPetals(theme, phase, intensity)
        ThemeBgStyle.CRYO_CRYSTALS -> drawCryoCrystals(theme, phase, intensity)
        ThemeBgStyle.SOLAR_CORONA -> drawSolarCorona(theme, phase, intensity)
        ThemeBgStyle.NEBULA_VORTEX -> drawNebulaVortex(theme, phase, intensity)
        ThemeBgStyle.IMPERIAL_GOLD -> drawImperialGold(theme, phase, intensity)
        ThemeBgStyle.PRISM_SPECTRUM -> drawPrismSpectrum(theme, phase, intensity)
        ThemeBgStyle.AMOLED_PURE, ThemeBgStyle.PURE_LIGHT -> Unit
    }
}

private fun DrawScope.drawAmoledPure(theme: GameTheme, phase: Float, intensity: Float) {
    drawRect(color = Color.Black)
    for (i in 0 until 14) {
        val x = ((i * 89 + 17) % 100) / 100f * size.width
        val y = ((i * 53 + 29) % 100) / 100f * size.height
        val pulse = 0.25f + 0.35f * sin((phase * 2f + i * 0.45f) * PI.toFloat()).let { (it + 1f) * 0.5f }
        drawCircle(
            color = (if (i % 2 == 0) theme.accentPrimary else Color.White).copy(alpha = pulse * 0.45f * intensity),
            radius = 1.6f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawPureLight(theme: GameTheme, phase: Float, intensity: Float) {
    drawRect(color = Color.White)
    val step = (size.width / 10f).coerceAtLeast(36f)
    val driftY = (phase * step) % step
    var y = driftY - step
    while (y < size.height) {
        var x = step * 0.5f
        while (x < size.width) {
            drawCircle(
                color = theme.accentPrimary.copy(alpha = 0.055f * intensity),
                radius = 1.6f,
                center = Offset(x, y)
            )
            x += step
        }
        y += step
    }
}

private fun DrawScope.drawJungleCanopy(theme: GameTheme, phase: Float, intensity: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentPrimary.copy(alpha = 0.14f * intensity), Color.Transparent),
            center = Offset(size.width * 0.35f, size.height * 0.18f),
            radius = size.width * 0.78f
        ),
        center = Offset(size.width * 0.35f, size.height * 0.18f),
        radius = size.width * 0.78f
    )

    for (v in 0 until 3) {
        val baseX = size.width * (0.16f + v * 0.34f)
        val sway = sin((phase * 2f + v * 0.8f) * PI.toFloat()) * 22f
        val vinePath = Path().apply {
            moveTo(baseX, 0f)
            quadraticTo(baseX + sway, size.height * 0.32f, baseX - sway * 0.6f, size.height * 0.68f)
            quadraticTo(baseX + sway * 0.5f, size.height * 0.85f, baseX, size.height)
        }
        drawPath(
            path = vinePath,
            color = theme.accentPrimary.copy(alpha = 0.08f * intensity),
            style = Stroke(width = 6f)
        )
    }

    for (i in 0 until 16) {
        val sx = ((i * 67 + 23) % 100) / 100f
        val sy = ((i * 41 + 11) % 100) / 100f
        val driftX = sin((phase * 2f + i * 0.7f) * PI.toFloat()) * 18f
        val driftY = sin((phase * 2f + i * 1.1f) * PI.toFloat()) * 14f
        val glow = 0.25f + 0.55f * ((sin((phase * 4f + i) * PI.toFloat()) + 1f) * 0.5f)
        val col = if (i % 3 == 0) theme.accentSecondary else theme.accentPrimary
        drawCircle(
            color = col.copy(alpha = glow * 0.45f * intensity),
            radius = 3.2f,
            center = Offset(sx * size.width + driftX, sy * size.height + driftY)
        )
    }
}

private fun DrawScope.drawCyberGrid(theme: GameTheme, phase: Float, intensity: Float) {
    val cols = 10
    val stepX = size.width / cols
    val stepY = stepX
    val offsetY = (phase * stepY * 2f) % stepY

    for (c in 0..cols) {
        val x = c * stepX
        drawLine(
            color = theme.gridColor.copy(alpha = 0.14f * intensity),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1.2f
        )
    }
    var y = offsetY - stepY
    while (y < size.height) {
        drawLine(
            color = theme.gridColor.copy(alpha = 0.14f * intensity),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.2f
        )
        y += stepY
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentPrimary.copy(alpha = 0.13f * intensity), Color.Transparent),
            center = Offset(size.width * 0.2f, size.height * 0.25f),
            radius = size.width * 0.65f
        ),
        center = Offset(size.width * 0.2f, size.height * 0.25f),
        radius = size.width * 0.65f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentSecondary.copy(alpha = 0.12f * intensity), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.72f),
            radius = size.width * 0.55f
        ),
        center = Offset(size.width * 0.85f, size.height * 0.72f),
        radius = size.width * 0.55f
    )
}

private fun DrawScope.drawObsidianShards(theme: GameTheme, phase: Float, intensity: Float) {
    val drift = sin(phase * 2f * PI.toFloat()) * 18f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentPrimary.copy(alpha = 0.12f * intensity), Color.Transparent),
            center = Offset(size.width * 0.5f + drift, size.height * 0.22f),
            radius = size.width * 0.7f
        ),
        center = Offset(size.width * 0.5f + drift, size.height * 0.22f),
        radius = size.width * 0.7f
    )

    val path = Path().apply {
        moveTo(0f, size.height * 0.3f)
        lineTo(size.width * 0.55f, size.height * 0.12f + drift)
        lineTo(size.width, size.height * 0.44f)
    }
    drawPath(path, color = theme.accentPrimary.copy(alpha = 0.08f * intensity), style = Stroke(width = 2f))

    val path2 = Path().apply {
        moveTo(0f, size.height * 0.75f)
        lineTo(size.width * 0.45f, size.height * 0.56f - drift)
        lineTo(size.width, size.height * 0.82f)
    }
    drawPath(path2, color = theme.accentSecondary.copy(alpha = 0.07f * intensity), style = Stroke(width = 1.5f))
}

private fun DrawScope.drawSynthwaveHorizon(theme: GameTheme, phase: Float, intensity: Float) {
    val horizonY = size.height * 0.56f
    val sunCenter = Offset(size.width * 0.5f, horizonY - size.width * 0.14f)
    val sunRadius = size.width * 0.24f
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(
                theme.accentTertiary.copy(alpha = 0.22f * intensity),
                theme.accentPrimary.copy(alpha = 0.18f * intensity),
                Color.Transparent
            ),
            startY = sunCenter.y - sunRadius,
            endY = sunCenter.y + sunRadius
        ),
        center = sunCenter,
        radius = sunRadius
    )

    val numLines = 9
    for (i in 0..numLines) {
        val ratio = i / numLines.toFloat()
        val bottomX = ratio * size.width
        val topX = size.width * 0.5f + (ratio - 0.5f) * size.width * 0.28f
        drawLine(
            color = theme.accentPrimary.copy(alpha = 0.16f * intensity),
            start = Offset(topX, horizonY),
            end = Offset(bottomX, size.height),
            strokeWidth = 1.5f
        )
    }
    for (j in 0..7) {
        val t = ((j / 8f) + phase) % 1f
        val y = horizonY + (t * t) * (size.height - horizonY)
        drawLine(
            color = theme.accentPrimary.copy(alpha = 0.16f * t * intensity),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.5f
        )
    }
}

private fun DrawScope.drawMagmaEmbers(theme: GameTheme, phase: Float, intensity: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentPrimary.copy(alpha = 0.18f * intensity), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.92f),
            radius = size.width * 0.85f
        ),
        center = Offset(size.width * 0.5f, size.height * 0.92f),
        radius = size.width * 0.85f
    )

    for (i in 0 until 18) {
        val seedX = ((i * 73 + 19) % 100) / 100f
        val speed = 0.6f + ((i * 37) % 10) * 0.08f
        val progress = ((phase * speed) + i * 0.13f) % 1f
        val x = seedX * size.width + sin((progress * 6f + i).toDouble()).toFloat() * 16f
        val y = size.height * (1f - progress)
        val alpha = sin(progress * PI.toFloat()) * 0.45f * intensity
        val radius = 2.5f + (i % 4) * 1.4f
        drawCircle(
            color = if (i % 2 == 0) theme.accentSecondary.copy(alpha = alpha) else theme.accentPrimary.copy(alpha = alpha),
            radius = radius,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawAuroraRibbons(theme: GameTheme, phase: Float, intensity: Float) {
    val waveColors = listOf(theme.accentPrimary, theme.accentTertiary, theme.accentSecondary)
    waveColors.forEachIndexed { idx, col ->
        val path = Path()
        val baseY = size.height * (0.22f + idx * 0.22f)
        path.moveTo(0f, baseY)
        val steps = 16
        for (s in 0..steps) {
            val t = s / steps.toFloat()
            val x = t * size.width
            val y = baseY + sin((t * 3.5f + phase * 2f + idx * 1.1f) * PI.toFloat()) * 55f
            path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = col.copy(alpha = 0.13f * intensity),
            style = Stroke(width = 48f)
        )
        drawPath(
            path = path,
            color = col.copy(alpha = 0.18f * intensity),
            style = Stroke(width = 6f)
        )
    }
}

private fun DrawScope.drawSakuraPetals(theme: GameTheme, phase: Float, intensity: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentPrimary.copy(alpha = 0.16f * intensity), Color.Transparent),
            center = Offset(size.width * 0.78f, size.height * 0.18f),
            radius = size.width * 0.68f
        ),
        center = Offset(size.width * 0.78f, size.height * 0.18f),
        radius = size.width * 0.68f
    )
    for (i in 0 until 20) {
        val progress = ((phase * (0.7f + (i % 4) * 0.15f)) + i * 0.17f) % 1f
        val baseX = ((i * 59 + 13) % 100) / 100f * size.width
        val x = baseX + sin((progress * 4f + i) * PI.toFloat()) * 24f
        val y = progress * (size.height + 24f) - 12f
        val alpha = (0.22f + 0.35f * sin(progress * PI.toFloat())) * intensity
        val petalR = 4.2f + (i % 3) * 1.6f
        val col = if (i % 4 == 0) theme.accentSecondary else theme.accentPrimary
        drawCircle(
            color = col.copy(alpha = alpha),
            radius = petalR,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawCryoCrystals(theme: GameTheme, phase: Float, intensity: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentPrimary.copy(alpha = 0.18f * intensity), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.3f),
            radius = size.width * 0.85f
        ),
        center = Offset(size.width * 0.5f, size.height * 0.3f),
        radius = size.width * 0.85f
    )
    val drift = sin(phase * 2f * PI.toFloat()) * 14f
    for (k in 0 until 4) {
        val cx = size.width * (0.2f + (k % 2) * 0.6f)
        val cy = size.height * (0.24f + (k / 2) * 0.48f) + if (k % 2 == 0) drift else -drift
        val rad = 36f + k * 14f
        val hex = Path().apply {
            for (v in 0 until 6) {
                val a = (-90.0 + v * 60.0 + phase * 30.0) * PI / 180.0
                val px = cx + (cos(a) * rad).toFloat()
                val py = cy + (sin(a) * rad).toFloat()
                if (v == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(hex, color = theme.accentPrimary.copy(alpha = 0.12f * intensity), style = Stroke(width = 1.8f))
    }
}

private fun DrawScope.drawSolarCorona(theme: GameTheme, phase: Float, intensity: Float) {
    val sunCenter = Offset(size.width * 0.5f, size.height * 0.24f)
    val pulseR = size.width * (0.36f + 0.04f * sin(phase * 2f * PI.toFloat()))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                theme.accentTertiary.copy(alpha = 0.24f * intensity),
                theme.accentSecondary.copy(alpha = 0.12f * intensity),
                Color.Transparent
            ),
            center = sunCenter,
            radius = pulseR * 1.9f
        ),
        center = sunCenter,
        radius = pulseR * 1.9f
    )
    for (ring in 1..3) {
        val r = pulseR * (0.55f + ring * 0.36f)
        drawCircle(
            color = theme.accentPrimary.copy(alpha = (0.18f - ring * 0.04f) * intensity),
            radius = r,
            center = sunCenter,
            style = Stroke(width = 2f)
        )
    }
}

private fun DrawScope.drawNebulaVortex(theme: GameTheme, phase: Float, intensity: Float) {
    val center = Offset(size.width * 0.5f, size.height * 0.45f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentTertiary.copy(alpha = 0.18f * intensity), Color.Transparent),
            center = Offset(size.width * 0.26f, size.height * 0.3f),
            radius = size.width * 0.72f
        ),
        center = Offset(size.width * 0.26f, size.height * 0.3f),
        radius = size.width * 0.72f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentSecondary.copy(alpha = 0.15f * intensity), Color.Transparent),
            center = Offset(size.width * 0.76f, size.height * 0.68f),
            radius = size.width * 0.68f
        ),
        center = Offset(size.width * 0.76f, size.height * 0.68f),
        radius = size.width * 0.68f
    )
    for (s in 0 until 24) {
        val angle = (s * 0.42f + phase * 2f * PI.toFloat())
        val dist = ((s + 3) / 27f) * size.width * 0.55f
        val x = center.x + cos(angle) * dist
        val y = center.y + sin(angle) * dist * 1.25f
        val alpha = (0.25f + 0.35f * ((sin(phase * 4f + s) + 1f) * 0.5f)) * intensity
        drawCircle(
            color = (if (s % 2 == 0) theme.accentPrimary else Color.White).copy(alpha = alpha),
            radius = if (s % 3 == 0) 2.4f else 1.6f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawImperialGold(theme: GameTheme, phase: Float, intensity: Float) {
    val shift = sin(phase * 2f * PI.toFloat()) * 16f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentSecondary.copy(alpha = 0.14f * intensity), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.18f + shift),
            radius = size.width * 0.75f
        ),
        center = Offset(size.width * 0.5f, size.height * 0.18f + shift),
        radius = size.width * 0.75f
    )
    val step = (size.width / 5f).coerceAtLeast(48f)
    var offset = -size.height
    while (offset < size.width + size.height) {
        drawLine(
            color = theme.accentPrimary.copy(alpha = 0.08f * intensity),
            start = Offset(offset, 0f),
            end = Offset(offset + size.height * 0.55f, size.height),
            strokeWidth = 1.4f
        )
        offset += step
    }
}

private fun DrawScope.drawPrismSpectrum(theme: GameTheme, phase: Float, intensity: Float) {
    val bands = theme.brickPalette
    bands.forEachIndexed { idx, col ->
        val angleDrift = sin((phase * 2f + idx * 0.35f) * PI.toFloat()) * size.width * 0.12f
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, col.copy(alpha = 0.14f * intensity), Color.Transparent)
            ),
            start = Offset(size.width * (0.1f + idx * 0.2f) + angleDrift, 0f),
            end = Offset(size.width * (0.85f - idx * 0.15f) - angleDrift, size.height),
            strokeWidth = 34f
        )
    }
    val cx = size.width * 0.5f
    val cy = size.height * 0.36f
    val r = size.width * 0.22f
    val diamond = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r * 0.75f, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r * 0.75f, cy)
        close()
    }
    drawPath(diamond, color = theme.accentPrimary.copy(alpha = 0.2f * intensity), style = Stroke(width = 2.2f))
}

private fun DrawScope.drawMaterialDynamic(theme: GameTheme, phase: Float, intensity: Float) {
    val angle = phase * 2f * PI.toFloat()
    val blobAlpha = if (theme.isLight) 0.16f * intensity else 0.18f * intensity

    val c1 = Offset(
        x = size.width * (0.28f + 0.08f * cos(angle)),
        y = size.height * (0.22f + 0.06f * sin(angle))
    )
    val c2 = Offset(
        x = size.width * (0.76f + 0.07f * sin(angle + 1.2f)),
        y = size.height * (0.56f + 0.07f * cos(angle + 1.2f))
    )
    val c3 = Offset(
        x = size.width * (0.38f + 0.06f * cos(angle + 2.4f)),
        y = size.height * (0.82f + 0.05f * sin(angle + 2.4f))
    )

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentPrimary.copy(alpha = blobAlpha), Color.Transparent),
            center = c1,
            radius = size.width * 0.72f
        ),
        center = c1,
        radius = size.width * 0.72f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentSecondary.copy(alpha = blobAlpha * 0.85f), Color.Transparent),
            center = c2,
            radius = size.width * 0.65f
        ),
        center = c2,
        radius = size.width * 0.65f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.accentTertiary.copy(alpha = blobAlpha * 0.75f), Color.Transparent),
            center = c3,
            radius = size.width * 0.58f
        ),
        center = c3,
        radius = size.width * 0.58f
    )
}
