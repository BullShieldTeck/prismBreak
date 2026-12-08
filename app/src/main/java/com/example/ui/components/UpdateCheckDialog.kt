package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GameTheme
import com.example.update.UpdateCheckUiState

@Composable
fun UpdateCheckDialog(
    state: UpdateCheckUiState,
    theme: GameTheme,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    if (state is UpdateCheckUiState.Idle) return
    val context = LocalContext.current

    when (state) {
        UpdateCheckUiState.Idle -> Unit

        UpdateCheckUiState.Checking -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = theme.surfaceElevated,
                title = {
                    Text(
                        text = "Recherche de mise à jour",
                        color = theme.textPrimary
                    )
                },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = theme.accentPrimary,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )
                        Text(
                            text = "Vérification des mises à jour sur GitHub...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Annuler", color = theme.accentPrimary)
                    }
                }
            )
        }

        UpdateCheckUiState.NoInternet -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = theme.surfaceElevated,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Pas de connexion Internet",
                        color = theme.textPrimary
                    )
                },
                text = {
                    Text(
                        text = "Vous n'êtes pas connecté à Internet.\n\nActivez le Wi-Fi ou les données mobiles puis réessayez pour vérifier les mises à jour.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = onRetry) {
                        Text("Réessayer", color = theme.accentPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Fermer", color = theme.textSecondary)
                    }
                }
            )
        }

        is UpdateCheckUiState.UpToDate -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = theme.surfaceElevated,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Jeu à jour",
                        color = theme.textPrimary
                    )
                },
                text = {
                    Text(
                        text = "Vous utilisez déjà la dernière version disponible (v${state.currentVersion}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = onDismiss) {
                        Text("OK", color = theme.accentPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        is UpdateCheckUiState.UpdateAvailable -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = theme.surfaceElevated,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = theme.accentPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Mise à jour disponible !",
                        color = theme.textPrimary
                    )
                },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "v${state.currentVersion} → v${state.latestVersion}",
                            style = MaterialTheme.typography.titleMedium,
                            color = theme.accentPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.releaseTitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.releaseTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = theme.textPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = theme.surfaceCard,
                            border = BorderStroke(1.dp, theme.cardBorder)
                        ) {
                            Text(
                                text = state.releaseNotes.ifBlank {
                                    "Nouvelle version disponible sur GitHub."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary,
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "L'APK sera téléchargé via votre navigateur. Votre progression locale sera conservée.",
                            style = MaterialTheme.typography.bodySmall,
                            color = theme.textSecondary
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val openedPrimary = runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(state.downloadUrl))
                                )
                            }.isSuccess
                            if (!openedPrimary) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(state.releasePageUrl))
                                    )
                                }
                            }
                            onDismiss()
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = theme.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Télécharger l'APK",
                                color = theme.accentPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Plus tard", color = theme.textSecondary)
                    }
                }
            )
        }

        is UpdateCheckUiState.Error -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                containerColor = theme.surfaceElevated,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Vérification impossible",
                        color = theme.textPrimary
                    )
                },
                text = {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = theme.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = onRetry) {
                        Text("Réessayer", color = theme.accentPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) {
                        Text("Fermer", color = theme.textSecondary)
                    }
                }
            )
        }
    }
}
