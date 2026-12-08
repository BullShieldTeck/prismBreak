package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import com.example.engine.Brick
import com.example.engine.BrickType
import com.example.engine.GameConstants
import com.example.engine.GameRenderSnapshot
import com.example.ui.theme.GameTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PaddleStyle
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameArenaCanvas(
    snapshot: GameRenderSnapshot,
    theme: GameTheme,
    screenShakeEnabled: Boolean,
    bgPhase: Float,
    backgroundBitmap: ImageBitmap? = null,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val shakeRng = remember { Random(42) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val scale = minOf(
            size.width / GameConstants.WORLD_WIDTH,
            size.height / GameConstants.WORLD_HEIGHT
        )
        val arenaWidth = GameConstants.WORLD_WIDTH * scale
        val arenaHeight = GameConstants.WORLD_HEIGHT * scale
        val originX = (size.width - arenaWidth) * 0.5f
        val originY = (size.height - arenaHeight) * 0.5f

        val shakeMag = if (screenShakeEnabled) snapshot.shakeIntensity * scale else 0f
        val shakeDx = if (shakeMag > 0.2f) (shakeRng.nextFloat() - 0.5f) * 2f * shakeMag else 0f
        val shakeDy = if (shakeMag > 0.2f) (shakeRng.nextFloat() - 0.5f) * 2f * shakeMag else 0f

        // Background across full canvas
        drawThemeBackground(theme = theme, phase = bgPhase, intensity = 0.85f)

        withTransform({
            translate(left = originX + shakeDx, top = originY + shakeDy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            // Arena container background (custom center-cropped image without distortion, or glass tint)
            if (backgroundBitmap != null) {
                val clipArena = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            left = 0f,
                            top = 0f,
                            right = GameConstants.WORLD_WIDTH,
                            bottom = GameConstants.WORLD_HEIGHT,
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                    )
                }
                clipPath(clipArena) {
                    val imgW = backgroundBitmap.width.toFloat().coerceAtLeast(1f)
                    val imgH = backgroundBitmap.height.toFloat().coerceAtLeast(1f)
                    val cropScale = maxOf(
                        GameConstants.WORLD_WIDTH / imgW,
                        GameConstants.WORLD_HEIGHT / imgH
                    )
                    val drawW = (imgW * cropScale).toInt().coerceAtLeast(1)
                    val drawH = (imgH * cropScale).toInt().coerceAtLeast(1)
                    val dx = ((GameConstants.WORLD_WIDTH - drawW) * 0.5f).toInt()
                    val dy = ((GameConstants.WORLD_HEIGHT - drawH) * 0.5f).toInt()
                    drawImage(
                        image = backgroundBitmap,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize(drawW, drawH)
                    )
                    drawRect(
                        color = Color.Black.copy(alpha = 0.34f),
                        topLeft = Offset.Zero,
                        size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT)
                    )
                }
            } else {
                when (theme.bgStyle) {
                    com.example.ui.theme.ThemeBgStyle.AMOLED_PURE -> {
                        drawRoundRect(
                            color = Color.Black,
                            topLeft = Offset.Zero,
                            size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                    }
                    com.example.ui.theme.ThemeBgStyle.PURE_LIGHT -> {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset.Zero,
                            size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                    }
                    else -> {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.22f),
                            topLeft = Offset.Zero,
                            size = Size(GameConstants.WORLD_WIDTH, GameConstants.WORLD_HEIGHT),
                            cornerRadius = CornerRadius(18f, 18f)
                        )
                    }
                }
            }
            drawRoundRect(
                color = theme.borderGlow.copy(alpha = 0.55f),
                topLeft = Offset(2f, 2f),
                size = Size(GameConstants.WORLD_WIDTH - 4f, GameConstants.WORLD_HEIGHT - 4f),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 4f)
            )

            // Temporary bottom shield
            if (snapshot.timers.shieldRemaining > 0f) {
                val shieldAlpha = (0.65f + snapshot.shieldPulse * 0.35f).coerceIn(0f, 1f)
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            theme.shieldColor.copy(alpha = shieldAlpha),
                            (if (theme.isLight) theme.accentPrimary else Color.White).copy(alpha = shieldAlpha),
                            theme.shieldColor.copy(alpha = shieldAlpha),
                            Color.Transparent
                        )
                    ),
                    start = Offset(14f, GameConstants.SHIELD_Y),
                    end = Offset(GameConstants.WORLD_WIDTH - 14f, GameConstants.SHIELD_Y),
                    strokeWidth = 10f + snapshot.shieldPulse * 6f
                )
            }

            // Bricks
            for (brick in snapshot.bricks) {
                drawBrick(brick, theme, snapshot.frameTick, textMeasurer)
            }

            // Shockwaves
            for (sw in snapshot.shockwaves) {
                drawCircle(
                    color = sw.color.copy(alpha = sw.alpha.coerceIn(0f, 1f)),
                    radius = sw.radius,
                    center = Offset(sw.x, sw.y),
                    style = Stroke(width = 8f)
                )
            }

            // Falling Power-ups with crisp procedural icons
            for (cap in snapshot.powerUps) {
                drawPowerUpCapsule(
                    type = cap.type,
                    center = Offset(cap.x, cap.y),
                    radius = 25f
                )
            }

            // Lasers
            for (bolt in snapshot.lasers) {
                drawLine(
                    color = theme.accentSecondary,
                    start = Offset(bolt.x, bolt.y),
                    end = Offset(bolt.x, bolt.y + 26f),
                    strokeWidth = 6f
                )
                drawLine(
                    color = if (theme.isLight) theme.accentPrimary else Color.White,
                    start = Offset(bolt.x, bolt.y),
                    end = Offset(bolt.x, bolt.y + 20f),
                    strokeWidth = 2.5f
                )
            }

            // Paddle
            drawPaddle(snapshot, theme)

            // Balls & trails
            val isFire = snapshot.timers.fireballRemaining > 0f
            val activeBallColor = if (isFire) theme.fireballColor else theme.ballGlow
            for (ball in snapshot.balls) {
                if (!ball.isAttachedToPaddle) {
                    // Trail (only drawn when ball is in free flight, never when magnetized)
                    ball.trail.forEachIndexed { idx, (tx, ty) ->
                        val ratio = 1f - (idx / ball.trail.size.toFloat())
                        drawCircle(
                            color = activeBallColor.copy(alpha = ratio * 0.42f),
                            radius = ball.radius * ratio * 0.92f,
                            center = Offset(tx, ty)
                        )
                    }
                }
                // Outer halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            activeBallColor.copy(alpha = 0.72f),
                            Color.Transparent
                        ),
                        center = Offset(ball.x, ball.y),
                        radius = ball.radius * 2.4f
                    ),
                    radius = ball.radius * 2.4f,
                    center = Offset(ball.x, ball.y)
                )
                // Core sphere
                drawCircle(
                    color = if (isFire) Color(0xFFFFE066) else theme.ballCore,
                    radius = ball.radius,
                    center = Offset(ball.x, ball.y)
                )
                drawCircle(
                    color = activeBallColor,
                    radius = ball.radius,
                    center = Offset(ball.x, ball.y),
                    style = Stroke(width = 2.5f)
                )
            }

            // Particles
            for (p in snapshot.particles) {
                val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
                rotate(degrees = p.rotation, pivot = Offset(p.x, p.y)) {
                    drawRect(
                        color = p.color.copy(alpha = alpha),
                        topLeft = Offset(p.x - p.size * 0.5f, p.y - p.size * 0.5f),
                        size = Size(p.size, p.size * 0.7f)
                    )
                }
            }

            // Floating score/combo popups
            for (pop in snapshot.popups) {
                val alpha = (pop.life / pop.maxLife).coerceIn(0f, 1f)
                val layout = textMeasurer.measure(
                    text = pop.text,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = pop.color.copy(alpha = alpha)
                    )
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(pop.x - layout.size.width * 0.5f, pop.y)
                )
            }
        }
    }
}

private fun DrawScope.drawBrick(
    brick: Brick,
    theme: GameTheme,
    frameTick: Long,
    textMeasurer: TextMeasurer
) {
    val baseColor = when (brick.type) {
        BrickType.INDESTRUCTIBLE -> theme.armorColor
        BrickType.EXPLOSIVE -> theme.explosiveColor
        BrickType.BONUS_GUARANTEED -> theme.bonusColor
        BrickType.REGENERATING -> theme.regenColor
        BrickType.BOSS_CORE -> theme.accentSecondary
        BrickType.BOSS_SHIELD -> theme.accentTertiary
        else -> theme.brickPalette[brick.colorIndex % theme.brickPalette.size]
    }

    val pulse = if (brick.type == BrickType.EXPLOSIVE || brick.type == BrickType.BOSS_CORE || brick.type == BrickType.BONUS_GUARANTEED) {
        0.82f + 0.18f * sin(frameTick * 0.12f)
    } else 1f

    val topLeft = Offset(brick.x, brick.y)
    val brickSize = Size(brick.width, brick.height)
    val corner = CornerRadius(if (brick.type == BrickType.BOSS_CORE) 12f else 8f, if (brick.type == BrickType.BOSS_CORE) 12f else 8f)

    // Subtle glow behind special bricks
    if (brick.type == BrickType.BOSS_CORE || brick.type == BrickType.EXPLOSIVE || brick.type == BrickType.BONUS_GUARANTEED) {
        drawRoundRect(
            color = baseColor.copy(alpha = 0.25f * pulse),
            topLeft = topLeft - Offset(4f, 4f),
            size = Size(brick.width + 8f, brick.height + 8f),
            cornerRadius = CornerRadius(12f, 12f)
        )
    }

    // Brick body
    val fillTop = baseColor.copy(alpha = 0.92f * pulse)
    val fillBottom = baseColor.copy(alpha = 0.52f * pulse)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(fillTop, fillBottom),
            startY = brick.y,
            endY = brick.y + brick.height
        ),
        topLeft = topLeft,
        size = brickSize,
        cornerRadius = corner
    )

    // Hit flash
    if (brick.hitFlash > 0.05f) {
        drawRoundRect(
            color = Color.White.copy(alpha = brick.hitFlash * 0.7f),
            topLeft = topLeft,
            size = brickSize,
            cornerRadius = corner
        )
    }

    // Top specular glass highlight
    drawRoundRect(
        color = Color.White.copy(alpha = 0.35f),
        topLeft = Offset(brick.x + 4f, brick.y + 3f),
        size = Size(brick.width - 8f, 6f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    // Border
    drawRoundRect(
        color = if (brick.type == BrickType.INDESTRUCTIBLE) Color.White.copy(alpha = 0.45f) else baseColor,
        topLeft = topLeft,
        size = brickSize,
        cornerRadius = corner,
        style = Stroke(width = if (brick.type == BrickType.INDESTRUCTIBLE || brick.type == BrickType.BOSS_CORE) 3f else 1.8f)
    )

    // Visible procedural cracks for multi-hit / damaged bricks
    if (brick.maxHp > 1 && brick.hp < brick.maxHp && brick.type != BrickType.INDESTRUCTIBLE) {
        val damageRatio = 1f - (brick.hp.toFloat() / brick.maxHp.toFloat())
        val crackPath = Path().apply {
            moveTo(brick.x + brick.width * 0.22f, brick.y + 2f)
            lineTo(brick.x + brick.width * 0.38f, brick.y + brick.height * 0.52f)
            lineTo(brick.x + brick.width * 0.56f, brick.y + brick.height * 0.44f)
            if (damageRatio >= 0.45f) {
                lineTo(brick.x + brick.width * 0.74f, brick.y + brick.height - 2f)
            }
        }
        drawPath(
            path = crackPath,
            color = Color.Black.copy(alpha = 0.65f),
            style = Stroke(width = 2.6f)
        )
    }

    // Special icons / markers
    when (brick.type) {
        BrickType.INDESTRUCTIBLE -> {
            drawCircle(Color.White.copy(alpha = 0.45f), 3.5f, Offset(brick.x + 10f, brick.centerY))
            drawCircle(Color.White.copy(alpha = 0.45f), 3.5f, Offset(brick.x + brick.width - 10f, brick.centerY))
        }
        BrickType.EXPLOSIVE -> {
            val layout = textMeasurer.measure(
                text = "✦",
                style = TextStyle(fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
            )
            drawText(layout, topLeft = Offset(brick.centerX - layout.size.width * 0.5f, brick.centerY - layout.size.height * 0.5f))
        }
        BrickType.BONUS_GUARANTEED -> {
            val layout = textMeasurer.measure(
                text = "★",
                style = TextStyle(fontSize = 18.sp, color = Color(0xFF0A0D18), fontWeight = FontWeight.Bold)
            )
            drawText(layout, topLeft = Offset(brick.centerX - layout.size.width * 0.5f, brick.centerY - layout.size.height * 0.5f))
        }
        BrickType.MOVING -> {
            val layout = textMeasurer.measure(
                text = "↔",
                style = TextStyle(fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
            )
            drawText(layout, topLeft = Offset(brick.centerX - layout.size.width * 0.5f, brick.centerY - layout.size.height * 0.5f))
        }
        BrickType.REGENERATING -> {
            val layout = textMeasurer.measure(
                text = "↻",
                style = TextStyle(fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
            )
            drawText(layout, topLeft = Offset(brick.centerX - layout.size.width * 0.5f, brick.centerY - layout.size.height * 0.5f))
        }
        BrickType.BOSS_CORE -> {
            val layout = textMeasurer.measure(
                text = "${brick.hp}",
                style = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            )
            drawText(layout, topLeft = Offset(brick.centerX - layout.size.width * 0.5f, brick.centerY - layout.size.height * 0.5f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawPaddle(snapshot: GameRenderSnapshot, theme: GameTheme) {
    val paddle = snapshot.paddle
    val topLeft = Offset(paddle.x, paddle.y)
    val pSize = Size(paddle.width, paddle.height)

    // Magnet or Laser aura
    val auraColor = when {
        snapshot.timers.laserRemaining > 0f -> theme.accentSecondary
        snapshot.timers.magnetRemaining > 0f -> Color(0xFFA855F7)
        else -> theme.paddleEdge
    }

    drawRoundRect(
        color = auraColor.copy(alpha = 0.28f),
        topLeft = topLeft - Offset(6f, 6f),
        size = Size(paddle.width + 12f, paddle.height + 12f),
        cornerRadius = CornerRadius(18f, 18f)
    )

    val gradient = when (theme.paddleStyle) {
        PaddleStyle.CHROME_RETRO -> Brush.verticalGradient(
            listOf(Color.White, theme.paddleEdge, Color(0xFF1F1033)),
            startY = paddle.y,
            endY = paddle.y + paddle.height
        )
        PaddleStyle.GLASS_BLADE -> Brush.horizontalGradient(
            listOf(theme.paddleEdge, theme.paddleCore, theme.paddleEdge),
            startX = paddle.x,
            endX = paddle.x + paddle.width
        )
        else -> Brush.horizontalGradient(
            listOf(theme.paddleEdge, theme.paddleCore, theme.paddleEdge),
            startX = paddle.x,
            endX = paddle.x + paddle.width
        )
    }

    drawRoundRect(
        brush = gradient,
        topLeft = topLeft,
        size = pSize,
        cornerRadius = CornerRadius(13f, 13f)
    )
    drawRoundRect(
        color = if (theme.isLight) theme.paddleCore.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.65f),
        topLeft = topLeft,
        size = pSize,
        cornerRadius = CornerRadius(13f, 13f),
        style = Stroke(width = 2f)
    )

    // Laser turrets when active
    if (snapshot.timers.laserRemaining > 0f) {
        drawRect(
            color = theme.accentSecondary,
            topLeft = Offset(paddle.x + 12f, paddle.y - 10f),
            size = Size(10f, 12f)
        )
        drawRect(
            color = theme.accentSecondary,
            topLeft = Offset(paddle.x + paddle.width - 22f, paddle.y - 10f),
            size = Size(10f, 12f)
        )
    }
}
