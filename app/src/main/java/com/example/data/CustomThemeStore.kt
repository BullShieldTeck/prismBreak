package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Base64
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.ui.theme.GameTheme
import com.example.ui.theme.MusicTrack
import com.example.ui.theme.PaddleStyle
import com.example.ui.theme.SoundTimbre
import com.example.ui.theme.ThemeBgStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlin.random.Random

enum class CustomBgMode {
    NONE,
    SINGLE_IMAGE,
    IMAGE_FOLDER
}

data class CustomThemeSpec(
    val id: String = "custom_${UUID.randomUUID().toString().take(8)}",
    val name: String = "Mon Thème",
    val bgMode: CustomBgMode = CustomBgMode.NONE,
    val singleImagePath: String? = null,
    val folderUri: String? = null,
    val extraImagePaths: List<String> = emptyList(),
    val bgColorArgb: Long = 0xFF070C1A,
    val accentPrimaryArgb: Long = 0xFF00F0FF,
    val accentSecondaryArgb: Long = 0xFFFF2E93,
    val brickPaletteArgbs: List<Long> = listOf(
        0xFF00F0FF,
        0xFF3A86FF,
        0xFF7B61FF,
        0xFFFF2E93,
        0xFF06D6A0
    ),
    val soundTimbre: SoundTimbre = SoundTimbre.CYBER_PURE,
    val musicTrack: MusicTrack = MusicTrack.CYBER_PULSE
) {
    fun toGameTheme(): GameTheme {
        val bg = Color(bgColorArgb)
        val primary = Color(accentPrimaryArgb)
        val secondary = Color(accentSecondaryArgb)
        val bricks = brickPaletteArgbs.map { Color(it) }.ifEmpty {
            listOf(primary, secondary, Color(0xFF7B61FF), Color(0xFF06D6A0), Color(0xFFFFD166))
        }
        val bgLuminance = bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f
        val primaryLuminance = primary.red * 0.299f + primary.green * 0.587f + primary.blue * 0.114f
        val isLightTheme = bgMode == CustomBgMode.NONE && bgLuminance > 0.65f
        val subtitle = when (bgMode) {
            CustomBgMode.SINGLE_IMAGE -> "Thème personnalisé • Image de fond"
            CustomBgMode.IMAGE_FOLDER -> "Thème personnalisé • Dossier aléatoire"
            CustomBgMode.NONE -> "Thème personnalisé • Couleurs & Audio"
        }
        return GameTheme(
            id = id,
            title = name,
            subtitle = subtitle,
            unlockHint = "Thème personnalisé",
            requiredStars = 0,
            bgTop = bg,
            bgBottom = if (isLightTheme) {
                bg
            } else {
                Color(
                    red = (bg.red * 0.72f).coerceIn(0f, 1f),
                    green = (bg.green * 0.72f).coerceIn(0f, 1f),
                    blue = (bg.blue * 0.72f).coerceIn(0f, 1f),
                    alpha = 1f
                )
            },
            surfaceCard = if (isLightTheme) Color(0xFFF1F5F9) else Color(0xD60C1222),
            surfaceElevated = if (isLightTheme) Color(0xFFFFFFFF) else Color(0xEB151D34),
            accentPrimary = primary,
            accentSecondary = secondary,
            accentTertiary = bricks.getOrElse(2) { primary },
            gridColor = if (isLightTheme) Color(0x140F172A) else primary.copy(alpha = 0.14f),
            borderGlow = primary,
            paddleCore = if (isLightTheme) Color(0xFF0F172A) else Color.White,
            paddleEdge = primary,
            ballCore = if (isLightTheme) Color(0xFF0F172A) else Color.White,
            ballGlow = primary,
            fireballColor = Color(0xFFFF5E3A),
            shieldColor = primary,
            brickPalette = bricks,
            armorColor = Color(0xFF64748B),
            explosiveColor = Color(0xFFFF4D6D),
            bonusColor = if (isLightTheme) Color(0xFFD97706) else Color(0xFFFFD166),
            regenColor = Color(0xFF2EC4B6),
            bgStyle = if (isLightTheme) ThemeBgStyle.PURE_LIGHT else ThemeBgStyle.CYBER_GRID,
            soundTimbre = soundTimbre,
            paddleStyle = PaddleStyle.NEON_BEAM,
            musicTrack = musicTrack,
            isLight = isLightTheme,
            textPrimary = if (isLightTheme) Color(0xFF0F172A) else Color.White,
            textSecondary = if (isLightTheme) Color(0xFF475569) else Color(0xB8FFFFFF),
            cardBorder = if (isLightTheme) Color(0x1F0F172A) else Color(0x24FFFFFF),
            onAccentPrimary = if (primaryLuminance < 0.52f) Color.White else Color(0xFF060913)
        )
    }
}

class CustomThemeStore(private val context: Context) {
    private val rootDir = File(context.filesDir, "custom_themes").apply { mkdirs() }
    private val imagesDir = File(rootDir, "images").apply { mkdirs() }
    private val indexFile = File(rootDir, "themes.json")

    private val _themes = MutableStateFlow<List<CustomThemeSpec>>(emptyList())
    val themes: StateFlow<List<CustomThemeSpec>> = _themes.asStateFlow()

    init {
        _themes.value = loadFromDisk()
    }

    fun getById(id: String): CustomThemeSpec? = _themes.value.firstOrNull { it.id == id }

    suspend fun saveTheme(spec: CustomThemeSpec) = withContext(Dispatchers.IO) {
        val current = _themes.value.toMutableList()
        val idx = current.indexOfFirst { it.id == spec.id }
        if (idx >= 0) {
            current[idx] = spec
        } else {
            current.add(0, spec)
        }
        writeToDisk(current)
        _themes.value = current
    }

    suspend fun deleteTheme(themeId: String) = withContext(Dispatchers.IO) {
        val target = _themes.value.firstOrNull { it.id == themeId }
        val updated = _themes.value.filterNot { it.id == themeId }
        writeToDisk(updated)
        _themes.value = updated

        if (target != null) {
            val stillReferenced = updated.flatMap {
                listOfNotNull(it.singleImagePath) + it.extraImagePaths
            }.toSet()
            (listOfNotNull(target.singleImagePath) + target.extraImagePaths).forEach { path ->
                if (path !in stillReferenced) {
                    runCatching { File(path).delete() }
                }
            }
        }
    }

    suspend fun importPickedImage(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@withContext null
            saveScaledImageBytes(bytes)
        }.getOrNull()
    }

    suspend fun persistFolderPermission(treeUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(treeUri, flags)
        }
        treeUri.toString()
    }

    fun countFolderImages(spec: CustomThemeSpec): Int {
        var count = spec.extraImagePaths.count { File(it).exists() }
        val uriStr = spec.folderUri
        if (!uriStr.isNullOrBlank()) {
            count += listChildImageUris(Uri.parse(uriStr)).size
        }
        return count
    }

    suspend fun loadRandomBackgroundBitmap(
        spec: CustomThemeSpec,
        previousKey: String?
    ): Pair<String, ImageBitmap>? = withContext(Dispatchers.IO) {
        when (spec.bgMode) {
            CustomBgMode.NONE -> null
            CustomBgMode.SINGLE_IMAGE -> {
                val path = spec.singleImagePath ?: return@withContext null
                val file = File(path)
                if (!file.exists()) return@withContext null
                val bmp = decodeSampledFile(file) ?: return@withContext null
                path to bmp.asImageBitmap()
            }
            CustomBgMode.IMAGE_FOLDER -> {
                val candidates = mutableListOf<Pair<String, () -> Bitmap?>>()
                spec.extraImagePaths.forEach { p ->
                    val f = File(p)
                    if (f.exists()) {
                        candidates.add(p to { decodeSampledFile(f) })
                    }
                }
                val uriStr = spec.folderUri
                if (!uriStr.isNullOrBlank()) {
                    listChildImageUris(Uri.parse(uriStr)).forEach { childUri ->
                        val key = childUri.toString()
                        candidates.add(key to { decodeSampledUri(childUri) })
                    }
                }
                if (candidates.isEmpty()) return@withContext null
                val filtered = if (candidates.size > 1 && previousKey != null) {
                    candidates.filter { it.first != previousKey }
                } else {
                    candidates
                }
                val chosen = filtered[Random.nextInt(filtered.size)]
                val bmp = chosen.second() ?: return@withContext null
                chosen.first to bmp.asImageBitmap()
            }
        }
    }

    suspend fun exportThemeToUri(spec: CustomThemeSpec, destUri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val json = specToJson(spec, includeImagesBase64 = true).toString(2)
            context.contentResolver.openOutputStream(destUri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: return@withContext false
            true
        }.getOrDefault(false)
    }

    suspend fun importThemeFromUri(srcUri: Uri): CustomThemeSpec? = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(srcUri)?.use {
                it.readBytes().toString(Charsets.UTF_8)
            } ?: return@withContext null
            val obj = JSONObject(raw)
            val newId = "custom_${UUID.randomUUID().toString().take(8)}"
            val name = obj.optString("name", "Thème Importé").take(36).ifBlank { "Thème Importé" }
            val bgMode = runCatching {
                CustomBgMode.valueOf(obj.optString("bgMode", CustomBgMode.NONE.name))
            }.getOrDefault(CustomBgMode.NONE)

            var singlePath: String? = null
            val base64Single = obj.optString("singleImageBase64", "")
            if (base64Single.isNotBlank()) {
                val bytes = Base64.decode(base64Single, Base64.DEFAULT)
                singlePath = saveScaledImageBytes(bytes)
            }

            val extraPaths = mutableListOf<String>()
            val extraArr = obj.optJSONArray("extraImagesBase64")
            if (extraArr != null) {
                for (i in 0 until extraArr.length()) {
                    val b64 = extraArr.optString(i, "")
                    if (b64.isNotBlank()) {
                        val bytes = Base64.decode(b64, Base64.DEFAULT)
                        saveScaledImageBytes(bytes)?.let { extraPaths.add(it) }
                    }
                }
            }

            val finalBgMode = when {
                bgMode == CustomBgMode.IMAGE_FOLDER && extraPaths.isEmpty() -> CustomBgMode.NONE
                bgMode == CustomBgMode.SINGLE_IMAGE && singlePath == null -> CustomBgMode.NONE
                else -> bgMode
            }

            val brickArr = obj.optJSONArray("brickPaletteArgbs")
            val bricks = mutableListOf<Long>()
            if (brickArr != null) {
                for (i in 0 until brickArr.length()) {
                    bricks.add(brickArr.optLong(i, 0xFF00F0FF))
                }
            }
            val timbre = runCatching {
                SoundTimbre.valueOf(obj.optString("soundTimbre", SoundTimbre.CYBER_PURE.name))
            }.getOrDefault(SoundTimbre.CYBER_PURE)
            val track = runCatching {
                MusicTrack.valueOf(obj.optString("musicTrack", MusicTrack.CYBER_PULSE.name))
            }.getOrDefault(MusicTrack.CYBER_PULSE)

            val imported = CustomThemeSpec(
                id = newId,
                name = name,
                bgMode = finalBgMode,
                singleImagePath = singlePath,
                folderUri = null,
                extraImagePaths = extraPaths,
                bgColorArgb = obj.optLong("bgColorArgb", 0xFF070C1A),
                accentPrimaryArgb = obj.optLong("accentPrimaryArgb", 0xFF00F0FF),
                accentSecondaryArgb = obj.optLong("accentSecondaryArgb", 0xFFFF2E93),
                brickPaletteArgbs = bricks.ifEmpty {
                    listOf(0xFF00F0FF, 0xFF3A86FF, 0xFF7B61FF, 0xFFFF2E93, 0xFF06D6A0)
                },
                soundTimbre = timbre,
                musicTrack = track
            )
            saveTheme(imported)
            imported
        }.getOrNull()
    }

    private fun listChildImageUris(treeUri: Uri): List<Uri> {
        val result = mutableListOf<Uri>()
        runCatching {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            )
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val childId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else ""
                    if (mime.startsWith("image/", ignoreCase = true)) {
                        result.add(DocumentsContract.buildDocumentUriUsingTree(treeUri, childId))
                    }
                }
            }
        }
        return result
    }

    private fun saveScaledImageBytes(bytes: ByteArray): String? {
        val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, optsBounds)
        if (optsBounds.outWidth <= 0 || optsBounds.outHeight <= 0) return null

        val sample = computeInSampleSize(optsBounds.outWidth, optsBounds.outHeight, 1600, 1600)
        val optsDecode = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, optsDecode) ?: return null

        val outFile = File(imagesDir, "bg_${UUID.randomUUID().toString().take(10)}.jpg")
        outFile.outputStream().use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        bmp.recycle()
        return outFile.absolutePath
    }

    private fun decodeSampledFile(file: File): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val sample = computeInSampleSize(bounds.outWidth, bounds.outHeight, 1440, 1920)
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(file.absolutePath, opts)
        }.getOrNull()
    }

    private fun decodeSampledUri(uri: Uri): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val sample = computeInSampleSize(bounds.outWidth, bounds.outHeight, 1440, 1920)
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
    }

    private fun computeInSampleSize(width: Int, height: Int, reqW: Int, reqH: Int): Int {
        var inSampleSize = 1
        if (height > reqH || width > reqW) {
            val halfH = height / 2
            val halfW = width / 2
            while ((halfH / inSampleSize) >= reqH && (halfW / inSampleSize) >= reqW) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun loadFromDisk(): List<CustomThemeSpec> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(indexFile.readText(Charsets.UTF_8))
            val list = mutableListOf<CustomThemeSpec>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(jsonToSpec(obj))
            }
            list
        }.getOrDefault(emptyList())
    }

    private fun writeToDisk(list: List<CustomThemeSpec>) {
        val arr = JSONArray()
        list.forEach { arr.put(specToJson(it, includeImagesBase64 = false)) }
        indexFile.writeText(arr.toString(2), Charsets.UTF_8)
    }

    private fun specToJson(spec: CustomThemeSpec, includeImagesBase64: Boolean): JSONObject {
        return JSONObject().apply {
            put("version", 1)
            put("id", spec.id)
            put("name", spec.name)
            put("bgMode", spec.bgMode.name)
            if (spec.singleImagePath != null) put("singleImagePath", spec.singleImagePath)
            if (spec.folderUri != null) put("folderUri", spec.folderUri)
            put("extraImagePaths", JSONArray(spec.extraImagePaths))
            put("bgColorArgb", spec.bgColorArgb)
            put("accentPrimaryArgb", spec.accentPrimaryArgb)
            put("accentSecondaryArgb", spec.accentSecondaryArgb)
            put("brickPaletteArgbs", JSONArray(spec.brickPaletteArgbs))
            put("soundTimbre", spec.soundTimbre.name)
            put("musicTrack", spec.musicTrack.name)

            if (includeImagesBase64) {
                spec.singleImagePath?.let { path ->
                    val f = File(path)
                    if (f.exists()) {
                        encodeCompressedFileToBase64(f)?.let { put("singleImageBase64", it) }
                    }
                }
                val b64Arr = JSONArray()
                var embeddedCount = 0
                spec.extraImagePaths.forEach { path ->
                    if (embeddedCount < 18) {
                        val f = File(path)
                        if (f.exists()) {
                            encodeCompressedFileToBase64(f)?.let {
                                b64Arr.put(it)
                                embeddedCount++
                            }
                        }
                    }
                }
                spec.folderUri?.let { uriStr ->
                    listChildImageUris(Uri.parse(uriStr)).forEach { childUri ->
                        if (embeddedCount < 18) {
                            encodeCompressedUriToBase64(childUri)?.let {
                                b64Arr.put(it)
                                embeddedCount++
                            }
                        }
                    }
                }
                if (b64Arr.length() > 0) {
                    put("extraImagesBase64", b64Arr)
                }
            }
        }
    }

    private fun encodeCompressedFileToBase64(file: File): String? {
        return runCatching {
            val bmp = decodeSampledFile(file) ?: return@runCatching null
            val bytes = encodePreviewBytes(bmp)
            bmp.recycle()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun encodeCompressedUriToBase64(uri: Uri): String? {
        return runCatching {
            val bmp = decodeSampledUri(uri) ?: return@runCatching null
            val bytes = encodePreviewBytes(bmp)
            bmp.recycle()
            Base64.encodeToString(bytes, Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun jsonToSpec(obj: JSONObject): CustomThemeSpec {
        val extraArr = obj.optJSONArray("extraImagePaths")
        val extras = mutableListOf<String>()
        if (extraArr != null) {
            for (i in 0 until extraArr.length()) {
                extras.add(extraArr.optString(i))
            }
        }
        val brickArr = obj.optJSONArray("brickPaletteArgbs")
        val bricks = mutableListOf<Long>()
        if (brickArr != null) {
            for (i in 0 until brickArr.length()) {
                bricks.add(brickArr.optLong(i))
            }
        }
        return CustomThemeSpec(
            id = obj.optString("id"),
            name = obj.optString("name", "Mon Thème"),
            bgMode = runCatching {
                CustomBgMode.valueOf(obj.optString("bgMode", CustomBgMode.NONE.name))
            }.getOrDefault(CustomBgMode.NONE),
            singleImagePath = obj.optString("singleImagePath").takeIf { it.isNotBlank() },
            folderUri = obj.optString("folderUri").takeIf { it.isNotBlank() },
            extraImagePaths = extras,
            bgColorArgb = obj.optLong("bgColorArgb", 0xFF070C1A),
            accentPrimaryArgb = obj.optLong("accentPrimaryArgb", 0xFF00F0FF),
            accentSecondaryArgb = obj.optLong("accentSecondaryArgb", 0xFFFF2E93),
            brickPaletteArgbs = bricks.ifEmpty {
                listOf(0xFF00F0FF, 0xFF3A86FF, 0xFF7B61FF, 0xFFFF2E93, 0xFF06D6A0)
            },
            soundTimbre = runCatching {
                SoundTimbre.valueOf(obj.optString("soundTimbre", SoundTimbre.CYBER_PURE.name))
            }.getOrDefault(SoundTimbre.CYBER_PURE),
            musicTrack = runCatching {
                MusicTrack.valueOf(obj.optString("musicTrack", MusicTrack.CYBER_PULSE.name))
            }.getOrDefault(MusicTrack.CYBER_PULSE)
        )
    }

    companion object {
        fun encodePreviewBytes(bmp: Bitmap): ByteArray {
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 80, out)
            return out.toByteArray()
        }
    }
}
