package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomBgMode
import com.example.data.CustomThemeSpec
import com.example.ui.components.AnimatedThemeBackground
import com.example.ui.components.ErgonomicBottomBackBar
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GameTheme
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.SoundTimbre
import kotlinx.coroutines.launch

private val ColorSwatches = listOf(
    0xFF00F0FFL, 0xFF3A86FFL, 0xFF7B61FFL, 0xFFA855F7L,
    0xFFFF2E93L, 0xFFFF4D6DL, 0xFFFF6D00L, 0xFFFFD166L,
    0xFF22E58AL, 0xFF10B981L, 0xFF38BDF8L, 0xFFFFFFFFL
)

private val BgColorSwatches = listOf(
    0xFF000000L, 0xFF040714L, 0xFF0A0B0EL, 0xFF14072BL,
    0xFF04140CL, 0xFF140607L, 0xFF041218L, 0xFF111827L,
    0xFFFFFFFFL, 0xFFF1F5F9L
)

@Composable
fun ThemeEditorScreen(
    activeTheme: GameTheme,
    initialSpec: CustomThemeSpec?,
    onImportImage: suspend (android.net.Uri) -> String?,
    onPersistFolder: suspend (android.net.Uri) -> String?,
    onCountFolderImages: (CustomThemeSpec) -> Int,
    onPreviewSound: (SoundTimbre) -> Unit,
    onPreviewMusic: (MusicTrack) -> Unit = {},
    onStopPreviewMusic: () -> Unit = {},
    onSaveTheme: (CustomThemeSpec) -> Unit,
    onDeleteTheme: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    DisposableEffect(Unit) {
        onDispose { onStopPreviewMusic() }
    }

    val scope = rememberCoroutineScope()
    val isEditing = initialSpec != null

    var name by remember { mutableStateOf(initialSpec?.name ?: "Mon Thème 2026") }
    var bgMode by remember { mutableStateOf(initialSpec?.bgMode ?: CustomBgMode.NONE) }
    var singleImagePath by remember { mutableStateOf(initialSpec?.singleImagePath) }
    var folderUri by remember { mutableStateOf(initialSpec?.folderUri) }
    val extraImagePaths = remember {
        mutableStateListOf<String>().apply {
            addAll(initialSpec?.extraImagePaths ?: emptyList())
        }
    }
    var bgColorArgb by remember { mutableLongStateOf(initialSpec?.bgColorArgb ?: 0xFF070C1AL) }
    var accentPrimaryArgb by remember { mutableLongStateOf(initialSpec?.accentPrimaryArgb ?: 0xFF00F0FFL) }
    var accentSecondaryArgb by remember { mutableLongStateOf(initialSpec?.accentSecondaryArgb ?: 0xFFFF2E93L) }
    val brickPalette = remember {
        mutableStateListOf<Long>().apply {
            addAll(
                initialSpec?.brickPaletteArgbs ?: listOf(
                    0xFF00F0FFL, 0xFF3A86FFL, 0xFF7B61FFL, 0xFFFF2E93L, 0xFF06D6A0L
                )
            )
        }
    }
    var soundTimbre by remember { mutableStateOf(initialSpec?.soundTimbre ?: SoundTimbre.CYBER_PURE) }
    var musicTrack by remember { mutableStateOf(initialSpec?.musicTrack ?: MusicTrack.CYBER_PULSE) }
    var isPreviewingMusic by remember { mutableStateOf(false) }

    // 0 = Principal, 1 = Secondaire, 2 = Fond, 3..7 = Brique 1..5
    var activeColorTarget by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val singleImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onImportImage(uri)
                if (path != null) {
                    singleImagePath = path
                    bgMode = CustomBgMode.SINGLE_IMAGE
                }
            }
        }
    }

    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                uris.forEach { uri ->
                    onImportImage(uri)?.let { extraImagePaths.add(it) }
                }
                bgMode = CustomBgMode.IMAGE_FOLDER
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            scope.launch {
                val persisted = onPersistFolder(treeUri)
                if (persisted != null) {
                    folderUri = persisted
                    bgMode = CustomBgMode.IMAGE_FOLDER
                }
            }
        }
    }

    val previewSpec = CustomThemeSpec(
        id = initialSpec?.id ?: "preview",
        name = name.ifBlank { "Mon Thème" },
        bgMode = bgMode,
        singleImagePath = singleImagePath,
        folderUri = folderUri,
        extraImagePaths = extraImagePaths.toList(),
        bgColorArgb = bgColorArgb,
        accentPrimaryArgb = accentPrimaryArgb,
        accentSecondaryArgb = accentSecondaryArgb,
        brickPaletteArgbs = brickPalette.toList(),
        soundTimbre = soundTimbre,
        musicTrack = musicTrack
    )

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedThemeBackground(theme = activeTheme)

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) "MODIFIER LE THÈME" else "CRÉER UN THÈME",
                    style = MaterialTheme.typography.headlineMedium,
                    color = activeTheme.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                if (isEditing && initialSpec != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("editor_delete_theme_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Supprimer ce thème",
                            tint = DangerRed
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live mini preview
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, Color(accentPrimaryArgb), RoundedCornerShape(16.dp))
                ) {
                    drawRect(color = Color(bgColorArgb))
                    val bw = (size.width - 48f) / 5f
                    brickPalette.forEachIndexed { idx, argb ->
                        drawRoundRect(
                            color = Color(argb),
                            topLeft = Offset(16f + idx * (bw + 4f), 14f),
                            size = Size(bw, 16f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                    drawCircle(
                        color = Color(accentSecondaryArgb),
                        radius = 8f,
                        center = Offset(size.width * 0.65f, 48f)
                    )
                    drawCircle(
                        color = if (bgColorArgb == 0xFFFFFFFFL || bgColorArgb == 0xFFF1F5F9L) Color(0xFF0F172A) else Color.White,
                        radius = 5f,
                        center = Offset(size.width * 0.65f, 48f)
                    )
                    drawRoundRect(
                        color = Color(accentPrimaryArgb),
                        topLeft = Offset(size.width * 0.34f, size.height - 16f),
                        size = Size(size.width * 0.32f, 8f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }

                // Theme Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 28) name = it },
                    label = { Text("Nom du thème") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theme_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeTheme.accentPrimary,
                        unfocusedBorderColor = activeTheme.cardBorder,
                        focusedTextColor = activeTheme.textPrimary,
                        unfocusedTextColor = activeTheme.textPrimary,
                        focusedLabelColor = activeTheme.accentPrimary,
                        unfocusedLabelColor = activeTheme.textSecondary
                    )
                )

                // Background Image / Folder Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = activeTheme.surfaceCard,
                    border = BorderStroke(1.dp, activeTheme.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "ARRIÈRE-PLAN DE LA ZONE DE JEU",
                            style = MaterialTheme.typography.labelLarge,
                            color = activeTheme.accentPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                CustomBgMode.NONE to "Couleur",
                                CustomBgMode.SINGLE_IMAGE to "1 Image",
                                CustomBgMode.IMAGE_FOLDER to "Dossier"
                            ).forEach { (mode, label) ->
                                val selected = bgMode == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = { bgMode = mode },
                                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.weight(1f),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = activeTheme.accentPrimary,
                                        selectedLabelColor = activeTheme.onAccentPrimary,
                                        containerColor = Color.Transparent,
                                        labelColor = activeTheme.textPrimary
                                    )
                                )
                            }
                        }

                        if (bgMode == CustomBgMode.SINGLE_IMAGE) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    singleImagePicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, tint = activeTheme.accentPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (singleImagePath != null) "Changer l'image" else "Choisir une image",
                                    color = activeTheme.textPrimary
                                )
                            }
                            if (singleImagePath != null) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Image prête • recadrage centré sans déformation",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = activeTheme.accentPrimary
                                )
                            }
                        } else if (bgMode == CustomBgMode.IMAGE_FOLDER) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { folderPicker.launch(null) },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = activeTheme.accentPrimary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Dossier", color = activeTheme.textPrimary, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        multiImagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = activeTheme.accentSecondary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Photos", color = activeTheme.textPrimary, maxLines = 1)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            val count = onCountFolderImages(previewSpec)
                            Text(
                                text = "$count image(s) dans le pool • 1 image aléatoire par niveau",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (count > 0) activeTheme.accentPrimary else activeTheme.malusTextColor
                            )
                            if (extraImagePaths.isNotEmpty() || folderUri != null) {
                                TextButton(
                                    onClick = {
                                        extraImagePaths.clear()
                                        folderUri = null
                                    }
                                ) {
                                    Text("Vider la sélection", color = DangerRed)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Note : Format idéal portrait 2:3 (ex. 1080 × 1620 px ou 1000 × 1500 px). L'image est recadrée automatiquement sans déformation et incluse dans l'export du thème.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = activeTheme.textSecondary
                        )
                    }
                }

                // Color Customization Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = activeTheme.surfaceCard,
                    border = BorderStroke(1.dp, activeTheme.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "COULEURS",
                            style = MaterialTheme.typography.labelLarge,
                            color = activeTheme.accentPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Target selectors
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ColorTargetChip("Principal", Color(accentPrimaryArgb), activeColorTarget == 0, activeTheme, Modifier.weight(1f)) {
                                activeColorTarget = 0
                            }
                            ColorTargetChip("Secondaire", Color(accentSecondaryArgb), activeColorTarget == 1, activeTheme, Modifier.weight(1f)) {
                                activeColorTarget = 1
                            }
                            ColorTargetChip("Fond", Color(bgColorArgb), activeColorTarget == 2, activeTheme, Modifier.weight(1f)) {
                                activeColorTarget = 2
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Rangées de briques (touchez une pastille pour modifier)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                            color = activeTheme.textSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            brickPalette.forEachIndexed { idx, argb ->
                                val selected = activeColorTarget == (3 + idx)
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(argb))
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) activeTheme.textPrimary else activeTheme.cardBorder,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { activeColorTarget = 3 + idx }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        val paletteChoices = if (activeColorTarget == 2) BgColorSwatches else ColorSwatches
                        val currentArgb = when (activeColorTarget) {
                            0 -> accentPrimaryArgb
                            1 -> accentSecondaryArgb
                            2 -> bgColorArgb
                            else -> brickPalette.getOrElse(activeColorTarget - 3) { 0xFF00F0FFL }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            paletteChoices.take(6).forEach { swatch ->
                                SwatchDot(
                                    argb = swatch,
                                    selected = swatch == currentArgb,
                                    theme = activeTheme,
                                    onClick = {
                                        when (activeColorTarget) {
                                            0 -> accentPrimaryArgb = swatch
                                            1 -> accentSecondaryArgb = swatch
                                            2 -> bgColorArgb = swatch
                                            else -> brickPalette[activeColorTarget - 3] = swatch
                                        }
                                    }
                                )
                            }
                        }
                        if (paletteChoices.size > 6) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                paletteChoices.drop(6).forEach { swatch ->
                                    SwatchDot(
                                        argb = swatch,
                                        selected = swatch == currentArgb,
                                        theme = activeTheme,
                                        onClick = {
                                            when (activeColorTarget) {
                                                0 -> accentPrimaryArgb = swatch
                                                1 -> accentSecondaryArgb = swatch
                                                2 -> bgColorArgb = swatch
                                                else -> brickPalette[activeColorTarget - 3] = swatch
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Sound Timbre Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = activeTheme.surfaceCard,
                    border = BorderStroke(1.dp, activeTheme.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PACK SONORE",
                                style = MaterialTheme.typography.labelLarge,
                                color = activeTheme.accentPrimary
                            )
                            TextButton(onClick = { onPreviewSound(soundTimbre) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = activeTheme.accentPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tester", color = activeTheme.accentPrimary)
                            }
                        }
                        SoundTimbre.entries.forEach { timbre ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        soundTimbre = timbre
                                        onPreviewSound(timbre)
                                    }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (soundTimbre == timbre) activeTheme.accentPrimary else Color.Transparent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = timbre.displayName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (soundTimbre == timbre) activeTheme.textPrimary else activeTheme.textSecondary
                                    )
                                    Text(
                                        text = timbre.subtitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                        color = activeTheme.textSecondary.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Ambient Music Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = activeTheme.surfaceCard,
                    border = BorderStroke(1.dp, activeTheme.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MUSIQUE D'AMBIANCE",
                                style = MaterialTheme.typography.labelLarge,
                                color = activeTheme.accentSecondary
                            )
                            TextButton(
                                onClick = {
                                    if (isPreviewingMusic) {
                                        isPreviewingMusic = false
                                        onStopPreviewMusic()
                                    } else {
                                        isPreviewingMusic = true
                                        onPreviewMusic(musicTrack)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isPreviewingMusic) Icons.Rounded.Stop else Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = activeTheme.accentSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isPreviewingMusic) "Stop" else "Écouter",
                                    color = activeTheme.accentSecondary
                                )
                            }
                        }
                        MusicTrack.entries.forEach { track ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        musicTrack = track
                                        isPreviewingMusic = true
                                        onPreviewMusic(track)
                                    }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (musicTrack == track) activeTheme.accentSecondary else Color.Transparent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = track.displayName,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (musicTrack == track) activeTheme.textPrimary else activeTheme.textSecondary
                                    )
                                    Text(
                                        text = track.subtitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                                        color = activeTheme.textSecondary.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            ErgonomicBottomBackBar(
                theme = activeTheme,
                onBack = onBack,
                backTestTag = "theme_editor_back",
                trailingContent = {
                    Button(
                        onClick = {
                            val finalSpec = previewSpec.copy(
                                id = initialSpec?.id ?: CustomThemeSpec().id,
                                name = name.trim().ifBlank { "Mon Thème" }
                            )
                            onSaveTheme(finalSpec)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("save_custom_theme_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeTheme.accentPrimary,
                            contentColor = activeTheme.onAccentPrimary
                        )
                    ) {
                        Text(
                            text = if (isEditing) "Enregistrer" else "Créer & Activer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }

        if (showDeleteConfirm && initialSpec != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                containerColor = activeTheme.surfaceElevated,
                title = { Text("Supprimer ce thème ?", color = activeTheme.textPrimary) },
                text = {
                    Text(
                        "Voulez-vous vraiment supprimer « ${initialSpec.name} » ? Cette action est définitive.",
                        color = activeTheme.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirm = false
                        onDeleteTheme(initialSpec.id)
                        onBack()
                    }) {
                        Text("Supprimer", color = DangerRed)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("Annuler", color = activeTheme.accentPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun ColorTargetChip(
    label: String,
    color: Color,
    selected: Boolean,
    theme: GameTheme,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) theme.accentPrimary.copy(alpha = 0.16f) else Color.Transparent,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) theme.accentPrimary else theme.cardBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.dp, theme.cardBorder, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = theme.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SwatchDot(
    argb: Long,
    selected: Boolean,
    theme: GameTheme,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color(argb))
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) theme.accentPrimary else theme.cardBorder,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = if (argb == 0xFFFFFFFFL || argb == 0xFFF1F5F9L || argb == 0xFFFFD166L) Color.Black else Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
