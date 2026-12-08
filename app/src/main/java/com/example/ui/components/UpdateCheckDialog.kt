package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GameTheme
import com.example.update.UpdateCheckUiState
import com.example.update.UpdateChecker

@Composable
fun UpdateCheckDialog(
    state: UpdateCheckUiState,
    theme: GameTheme,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    if (state is UpdateCheckUiState.Idle) return
    val context = LocalContext.current

    val accentColor = when (state) {
        UpdateCheckUiState.NoInternet, is UpdateCheckUiState.Error -> DangerRed
        else -> theme.accentPrimary
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(26.dp),
            color = theme.surfaceElevated,
            border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (state) {
                    UpdateCheckUiState.Idle -> Unit

                    UpdateCheckUiState.Checking -> {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .background(theme.accentPrimary.copy(alpha = 0.14f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = theme.accentPrimary,
                                modifier = Modifier.size(30.dp),
                                strokeWidth = 3.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Recherche de mise à jour",
                            style = MaterialTheme.typography.titleLarge,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Connexion aux releases GitHub...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        TextButton(onClick = onDismiss) {
                            Text("Annuler", color = theme.textSecondary)
                        }
                    }

                    UpdateCheckUiState.NoInternet -> {
                        DialogIconHalo(
                            icon = Icons.Rounded.WifiOff,
                            tint = DangerRed
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Pas de connexion Internet",
                            style = MaterialTheme.typography.titleLarge,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = theme.surfaceCard,
                            border = BorderStroke(1.dp, theme.cardBorder)
                        ) {
                            Text(
                                text = "Vous n'êtes pas connecté à Internet.\n\nActivez le Wi-Fi ou les données mobiles puis réessayez pour vérifier les mises à jour.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onRetry,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = theme.onAccentPrimary
                            )
                        ) {
                            Text("Réessayer", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = onDismiss) {
                            Text("Fermer", color = theme.textSecondary)
                        }
                    }

                    is UpdateCheckUiState.UpToDate -> {
                        DialogIconHalo(
                            icon = Icons.Rounded.CheckCircle,
                            tint = theme.accentPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Tout est à jour !",
                            style = MaterialTheme.typography.titleLarge,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Vous profitez déjà de la dernière version publiée sur GitHub.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = theme.surfaceCard,
                            border = BorderStroke(1.dp, theme.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Version installée",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = theme.textSecondary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = theme.accentPrimary.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, theme.accentPrimary.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "v${state.currentVersion}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = theme.accentPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                HorizontalDivider(color = theme.cardBorder.copy(alpha = 0.6f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Source officielle",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = theme.textSecondary
                                    )
                                    Text(
                                        text = "GitHub • ekho.re",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = theme.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = theme.onAccentPrimary
                            )
                        ) {
                            Text("Parfait", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = { openExternalUrl(context, UpdateChecker.RELEASES_PAGE_URL) }
                        ) {
                            Text("Voir les releases GitHub", color = theme.textSecondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = theme.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    is UpdateCheckUiState.UpdateAvailable -> {
                        DialogIconHalo(
                            icon = Icons.Rounded.SystemUpdate,
                            tint = theme.accentPrimary
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Nouvelle version disponible !",
                            style = MaterialTheme.typography.titleLarge,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = theme.accentPrimary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, theme.accentPrimary.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "v${state.currentVersion}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = theme.textSecondary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = theme.accentPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "v${state.latestVersion}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = theme.accentPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = theme.surfaceCard,
                            border = BorderStroke(1.dp, theme.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Ce qui change",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = theme.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                val items = state.highlights.ifEmpty {
                                    listOf(
                                        state.releaseNotes.ifBlank {
                                            "Améliorations et nouveautés disponibles sur GitHub."
                                        }
                                    )
                                }
                                items.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 7.dp)
                                                .size(6.dp)
                                                .background(theme.accentPrimary, CircleShape)
                                        )
                                        Text(
                                            text = item,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = theme.textSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = theme.accentSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Votre progression locale sera conservée.",
                                style = MaterialTheme.typography.bodySmall,
                                color = theme.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val opened = openExternalUrl(context, state.downloadUrl)
                                if (!opened) {
                                    openExternalUrl(context, state.releasePageUrl)
                                }
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = theme.onAccentPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Télécharger v${state.latestVersion}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { openExternalUrl(context, state.releasePageUrl) }
                            ) {
                                Text("Voir sur GitHub", color = theme.textSecondary)
                            }
                            TextButton(onClick = onDismiss) {
                                Text("Plus tard", color = theme.textSecondary)
                            }
                        }
                    }

                    is UpdateCheckUiState.Error -> {
                        DialogIconHalo(
                            icon = Icons.Rounded.ErrorOutline,
                            tint = DangerRed
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Vérification impossible",
                            style = MaterialTheme.typography.titleLarge,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = theme.surfaceCard,
                            border = BorderStroke(1.dp, theme.cardBorder)
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = theme.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onRetry,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = theme.accentPrimary,
                                contentColor = theme.onAccentPrimary
                            )
                        ) {
                            Text("Réessayer", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(onClick = onDismiss) {
                            Text("Fermer", color = theme.textSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogIconHalo(
    icon: ImageVector,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(62.dp)
            .background(tint.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(32.dp)
        )
    }
}

private fun openExternalUrl(context: Context, url: String): Boolean {
    return runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.isSuccess
}
