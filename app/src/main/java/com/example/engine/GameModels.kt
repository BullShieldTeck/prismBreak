package com.example.engine

import androidx.compose.ui.graphics.Color

object GameConstants {
    const val WORLD_WIDTH = 1000f
    const val WORLD_HEIGHT = 1500f
    const val PADDLE_Y = 1315f
    const val PADDLE_HEIGHT = 26f
    const val PADDLE_DEFAULT_WIDTH = 210f
    const val PADDLE_WIDE_WIDTH = 320f
    const val PADDLE_SHRINK_WIDTH = 130f
    const val BALL_RADIUS = 13f
    const val BASE_BALL_SPEED = 700f
    const val SHIELD_Y = 1445f
    const val FIXED_DT = 1f / 120f
}

enum class BrickType {
    STANDARD,
    MULTI_HIT,
    INDESTRUCTIBLE,
    EXPLOSIVE,
    MOVING,
    REGENERATING,
    BONUS_GUARANTEED,
    BOSS_CORE,
    BOSS_SHIELD
}

data class Brick(
    val id: Int,
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val type: BrickType,
    var hp: Int,
    val maxHp: Int,
    val colorIndex: Int,
    var vx: Float = 0f,
    val minX: Float = 24f,
    val maxX: Float = GameConstants.WORLD_WIDTH - 24f,
    var regenTimer: Float = 0f,
    var hitFlash: Float = 0f
) {
    val centerX: Float get() = x + width * 0.5f
    val centerY: Float get() = y + height * 0.5f
    val isRequiredToClear: Boolean
        get() = type != BrickType.INDESTRUCTIBLE
}

data class Ball(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float = GameConstants.BALL_RADIUS,
    var isAttachedToPaddle: Boolean = false,
    var attachedOffsetX: Float = 0f,
    var flatFlightTimer: Float = 0f,
    var wallBouncesSinceHit: Int = 0,
    val trail: MutableList<Pair<Float, Float>> = mutableListOf()
)

data class Paddle(
    var x: Float = (GameConstants.WORLD_WIDTH - GameConstants.PADDLE_DEFAULT_WIDTH) * 0.5f,
    val y: Float = GameConstants.PADDLE_Y,
    var width: Float = GameConstants.PADDLE_DEFAULT_WIDTH,
    val height: Float = GameConstants.PADDLE_HEIGHT,
    var lastVelocityX: Float = 0f
) {
    val centerX: Float get() = x + width * 0.5f
}

data class FallingPowerUp(
    val id: Int,
    var x: Float,
    var y: Float,
    val vy: Float = 285f,
    val width: Float = 86f,
    val height: Float = 36f,
    val type: PowerUpType
)

data class LaserBolt(
    val id: Int,
    var x: Float,
    var y: Float,
    val vy: Float = -1250f
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    val maxLife: Float,
    val color: Color,
    var rotation: Float = 0f,
    val spin: Float = 0f
)

data class Shockwave(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    var alpha: Float,
    val color: Color
)

data class FloatingPopup(
    val id: Int,
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float = 0.85f,
    val maxLife: Float = 0.85f
)

enum class GameStatus {
    READY_TO_LAUNCH,
    PLAYING,
    PAUSED,
    VICTORY,
    CAMPAIGN_COMPLETE,
    GAME_OVER
}

data class ActivePowerUpTimers(
    val fireballRemaining: Float = 0f,
    val wideRemaining: Float = 0f,
    val shrinkRemaining: Float = 0f,
    val magnetRemaining: Float = 0f,
    val laserRemaining: Float = 0f,
    val shieldRemaining: Float = 0f,
    val slowRemaining: Float = 0f,
    val speedSurgeRemaining: Float = 0f,
    val chainBombCharges: Int = 0
)

data class LevelMetadata(
    val number: Int,
    val chapter: Int,
    val chapterTitle: String,
    val name: String,
    val isBoss: Boolean,
    val baseSpeed: Float,
    val starThresholds: Triple<Int, Int, Int>
)

sealed interface GameSoundEvent {
    data object PaddleHit : GameSoundEvent
    data object WallHit : GameSoundEvent
    data class BrickHit(val combo: Int, val destroyed: Boolean) : GameSoundEvent
    data object ArmorClang : GameSoundEvent
    data object Explosion : GameSoundEvent
    data class PowerUpCollected(val isMalus: Boolean) : GameSoundEvent
    data object LaserFired : GameSoundEvent
    data object ShieldDeflect : GameSoundEvent
    data object LifeLost : GameSoundEvent
    data object Victory : GameSoundEvent
}

data class GameRenderSnapshot(
    val frameTick: Long = 0L,
    val status: GameStatus = GameStatus.READY_TO_LAUNCH,
    val isEndlessMode: Boolean = false,
    val levelMeta: LevelMetadata? = null,
    val endlessWave: Int = 1,
    val score: Int = 0,
    val bestScore: Int = 0,
    val lives: Int = 3,
    val livesLost: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val bricksRemaining: Int = 0,
    val totalBreakableBricks: Int = 1,
    val bossHp: Int = 0,
    val bossMaxHp: Int = 0,
    val earnedStars: Int = 0,
    val timers: ActivePowerUpTimers = ActivePowerUpTimers(),
    val paddle: Paddle = Paddle(),
    val balls: List<Ball> = emptyList(),
    val bricks: List<Brick> = emptyList(),
    val powerUps: List<FallingPowerUp> = emptyList(),
    val lasers: List<LaserBolt> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val shockwaves: List<Shockwave> = emptyList(),
    val popups: List<FloatingPopup> = emptyList(),
    val shakeIntensity: Float = 0f,
    val shieldPulse: Float = 0f
)
