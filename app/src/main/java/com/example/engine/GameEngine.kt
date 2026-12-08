package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GameTheme
import com.example.ui.theme.GameThemes
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

data class PendingStatsDelta(
    val bricksBrokenDelta: Int,
    val maxCombo: Int,
    val powerUpsDelta: Int,
    val bossesDefeatedDelta: Int,
    val isEndless: Boolean,
    val endlessScore: Int,
    val endlessWave: Int
)

class GameEngine(
    private val onSoundEvent: (GameSoundEvent) -> Unit = {},
    private val onHapticLight: () -> Unit = {},
    private val onHapticMedium: () -> Unit = {},
    private val onHapticHeavy: () -> Unit = {},
    private val onLevelVictory: (level: Int, stars: Int, score: Int, bricksBrokenDelta: Int, maxCombo: Int, powerUpsDelta: Int, isBoss: Boolean) -> Unit = { _, _, _, _, _, _, _ -> },
    private val onEndlessGameOver: (score: Int, wave: Int, bricksBrokenDelta: Int, maxCombo: Int, powerUpsDelta: Int) -> Unit = { _, _, _, _, _ -> }
) {
    private val rnd = Random(System.nanoTime())
    private var nextEntityId = 1

    private var theme: GameTheme = GameThemes.NeonCyber
    private var status: GameStatus = GameStatus.READY_TO_LAUNCH
    private var isEndlessMode: Boolean = false
    private var levelMeta: LevelMetadata? = null
    private var endlessWave: Int = 1

    private var score: Int = 0
    private var bestScore: Int = 0
    private var lives: Int = 3
    private var livesLostRun: Int = 0
    private var combo: Int = 0
    private var maxCombo: Int = 0
    private var comboDecayTimer: Float = 0f
    private var bricksBrokenRun: Int = 0
    private var flushedBricksRun: Int = 0
    private var powerUpsCollectedRun: Int = 0
    private var flushedPowerUpsRun: Int = 0
    private var bossesDefeatedRun: Int = 0
    private var flushedBossesRun: Int = 0
    private var totalBreakableBricks: Int = 1
    private var tiltInputX: Float = 0f

    private val paddle = Paddle()
    private val balls = mutableListOf<Ball>()
    private val bricks = mutableListOf<Brick>()
    private val powerUps = mutableListOf<FallingPowerUp>()
    private val lasers = mutableListOf<LaserBolt>()
    private val particles = mutableListOf<Particle>()
    private val shockwaves = mutableListOf<Shockwave>()
    private val popups = mutableListOf<FloatingPopup>()

    private var fireballTimer = 0f
    private var wideTimer = 0f
    private var shrinkTimer = 0f
    private var magnetTimer = 0f
    private var laserTimer = 0f
    private var shieldTimer = 0f
    private var slowTimer = 0f
    private var speedSurgeTimer = 0f
    private var chainBombCharges = 0

    private var laserCooldown = 0f
    private var bossActionTimer = 0f
    private var shakeIntensity = 0f
    private var shieldPulse = 0f
    private var accumulator = 0f
    private var frameTick = 0L

    fun updateTheme(newTheme: GameTheme) {
        theme = newTheme
    }

    fun startCampaignLevel(levelNumber: Int, bestScoreForLevel: Int) {
        isEndlessMode = false
        bestScore = bestScoreForLevel
        score = 0
        lives = 3
        livesLostRun = 0
        combo = 0
        maxCombo = 0
        bricksBrokenRun = 0
        flushedBricksRun = 0
        powerUpsCollectedRun = 0
        flushedPowerUpsRun = 0
        bossesDefeatedRun = 0
        flushedBossesRun = 0
        endlessWave = 1
        loadCampaignLayout(levelNumber)
    }

    fun startEndlessMode(bestEndlessScore: Int) {
        isEndlessMode = true
        bestScore = bestEndlessScore
        score = 0
        lives = 3
        livesLostRun = 0
        combo = 0
        maxCombo = 0
        bricksBrokenRun = 0
        flushedBricksRun = 0
        powerUpsCollectedRun = 0
        flushedPowerUpsRun = 0
        bossesDefeatedRun = 0
        flushedBossesRun = 0
        endlessWave = 1
        loadEndlessWave(1)
    }

    fun consumePendingStatsDelta(): PendingStatsDelta {
        val bricksDelta = (bricksBrokenRun - flushedBricksRun).coerceAtLeast(0)
        val powerUpsDelta = (powerUpsCollectedRun - flushedPowerUpsRun).coerceAtLeast(0)
        val bossesDelta = (bossesDefeatedRun - flushedBossesRun).coerceAtLeast(0)
        flushedBricksRun = bricksBrokenRun
        flushedPowerUpsRun = powerUpsCollectedRun
        flushedBossesRun = bossesDefeatedRun
        return PendingStatsDelta(
            bricksBrokenDelta = bricksDelta,
            maxCombo = maxCombo,
            powerUpsDelta = powerUpsDelta,
            bossesDefeatedDelta = bossesDelta,
            isEndless = isEndlessMode,
            endlessScore = score,
            endlessWave = endlessWave
        )
    }

    private fun loadCampaignLayout(levelNumber: Int) {
        val definition = LevelCatalog.getLevel(levelNumber)
        levelMeta = definition.meta
        bricks.clear()
        bricks.addAll(definition.bricks.map { it.copy() })
        totalBreakableBricks = bricks.count { it.isRequiredToClear }.coerceAtLeast(1)
        resetArenaForServe()
    }

    private fun loadEndlessWave(wave: Int) {
        endlessWave = wave
        val definition = LevelCatalog.generateEndlessWave(wave, rnd)
        levelMeta = definition.meta
        bricks.clear()
        bricks.addAll(definition.bricks.map { it.copy() })
        totalBreakableBricks = bricks.count { it.isRequiredToClear }.coerceAtLeast(1)
        resetArenaForServe()
    }

    private fun resetArenaForServe() {
        clearPowerUpTimers()
        powerUps.clear()
        lasers.clear()
        particles.clear()
        shockwaves.clear()
        popups.clear()

        paddle.width = GameConstants.PADDLE_DEFAULT_WIDTH
        paddle.x = (GameConstants.WORLD_WIDTH - paddle.width) * 0.5f
        paddle.lastVelocityX = 0f

        balls.clear()
        balls.add(createAttachedBall(offsetX = 0f))
        bossActionTimer = 4.5f
        shakeIntensity = 0f
        shieldPulse = 0f
        status = GameStatus.READY_TO_LAUNCH
    }

    private fun clearPowerUpTimers() {
        fireballTimer = 0f
        wideTimer = 0f
        shrinkTimer = 0f
        magnetTimer = 0f
        laserTimer = 0f
        shieldTimer = 0f
        slowTimer = 0f
        speedSurgeTimer = 0f
        chainBombCharges = 0
        laserCooldown = 0f
    }

    private fun createAttachedBall(offsetX: Float): Ball {
        return Ball(
            id = nextEntityId++,
            x = (paddle.centerX + offsetX).coerceIn(GameConstants.BALL_RADIUS + 8f, GameConstants.WORLD_WIDTH - GameConstants.BALL_RADIUS - 8f),
            y = paddle.y - GameConstants.BALL_RADIUS - 1f,
            vx = 0f,
            vy = 0f,
            isAttachedToPaddle = true,
            attachedOffsetX = offsetX
        )
    }

    fun setTiltInput(normalizedX: Float) {
        tiltInputX = normalizedX
    }

    fun movePaddleBy(deltaWorldX: Float) {
        if (status == GameStatus.PAUSED ||
            status == GameStatus.VICTORY ||
            status == GameStatus.CAMPAIGN_COMPLETE ||
            status == GameStatus.GAME_OVER
        ) return

        val oldX = paddle.x
        paddle.x = (paddle.x + deltaWorldX).coerceIn(10f, GameConstants.WORLD_WIDTH - paddle.width - 10f)
        val actualDelta = paddle.x - oldX
        paddle.lastVelocityX = (actualDelta / GameConstants.FIXED_DT).coerceIn(-2200f, 2200f)

        for (ball in balls) {
            if (ball.isAttachedToPaddle) {
                ball.x = (paddle.centerX + ball.attachedOffsetX)
                    .coerceIn(ball.radius + 8f, GameConstants.WORLD_WIDTH - ball.radius - 8f)
                ball.y = paddle.y - ball.radius - 1f
            }
        }
    }

    fun onTapAction() {
        when (status) {
            GameStatus.READY_TO_LAUNCH -> {
                launchAttachedBalls()
                status = GameStatus.PLAYING
            }
            GameStatus.PLAYING -> {
                val hadAttached = balls.any { it.isAttachedToPaddle }
                if (hadAttached) {
                    launchAttachedBalls()
                } else if (laserTimer > 0f && laserCooldown <= 0f) {
                    fireLasers()
                }
            }
            else -> Unit
        }
    }

    fun pause() {
        if (status == GameStatus.PLAYING || status == GameStatus.READY_TO_LAUNCH) {
            status = GameStatus.PAUSED
        }
    }

    fun resume() {
        if (status == GameStatus.PAUSED) {
            status = if (balls.all { it.isAttachedToPaddle }) {
                GameStatus.READY_TO_LAUNCH
            } else {
                GameStatus.PLAYING
            }
        }
    }

    private fun launchAttachedBalls() {
        val speed = currentTargetSpeed()
        for (ball in balls) {
            if (ball.isAttachedToPaddle) {
                val ratio = (ball.attachedOffsetX / (paddle.width * 0.5f)).coerceIn(-0.85f, 0.85f)
                val angle = if (abs(ratio) < 0.08f) {
                    (if (rnd.nextBoolean()) 1f else -1f) * 0.24f
                } else {
                    ratio * (58f * PI.toFloat() / 180f)
                }
                ball.vx = sin(angle) * speed
                ball.vy = -cos(angle) * speed
                ball.isAttachedToPaddle = false
                ball.flatFlightTimer = 0f
                ball.wallBouncesSinceHit = 0
            }
        }
        onSoundEvent(GameSoundEvent.PaddleHit)
        onHapticLight()
    }

    private fun currentTargetSpeed(): Float {
        val base = levelMeta?.baseSpeed ?: GameConstants.BASE_BALL_SPEED
        val slowFactor = if (slowTimer > 0f) 0.72f else 1f
        val surgeFactor = if (speedSurgeTimer > 0f) 1.32f else 1f
        return (base * slowFactor * surgeFactor).coerceIn(430f, 1520f)
    }

    fun step(deltaSeconds: Float) {
        frameTick++
        val clampedDt = deltaSeconds.coerceIn(0f, 0.05f)
        shakeIntensity = max(0f, shakeIntensity - clampedDt * 28f)
        shieldPulse = max(0f, shieldPulse - clampedDt * 2.5f)

        updateVisualEffects(clampedDt)

        if (status != GameStatus.PLAYING) {
            if (status == GameStatus.READY_TO_LAUNCH && abs(tiltInputX) > 0.01f) {
                movePaddleBy(tiltInputX * 1250f * clampedDt)
            } else {
                paddle.lastVelocityX *= 0.8f
            }
            return
        }

        accumulator += clampedDt
        var subIterations = 0
        while (accumulator >= GameConstants.FIXED_DT && subIterations < 6) {
            if (abs(tiltInputX) > 0.01f) {
                movePaddleBy(tiltInputX * 1250f * GameConstants.FIXED_DT)
            }
            stepSimulation(GameConstants.FIXED_DT)
            accumulator -= GameConstants.FIXED_DT
            subIterations++
        }
        if (subIterations >= 6) accumulator = 0f
        paddle.lastVelocityX *= 0.88f
    }

    private fun stepSimulation(dt: Float) {
        updateTimers(dt)
        updatePaddleWidth()
        updateMovingAndRegenBricks(dt)
        updateBossBehavior(dt)
        updateLasers(dt)
        updatePowerUps(dt)
        updateBalls(dt)
        checkWaveOrLevelCompletion()
    }

    private fun updateTimers(dt: Float) {
        if (fireballTimer > 0f) fireballTimer = max(0f, fireballTimer - dt)
        if (wideTimer > 0f) wideTimer = max(0f, wideTimer - dt)
        if (shrinkTimer > 0f) shrinkTimer = max(0f, shrinkTimer - dt)
        if (magnetTimer > 0f) magnetTimer = max(0f, magnetTimer - dt)
        if (laserTimer > 0f) {
            laserTimer = max(0f, laserTimer - dt)
            laserCooldown -= dt
            if (laserCooldown <= 0f) {
                fireLasers()
                laserCooldown = 0.34f
            }
        }
        if (shieldTimer > 0f) shieldTimer = max(0f, shieldTimer - dt)
        if (slowTimer > 0f) slowTimer = max(0f, slowTimer - dt)
        if (speedSurgeTimer > 0f) speedSurgeTimer = max(0f, speedSurgeTimer - dt)

        if (combo > 0) {
            comboDecayTimer -= dt
            if (comboDecayTimer <= 0f) {
                combo = 0
            }
        }
    }

    private fun updatePaddleWidth() {
        val targetWidth = when {
            wideTimer > 0f && shrinkTimer <= 0f -> GameConstants.PADDLE_WIDE_WIDTH
            shrinkTimer > 0f && wideTimer <= 0f -> GameConstants.PADDLE_SHRINK_WIDTH
            else -> GameConstants.PADDLE_DEFAULT_WIDTH
        }
        if (abs(paddle.width - targetWidth) > 0.5f) {
            val center = paddle.centerX
            paddle.width += (targetWidth - paddle.width) * 0.16f
            paddle.x = (center - paddle.width * 0.5f)
                .coerceIn(10f, GameConstants.WORLD_WIDTH - paddle.width - 10f)
        }
    }

    private fun updateMovingAndRegenBricks(dt: Float) {
        for (brick in bricks) {
            if (brick.hitFlash > 0f) {
                brick.hitFlash = max(0f, brick.hitFlash - dt * 5f)
            }
            if (brick.type == BrickType.MOVING || brick.type == BrickType.BOSS_CORE || brick.type == BrickType.BOSS_SHIELD) {
                if (abs(brick.vx) > 0.1f) {
                    brick.x += brick.vx * dt
                    if (brick.x <= brick.minX) {
                        brick.x = brick.minX
                        brick.vx = abs(brick.vx)
                    } else if (brick.x + brick.width >= brick.maxX) {
                        brick.x = brick.maxX - brick.width
                        brick.vx = -abs(brick.vx)
                    }
                }
            }
            if (brick.type == BrickType.REGENERATING && brick.hp in 1 until brick.maxHp) {
                brick.regenTimer += dt
                if (brick.regenTimer >= 5.5f) {
                    brick.hp = (brick.hp + 1).coerceAtMost(brick.maxHp)
                    brick.regenTimer = 0f
                    spawnPopup(brick.centerX, brick.y, "RÉGÉN+", theme.regenColor)
                }
            }
        }
    }

    private fun updateBossBehavior(dt: Float) {
        val meta = levelMeta ?: return
        if (!meta.isBoss) return
        val bossCores = bricks.filter { it.type == BrickType.BOSS_CORE }
        if (bossCores.isEmpty()) return

        bossActionTimer -= dt
        if (bossActionTimer <= 0f) {
            bossActionTimer = 6.0f
            // Boss emits a pulse and restores 1 shield brick or drops a tactical power-up
            val core = bossCores.random(rnd)
            shockwaves.add(
                Shockwave(
                    x = core.centerX,
                    y = core.centerY,
                    radius = 20f,
                    maxRadius = 210f,
                    alpha = 0.7f,
                    color = theme.accentSecondary
                )
            )
            // Restore HP to damaged shield if present
            val damagedShield = bricks.firstOrNull { it.type == BrickType.BOSS_SHIELD && it.hp < it.maxHp }
            if (damagedShield != null) {
                damagedShield.hp += 1
                spawnPopup(damagedShield.centerX, damagedShield.y, "BOUCLIER +1", theme.accentSecondary)
            }
        }
    }

    private fun fireLasers() {
        lasers.add(LaserBolt(nextEntityId++, paddle.x + 18f, paddle.y - 12f))
        lasers.add(LaserBolt(nextEntityId++, paddle.x + paddle.width - 18f, paddle.y - 12f))
        onSoundEvent(GameSoundEvent.LaserFired)
    }

    private fun updateLasers(dt: Float) {
        val iter = lasers.iterator()
        while (iter.hasNext()) {
            val bolt = iter.next()
            bolt.y += bolt.vy * dt
            if (bolt.y < -20f) {
                iter.remove()
                continue
            }
            val hitBrick = bricks.firstOrNull { b ->
                bolt.x in (b.x - 4f)..(b.x + b.width + 4f) &&
                    bolt.y in b.y..(b.y + b.height)
            }
            if (hitBrick != null) {
                iter.remove()
                damageBrick(hitBrick, isFireball = false, isExplosion = false)
            }
        }
    }

    private fun updatePowerUps(dt: Float) {
        val iter = powerUps.iterator()
        while (iter.hasNext()) {
            val cap = iter.next()
            cap.y += cap.vy * dt
            if (cap.y - cap.height * 0.5f > GameConstants.WORLD_HEIGHT + 30f) {
                iter.remove()
                continue
            }
            val overlapsX = cap.x + cap.width * 0.5f >= paddle.x - 8f &&
                cap.x - cap.width * 0.5f <= paddle.x + paddle.width + 8f
            val overlapsY = cap.y + cap.height * 0.5f >= paddle.y - 8f &&
                cap.y - cap.height * 0.5f <= paddle.y + paddle.height + 12f
            if (overlapsX && overlapsY) {
                applyPowerUp(cap.type)
                spawnBurst(cap.x, cap.y, cap.type.badgeColor, count = 12)
                spawnPopup(cap.x, paddle.y - 28f, cap.type.label, cap.type.badgeColor)
                iter.remove()
            }
        }
    }

    private fun applyPowerUp(type: PowerUpType) {
        powerUpsCollectedRun++
        if (!type.isMalus) {
            addScore(100)
        }
        onSoundEvent(GameSoundEvent.PowerUpCollected(type.isMalus))
        if (type.isMalus) onHapticMedium() else onHapticLight()

        when (type) {
            PowerUpType.MULTI_BALL -> spawnExtraBalls(2)
            PowerUpType.FIREBALL -> fireballTimer = 8.5f
            PowerUpType.WIDE_PADDLE -> {
                wideTimer = 14f
                shrinkTimer = 0f
            }
            PowerUpType.MAGNET -> magnetTimer = 14f
            PowerUpType.LASER -> {
                laserTimer = 10f
                laserCooldown = 0.05f
            }
            PowerUpType.CHAIN_BOMB -> chainBombCharges += 2
            PowerUpType.SHIELD -> shieldTimer = 14f
            PowerUpType.SLOW_BALL -> {
                slowTimer = 11f
                speedSurgeTimer = 0f
            }
            PowerUpType.EXTRA_LIFE -> {
                lives = (lives + 1).coerceAtMost(6)
            }
            PowerUpType.SHRINK_PADDLE -> {
                shrinkTimer = 10f
                wideTimer = 0f
            }
            PowerUpType.SPEED_SURGE -> {
                speedSurgeTimer = 10f
                slowTimer = 0f
            }
        }
        score += when {
            !type.isMalus -> 100
            type == PowerUpType.SPEED_SURGE -> 150
            else -> 0
        }
        if (score > bestScore) bestScore = score
    }

    private fun spawnExtraBalls(count: Int) {
        val source = balls.firstOrNull { !it.isAttachedToPaddle } ?: balls.firstOrNull() ?: return
        val speed = currentTargetSpeed()
        val baseAngle = if (source.isAttachedToPaddle) -PI.toFloat() / 2f else atan2(source.vy, source.vx)
        repeat(count) { idx ->
            if (balls.size >= 9) return@repeat
            val spread = if (idx % 2 == 0) 0.34f else -0.34f
            val angle = baseAngle + spread * (1 + idx / 2)
            var nvx = cos(angle) * speed
            var nvy = sin(angle) * speed
            if (abs(nvy) < speed * 0.25f) {
                nvy = if (nvy >= 0f) speed * 0.32f else -speed * 0.32f
                val norm = hypot(nvx, nvy)
                nvx = (nvx / norm) * speed
                nvy = (nvy / norm) * speed
            }
            balls.add(
                Ball(
                    id = nextEntityId++,
                    x = source.x,
                    y = source.y,
                    vx = nvx,
                    vy = nvy
                )
            )
        }
    }

    private fun updateBalls(dt: Float) {
        val targetSpeed = currentTargetSpeed()
        val removedBallIds = mutableListOf<Int>()

        for (ball in balls) {
            if (ball.isAttachedToPaddle) {
                if (ball.trail.isNotEmpty()) ball.trail.clear()
                ball.x = (paddle.centerX + ball.attachedOffsetX)
                    .coerceIn(ball.radius + 8f, GameConstants.WORLD_WIDTH - ball.radius - 8f)
                ball.y = paddle.y - ball.radius - 1f
                continue
            }

            // Smoothly normalize speed toward currentTargetSpeed
            val currentMag = hypot(ball.vx, ball.vy).coerceAtLeast(1f)
            val blendedSpeed = currentMag + (targetSpeed - currentMag) * 0.12f
            ball.vx = (ball.vx / currentMag) * blendedSpeed
            ball.vy = (ball.vy / currentMag) * blendedSpeed

            // Anti-infinite horizontal loop safeguard
            if (abs(ball.vy) < blendedSpeed * 0.16f) {
                ball.flatFlightTimer += dt
                if (ball.flatFlightTimer > 1.2f || ball.wallBouncesSinceHit >= 4) {
                    val pushDir = if (ball.y < GameConstants.WORLD_HEIGHT * 0.48f) 1f else -1f
                    ball.vy = pushDir * blendedSpeed * 0.32f
                    val newMag = hypot(ball.vx, ball.vy)
                    ball.vx = (ball.vx / newMag) * blendedSpeed
                    ball.vy = (ball.vy / newMag) * blendedSpeed
                    ball.flatFlightTimer = 0f
                    ball.wallBouncesSinceHit = 0
                }
            } else {
                ball.flatFlightTimer = max(0f, ball.flatFlightTimer - dt * 0.5f)
            }

            // Sub-stepping prevents brick tunneling even at extreme speeds
            val travelDist = hypot(ball.vx * dt, ball.vy * dt)
            val subSteps = (travelDist / (ball.radius * 0.42f)).toInt().coerceIn(1, 10)
            val subDt = dt / subSteps

            for (s in 0 until subSteps) {
                ball.x += ball.vx * subDt
                ball.y += ball.vy * subDt

                // Left / Right walls
                if (ball.x - ball.radius <= 0f) {
                    ball.x = ball.radius
                    ball.vx = abs(ball.vx)
                    ball.wallBouncesSinceHit++
                    onSoundEvent(GameSoundEvent.WallHit)
                } else if (ball.x + ball.radius >= GameConstants.WORLD_WIDTH) {
                    ball.x = GameConstants.WORLD_WIDTH - ball.radius
                    ball.vx = -abs(ball.vx)
                    ball.wallBouncesSinceHit++
                    onSoundEvent(GameSoundEvent.WallHit)
                }

                // Top ceiling
                if (ball.y - ball.radius <= 0f) {
                    ball.y = ball.radius
                    ball.vy = abs(ball.vy)
                    ball.wallBouncesSinceHit++
                    onSoundEvent(GameSoundEvent.WallHit)
                }

                // Bottom temporary shield
                if (shieldTimer > 0f && ball.vy > 0f &&
                    ball.y + ball.radius >= GameConstants.SHIELD_Y &&
                    ball.y - ball.radius <= GameConstants.SHIELD_Y + 14f
                ) {
                    ball.y = GameConstants.SHIELD_Y - ball.radius
                    ball.vy = -abs(ball.vy)
                    shieldPulse = 1f
                    onSoundEvent(GameSoundEvent.ShieldDeflect)
                    onHapticLight()
                    spawnBurst(ball.x, GameConstants.SHIELD_Y, theme.shieldColor, count = 8)
                }

                // Paddle collision
                if (ball.vy > 0f &&
                    ball.y + ball.radius >= paddle.y &&
                    ball.y - ball.radius <= paddle.y + paddle.height &&
                    ball.x + ball.radius >= paddle.x &&
                    ball.x - ball.radius <= paddle.x + paddle.width
                ) {
                    handlePaddleBounce(ball)
                    if (ball.isAttachedToPaddle) break
                }

                // Brick collisions
                handleBrickCollisionsForSubStep(ball)
            }

            // Record trail point
            ball.trail.add(0, ball.x to ball.y)
            while (ball.trail.size > 12) {
                ball.trail.removeAt(ball.trail.lastIndex)
            }

            if (ball.y - ball.radius > GameConstants.WORLD_HEIGHT + 30f) {
                removedBallIds.add(ball.id)
            }
        }

        if (removedBallIds.isNotEmpty()) {
            balls.removeAll { it.id in removedBallIds }
            if (balls.isEmpty()) {
                handleAllBallsLost()
            }
        }
    }

    private fun handlePaddleBounce(ball: Ball) {
        ball.wallBouncesSinceHit = 0
        ball.flatFlightTimer = 0f
        combo = 0

        if (magnetTimer > 0f) {
            ball.isAttachedToPaddle = true
            ball.trail.clear()
            ball.attachedOffsetX = (ball.x - paddle.centerX)
                .coerceIn(-paddle.width * 0.44f, paddle.width * 0.44f)
            ball.vx = 0f
            ball.vy = 0f
            ball.y = paddle.y - ball.radius - 1f
            onSoundEvent(GameSoundEvent.PaddleHit)
            onHapticLight()
            return
        }

        val speed = currentTargetSpeed()
        val hitRatio = ((ball.x - paddle.centerX) / (paddle.width * 0.5f)).coerceIn(-1f, 1f)
        val maxAngleRad = 64f * PI.toFloat() / 180f
        val angle = hitRatio * maxAngleRad
        val spinBoost = (paddle.lastVelocityX * 0.06f).coerceIn(-110f, 110f)

        var newVx = sin(angle) * speed + spinBoost
        var newVy = -cos(angle) * speed
        if (abs(newVy) < speed * 0.25f) {
            newVy = -speed * 0.28f
        }
        val mag = hypot(newVx, newVy)
        ball.vx = (newVx / mag) * speed
        ball.vy = (newVy / mag) * speed
        ball.y = paddle.y - ball.radius - 1f

        onSoundEvent(GameSoundEvent.PaddleHit)
        onHapticLight()
        spawnBurst(ball.x, paddle.y, theme.paddleEdge, count = 6)
    }

    private fun handleBrickCollisionsForSubStep(ball: Ball) {
        val isFire = fireballTimer > 0f
        // Find closest intersecting brick
        var hitBrick: Brick? = null
        var minDistSq = Float.MAX_VALUE
        var bestDx = 0f
        var bestDy = 0f

        for (brick in bricks) {
            val closestX = ball.x.coerceIn(brick.x, brick.x + brick.width)
            val closestY = ball.y.coerceIn(brick.y, brick.y + brick.height)
            val dx = ball.x - closestX
            val dy = ball.y - closestY
            val distSq = dx * dx + dy * dy
            if (distSq <= ball.radius * ball.radius && distSq < minDistSq) {
                minDistSq = distSq
                hitBrick = brick
                bestDx = dx
                bestDy = dy
            }
        }

        val target = hitBrick ?: return
        ball.wallBouncesSinceHit = 0
        ball.flatFlightTimer = 0f

        val shouldBounce = !isFire || (target.type == BrickType.BOSS_CORE)
        if (shouldBounce) {
            val overlapLeft = (ball.x + ball.radius) - target.x
            val overlapRight = (target.x + target.width) - (ball.x - ball.radius)
            val overlapTop = (ball.y + ball.radius) - target.y
            val overlapBottom = (target.y + target.height) - (ball.y - ball.radius)
            val minHoriz = min(overlapLeft, overlapRight)
            val minVert = min(overlapTop, overlapBottom)

            if (abs(bestDx) > abs(bestDy) || minHoriz < minVert) {
                ball.vx = if (ball.x < target.centerX) -abs(ball.vx) else abs(ball.vx)
                ball.x = if (ball.vx < 0f) target.x - ball.radius - 0.5f else target.x + target.width + ball.radius + 0.5f
            } else {
                ball.vy = if (ball.y < target.centerY) -abs(ball.vy) else abs(ball.vy)
                ball.y = if (ball.vy < 0f) target.y - ball.radius - 0.5f else target.y + target.height + ball.radius + 0.5f
            }

            // Safeguard against flat angle after brick hit
            val speed = hypot(ball.vx, ball.vy)
            if (abs(ball.vy) < speed * 0.14f) {
                ball.vy = (if (ball.vy >= 0f) 1f else -1f) * speed * 0.18f
                val m = hypot(ball.vx, ball.vy)
                ball.vx = (ball.vx / m) * speed
                ball.vy = (ball.vy / m) * speed
            }
        }

        val triggerChainBomb = chainBombCharges > 0
        if (triggerChainBomb) {
            chainBombCharges--
            detonateExplosion(target.centerX, target.centerY, radius = 175f)
        } else {
            damageBrick(target, isFireball = isFire, isExplosion = false)
        }
    }

    private fun damageBrick(brick: Brick, isFireball: Boolean, isExplosion: Boolean) {
        if (brick.type == BrickType.INDESTRUCTIBLE && !isFireball && !isExplosion) {
            brick.hitFlash = 1f
            onSoundEvent(GameSoundEvent.ArmorClang)
            onHapticLight()
            spawnBurst(brick.centerX, brick.centerY, theme.armorColor, count = 5)
            return
        }

        val dmg = when {
            isFireball && brick.type != BrickType.BOSS_CORE -> 99
            isExplosion -> 3
            else -> 1
        }
        brick.hp -= dmg
        brick.hitFlash = 1f
        brick.regenTimer = 0f

        if (brick.hp <= 0) {
            destroyBrick(brick, fromExplosion = isExplosion)
        } else {
            combo = (combo + 1).coerceAtMost(25)
            maxCombo = max(maxCombo, combo)
            comboDecayTimer = 2.6f
            addScore(35)
            onSoundEvent(GameSoundEvent.BrickHit(combo, destroyed = false))
            onHapticLight()
            spawnBurst(brick.centerX, brick.centerY, brickColor(brick), count = 5)
        }
    }

    private fun destroyBrick(brick: Brick, fromExplosion: Boolean) {
        if (!bricks.remove(brick)) return
        bricksBrokenRun++

        combo = (combo + 1).coerceAtMost(25)
        maxCombo = max(maxCombo, combo)
        comboDecayTimer = 2.6f

        val basePts = when (brick.type) {
            BrickType.BOSS_CORE -> 1500
            BrickType.BOSS_SHIELD -> 250
            BrickType.MULTI_HIT -> 140
            BrickType.EXPLOSIVE -> 180
            BrickType.REGENERATING -> 200
            BrickType.MOVING -> 160
            BrickType.BONUS_GUARANTEED -> 150
            else -> 100
        }
        val gained = addScore(basePts)
        val c = brickColor(brick)
        spawnBurst(brick.centerX, brick.centerY, c, count = if (brick.type == BrickType.BOSS_CORE) 36 else 14)

        if (combo >= 3) {
            spawnPopup(brick.centerX, brick.y, "+$gained x$combo", theme.accentPrimary)
        }

        if (brick.type == BrickType.EXPLOSIVE && !fromExplosion) {
            detonateExplosion(brick.centerX, brick.centerY, radius = 175f)
        } else if (brick.type == BrickType.BOSS_CORE) {
            bossesDefeatedRun++
            shakeIntensity = 18f
            shockwaves.add(Shockwave(brick.centerX, brick.centerY, 20f, 340f, 1f, theme.accentSecondary))
            onSoundEvent(GameSoundEvent.Explosion)
            onHapticHeavy()
        } else {
            onSoundEvent(GameSoundEvent.BrickHit(combo, destroyed = true))
            onHapticLight()
        }

        maybeSpawnPowerUp(brick)
    }

    private fun detonateExplosion(cx: Float, cy: Float, radius: Float) {
        shakeIntensity = max(shakeIntensity, 13f)
        shockwaves.add(Shockwave(cx, cy, 18f, radius, 0.95f, theme.explosiveColor))
        onSoundEvent(GameSoundEvent.Explosion)
        onHapticHeavy()
        spawnBurst(cx, cy, theme.explosiveColor, count = 24)
        spawnPopup(cx, cy - 12f, "BOOM !", theme.explosiveColor)

        val nearby = bricks.filter { b ->
            hypot(b.centerX - cx, b.centerY - cy) <= radius
        }.toList()

        for (b in nearby) {
            if (b.type == BrickType.EXPLOSIVE) {
                if (bricks.remove(b)) {
                    bricksBrokenRun++
                    addScore(180)
                    spawnBurst(b.centerX, b.centerY, theme.explosiveColor, count = 16)
                    detonateExplosion(b.centerX, b.centerY, radius * 0.9f)
                }
            } else {
                damageBrick(b, isFireball = false, isExplosion = true)
            }
        }
    }

    private fun maybeSpawnPowerUp(brick: Brick) {
        if (powerUps.size >= 5) return
        val shouldDrop = when (brick.type) {
            BrickType.BONUS_GUARANTEED -> true
            BrickType.BOSS_CORE -> true
            BrickType.EXPLOSIVE -> rnd.nextFloat() < 0.35f
            else -> rnd.nextFloat() < 0.24f
        }
        if (!shouldDrop) return

        val type = pickPowerUpType(guaranteedGood = brick.type == BrickType.BONUS_GUARANTEED)
        powerUps.add(
            FallingPowerUp(
                id = nextEntityId++,
                x = brick.centerX,
                y = brick.centerY,
                type = type
            )
        )
    }

    private fun pickPowerUpType(guaranteedGood: Boolean): PowerUpType {
        val roll = rnd.nextFloat()
        if (!guaranteedGood && roll < 0.13f) {
            return if (rnd.nextBoolean()) PowerUpType.SHRINK_PADDLE else PowerUpType.SPEED_SURGE
        }
        val goodPool = listOf(
            PowerUpType.MULTI_BALL,
            PowerUpType.FIREBALL,
            PowerUpType.WIDE_PADDLE,
            PowerUpType.MAGNET,
            PowerUpType.LASER,
            PowerUpType.CHAIN_BOMB,
            PowerUpType.SHIELD,
            PowerUpType.SLOW_BALL,
            PowerUpType.EXTRA_LIFE
        )
        // Slightly lower chance for Extra Life
        return if (rnd.nextFloat() < 0.08f && lives < 5) {
            PowerUpType.EXTRA_LIFE
        } else {
            goodPool[rnd.nextInt(goodPool.size - 1)]
        }
    }

    private fun addScore(basePoints: Int): Int {
        val comboMult = 1f + (combo.coerceAtLeast(1) - 1) * 0.15f
        val surgeMult = if (speedSurgeTimer > 0f) 1.5f else 1f
        val total = (basePoints * comboMult * surgeMult).toInt()
        score += total
        if (score > bestScore) bestScore = score
        return total
    }

    private fun handleAllBallsLost() {
        lives -= 1
        livesLostRun++
        combo = 0
        onSoundEvent(GameSoundEvent.LifeLost)
        onHapticMedium()

        if (lives <= 0) {
            status = GameStatus.GAME_OVER
            if (isEndlessMode) {
                val delta = consumePendingStatsDelta()
                onEndlessGameOver(score, endlessWave, delta.bricksBrokenDelta, delta.maxCombo, delta.powerUpsDelta)
            }
        } else {
            clearPowerUpTimers()
            powerUps.clear()
            lasers.clear()
            paddle.width = GameConstants.PADDLE_DEFAULT_WIDTH
            paddle.x = (GameConstants.WORLD_WIDTH - paddle.width) * 0.5f
            balls.add(createAttachedBall(0f))
            status = GameStatus.READY_TO_LAUNCH
        }
    }

    private fun checkWaveOrLevelCompletion() {
        val meta = levelMeta ?: return
        val cleared = if (meta.isBoss) {
            bricks.none { it.type == BrickType.BOSS_CORE }
        } else {
            bricks.none { it.isRequiredToClear }
        }
        if (!cleared) return

        // Bonus points for remaining lives
        val lifeBonus = lives * 250
        score += lifeBonus
        if (score > bestScore) bestScore = score
        onSoundEvent(GameSoundEvent.Victory)

        if (isEndlessMode) {
            val nextWave = endlessWave + 1
            spawnPopup(GameConstants.WORLD_WIDTH * 0.5f, GameConstants.WORLD_HEIGHT * 0.45f, "VAGUE $nextWave !", theme.accentPrimary)
            loadEndlessWave(nextWave)
            // Keep player's score and lives in endless mode, start wave ready or keep flowing
            status = GameStatus.READY_TO_LAUNCH
        } else {
            val stars = computeEarnedStars(meta, score)
            val delta = consumePendingStatsDelta()
            val bossFlag = meta.isBoss && delta.bossesDefeatedDelta > 0
            onLevelVictory(meta.number, stars, score, delta.bricksBrokenDelta, delta.maxCombo, delta.powerUpsDelta, bossFlag)
            status = if (meta.number >= 120) GameStatus.CAMPAIGN_COMPLETE else GameStatus.VICTORY
        }
    }

    private fun computeEarnedStars(meta: LevelMetadata, finalScore: Int): Int =
        computeStarsForCampaign(meta, finalScore, livesLostRun)

    private fun updateVisualEffects(dt: Float) {
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy += 420f * dt
            p.rotation += p.spin * dt
            p.life -= dt
            if (p.life <= 0f) pIter.remove()
        }

        val sIter = shockwaves.iterator()
        while (sIter.hasNext()) {
            val s = sIter.next()
            s.radius += (s.maxRadius - s.radius) * (dt * 9f).coerceAtMost(1f)
            s.alpha -= dt * 2.4f
            if (s.alpha <= 0f) sIter.remove()
        }

        val popIter = popups.iterator()
        while (popIter.hasNext()) {
            val pop = popIter.next()
            pop.y -= 58f * dt
            pop.life -= dt
            if (pop.life <= 0f) popIter.remove()
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
        if (particles.size > 220) return
        repeat(count) {
            val angle = rnd.nextFloat() * (2f * PI.toFloat())
            val speed = 110f + rnd.nextFloat() * 340f
            val life = 0.35f + rnd.nextFloat() * 0.4f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 60f,
                    size = 5f + rnd.nextFloat() * 7f,
                    life = life,
                    maxLife = life,
                    color = color,
                    rotation = rnd.nextFloat() * 360f,
                    spin = (rnd.nextFloat() - 0.5f) * 520f
                )
            )
        }
    }

    private fun spawnPopup(x: Float, y: Float, text: String, color: Color) {
        if (popups.size > 14) popups.removeAt(0)
        popups.add(
            FloatingPopup(
                id = nextEntityId++,
                x = x.coerceIn(90f, GameConstants.WORLD_WIDTH - 90f),
                y = y.coerceIn(110f, GameConstants.WORLD_HEIGHT - 120f),
                text = text,
                color = color
            )
        )
    }

    private fun brickColor(brick: Brick): Color {
        return when (brick.type) {
            BrickType.INDESTRUCTIBLE -> theme.armorColor
            BrickType.EXPLOSIVE -> theme.explosiveColor
            BrickType.BONUS_GUARANTEED -> theme.bonusColor
            BrickType.REGENERATING -> theme.regenColor
            BrickType.BOSS_CORE -> theme.accentSecondary
            BrickType.BOSS_SHIELD -> theme.accentTertiary
            else -> theme.brickPalette[brick.colorIndex % theme.brickPalette.size]
        }
    }

    fun snapshot(): GameRenderSnapshot {
        val bossCores = bricks.filter { it.type == BrickType.BOSS_CORE }
        val bossHp = bossCores.sumOf { it.hp.coerceAtLeast(0) }
        val bossMax = bossCores.sumOf { it.maxHp.coerceAtLeast(1) }
        val meta = levelMeta
        val stars = if (meta != null && (status == GameStatus.VICTORY || status == GameStatus.CAMPAIGN_COMPLETE)) {
            computeEarnedStars(meta, score)
        } else 0

        return GameRenderSnapshot(
            frameTick = frameTick,
            status = status,
            isEndlessMode = isEndlessMode,
            levelMeta = meta,
            endlessWave = endlessWave,
            score = score,
            bestScore = bestScore,
            lives = lives,
            livesLost = livesLostRun,
            combo = combo,
            maxCombo = maxCombo,
            bricksRemaining = bricks.count { it.isRequiredToClear },
            totalBreakableBricks = totalBreakableBricks,
            bossHp = bossHp,
            bossMaxHp = bossMax,
            earnedStars = stars,
            timers = ActivePowerUpTimers(
                fireballRemaining = fireballTimer,
                wideRemaining = wideTimer,
                shrinkRemaining = shrinkTimer,
                magnetRemaining = magnetTimer,
                laserRemaining = laserTimer,
                shieldRemaining = shieldTimer,
                slowRemaining = slowTimer,
                speedSurgeRemaining = speedSurgeTimer,
                chainBombCharges = chainBombCharges
            ),
            paddle = paddle.copy(),
            balls = balls.map { it.copy(trail = it.trail.toMutableList()) },
            bricks = bricks.map { it.copy() },
            powerUps = powerUps.map { it.copy() },
            lasers = lasers.map { it.copy() },
            particles = particles.map { it.copy() },
            shockwaves = shockwaves.map { it.copy() },
            popups = popups.map { it.copy() },
            shakeIntensity = shakeIntensity,
            shieldPulse = shieldPulse
        )
    }

    companion object {
        fun computeStarsForCampaign(meta: LevelMetadata, finalScore: Int, livesLost: Int): Int {
            val (_, s2, s3) = meta.starThresholds
            return when {
                livesLost == 0 || finalScore >= s3 -> 3
                livesLost <= 1 || finalScore >= s2 -> 2
                else -> 1
            }
        }
    }
}
