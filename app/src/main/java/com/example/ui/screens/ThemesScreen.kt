package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CustomThemeSpec
import com.example.data.PlayerProgress
import com.example.ui.components.AnimatedThemeBackground
import com.example.ui.components.ErgonomicBottomBackBar
import com.example.ui.components.drawThemeBackground
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GameTheme
import com.example.ui.theme.GameThemes

@Composable
fun ThemesScreen(
    activeTheme: GameTheme,
    progress: PlayerProgress,
    customThemes: List<CustomThemeSpec>,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onSelectTheme: (String) -> Unit,
    onCreateTheme: () -> Unit,
    onEditTheme: (String) -> Unit,
    onDeleteTheme: (String) -> Unit,
    onExportTheme: (CustomThemeSpec, android.net.Uri) -> Unit,
    onImportTheme: (android.net.Uri) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val isSystemDark = isSystemInDarkTheme()

    var pendingExportSpec by remember { mutableStateOf<CustomThemeSpec?>(null) }
    var pendingDeleteSpec by remember { mutableStateOf<CustomThemeSpec?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val spec = pendingExportSpec
        pendingExportSpec = null
        if (uri != null && spec != null) {
            onExportTheme(spec, uri)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportTheme(uri)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedThemeBackground(theme = activeTheme)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "THÈMES VISUELS",
                    style = MaterialTheme.typography.headlineMedium,
                    color = activeTheme.textPrimary
                )
                Text(
                    text = "Vos étoiles : ${progress.totalStars} ★",
                    style = MaterialTheme.typography.bodyMedium,
                    color = activeTheme.accentPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Create / Import Custom Theme Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCreateTheme,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("create_custom_theme_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeTheme.accentPrimary,
                        contentColor = activeTheme.onAccentPrimary
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Créer un thème")
                }

                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("import_theme_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, activeTheme.accentSecondary.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = activeTheme.accentSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Importer", color = activeTheme.textPrimary)
                }
            }

            if (statusBanner != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    onClick = onDismissBanner,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = activeTheme.accentPrimary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, activeTheme.accentPrimary)
                ) {
                    Text(
                        text = statusBanner,
                        style = MaterialTheme.typography.bodyMedium,
                        color = activeTheme.textPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (customThemes.isNotEmpty()) {
                    item {
                        Text(
                            text = "MES THÈMES (${customThemes.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = activeTheme.accentSecondary
                        )
                    }
                    items(customThemes, key = { it.id }) { spec ->
                        val gameTheme = spec.toGameTheme()
                        val selected = spec.id == activeTheme.id
                        CustomThemeShowcaseCard(
                            spec = spec,
                            themeItem = gameTheme,
                            activeTheme = activeTheme,
                            selected = selected,
                            onSelect = { onSelectTheme(spec.id) },
                            onEdit = { onEditTheme(spec.id) },
                            onExport = {
                                pendingExportSpec = spec
                                val safeName = spec.name.lowercase().replace(Regex("[^a-z0-9_-]"), "_")
                                exportLauncher.launch("${safeName.ifBlank { "theme" }}.prismtheme.json")
                            },
                            onDelete = { pendingDeleteSpec = spec }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "THÈMES INTÉGRÉS (${GameThemes.all.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = activeTheme.accentPrimary
                        )
                    }
                }

                items(GameThemes.all, key = { it.id }) { rawItem ->
                    val item = remember(rawItem, isSystemDark) {
                        GameThemes.resolveForContext(rawItem, context, isSystemDark)
                    }
                    val unlocked = progress.isThemeUnlocked(item.id)
                    val selected = item.id == activeTheme.id
                    ThemeShowcaseCard(
                        themeItem = item,
                        activeTheme = activeTheme,
                        unlocked = unlocked,
                        selected = selected,
                        onClick = { if (unlocked) onSelectTheme(item.id) }
                    )
                }
            }

            ErgonomicBottomBackBar(
                theme = activeTheme,
                onBack = onBack,
                backTestTag = "themes_back"
            )
        }

        val deleteTarget = pendingDeleteSpec
        if (deleteTarget != null) {
            AlertDialog(
                onDismissRequest = { pendingDeleteSpec = null },
                containerColor = activeTheme.surfaceElevated,
                title = { Text("Supprimer ce thème ?", color = activeTheme.textPrimary) },
                text = {
                    Text(
                        "Voulez-vous vraiment supprimer « ${deleteTarget.name} » ? Cette action est irréversible.",
                        color = activeTheme.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteTheme(deleteTarget.id)
                        pendingDeleteSpec = null
                    }) {
                        Text("Supprimer", color = DangerRed)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteSpec = null }) {
                        Text("Annuler", color = activeTheme.accentPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun CustomThemeShowcaseCard(
    spec: CustomThemeSpec,
    themeItem: GameTheme,
    activeTheme: GameTheme,
    selected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_theme_card_${spec.id}"),
        shape = RoundedCornerShape(20.dp),
        color = activeTheme.surfaceCard,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) activeTheme.accentPrimary else activeTheme.cardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            ThemeMiniPreviewCanvas(themeItem = themeItem)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = themeItem.title, style = MaterialTheme.typography.titleLarge, color = activeTheme.textPrimary)
                    Text(text = themeItem.subtitle, style = MaterialTheme.typography.bodyMedium, color = activeTheme.textSecondary)
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Actif",
                        tint = activeTheme.accentPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp), tint = activeTheme.accentPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Modifier", color = activeTheme.accentPrimary)
                }
                TextButton(onClick = onExport) {
                    Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp), tint = activeTheme.textPrimary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Exporter", color = activeTheme.textPrimary)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Supprimer", tint = DangerRed)
                }
            }
        }
    }
}

@Composable
private fun ThemeShowcaseCard(
    themeItem: GameTheme,
    activeTheme: GameTheme,
    unlocked: Boolean,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        selected -> activeTheme.accentPrimary
        unlocked -> activeTheme.cardBorder
        else -> activeTheme.cardBorder.copy(alpha = 0.5f)
    }

    Surface(
        onClick = onClick,
        enabled = unlocked,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_card_${themeItem.id}"),
        shape = RoundedCornerShape(20.dp),
        color = activeTheme.surfaceCard,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            ThemeMiniPreviewCanvas(themeItem = themeItem)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = themeItem.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (unlocked) activeTheme.textPrimary else activeTheme.textSecondary.copy(alpha = 0.6f)
                    )
                    Text(
                        text = themeItem.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = activeTheme.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (unlocked) {
                            if (selected) "Thème actif" else "Touchez pour activer"
                        } else {
                            themeItem.unlockHint
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unlocked) activeTheme.accentPrimary else activeTheme.accentSecondary
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Actif",
                        tint = activeTheme.accentPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                } else if (!unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Verrouillé",
                        tint = activeTheme.textSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ThemeMiniPreviewCanvas(
    themeItem: GameTheme,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(82.dp)
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
    ) {
        drawThemeBackground(theme = themeItem, phase = 0.35f, intensity = 1f)
        val brickW = (size.width - 48f) / 5f
        themeItem.brickPalette.forEachIndexed { idx, col ->
            drawRoundRect(
                color = col,
                topLeft = Offset(16f + idx * (brickW + 4f), 14f),
                size = Size(brickW, 14f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        drawCircle(
            color = themeItem.ballGlow,
            radius = 7f,
            center = Offset(size.width * 0.62f, 46f)
        )
        drawCircle(
            color = themeItem.ballCore,
            radius = 4.5f,
            center = Offset(size.width * 0.62f, 46f)
        )
        drawRoundRect(
            color = themeItem.paddleEdge,
            topLeft = Offset(size.width * 0.36f, size.height - 16f),
            size = Size(size.width * 0.28f, 8f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}
