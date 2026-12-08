package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.MusicPlaybackState
import com.example.data.ControlMode
import com.example.data.PlayerProgress
import com.example.engine.GameConstants
import com.example.engine.GameRenderSnapshot
import com.example.engine.GameStatus
import com.example.engine.PowerUpType
import com.example.ui.components.CampaignCompleteOverlay
import com.example.ui.components.GameArenaCanvas
import com.example.ui.components.PowerUpBadge
import com.example.ui.components.SfxIcon
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GameTheme
import com.example.ui.theme.ThemeBgStyle

@Composable
fun GameScreen(
    snapshot: GameRenderSnapshot,
    theme: GameTheme,
    progress: PlayerProgress,
    backgroundBitmap: ImageBitmap? = null,
    isTiltAvailable: Boolean = true,
    onStepSimulation: (Float) -> Unit,
    onMovePaddleBy: (Float) -> Unit,
    onArenaTap: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onQuitToMenu: () -> Unit,
    onPlayEndless: () -> Unit = {},
    onReturnHome: () -> Unit = onQuitToMenu,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSetControlMode: (ControlMode) -> Unit,
    onSetPaddleSensitivity: (Float) -> Unit,
    onSetTiltSensitivity: (Float) -> Unit,
    musicState: MusicPlaybackState = MusicPlaybackState(),
    onToggleMusic: () -> Unit = {},
    onPreviousMusic: () -> Unit = {},
    onNextMusic: () -> Unit = {},
    onSetMusicVolume: (Float) -> Unit = {},
    onSetSoundVolume: (Float) -> Unit = {},
    onPreviewSfxVolume: () -> Unit = {}
) {
    var showBonusGuide by remember { mutableStateOf(false) }
    var showQuitConfirm by remember { mutableStateOf(false) }

    val handleBackRequest: () -> Unit = {
        when {
            showQuitConfirm -> showQuitConfirm = false
            showBonusGuide -> {
                showBonusGuide = false
                onResume()
            }
            snapshot.status == GameStatus.CAMPAIGN_COMPLETE -> {
                onReturnHome()
            }
            snapshot.status == GameStatus.VICTORY ||
                snapshot.status == GameStatus.GAME_OVER -> {
                onQuitToMenu()
            }
            else -> {
                onPause()
                showQuitConfirm = true
            }
        }
    }

    BackHandler(onBack = handleBackRequest)

    // Display-synced 60/120 FPS frame loop
    LaunchedEffect(snapshot.status) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    onStepSimulation(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    val bgTransition = rememberInfiniteTransition(label = "arena_bg")
    val bgPhase by bgTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arena_bg_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (theme.bgStyle == ThemeBgStyle.AMOLED_PURE) Color.Black else theme.bgTop)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(top = 6.dp)
        ) {
            // Fixed-height Top Glass HUD so the playfield size never shifts
            GameHudBar(
                snapshot = snapshot,
                theme = theme,
                soundEnabled = progress.soundEnabled,
                musicEnabled = progress.musicEnabled,
                hapticsEnabled = progress.hapticsEnabled,
                onBackClick = handleBackRequest,
                onToggleSound = onToggleSound,
                onToggleMusic = onToggleMusic,
                onToggleHaptics = onToggleHaptics,
                onOpenBonusGuide = {
                    onPause()
                    showBonusGuide = true
                },
                onPause = onPause
            )

            // Main Playfield (fixed weight = 1f, never shifted by dynamic text)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                val worldScale = minOf(
                    widthPx / GameConstants.WORLD_WIDTH,
                    heightPx / GameConstants.WORLD_HEIGHT
                ).coerceAtLeast(0.01f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(worldScale) {
                            detectTapGestures(onTap = { onArenaTap() })
                        }
                        .pointerInput(worldScale) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                onMovePaddleBy(dragAmount / worldScale)
                            }
                        }
                ) {
                    GameArenaCanvas(
                        snapshot = snapshot,
                        theme = theme,
                        screenShakeEnabled = progress.screenShakeEnabled,
                        bgPhase = bgPhase,
                        backgroundBitmap = backgroundBitmap
                    )

                    // Floating Top Effects & Boss HP overlay (does NOT resize or shift the playfield)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        ActiveEffectsStrip(snapshot = snapshot, theme = theme)
                    }

                    // Ready-to-launch / Magnet hint
                    val hasAttachedBall = snapshot.balls.any { it.isAttachedToPaddle }
                    if (snapshot.status == GameStatus.READY_TO_LAUNCH ||
                        (snapshot.status == GameStatus.PLAYING && hasAttachedBall)
                    ) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 18.dp, start = 20.dp, end = 20.dp),
                            shape = RoundedCornerShape(50),
                            color = theme.surfaceElevated,
                            border = BorderStroke(1.dp, theme.accentPrimary.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = if (snapshot.status == GameStatus.READY_TO_LAUNCH) {
                                    stringResource(R.string.hint_tap_launch)
                                } else {
                                    stringResource(R.string.hint_magnet_release)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.textPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Fixed-height lower control strip (supports touch drag in both modes + indicates tilt if active)
            val isTiltMode = progress.controlMode == com.example.data.ControlMode.TILT && isTiltAvailable
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onArenaTap() })
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            val approxScale = size.width / GameConstants.WORLD_WIDTH
                            if (approxScale > 0f) {
                                onMovePaddleBy(dragAmount / approxScale)
                            }
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                color = theme.surfaceCard.copy(alpha = 0.72f),
                border = BorderStroke(
                    1.dp,
                    if (isTiltMode) theme.accentSecondary.copy(alpha = 0.45f)
                    else theme.accentPrimary.copy(alpha = 0.35f)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isTiltMode) {
                            "📱 PENCHEZ LE TÉLÉPHONE • TAP = TIR / LANCER"
                        } else {
                            "◀  GLISSEZ ICI POUR DIRIGER • TAP = TIR / LANCER  ▶"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = if (isTiltMode) theme.accentSecondary else theme.accentPrimary.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Bonus Guide Modal (automatically pauses game while open)
        if (showBonusGuide) {
            BonusGuideModal(
                theme = theme,
                onClose = {
                    showBonusGuide = false
                    onResume()
                }
            )
        } else if (snapshot.status == GameStatus.PAUSED && !showQuitConfirm) {
            GameOverlayModal(
                title = stringResource(R.string.title_paused),
                subtitle = snapshot.levelMeta?.name ?: "Mode Infini",
                theme = theme
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Live Control Mode + Sensitivity Controls right inside Pause menu
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = theme.surfaceCard,
                        border = BorderStroke(1.dp, theme.cardBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "CONTRÔLE DE LA BARRE",
                                style = MaterialTheme.typography.labelMedium,
                                color = theme.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val touchSelected = progress.controlMode == ControlMode.TOUCH
                                OutlinedButton(
                                    onClick = { onSetControlMode(ControlMode.TOUCH) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("pause_control_touch"),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    border = BorderStroke(
                                        width = if (touchSelected) 1.6.dp else 1.dp,
                                        color = if (touchSelected) theme.accentPrimary else theme.cardBorder
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (touchSelected) theme.accentPrimary.copy(alpha = 0.2f) else Color.Transparent,
                                        contentColor = theme.textPrimary
                                    )
                                ) {
                                    Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Doigt",
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                val tiltSelected = progress.controlMode == ControlMode.TILT && isTiltAvailable
                                OutlinedButton(
                                    onClick = { if (isTiltAvailable) onSetControlMode(ControlMode.TILT) },
                                    enabled = isTiltAvailable,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("pause_control_tilt"),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                    border = BorderStroke(
                                        width = if (tiltSelected) 1.6.dp else 1.dp,
                                        color = if (tiltSelected) theme.accentSecondary else theme.cardBorder
                                    ),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (tiltSelected) theme.accentSecondary.copy(alpha = 0.2f) else Color.Transparent,
                                        contentColor = theme.textPrimary
                                    )
                                ) {
                                    Icon(Icons.Rounded.ScreenRotation, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isTiltAvailable) "Inclinaison" else "Absent",
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (progress.controlMode == ControlMode.TILT && isTiltAvailable) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Sensibilité inclinaison", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
                                    Text(
                                        "${(progress.tiltSensitivity * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = theme.accentSecondary
                                    )
                                }
                                Slider(
                                    value = progress.tiltSensitivity,
                                    onValueChange = onSetTiltSensitivity,
                                    valueRange = 0.6f..1.8f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = theme.accentSecondary,
                                        activeTrackColor = theme.accentSecondary
                                    )
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Sensibilité tactile", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
                                    Text(
                                        "${(progress.paddleSensitivity * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = theme.accentPrimary
                                    )
                                }
                                Slider(
                                    value = progress.paddleSensitivity,
                                    onValueChange = onSetPaddleSensitivity,
                                    valueRange = 0.75f..1.5f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = theme.accentPrimary,
                                        activeTrackColor = theme.accentPrimary
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Audio & Music Controls inside Pause Menu
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = theme.surfaceCard,
                        border = BorderStroke(1.dp, theme.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "AUDIO & MUSIQUE",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = theme.accentSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (progress.musicEnabled) {
                                            musicState.currentTrackTitle.ifBlank { "Open Lo-Fi" }
                                        } else {
                                            "Musique coupée"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = theme.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onPreviousMusic,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("pause_music_prev")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipPrevious,
                                        contentDescription = "Piste précédente",
                                        tint = theme.textPrimary
                                    )
                                }
                                IconButton(
                                    onClick = onToggleMusic,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("pause_music_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (progress.musicEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                        contentDescription = "Activer ou couper la musique",
                                        tint = if (progress.musicEnabled) theme.accentSecondary else theme.textSecondary
                                    )
                                }
                                IconButton(
                                    onClick = onNextMusic,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("pause_music_next")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = "Piste suivante",
                                        tint = theme.textPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Volume musique", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
                                Text(
                                    "${(progress.musicVolume * 100).toInt()}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = theme.accentSecondary
                                )
                            }
                            Slider(
                                value = progress.musicVolume,
                                onValueChange = onSetMusicVolume,
                                valueRange = 0f..1f,
                                enabled = progress.musicEnabled,
                                modifier = Modifier.testTag("pause_music_volume"),
                                colors = SliderDefaults.colors(
                                    thumbColor = theme.accentSecondary,
                                    activeTrackColor = theme.accentSecondary
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Volume bruitages", style = MaterialTheme.typography.bodyMedium, color = theme.textPrimary)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "${(progress.soundVolume * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = theme.accentPrimary
                                    )
                                    IconButton(
                                        onClick = onToggleSound,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .testTag("pause_sound_toggle")
                                    ) {
                                        SfxIcon(
                                            enabled = progress.soundEnabled,
                                            tint = if (progress.soundEnabled) theme.accentPrimary else theme.textSecondary,
                                            contentDescription = "Activer ou couper les bruitages",
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Slider(
                                value = progress.soundVolume,
                                onValueChange = onSetSoundVolume,
                                onValueChangeFinished = onPreviewSfxVolume,
                                valueRange = 0f..1f,
                                enabled = progress.soundEnabled,
                                modifier = Modifier.testTag("pause_sound_volume"),
                                colors = SliderDefaults.colors(
                                    thumbColor = theme.accentPrimary,
                                    activeTrackColor = theme.accentPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = onResume,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("resume_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accentPrimary,
                            contentColor = theme.onAccentPrimary
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showBonusGuide = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pause_bonus_guide_button"),
                        border = BorderStroke(1.dp, theme.accentPrimary.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = theme.accentPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Aperçu des bonus", color = theme.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRestart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("restart_button"),
                        border = BorderStroke(1.dp, theme.cardBorder),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = theme.textPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.action_restart), color = theme.textPrimary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showQuitConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quit_menu_button"),
                        border = BorderStroke(1.dp, theme.accentSecondary.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Quitter la partie", color = theme.textPrimary)
                    }
                }
            }
        } else {
            when (snapshot.status) {
                GameStatus.CAMPAIGN_COMPLETE -> {
                    CampaignCompleteOverlay(
                        gameTitle = "PRISMBREAK",
                        subtitle = snapshot.levelMeta?.name ?: "",
                        score = snapshot.score,
                        earnedStars = snapshot.earnedStars,
                        statsLine = "Combo Max x${snapshot.maxCombo.coerceAtLeast(1)}",
                        theme = theme,
                        onPlayEndless = onPlayEndless,
                        onReturnHome = onReturnHome
                    )
                }

                GameStatus.VICTORY -> {
                    GameOverlayModal(
                        title = stringResource(R.string.title_victory),
                        subtitle = snapshot.levelMeta?.name ?: "",
                        theme = theme
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 1..3) {
                                Icon(
                                    imageVector = if (i <= snapshot.earnedStars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = null,
                                    tint = if (i <= snapshot.earnedStars) theme.highlightGold else theme.textSecondary.copy(alpha = 0.35f),
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "SCORE : ${snapshot.score}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = theme.accentPrimary
                        )
                        Text(
                            text = "Combo Max x${snapshot.maxCombo.coerceAtLeast(1)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (snapshot.earnedStars >= 3) {
                                if (snapshot.livesLost == 0) {
                                    "Sans faute ! 3★ obtenues"
                                } else {
                                    "Objectif de score 3★ atteint !"
                                }
                            } else {
                                "Pour 3★ : terminez sans perdre de vie ou atteignez ${snapshot.levelMeta?.starThresholds?.third ?: 0} pts"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (snapshot.earnedStars >= 3) theme.positiveAccent else theme.highlightGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onNextLevel,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("next_level_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = theme.onAccentPrimary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_next_level), style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onRestart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_restart), color = theme.textPrimary)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onQuitToMenu,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_quit_menu), color = theme.textPrimary)
                        }
                    }
                }

                GameStatus.GAME_OVER -> {
                    GameOverlayModal(
                        title = stringResource(R.string.title_gameover),
                        subtitle = if (snapshot.isEndlessMode) "Vague atteinte : ${snapshot.endlessWave}" else snapshot.levelMeta?.name ?: "",
                        theme = theme
                    ) {
                        Text(
                            text = "SCORE : ${snapshot.score}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = theme.accentSecondary
                        )
                        Text(
                            text = "Record : ${snapshot.bestScore}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onRestart,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("gameover_restart_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = theme.onAccentPrimary
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.action_restart), style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onQuitToMenu,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.action_quit_menu), color = theme.textPrimary)
                        }
                    }
                }

                else -> Unit
            }
        }

        if (showQuitConfirm) {
            AlertDialog(
                onDismissRequest = { showQuitConfirm = false },
                containerColor = theme.surfaceElevated,
                title = { Text("Quitter la partie ?", color = theme.textPrimary) },
                text = {
                    Text(
                        "Votre partie en cours sera interrompue.",
                        color = theme.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showQuitConfirm = false
                        onQuitToMenu()
                    }) {
                        Text("Quitter", color = DangerRed)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showQuitConfirm = false }) {
                        Text("Continuer", color = theme.accentPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun GameHudBar(
    snapshot: GameRenderSnapshot,
    theme: GameTheme,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBackClick: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenBonusGuide: () -> Unit,
    onPause: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = theme.surfaceCard,
        border = BorderStroke(1.dp, theme.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("hud_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Retour",
                        tint = theme.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = if (snapshot.isEndlessMode) "VAGUE ${snapshot.endlessWave}" else "NIV. ${snapshot.levelMeta?.number ?: 1}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = theme.accentPrimary
                    )
                    Text(
                        text = "${snapshot.score}",
                        style = MaterialTheme.typography.titleLarge,
                        color = theme.textPrimary
                    )
                }
            }

            // Fixed-height Combo & Lives indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.height(18.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (snapshot.combo >= 2) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = theme.accentSecondary.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, theme.accentSecondary)
                        ) {
                            Text(
                                text = "x${snapshot.combo} COMBO",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = theme.accentSecondary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "VIES",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = theme.textSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..snapshot.lives.coerceAtMost(6)) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(theme.accentPrimary)
                        )
                    }
                }
            }

            // Quick toggles + Bonus Guide + Pause
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenBonusGuide,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("hud_bonus_guide_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Aperçu des bonus",
                        tint = theme.highlightGold,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onToggleMusic,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("hud_music_toggle")
                ) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                        contentDescription = "Musique",
                        tint = if (musicEnabled) theme.accentSecondary else theme.textSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("hud_sound_toggle")
                ) {
                    SfxIcon(
                        enabled = soundEnabled,
                        tint = if (soundEnabled) theme.accentPrimary else theme.textSecondary.copy(alpha = 0.55f),
                        contentDescription = "Bruitages",
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onToggleHaptics,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("hud_haptics_toggle")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = "Vibrations",
                        tint = if (hapticsEnabled) theme.accentPrimary else theme.textSecondary.copy(alpha = 0.55f),
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onPause,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("hud_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = "Pause",
                        tint = theme.textPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveEffectsStrip(
    snapshot: GameRenderSnapshot,
    theme: GameTheme
) {
    val t = snapshot.timers
    val pills = buildList {
        if (t.fireballRemaining > 0f) add(PowerUpType.FIREBALL to "${t.fireballRemaining.toInt()}s")
        if (t.wideRemaining > 0f) add(PowerUpType.WIDE_PADDLE to "${t.wideRemaining.toInt()}s")
        if (t.magnetRemaining > 0f) add(PowerUpType.MAGNET to "${t.magnetRemaining.toInt()}s")
        if (t.laserRemaining > 0f) add(PowerUpType.LASER to "${t.laserRemaining.toInt()}s")
        if (t.shieldRemaining > 0f) add(PowerUpType.SHIELD to "${t.shieldRemaining.toInt()}s")
        if (t.slowRemaining > 0f) add(PowerUpType.SLOW_BALL to "${t.slowRemaining.toInt()}s")
        if (t.chainBombCharges > 0) add(PowerUpType.CHAIN_BOMB to "x${t.chainBombCharges}")
        if (t.shrinkRemaining > 0f) add(PowerUpType.SHRINK_PADDLE to "${t.shrinkRemaining.toInt()}s")
        if (t.speedSurgeRemaining > 0f) add(PowerUpType.SPEED_SURGE to "${t.speedSurgeRemaining.toInt()}s")
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (snapshot.bossMaxHp > 0 && snapshot.bossHp > 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "BOSS : ${snapshot.levelMeta?.name ?: "Cœur"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.accentSecondary
                    )
                    Text(
                        text = "${snapshot.bossHp} / ${snapshot.bossMaxHp}",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { (snapshot.bossHp.toFloat() / snapshot.bossMaxHp.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = theme.accentSecondary,
                    trackColor = theme.cardBorder
                )
            }
        }

        if (pills.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                pills.take(4).forEach { (type, timerText) ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (theme.isLight) theme.surfaceElevated else type.badgeColor.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, type.badgeColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PowerUpBadge(type = type, size = 18.dp)
                            Text(
                                text = timerText,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                                color = theme.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BonusGuideModal(
    theme: GameTheme,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .testTag("bonus_guide_modal"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(18.dp)
                .widthIn(max = 420.dp)
                .heightIn(max = 620.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = theme.surfaceElevated,
            border = BorderStroke(1.5.dp, theme.accentPrimary.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Text(
                    text = "GUIDE DES BONUS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Jeu en pause pendant la lecture",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.accentPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PowerUpType.entries.forEach { p ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PowerUpBadge(type = p, size = 34.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (p.isMalus) "${p.label} (Malus)" else p.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (p.isMalus) theme.malusTextColor else theme.textPrimary
                                )
                                Text(
                                    text = p.description,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = theme.textSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("bonus_guide_resume_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.onAccentPrimary
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reprendre la partie", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun GameOverlayModal(
    title: String,
    subtitle: String,
    theme: GameTheme,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = theme.surfaceElevated,
            border = BorderStroke(1.5.dp, theme.accentPrimary.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.accentPrimary,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                content()
            }
        }
    }
}
