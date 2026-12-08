package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.GameTheme

private data class TutorialSlide(
    val icon: ImageVector,
    val title: String,
    val body: String
)

private val TutorialSlides = listOf(
    TutorialSlide(
        icon = Icons.Rounded.TouchApp,
        title = "Objectif & Contrôles",
        body = "Glissez le doigt pour déplacer la barre (ou activez le mode Inclinaison dans Pause).\nTouchez l'écran pour lancer la balle et brisez toutes les briques."
    ),
    TutorialSlide(
        icon = Icons.Rounded.Star,
        title = "Comment gagner 3 étoiles ★",
        body = "• 3★ : terminez le niveau sans perdre aucune vie, OU atteignez le score 3★ avec vos combos et bonus.\n• 2★ : 1 vie perdue max ou score 2★.\n• 1★ : niveau terminé."
    ),
    TutorialSlide(
        icon = Icons.Rounded.Bolt,
        title = "Capsules Bonus & Boss",
        body = "Attrapez les capsules bénéfiques (+100 pts chacune : Multi-Balle, Boule de Feu, Laser, Bouclier…) et évitez les malus rouges.\nUn Boss vous attend tous les 10 niveaux !"
    ),
    TutorialSlide(
        icon = Icons.Rounded.MusicNote,
        title = "Thèmes & Musique Lo-Fi",
        body = "Vos étoiles débloquent 15 thèmes (dont Material You).\nContrôlez la musique Open Lo-Fi sur l'accueil, en partie ou téléchargez le pack complet (166 pistes) dans Paramètres."
    )
)

@Composable
fun QuickTutorialDialog(
    theme: GameTheme,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val slide = TutorialSlides[step]
    val accent = when (step) {
        1 -> theme.highlightGold
        2 -> theme.accentSecondary
        else -> theme.accentPrimary
    }

    Dialog(onDismissRequest = onFinish) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("quick_tutorial_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = theme.surfaceElevated,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.7f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "Tutoriel • ${step + 1}/${TutorialSlides.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier.testTag("tutorial_skip_button")
                    ) {
                        Text("Passer", color = theme.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = slide.icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = slide.title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                    color = theme.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = slide.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = theme.textSecondary,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TutorialSlides.indices.forEach { idx ->
                        val active = idx == step
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 22.dp else 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) theme.accentPrimary else theme.textSecondary.copy(alpha = 0.3f)
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step = (step - 1).coerceAtLeast(0) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("tutorial_prev_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            border = BorderStroke(1.dp, theme.cardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = theme.textPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Précédent",
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val isLast = step == TutorialSlides.lastIndex
                    Button(
                        onClick = {
                            if (isLast) onFinish() else step++
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("tutorial_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accentPrimary,
                            contentColor = theme.onAccentPrimary
                        )
                    ) {
                        Text(
                            text = if (isLast) "C'est parti !" else "Suivant",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Bold
                        )
                        if (!isLast) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
