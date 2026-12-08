package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.GameBadge
import com.example.ui.screens.ThemeMiniPreviewCanvas
import com.example.ui.theme.GameTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class UnlockCelebration(
    val newThemes: List<GameTheme>,
    val newBadges: List<GameBadge>
)

@Composable
fun UnlockCelebrationDialog(
    celebration: UnlockCelebration,
    activeTheme: GameTheme,
    onActivateTheme: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val entranceScale = remember { Animatable(0.76f) }
    val entranceAlpha = remember { Animatable(0f) }

    LaunchedEffect(celebration) {
        entranceScale.snapTo(0.76f)
        entranceAlpha.snapTo(0f)
        entranceAlpha.animateTo(1f, animationSpec = tween(220, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(celebration) {
        entranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "unlock_celebration")
    val spinPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "unlock_spin"
    )
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "unlock_pulse"
    )

    val totalUnlocked = celebration.newThemes.size + celebration.newBadges.size
    val heading = when {
        celebration.newThemes.isNotEmpty() && celebration.newBadges.isNotEmpty() ->
            "RÉCOMPENSES DÉBLOQUÉES !"
        celebration.newThemes.size > 1 -> "NOUVEAUX THÈMES DÉBLOQUÉS !"
        celebration.newThemes.size == 1 -> "NOUVEAU THÈME DÉBLOQUÉ !"
        celebration.newBadges.size > 1 -> "NOUVEAUX BADGES OBTENUS !"
        else -> "NOUVEAU BADGE OBTENU !"
    }

    val subSummary = buildList {
        if (celebration.newThemes.isNotEmpty()) {
            add("${celebration.newThemes.size} thème${if (celebration.newThemes.size > 1) "s" else ""}")
        }
        if (celebration.newBadges.isNotEmpty()) {
            add("${celebration.newBadges.size} badge${if (celebration.newBadges.size > 1) "s" else ""}")
        }
    }.joinToString(" • ")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .heightIn(max = 640.dp)
                    .scale(entranceScale.value)
                    .alpha(entranceAlpha.value)
                    .testTag("unlock_celebration_dialog"),
                shape = RoundedCornerShape(28.dp),
                color = activeTheme.surfaceElevated,
                border = BorderStroke(
                    width = 2.dp,
                    color = activeTheme.highlightGold.copy(alpha = pulseGlow * 0.9f)
                )
            ) {
                Box {
                    // Animated celebratory burst & floating particles behind header
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    ) {
                        val cx = size.width * 0.5f
                        val cy = 62.dp.toPx()

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    activeTheme.highlightGold.copy(alpha = 0.28f * pulseGlow),
                                    activeTheme.accentPrimary.copy(alpha = 0.12f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = size.width * 0.52f
                            ),
                            center = Offset(cx, cy),
                            radius = size.width * 0.52f
                        )

                        // Rotating light rays
                        val rayCount = 12
                        for (i in 0 until rayCount) {
                            val angle = ((i / rayCount.toFloat()) + spinPhase) * 2f * PI.toFloat()
                            val inner = 26.dp.toPx()
                            val outer = 108.dp.toPx()
                            drawLine(
                                color = (if (i % 2 == 0) activeTheme.highlightGold else activeTheme.accentPrimary)
                                    .copy(alpha = 0.22f * pulseGlow),
                                start = Offset(cx + cos(angle) * inner, cy + sin(angle) * inner),
                                end = Offset(cx + cos(angle) * outer, cy + sin(angle) * outer),
                                strokeWidth = 4f
                            )
                        }

                        // Orbiting celebratory confetti sparks
                        for (p in 0 until 16) {
                            val t = (spinPhase * 1.4f + p * 0.19f) % 1f
                            val a = p * 0.39f + spinPhase * 2f * PI.toFloat()
                            val dist = (28f + t * 145f)
                            val px = cx + cos(a) * dist
                            val py = cy + sin(a) * dist * 0.72f
                            val alpha = (1f - t) * 0.85f
                            val col = when (p % 3) {
                                0 -> activeTheme.highlightGold
                                1 -> activeTheme.accentPrimary
                                else -> activeTheme.accentSecondary
                            }
                            drawCircle(
                                color = col.copy(alpha = alpha),
                                radius = (3.5f + (p % 3) * 1.4f),
                                center = Offset(px, py)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top celebratory emblem
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = activeTheme.highlightGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.5.dp, activeTheme.highlightGold),
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (celebration.newThemes.isNotEmpty() && celebration.newBadges.isEmpty()) {
                                        Icons.Rounded.Palette
                                    } else {
                                        Icons.Rounded.AutoAwesome
                                    },
                                    contentDescription = null,
                                    tint = activeTheme.highlightGold,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = heading,
                            style = MaterialTheme.typography.headlineSmall,
                            color = activeTheme.textPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                        if (totalUnlocked > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = subSummary,
                                style = MaterialTheme.typography.labelLarge,
                                color = activeTheme.highlightGold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            celebration.newThemes.forEach { unlockedTheme ->
                                val isEquipped = activeTheme.id == unlockedTheme.id
                                UnlockedThemeRewardCard(
                                    unlockedTheme = unlockedTheme,
                                    hostTheme = activeTheme,
                                    isEquipped = isEquipped,
                                    onEquip = { onActivateTheme(unlockedTheme.id) }
                                )
                            }

                            celebration.newBadges.forEach { badge ->
                                UnlockedBadgeRewardCard(
                                    badge = badge,
                                    hostTheme = activeTheme
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("unlock_celebration_dismiss"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = activeTheme.accentPrimary,
                                contentColor = activeTheme.onAccentPrimary
                            )
                        ) {
                            Text(
                                text = "Génial !",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnlockedThemeRewardCard(
    unlockedTheme: GameTheme,
    hostTheme: GameTheme,
    isEquipped: Boolean,
    onEquip: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unlocked_theme_reward_${unlockedTheme.id}"),
        shape = RoundedCornerShape(18.dp),
        color = hostTheme.surfaceCard,
        border = BorderStroke(1.5.dp, unlockedTheme.accentPrimary.copy(alpha = 0.85f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            ThemeMiniPreviewCanvas(
                themeItem = unlockedTheme,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "THÈME • ${unlockedTheme.requiredStars} ★",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = hostTheme.highlightGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = unlockedTheme.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = hostTheme.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = unlockedTheme.subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                        color = hostTheme.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (isEquipped) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = hostTheme.positiveAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, hostTheme.positiveAccent)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = hostTheme.positiveAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Actif",
                                style = MaterialTheme.typography.labelMedium,
                                color = hostTheme.positiveAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = onEquip,
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("equip_unlocked_theme_${unlockedTheme.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, hostTheme.accentPrimary)
                    ) {
                        Text(
                            text = "Activer",
                            style = MaterialTheme.typography.labelLarge,
                            color = hostTheme.accentPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnlockedBadgeRewardCard(
    badge: GameBadge,
    hostTheme: GameTheme
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unlocked_badge_reward_${badge.id}"),
        shape = RoundedCornerShape(18.dp),
        color = hostTheme.surfaceCard,
        border = BorderStroke(1.5.dp, badge.tier.borderColor.copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GamingBadgeEmblem(
                iconKind = badge.iconKind,
                tier = badge.tier,
                unlocked = true,
                size = 54.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "BADGE ${badge.tier.label.uppercase()}",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = badge.tier.borderColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = hostTheme.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = hostTheme.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
