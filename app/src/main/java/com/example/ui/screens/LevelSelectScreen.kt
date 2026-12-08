package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProgress
import com.example.engine.LevelCatalog
import com.example.engine.LevelMetadata
import com.example.ui.components.AnimatedThemeBackground
import com.example.ui.components.ErgonomicBottomBackBar
import com.example.ui.theme.GameTheme

private val chapterLabels = listOf(
    1 to "Ch. I",
    2 to "Ch. II",
    3 to "Ch. III",
    4 to "Ch. IV",
    5 to "Ch. V",
    6 to "Ch. VI",
    7 to "Ch. VII",
    8 to "Ch. VIII",
    9 to "Ch. IX",
    10 to "Ch. X",
    11 to "Ch. XI",
    12 to "Ch. XII"
)

@Composable
fun LevelSelectScreen(
    theme: GameTheme,
    progress: PlayerProgress,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedChapter by remember {
        mutableIntStateOf(((progress.highestUnlockedLevel - 1) / 10 + 1).coerceIn(1, 12))
    }
    var lockedLevelTarget by remember { mutableStateOf<LevelMetadata?>(null) }
    val chapterRowState = rememberLazyListState()

    LaunchedEffect(selectedChapter) {
        chapterRowState.animateScrollToItem((selectedChapter - 1).coerceIn(0, 11))
    }

    val chapterLevels = remember(selectedChapter) {
        LevelCatalog.allMetadata.filter { it.chapter == selectedChapter }
    }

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
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CAMPAGNE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary
                )
                Text(
                    text = "${progress.totalStars} / 360 étoiles obtenues • 12 chapitres",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.accentPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Horizontal Scrollable Chapter Tabs (12 chapters)
            LazyRow(
                state = chapterRowState,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chapterLabels, key = { it.first }) { (ch, label) ->
                    val active = selectedChapter == ch
                    val unlocked = progress.highestUnlockedLevel >= (ch - 1) * 10 + 1
                    FilterChip(
                        selected = active,
                        onClick = { selectedChapter = ch },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        leadingIcon = if (!unlocked) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Chapitre verrouillé",
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("chapter_tab_$ch"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = theme.accentPrimary,
                            selectedLabelColor = theme.onAccentPrimary,
                            selectedLeadingIconColor = theme.onAccentPrimary,
                            containerColor = theme.surfaceCard,
                            labelColor = if (unlocked) theme.textPrimary else theme.textSecondary,
                            iconColor = theme.textSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = active,
                            borderColor = theme.cardBorder,
                            selectedBorderColor = theme.accentPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Chapitre $selectedChapter / 12 • ${chapterLevels.firstOrNull()?.chapterTitle ?: ""}",
                style = MaterialTheme.typography.titleLarge,
                color = theme.textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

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
                items(chapterLevels, key = { it.number }) { level ->
                    val unlocked = level.number <= progress.highestUnlockedLevel
                    val stars = progress.levelStars[level.number] ?: 0
                    val bestScore = progress.levelBestScores[level.number] ?: 0
                    LevelCard(
                        level = level,
                        unlocked = unlocked,
                        stars = stars,
                        bestScore = bestScore,
                        theme = theme,
                        onClick = {
                            if (unlocked) {
                                onSelectLevel(level.number)
                            } else {
                                lockedLevelTarget = level
                            }
                        }
                    )
                }
            }

            ErgonomicBottomBackBar(
                theme = theme,
                onBack = onBack,
                backTestTag = "level_select_back"
            )
        }

        val lockedTarget = lockedLevelTarget
        if (lockedTarget != null) {
            LockedLevelDialog(
                level = lockedTarget,
                highestUnlockedLevel = progress.highestUnlockedLevel,
                theme = theme,
                onPlayCurrentHighest = {
                    lockedLevelTarget = null
                    onSelectLevel(progress.highestUnlockedLevel)
                },
                onDismiss = { lockedLevelTarget = null }
            )
        }
    }
}

@Composable
private fun LevelCard(
    level: LevelMetadata,
    unlocked: Boolean,
    stars: Int,
    bestScore: Int,
    theme: GameTheme,
    onClick: () -> Unit
) {
    val borderColor = when {
        !unlocked -> theme.cardBorder
        level.isBoss -> theme.accentSecondary
        else -> theme.accentPrimary.copy(alpha = 0.55f)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(124.dp)
            .testTag("level_card_${level.number}"),
        shape = RoundedCornerShape(18.dp),
        color = if (unlocked) theme.surfaceCard else theme.surfaceCard.copy(alpha = 0.55f),
        border = BorderStroke(if (level.isBoss && unlocked) 1.8.dp else 1.dp, borderColor)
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
                Text(
                    text = if (level.isBoss) "BOSS ${level.number}" else "NIV. ${level.number}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (level.isBoss) theme.accentSecondary else theme.accentPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Verrouillé",
                        tint = theme.textSecondary.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                } else if (level.isBoss) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = "Niveau Boss",
                        tint = theme.accentSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = level.name,
                style = MaterialTheme.typography.titleMedium,
                color = if (unlocked) theme.textPrimary else theme.textSecondary.copy(alpha = 0.6f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (i in 1..3) {
                        Icon(
                            imageVector = if (i <= stars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = if (i <= stars) theme.highlightGold else theme.textSecondary.copy(alpha = 0.35f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (bestScore > 0) {
                    Text(
                        text = "$bestScore",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = theme.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun LockedLevelDialog(
    level: LevelMetadata,
    highestUnlockedLevel: Int,
    theme: GameTheme,
    onPlayCurrentHighest: () -> Unit,
    onDismiss: () -> Unit
) {
    val accent = if (level.isBoss) theme.accentSecondary else theme.accentPrimary
    val message = if (level.number == highestUnlockedLevel + 1) {
        "Terminez d'abord le niveau $highestUnlockedLevel pour débloquer ce niveau."
    } else {
        "Terminez d'abord les niveaux précédents (du niveau $highestUnlockedLevel au niveau ${level.number - 1}) pour débloquer ce niveau."
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .testTag("locked_level_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = theme.surfaceElevated,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (level.isBoss) "BOSS • NIVEAU ${level.number}" else "NIVEAU ${level.number}",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Niveau verrouillé",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                    color = theme.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = level.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = theme.surfaceCard,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "Prochain niveau disponible : Niveau $highestUnlockedLevel",
                        style = MaterialTheme.typography.labelLarge,
                        color = theme.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onPlayCurrentHighest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("locked_level_play_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.onAccentPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Jouer le niveau $highestUnlockedLevel",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("locked_level_ok_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, theme.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textPrimary)
                ) {
                    Text("Compris")
                }
            }
        }
    }
}
