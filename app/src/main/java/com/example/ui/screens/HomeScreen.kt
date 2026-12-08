package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.R
import com.example.audio.MusicPlaybackState
import com.example.data.BadgeIconKind
import com.example.data.BadgeTier
import com.example.data.PlayerProgress
import com.example.ui.components.AnimatedThemeBackground
import com.example.ui.components.GamingBadgeEmblem
import com.example.ui.theme.GameTheme

@Composable
fun HomeScreen(
    theme: GameTheme,
    progress: PlayerProgress,
    showReminderOnboardingDialog: Boolean,
    showStreakDialog: Boolean,
    onAcceptReminderOnboarding: () -> Unit,
    onDeclineReminderOnboarding: () -> Unit,
    onDismissStreakDialog: () -> Unit,
    onPlayCampaign: () -> Unit,
    onPlayEndless: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit = {},
    musicState: MusicPlaybackState = MusicPlaybackState(),
    onPreviousMusic: () -> Unit = {},
    onNextMusic: () -> Unit = {},
    onExitApp: () -> Unit
) {
    var showExitConfirm by remember { mutableStateOf(false) }
    BackHandler { showExitConfirm = true }
    val context = LocalContext.current
    val unlockedBadgesCount = remember(progress) { com.example.data.BadgeCatalog.unlockedIds(progress).size }
    val totalBadgesCount = com.example.data.BadgeCatalog.all.size

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedThemeBackground(theme = theme)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 12.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with quick music & audio toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleMusic,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_music_toggle")
                ) {
                    Icon(
                        imageVector = if (progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = "Musique d'ambiance",
                        tint = if (progress.musicEnabled) theme.accentSecondary else theme.textSecondary
                    )
                }
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (progress.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = "Son",
                        tint = if (progress.soundEnabled) theme.accentPrimary else theme.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hero Title Block
            Text(
                text = "PRISMBREAK",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                color = theme.textPrimary,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Édition 2026 • v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 0.8.sp),
                color = theme.textSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Compact Open Lo-Fi Mini Player
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_music_player"),
                shape = RoundedCornerShape(18.dp),
                color = theme.surfaceCard,
                border = BorderStroke(1.dp, theme.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                        contentDescription = null,
                        tint = if (progress.musicEnabled) theme.accentSecondary else theme.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (progress.musicEnabled) {
                                musicState.currentTrackTitle.ifBlank { "Open Lo-Fi" }
                            } else {
                                "Musique coupée"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = theme.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Aléatoire • ${musicState.totalTracks} pistes Lo-Fi",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                            color = theme.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onPreviousMusic,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("home_music_prev")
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
                            .testTag("home_music_player_toggle")
                    ) {
                        Icon(
                            imageVector = if (progress.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                            contentDescription = "Activer ou couper la musique",
                            tint = if (progress.musicEnabled) theme.accentSecondary else theme.textSecondary
                        )
                    }
                    IconButton(
                        onClick = onNextMusic,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("home_music_next")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Piste suivante",
                            tint = theme.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stats Glass Card (tappable to view Stats & Badges)
            Surface(
                onClick = onOpenStats,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_stats_card"),
                shape = RoundedCornerShape(22.dp),
                color = theme.surfaceCard,
                border = BorderStroke(1.dp, theme.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 15.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatColumn(
                        label = "ÉTOILES",
                        value = "${progress.totalStars} / 360",
                        accent = theme.highlightGold,
                        labelColor = theme.textSecondary
                    )
                    StatColumn(
                        label = "SÉRIE",
                        value = "${progress.currentStreakDays} j",
                        accent = theme.accentPrimary,
                        labelColor = theme.textSecondary
                    )
                    StatColumn(
                        label = "RECORD INFINI",
                        value = "${progress.endlessHighScore}",
                        accent = theme.accentSecondary,
                        labelColor = theme.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Campaign CTA
            Button(
                onClick = onPlayCampaign,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .testTag("campaign_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.accentPrimary,
                    contentColor = theme.onAccentPrimary
                )
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = stringResource(R.string.action_play_campaign),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "12 chapitres • Boss tous les 10 niveaux",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.onAccentPrimary.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Endless Arcade Mode CTA
            OutlinedButton(
                onClick = onPlayEndless,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .testTag("endless_button"),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, theme.accentSecondary.copy(alpha = 0.85f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = theme.surfaceCard,
                    contentColor = theme.textPrimary
                )
            ) {
                Icon(
                    Icons.Rounded.AllInclusive,
                    contentDescription = null,
                    tint = theme.accentSecondary,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.action_play_endless),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Secondary Menu Tiles (2x2 clean grid)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    icon = Icons.Rounded.Palette,
                    title = "Thèmes",
                    subtitle = "${com.example.ui.theme.GameThemes.all.size} ambiances + créateur",
                    accent = theme.accentPrimary,
                    theme = theme,
                    onClick = onOpenThemes,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("themes_button")
                )
                MenuTile(
                    icon = Icons.Rounded.EmojiEvents,
                    title = "Stats & Badges",
                    subtitle = "$unlockedBadgesCount/$totalBadgesCount badges",
                    accent = theme.highlightGold,
                    theme = theme,
                    onClick = onOpenStats,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("stats_badges_button")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    icon = Icons.Rounded.Settings,
                    title = "Réglages",
                    subtitle = "Contrôles & sons",
                    accent = theme.accentTertiary,
                    theme = theme,
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_button")
                )
                MenuTile(
                    icon = Icons.Rounded.Info,
                    title = "Crédits",
                    subtitle = "Guide",
                    accent = theme.accentSecondary,
                    theme = theme,
                    onClick = onOpenAbout,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("about_button")
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(14.dp))

            // Dedicated Quit Game Button (always triggers confirmation)
            OutlinedButton(
                onClick = { showExitConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("home_quit_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, theme.accentSecondary.copy(alpha = 0.55f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = theme.surfaceCard,
                    contentColor = theme.textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = null,
                    tint = theme.accentSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quitter le jeu",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Clickable Creator Signature Footer with transparent logo
            Row(
                modifier = Modifier
                    .clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://ekho.re"))
                            )
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("home_creator_website"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ekho_creator_logo),
                    contentDescription = "Logo ekho.re",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Créé par ",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.textSecondary
                )
                Text(
                    text = "ekho.re",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = theme.accentPrimary
                )
            }
        }

        if (showReminderOnboardingDialog) {
            ReminderOnboardingDialog(
                theme = theme,
                onAccept = onAcceptReminderOnboarding,
                onDecline = onDeclineReminderOnboarding
            )
        } else if (showStreakDialog) {
            StreakWelcomeDialog(
                theme = theme,
                progress = progress,
                onDismiss = onDismissStreakDialog
            )
        }

        if (showExitConfirm) {
            AlertDialog(
                onDismissRequest = { showExitConfirm = false },
                containerColor = theme.surfaceElevated,
                title = { Text("Quitter PrismBreak ?", color = theme.textPrimary) },
                text = {
                    Text(
                        "Voulez-vous fermer le jeu ?",
                        color = theme.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showExitConfirm = false
                        onExitApp()
                    }) {
                        Text("Quitter", color = theme.accentSecondary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text("Annuler", color = theme.accentPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun StreakWelcomeDialog(
    theme: GameTheme,
    progress: PlayerProgress,
    onDismiss: () -> Unit
) {
    val streak = progress.currentStreakDays.coerceAtLeast(1)
    val iconKind = when {
        streak >= 7 -> BadgeIconKind.ROYAL_CROWN
        streak >= 3 -> BadgeIconKind.LIGHTNING_TWIN
        else -> BadgeIconKind.FLAME_CHEVRON
    }
    val tier = when {
        streak >= 30 -> BadgeTier.PRISM
        streak >= 7 -> BadgeTier.GOLD
        streak >= 3 -> BadgeTier.SILVER
        else -> BadgeTier.BRONZE
    }
    val motivation = when {
        streak >= 30 -> "Incroyable régularité ! Vous êtes une véritable légende PrismBreak."
        streak >= 7 -> "Une semaine complète sans faillir ! Continuez sur cette lancée."
        streak >= 3 -> "Super rythme ! Votre série prend de l'élan jour après jour."
        streak == 2 -> "Déjà 2 jours de suite ! Revenez demain pour débloquer l'élan 3 jours."
        else -> "Bienvenue ! Jouez chaque jour pour bâtir une série imbattable."
    }
    val litDays = ((streak - 1) % 7) + 1

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("streak_welcome_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = theme.surfaceElevated,
            border = BorderStroke(1.8.dp, theme.accentPrimary.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GamingBadgeEmblem(
                    iconKind = iconKind,
                    tier = tier,
                    unlocked = true,
                    size = 74.dp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "SÉRIE QUOTIDIENNE",
                    style = MaterialTheme.typography.labelLarge,
                    color = theme.accentPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "$streak jour${if (streak > 1) "s" else ""} consécutif${if (streak > 1) "s" else ""}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = theme.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Meilleure série : ${progress.bestStreakDays} j",
                    style = MaterialTheme.typography.labelMedium,
                    color = theme.highlightGold
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 7-day cycle indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (day in 1..7) {
                        val active = day <= litDays
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    color = if (active) theme.accentPrimary else theme.textPrimary.copy(alpha = 0.1f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$day",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) theme.onAccentPrimary else theme.textSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = motivation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textPrimary.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("streak_popup_dismiss"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.onAccentPrimary
                    )
                ) {
                    Text(
                        text = "C'est parti !",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ReminderOnboardingDialog(
    theme: GameTheme,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Dialog(onDismissRequest = onDecline) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reminder_onboarding_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = theme.surfaceElevated,
            border = BorderStroke(1.8.dp, theme.accentPrimary.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            color = theme.accentPrimary.copy(alpha = 0.16f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "RAPPEL QUOTIDIEN",
                    style = MaterialTheme.typography.labelLarge,
                    color = theme.accentPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Ne perdez jamais votre série",
                    style = MaterialTheme.typography.headlineSmall,
                    color = theme.textPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Souhaitez-vous recevoir une petite notification locale chaque jour (19h00 par défaut) pour préserver votre suite de jours consécutifs ?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textPrimary.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = theme.surfaceCard,
                    border = BorderStroke(1.dp, theme.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Vous pourrez régler l'heure ou désactiver le rappel à tout moment dans Réglages → Rappel quotidien de série.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = theme.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reminder_onboarding_accept"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.accentPrimary,
                        contentColor = theme.onAccentPrimary
                    )
                ) {
                    Text(
                        text = "Activer le rappel",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("reminder_onboarding_decline"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, theme.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textSecondary)
                ) {
                    Text(
                        text = "Non, pas de rappel",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, accent: Color, labelColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = accent
        )
    }
}

@Composable
private fun MenuTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    theme: GameTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(18.dp),
        color = theme.surfaceCard,
        border = BorderStroke(1.dp, theme.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = theme.textPrimary)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = theme.textSecondary
            )
        }
    }
}
