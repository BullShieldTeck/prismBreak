package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BadgeCatalog
import com.example.data.GameBadge
import com.example.data.PlayerProgress
import com.example.ui.components.AnimatedThemeBackground
import com.example.ui.components.ErgonomicBottomBackBar
import com.example.ui.components.GamingBadgeEmblem
import com.example.ui.theme.GameTheme

@Composable
fun StatsBadgesScreen(
    theme: GameTheme,
    progress: PlayerProgress,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val unlockedSet = BadgeCatalog.unlockedIds(progress)

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedThemeBackground(theme = theme)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding()
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STATS & BADGES",
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = theme.surfaceCard,
                    border = BorderStroke(1.2.dp, theme.highlightGold.copy(alpha = 0.65f)),
                    modifier = Modifier.testTag("stats_badges_counter_badge")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Badges débloqués",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = theme.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${unlockedSet.size}/${BadgeCatalog.all.size}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = theme.highlightGold,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Badges",
                                tint = theme.highlightGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                item(span = { GridItemSpan(2) }) {
                    StatsSummaryCard(theme = theme, progress = progress, unlockedCount = unlockedSet.size)
                }

                item(span = { GridItemSpan(2) }) {
                    Text(
                        text = "RÉCOMPENSES & BADGES",
                        style = MaterialTheme.typography.labelLarge,
                        color = theme.accentSecondary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(BadgeCatalog.all, key = { it.id }) { badge ->
                    val unlocked = badge.id in unlockedSet
                    BadgeCard(
                        badge = badge,
                        unlocked = unlocked,
                        progressText = badge.progressText(progress),
                        theme = theme
                    )
                }
            }

            ErgonomicBottomBackBar(
                theme = theme,
                onBack = onBack,
                backTestTag = "stats_back"
            )
        }
    }
}

@Composable
private fun StatsSummaryCard(
    theme: GameTheme,
    progress: PlayerProgress,
    unlockedCount: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = theme.surfaceCard,
        border = BorderStroke(1.5.dp, theme.accentPrimary.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBox(
                    label = "SÉRIE ACTUELLE",
                    value = "${progress.currentStreakDays} j",
                    accent = theme.highlightGold,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "MEILLEURE SÉRIE",
                    value = "${progress.bestStreakDays} j",
                    accent = theme.accentSecondary,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "BADGES",
                    value = "$unlockedCount/${BadgeCatalog.all.size}",
                    accent = theme.accentPrimary,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBox(
                    label = "BRIQUES BRISÉES",
                    value = "${progress.totalBricksBroken}",
                    accent = theme.textPrimary,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "COMBO MAX",
                    value = "x${progress.maxComboEver.coerceAtLeast(1)}",
                    accent = theme.accentPrimary,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "BOSS VAINCUS",
                    value = "${progress.bossesDefeated}",
                    accent = theme.accentSecondary,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricBox(
                    label = "ÉTOILES",
                    value = "${progress.totalStars}/360",
                    accent = theme.highlightGold,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "BONUS CAPTURÉS",
                    value = "${progress.totalPowerUpsCollected}",
                    accent = theme.positiveAccent,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    label = "VAGUE INFINIE",
                    value = "${progress.endlessBestWave}",
                    accent = theme.textPrimary,
                    labelColor = theme.textSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = accent,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BadgeCard(
    badge: GameBadge,
    unlocked: Boolean,
    progressText: String,
    theme: GameTheme
) {
    val tierColor = badge.tier.borderColor
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(156.dp)
            .testTag("badge_card_${badge.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (unlocked) theme.surfaceCard else theme.surfaceCard.copy(alpha = 0.6f),
        border = BorderStroke(
            width = if (unlocked) 1.6.dp else 1.dp,
            color = if (unlocked) tierColor.copy(alpha = 0.85f) else theme.cardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GamingBadgeEmblem(
                    iconKind = badge.iconKind,
                    tier = badge.tier,
                    unlocked = unlocked,
                    size = 44.dp
                )

                if (unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Débloqué",
                        tint = tierColor,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Verrouillé",
                        tint = theme.textSecondary.copy(alpha = 0.45f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column {
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (unlocked) theme.textPrimary else theme.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                    color = if (unlocked) theme.textSecondary else theme.textSecondary.copy(alpha = 0.72f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badge.tier.label.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                    color = if (unlocked) tierColor else theme.textSecondary.copy(alpha = 0.6f)
                )
                Text(
                    text = if (unlocked) "Obtenu" else progressText,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = if (unlocked) theme.positiveAccent else theme.textSecondary
                )
            }
        }
    }
}
