package com.example.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class ThemeBgStyle {
    CYBER_GRID,
    OBSIDIAN_SHARDS,
    AMOLED_PURE,
    PURE_LIGHT,
    MATERIAL_DYNAMIC,
    SYNTHWAVE_HORIZON,
    JUNGLE_CANOPY,
    MAGMA_EMBERS,
    AURORA_RIBBONS,
    SAKURA_PETALS,
    CRYO_CRYSTALS,
    SOLAR_CORONA,
    NEBULA_VORTEX,
    IMPERIAL_GOLD,
    PRISM_SPECTRUM
}

enum class MusicTrack(
    val displayName: String,
    val subtitle: String,
    val bpmHome: Int,
    val bpmGame: Int
) {
    CYBER_PULSE("Cyber Néon", "Nappes synthé sombres & arpèges électro", 86, 122),
    MATERIAL_FLOW("Material Harmony", "Marimba doux, accords lumineux et pulse moderne", 84, 114),
    CRYSTAL_GLASS("Cristal & Verre", "Harmoniques cristallines et nappes pures", 78, 110),
    SYNTHWAVE_86("Synthwave 1986", "Basse rétro 80s et arpèges analogiques", 92, 126),
    JUNGLE_TRIBAL("Jungle Émeraude", "Kalimba pentatonique et percussions douces", 88, 118),
    MAGMA_FORGE("Magma & Forge", "Basse volcanique et pulsations intenses", 86, 128),
    AURORA_DRIFT("Aurore Boréale", "Nappes célestes planantes et arpèges aériens", 76, 108),
    SAKURA_ZEN("Sakura Zen", "Koto pincé japonais et ambiance apaisante", 76, 108),
    NEBULA_LOFI("Nébuleuse Lo-Fi", "Accords jazz-chill feutrés et groove cosmique", 80, 112),
    IMPERIAL_PRISM("Prisme Impérial", "Synthés majestueux et arpèges dorés", 84, 120)
}

enum class SoundTimbre(val displayName: String, val subtitle: String) {
    CYBER_PURE("Cyber Pur", "Lueurs néon nettes et précises"),
    MODERN_SOFT("Moderne 2026", "Attaque veloutée et basse douce"),
    ZEN_BAMBOO("Zen & Bambou", "Notes pentatoniques apaisantes"),
    CRYSTAL_GLASS("Cristal Verre", "Résonance claire et aérienne"),
    LOFI_CHILL("Lo-Fi Velvet", "Timbre feutré chaleureux"),
    RETRO_SYNTH("Synthé Rétro 86", "Son arcade classique 8-bit"),
    ANALOG_WARM("Analogique Chaud", "Synthèse ronde et profonde"),
    ETHEREAL_CHIME("Carillon Éthéré", "Harmoniques lumineuses douces"),
    HYPER_PULSE("Hyper Pulse", "Impact électro percutant")
}

enum class PaddleStyle {
    NEON_BEAM,
    GLASS_BLADE,
    CHROME_RETRO,
    FORGED_CORE,
    PRISM_WAVE
}

data class GameTheme(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlockHint: String,
    val requiredStars: Int,
    val bgTop: Color,
    val bgBottom: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentTertiary: Color,
    val gridColor: Color,
    val borderGlow: Color,
    val paddleCore: Color,
    val paddleEdge: Color,
    val ballCore: Color,
    val ballGlow: Color,
    val fireballColor: Color,
    val shieldColor: Color,
    val brickPalette: List<Color>,
    val armorColor: Color,
    val explosiveColor: Color,
    val bonusColor: Color,
    val regenColor: Color,
    val bgStyle: ThemeBgStyle,
    val soundTimbre: SoundTimbre,
    val paddleStyle: PaddleStyle,
    val musicTrack: MusicTrack = MusicTrack.CYBER_PULSE,
    val isLight: Boolean = false,
    val textPrimary: Color = Color.White,
    val textSecondary: Color = Color(0xB8FFFFFF),
    val cardBorder: Color = Color(0x24FFFFFF),
    val onAccentPrimary: Color = Color(0xFF060913)
) {
    val highlightGold: Color
        get() = if (isLight) Color(0xFFD97706) else Color(0xFFFFD166)

    val positiveAccent: Color
        get() = if (isLight) Color(0xFF059669) else Color(0xFF22E58A)

    val malusTextColor: Color
        get() = if (isLight) Color(0xFFDC2626) else Color(0xFFFCA5A5)
}

object GameThemes {
    val NeonCyber = GameTheme(
        id = "neon_cyber",
        title = "Néon Cyber 2026",
        subtitle = "Noir profond, lueurs cyan/magenta, grille holographique",
        unlockHint = "Thème par défaut",
        requiredStars = 0,
        bgTop = Color(0xFF040714),
        bgBottom = Color(0xFF0A1128),
        surfaceCard = Color(0xCC0F1730),
        surfaceElevated = Color(0xE6182447),
        accentPrimary = Color(0xFF00F0FF),
        accentSecondary = Color(0xFFFF2E93),
        accentTertiary = Color(0xFF7B61FF),
        gridColor = Color(0x2200F0FF),
        borderGlow = Color(0xFF00F0FF),
        paddleCore = Color(0xFFE0FCFF),
        paddleEdge = Color(0xFF00F0FF),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFF00F0FF),
        fireballColor = Color(0xFFFF5E3A),
        shieldColor = Color(0xFF00F0FF),
        brickPalette = listOf(
            Color(0xFF00F0FF),
            Color(0xFF3A86FF),
            Color(0xFF7B61FF),
            Color(0xFFFF2E93),
            Color(0xFF06D6A0)
        ),
        armorColor = Color(0xFF64748B),
        explosiveColor = Color(0xFFFF4D6D),
        bonusColor = Color(0xFFFFD166),
        regenColor = Color(0xFF2EC4B6),
        bgStyle = ThemeBgStyle.CYBER_GRID,
        soundTimbre = SoundTimbre.CYBER_PURE,
        paddleStyle = PaddleStyle.NEON_BEAM,
        musicTrack = MusicTrack.CYBER_PULSE
    )

    val ObsidianGlass = GameTheme(
        id = "obsidian_glass",
        title = "Obsidian Glass",
        subtitle = "Verre dépoli sombre, reflets platine et or brossé",
        unlockHint = "Débloqué dès le départ",
        requiredStars = 0,
        bgTop = Color(0xFF0A0B0E),
        bgBottom = Color(0xFF171A21),
        surfaceCard = Color(0xCC181B22),
        surfaceElevated = Color(0xE6232833),
        accentPrimary = Color(0xFFF5C451),
        accentSecondary = Color(0xFFE2E8F0),
        accentTertiary = Color(0xFF38BDF8),
        gridColor = Color(0x1AF5C451),
        borderGlow = Color(0xFFF5C451),
        paddleCore = Color(0xFFF8FAFC),
        paddleEdge = Color(0xFFF5C451),
        ballCore = Color(0xFFFFFBEB),
        ballGlow = Color(0xFFF5C451),
        fireballColor = Color(0xFFFF7A00),
        shieldColor = Color(0xFFF5C451),
        brickPalette = listOf(
            Color(0xFFE2E8F0),
            Color(0xFF94A3B8),
            Color(0xFFF5C451),
            Color(0xFF38BDF8),
            Color(0xFFA78BFA)
        ),
        armorColor = Color(0xFF475569),
        explosiveColor = Color(0xFFFB7185),
        bonusColor = Color(0xFFFACC15),
        regenColor = Color(0xFF34D399),
        bgStyle = ThemeBgStyle.OBSIDIAN_SHARDS,
        soundTimbre = SoundTimbre.CRYSTAL_GLASS,
        paddleStyle = PaddleStyle.GLASS_BLADE,
        musicTrack = MusicTrack.CRYSTAL_GLASS
    )

    val AmoledPure = GameTheme(
        id = "amoled_pure",
        title = "AMOLED Pur",
        subtitle = "Noir absolu minimaliste, contrastes purs et tracés néon",
        unlockHint = "Débloqué dès le départ",
        requiredStars = 0,
        bgTop = Color(0xFF000000),
        bgBottom = Color(0xFF000000),
        surfaceCard = Color(0xEE050508),
        surfaceElevated = Color(0xF50B0B10),
        accentPrimary = Color(0xFF00F0FF),
        accentSecondary = Color(0xFFFF2E93),
        accentTertiary = Color(0xFFFFFFFF),
        gridColor = Color(0x14FFFFFF),
        borderGlow = Color(0xFF00F0FF),
        paddleCore = Color(0xFFFFFFFF),
        paddleEdge = Color(0xFF00F0FF),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFF00F0FF),
        fireballColor = Color(0xFFFF5E3A),
        shieldColor = Color(0xFF00F0FF),
        brickPalette = listOf(
            Color(0xFF00F0FF),
            Color(0xFFFF2E93),
            Color(0xFF22E58A),
            Color(0xFFFACC15),
            Color(0xFFA855F7)
        ),
        armorColor = Color(0xFF475569),
        explosiveColor = Color(0xFFFF3B5C),
        bonusColor = Color(0xFFFFD166),
        regenColor = Color(0xFF2DD4BF),
        bgStyle = ThemeBgStyle.AMOLED_PURE,
        soundTimbre = SoundTimbre.CYBER_PURE,
        paddleStyle = PaddleStyle.NEON_BEAM,
        musicTrack = MusicTrack.CYBER_PULSE
    )

    val PureLight = GameTheme(
        id = "pure_light",
        title = "Clair Pur",
        subtitle = "Fond blanc pur minimaliste, contraste élevé et reflets azur",
        unlockHint = "Débloqué dès le départ",
        requiredStars = 0,
        bgTop = Color(0xFFFFFFFF),
        bgBottom = Color(0xFFFFFFFF),
        surfaceCard = Color(0xFFF1F5F9),
        surfaceElevated = Color(0xFFFFFFFF),
        accentPrimary = Color(0xFF0284C7),
        accentSecondary = Color(0xFFDB2777),
        accentTertiary = Color(0xFF7C3AED),
        gridColor = Color(0x140F172A),
        borderGlow = Color(0xFF0284C7),
        paddleCore = Color(0xFF0F172A),
        paddleEdge = Color(0xFF0284C7),
        ballCore = Color(0xFF0F172A),
        ballGlow = Color(0xFF0284C7),
        fireballColor = Color(0xFFEA580C),
        shieldColor = Color(0xFF0284C7),
        brickPalette = listOf(
            Color(0xFF0284C7),
            Color(0xFF2563EB),
            Color(0xFF7C3AED),
            Color(0xFFDB2777),
            Color(0xFF059669)
        ),
        armorColor = Color(0xFF64748B),
        explosiveColor = Color(0xFFE11D48),
        bonusColor = Color(0xFFD97706),
        regenColor = Color(0xFF0D9488),
        bgStyle = ThemeBgStyle.PURE_LIGHT,
        soundTimbre = SoundTimbre.MODERN_SOFT,
        paddleStyle = PaddleStyle.NEON_BEAM,
        musicTrack = MusicTrack.MATERIAL_FLOW,
        isLight = true,
        textPrimary = Color(0xFF0F172A),
        textSecondary = Color(0xFF475569),
        cardBorder = Color(0x1F0F172A),
        onAccentPrimary = Color.White
    )

    val MaterialYou = GameTheme(
        id = "material_you",
        title = "Material You",
        subtitle = "Couleurs dynamiques adaptées au fond d'écran du téléphone",
        unlockHint = "Débloqué dès le départ",
        requiredStars = 0,
        bgTop = Color(0xFF121318),
        bgBottom = Color(0xFF1C1E26),
        surfaceCard = Color(0xD920232D),
        surfaceElevated = Color(0xEC2B2F3C),
        accentPrimary = Color(0xFFA8C7FA),
        accentSecondary = Color(0xFFE5B8F4),
        accentTertiary = Color(0xFF8AB4F8),
        gridColor = Color(0x20A8C7FA),
        borderGlow = Color(0xFFA8C7FA),
        paddleCore = Color(0xFFF1F5F9),
        paddleEdge = Color(0xFFA8C7FA),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFFA8C7FA),
        fireballColor = Color(0xFFFF6B4A),
        shieldColor = Color(0xFFA8C7FA),
        brickPalette = listOf(
            Color(0xFFA8C7FA),
            Color(0xFF8AB4F8),
            Color(0xFFC58AF9),
            Color(0xFFE5B8F4),
            Color(0xFF78D9EC)
        ),
        armorColor = Color(0xFF8E918F),
        explosiveColor = Color(0xFFF2B8B5),
        bonusColor = Color(0xFFFDD663),
        regenColor = Color(0xFF81C995),
        bgStyle = ThemeBgStyle.MATERIAL_DYNAMIC,
        soundTimbre = SoundTimbre.MODERN_SOFT,
        paddleStyle = PaddleStyle.GLASS_BLADE,
        musicTrack = MusicTrack.MATERIAL_FLOW
    )

    val Synthwave1986 = GameTheme(
        id = "synthwave_1986",
        title = "Synthwave 1986",
        subtitle = "Hommage rétro-futuriste, horizon laser et chrome",
        unlockHint = "Débloqué à 6 étoiles",
        requiredStars = 6,
        bgTop = Color(0xFF14072B),
        bgBottom = Color(0xFF280B45),
        surfaceCard = Color(0xCC210C3A),
        surfaceElevated = Color(0xE6311254),
        accentPrimary = Color(0xFFFF3CAC),
        accentSecondary = Color(0xFF2AF598),
        accentTertiary = Color(0xFFFFB800),
        gridColor = Color(0x2EFF3CAC),
        borderGlow = Color(0xFFFF3CAC),
        paddleCore = Color(0xFFFFE5F4),
        paddleEdge = Color(0xFFFF3CAC),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFF00F5D4),
        fireballColor = Color(0xFFFF6B00),
        shieldColor = Color(0xFF2AF598),
        brickPalette = listOf(
            Color(0xFFFF3CAC),
            Color(0xFFFF8C42),
            Color(0xFFFFD166),
            Color(0xFF00F5D4),
            Color(0xFF9B5DE5)
        ),
        armorColor = Color(0xFF7E6B9B),
        explosiveColor = Color(0xFFFF2A55),
        bonusColor = Color(0xFFFFE600),
        regenColor = Color(0xFF00F5D4),
        bgStyle = ThemeBgStyle.SYNTHWAVE_HORIZON,
        soundTimbre = SoundTimbre.RETRO_SYNTH,
        paddleStyle = PaddleStyle.CHROME_RETRO,
        musicTrack = MusicTrack.SYNTHWAVE_86
    )

    val JungleCanopy = GameTheme(
        id = "jungle_canopy",
        title = "Jungle Émeraude",
        subtitle = "Canopée tropicale, lianes bioluminescentes et ambre sauvage",
        unlockHint = "Débloqué à 18 étoiles",
        requiredStars = 18,
        bgTop = Color(0xFF04140C),
        bgBottom = Color(0xFF0B2718),
        surfaceCard = Color(0xCC0C2418),
        surfaceElevated = Color(0xE6133524),
        accentPrimary = Color(0xFF22E58A),
        accentSecondary = Color(0xFFFACC15),
        accentTertiary = Color(0xFF34D399),
        gridColor = Color(0x2222E58A),
        borderGlow = Color(0xFF22E58A),
        paddleCore = Color(0xFFECFDF5),
        paddleEdge = Color(0xFF22E58A),
        ballCore = Color(0xFFFEF9C3),
        ballGlow = Color(0xFF4ADE80),
        fireballColor = Color(0xFFFF6B2B),
        shieldColor = Color(0xFF22E58A),
        brickPalette = listOf(
            Color(0xFF22C55E),
            Color(0xFF10B981),
            Color(0xFF84CC16),
            Color(0xFFFACC15),
            Color(0xFF14B8A6)
        ),
        armorColor = Color(0xFF4D6257),
        explosiveColor = Color(0xFFFB7185),
        bonusColor = Color(0xFFFDE047),
        regenColor = Color(0xFF4ADE80),
        bgStyle = ThemeBgStyle.JUNGLE_CANOPY,
        soundTimbre = SoundTimbre.ETHEREAL_CHIME,
        paddleStyle = PaddleStyle.PRISM_WAVE,
        musicTrack = MusicTrack.JUNGLE_TRIBAL
    )

    val MagmaPulse = GameTheme(
        id = "magma_pulse",
        title = "Magma Pulse",
        subtitle = "Roche volcanique, braises vives et éclats incandescents",
        unlockHint = "Débloqué à 36 étoiles",
        requiredStars = 36,
        bgTop = Color(0xFF140607),
        bgBottom = Color(0xFF2B0B0A),
        surfaceCard = Color(0xCC240B0B),
        surfaceElevated = Color(0xE6381211),
        accentPrimary = Color(0xFFFF6D00),
        accentSecondary = Color(0xFFFFD000),
        accentTertiary = Color(0xFFFF2A54),
        gridColor = Color(0x26FF6D00),
        borderGlow = Color(0xFFFF6D00),
        paddleCore = Color(0xFFFFE4C4),
        paddleEdge = Color(0xFFFF5400),
        ballCore = Color(0xFFFFF8E1),
        ballGlow = Color(0xFFFF9100),
        fireballColor = Color(0xFFFF2A00),
        shieldColor = Color(0xFFFFB703),
        brickPalette = listOf(
            Color(0xFFFF4800),
            Color(0xFFFF6D00),
            Color(0xFFFF9E00),
            Color(0xFFFFD000),
            Color(0xFFE01E37)
        ),
        armorColor = Color(0xFF5C4B51),
        explosiveColor = Color(0xFFFF1E42),
        bonusColor = Color(0xFFFFEA00),
        regenColor = Color(0xFFFB8500),
        bgStyle = ThemeBgStyle.MAGMA_EMBERS,
        soundTimbre = SoundTimbre.ANALOG_WARM,
        paddleStyle = PaddleStyle.FORGED_CORE,
        musicTrack = MusicTrack.MAGMA_FORGE
    )

    val AuroraBorealis = GameTheme(
        id = "aurora_borealis",
        title = "Aurora Borealis",
        subtitle = "Voiles lumineux émeraude, saphir et aurore violette",
        unlockHint = "Débloqué à 60 étoiles",
        requiredStars = 60,
        bgTop = Color(0xFF041218),
        bgBottom = Color(0xFF0C1830),
        surfaceCard = Color(0xCC0D1E2E),
        surfaceElevated = Color(0xE6142C42),
        accentPrimary = Color(0xFF2EE59D),
        accentSecondary = Color(0xFFA855F7),
        accentTertiary = Color(0xFF38BDF8),
        gridColor = Color(0x202EE59D),
        borderGlow = Color(0xFF2EE59D),
        paddleCore = Color(0xFFE6FFF6),
        paddleEdge = Color(0xFF2EE59D),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFF38BDF8),
        fireballColor = Color(0xFFFF6B6B),
        shieldColor = Color(0xFF2EE59D),
        brickPalette = listOf(
            Color(0xFF2EE59D),
            Color(0xFF00D2FF),
            Color(0xFF6366F1),
            Color(0xFFA855F7),
            Color(0xFF34D399)
        ),
        armorColor = Color(0xFF52667A),
        explosiveColor = Color(0xFFF43F5E),
        bonusColor = Color(0xFFFDE047),
        regenColor = Color(0xFF2DD4BF),
        bgStyle = ThemeBgStyle.AURORA_RIBBONS,
        soundTimbre = SoundTimbre.ETHEREAL_CHIME,
        paddleStyle = PaddleStyle.PRISM_WAVE,
        musicTrack = MusicTrack.AURORA_DRIFT
    )

    val SakuraCyber = GameTheme(
        id = "sakura_cyber",
        title = "Sakura Nuit",
        subtitle = "Ciel indigo nocturne, pétales lumineux et reflets cerisier",
        unlockHint = "Débloqué à 95 étoiles",
        requiredStars = 95,
        bgTop = Color(0xFF15081D),
        bgBottom = Color(0xFF261033),
        surfaceCard = Color(0xCC210E2E),
        surfaceElevated = Color(0xE6311544),
        accentPrimary = Color(0xFFFF7EB6),
        accentSecondary = Color(0xFF7AF0FF),
        accentTertiary = Color(0xFFFDA4AF),
        gridColor = Color(0x22FF7EB6),
        borderGlow = Color(0xFFFF7EB6),
        paddleCore = Color(0xFFFFF1F6),
        paddleEdge = Color(0xFFFF7EB6),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFFFF9ECE),
        fireballColor = Color(0xFFFF5D3B),
        shieldColor = Color(0xFF7AF0FF),
        brickPalette = listOf(
            Color(0xFFFF7EB6),
            Color(0xFFF472B6),
            Color(0xFFC084FC),
            Color(0xFF7AF0FF),
            Color(0xFFFDA4AF)
        ),
        armorColor = Color(0xFF6B5A7A),
        explosiveColor = Color(0xFFFF3366),
        bonusColor = Color(0xFFFDE047),
        regenColor = Color(0xFF5EEAD4),
        bgStyle = ThemeBgStyle.SAKURA_PETALS,
        soundTimbre = SoundTimbre.ZEN_BAMBOO,
        paddleStyle = PaddleStyle.PRISM_WAVE,
        musicTrack = MusicTrack.SAKURA_ZEN
    )

    val CryoGlacier = GameTheme(
        id = "cryo_glacier",
        title = "Cryo Glacier",
        subtitle = "Abysses arctiques, cristaux géométriques et givre azur",
        unlockHint = "Débloqué à 140 étoiles",
        requiredStars = 140,
        bgTop = Color(0xFF031320),
        bgBottom = Color(0xFF0A243B),
        surfaceCard = Color(0xCC0B1F33),
        surfaceElevated = Color(0xE612314F),
        accentPrimary = Color(0xFF7DD3FC),
        accentSecondary = Color(0xFFE0F2FE),
        accentTertiary = Color(0xFF22D3EE),
        gridColor = Color(0x207DD3FC),
        borderGlow = Color(0xFF38BDF8),
        paddleCore = Color(0xFFF0F9FF),
        paddleEdge = Color(0xFF38BDF8),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFF7DD3FC),
        fireballColor = Color(0xFFFF7849),
        shieldColor = Color(0xFF22D3EE),
        brickPalette = listOf(
            Color(0xFF38BDF8),
            Color(0xFF22D3EE),
            Color(0xFF7DD3FC),
            Color(0xFFA5F3FC),
            Color(0xFF60A5FA)
        ),
        armorColor = Color(0xFF475569),
        explosiveColor = Color(0xFFFB7185),
        bonusColor = Color(0xFFFACC15),
        regenColor = Color(0xFF2DD4BF),
        bgStyle = ThemeBgStyle.CRYO_CRYSTALS,
        soundTimbre = SoundTimbre.CRYSTAL_GLASS,
        paddleStyle = PaddleStyle.GLASS_BLADE,
        musicTrack = MusicTrack.CRYSTAL_GLASS
    )

    val SolarTempest = GameTheme(
        id = "solar_tempest",
        title = "Tempête Solaire",
        subtitle = "Couronne solaire dorée, ondes thermiques et plasma ambré",
        unlockHint = "Débloqué à 190 étoiles",
        requiredStars = 190,
        bgTop = Color(0xFF170D03),
        bgBottom = Color(0xFF2E1A04),
        surfaceCard = Color(0xCC241505),
        surfaceElevated = Color(0xE6382108),
        accentPrimary = Color(0xFFFFC300),
        accentSecondary = Color(0xFFFF6B2B),
        accentTertiary = Color(0xFFFFF275),
        gridColor = Color(0x24FFC300),
        borderGlow = Color(0xFFFFC300),
        paddleCore = Color(0xFFFFF8DC),
        paddleEdge = Color(0xFFFFB703),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFFFFD60A),
        fireballColor = Color(0xFFFF3B1D),
        shieldColor = Color(0xFFFFD60A),
        brickPalette = listOf(
            Color(0xFFFFC300),
            Color(0xFFFF9E00),
            Color(0xFFFF6D00),
            Color(0xFFFFEA00),
            Color(0xFFFB5607)
        ),
        armorColor = Color(0xFF6B5B45),
        explosiveColor = Color(0xFFFF2A54),
        bonusColor = Color(0xFFFFF275),
        regenColor = Color(0xFF4ADE80),
        bgStyle = ThemeBgStyle.SOLAR_CORONA,
        soundTimbre = SoundTimbre.HYPER_PULSE,
        paddleStyle = PaddleStyle.FORGED_CORE,
        musicTrack = MusicTrack.MAGMA_FORGE
    )

    val NebulaVoid = GameTheme(
        id = "nebula_void",
        title = "Nébuleuse Astrale",
        subtitle = "Cosmos ultraviolet, spirales stellaires et poussière d'étoiles",
        unlockHint = "Débloqué à 245 étoiles",
        requiredStars = 245,
        bgTop = Color(0xFF08051A),
        bgBottom = Color(0xFF190B3A),
        surfaceCard = Color(0xCC140A30),
        surfaceElevated = Color(0xE6201148),
        accentPrimary = Color(0xFFA78BFA),
        accentSecondary = Color(0xFF38BDF8),
        accentTertiary = Color(0xFFE879F9),
        gridColor = Color(0x22A78BFA),
        borderGlow = Color(0xFFA78BFA),
        paddleCore = Color(0xFFF5F3FF),
        paddleEdge = Color(0xFFA78BFA),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFFE879F9),
        fireballColor = Color(0xFFFF6B4A),
        shieldColor = Color(0xFF38BDF8),
        brickPalette = listOf(
            Color(0xFFA78BFA),
            Color(0xFFC084FC),
            Color(0xFFE879F9),
            Color(0xFF38BDF8),
            Color(0xFF818CF8)
        ),
        armorColor = Color(0xFF4C4A73),
        explosiveColor = Color(0xFFFB7185),
        bonusColor = Color(0xFFFDE047),
        regenColor = Color(0xFF34D399),
        bgStyle = ThemeBgStyle.NEBULA_VORTEX,
        soundTimbre = SoundTimbre.LOFI_CHILL,
        paddleStyle = PaddleStyle.NEON_BEAM,
        musicTrack = MusicTrack.NEBULA_LOFI
    )

    val ImperialOnyx = GameTheme(
        id = "imperial_onyx",
        title = "Onyx Impérial",
        subtitle = "Anthracite satiné, filigranes champagne et lignes d'or pur",
        unlockHint = "Débloqué à 300 étoiles",
        requiredStars = 300,
        bgTop = Color(0xFF0B0A08),
        bgBottom = Color(0xFF1A1610),
        surfaceCard = Color(0xCC18150F),
        surfaceElevated = Color(0xE6262016),
        accentPrimary = Color(0xFFFDE68A),
        accentSecondary = Color(0xFFF59E0B),
        accentTertiary = Color(0xFFFEF3C7),
        gridColor = Color(0x1EFDE68A),
        borderGlow = Color(0xFFF59E0B),
        paddleCore = Color(0xFFFFFBEB),
        paddleEdge = Color(0xFFF59E0B),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFFFDE68A),
        fireballColor = Color(0xFFFF5400),
        shieldColor = Color(0xFFFDE68A),
        brickPalette = listOf(
            Color(0xFFFDE68A),
            Color(0xFFFBBF24),
            Color(0xFFD97706),
            Color(0xFFE2E8F0),
            Color(0xFFF59E0B)
        ),
        armorColor = Color(0xFF57534E),
        explosiveColor = Color(0xFFF43F5E),
        bonusColor = Color(0xFFFEF08A),
        regenColor = Color(0xFF10B981),
        bgStyle = ThemeBgStyle.IMPERIAL_GOLD,
        soundTimbre = SoundTimbre.MODERN_SOFT,
        paddleStyle = PaddleStyle.CHROME_RETRO,
        musicTrack = MusicTrack.IMPERIAL_PRISM
    )

    val PrismApotheosis = GameTheme(
        id = "prism_apotheosis",
        title = "Prisme Absolu",
        subtitle = "Récompense ultime 360★ : faisceaux irisés et spectre infini",
        unlockHint = "Débloqué à 360 étoiles",
        requiredStars = 360,
        bgTop = Color(0xFF060718),
        bgBottom = Color(0xFF130B2E),
        surfaceCard = Color(0xCC0F122D),
        surfaceElevated = Color(0xE61A1E47),
        accentPrimary = Color(0xFF00F5D4),
        accentSecondary = Color(0xFFFF3CAC),
        accentTertiary = Color(0xFFFDE047),
        gridColor = Color(0x2600F5D4),
        borderGlow = Color(0xFF00F5D4),
        paddleCore = Color(0xFFFFFFFF),
        paddleEdge = Color(0xFF00F5D4),
        ballCore = Color(0xFFFFFFFF),
        ballGlow = Color(0xFFFF3CAC),
        fireballColor = Color(0xFFFF5E3A),
        shieldColor = Color(0xFF00F5D4),
        brickPalette = listOf(
            Color(0xFF00F5D4),
            Color(0xFF38BDF8),
            Color(0xFFA855F7),
            Color(0xFFFF3CAC),
            Color(0xFFFDE047)
        ),
        armorColor = Color(0xFF64748B),
        explosiveColor = Color(0xFFFF2A6D),
        bonusColor = Color(0xFFFDE047),
        regenColor = Color(0xFF22E58A),
        bgStyle = ThemeBgStyle.PRISM_SPECTRUM,
        soundTimbre = SoundTimbre.ETHEREAL_CHIME,
        paddleStyle = PaddleStyle.PRISM_WAVE,
        musicTrack = MusicTrack.IMPERIAL_PRISM
    )

    val all: List<GameTheme> = listOf(
        NeonCyber,
        ObsidianGlass,
        AmoledPure,
        PureLight,
        MaterialYou,
        Synthwave1986,
        JungleCanopy,
        MagmaPulse,
        AuroraBorealis,
        SakuraCyber,
        CryoGlacier,
        SolarTempest,
        NebulaVoid,
        ImperialOnyx,
        PrismApotheosis
    )

    fun byId(id: String): GameTheme = all.firstOrNull { it.id == id } ?: NeonCyber

    fun unlockedByStars(totalStars: Int): List<GameTheme> =
        all.filter { totalStars >= it.requiredStars }

    fun unlockedByStarsCount(totalStars: Int): Int =
        all.count { totalStars >= it.requiredStars }

    fun resolveForContext(
        theme: GameTheme,
        context: Context,
        isSystemDark: Boolean
    ): GameTheme {
        if (theme.id != MaterialYou.id) return theme

        val scheme: ColorScheme = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isSystemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                fallbackMaterialScheme(isSystemDark)
            }
        }.getOrElse {
            fallbackMaterialScheme(isSystemDark)
        }

        val isLight = !isSystemDark
        val bgTop = scheme.background
        val bgBottom = scheme.surface
        val cardSurface = scheme.surfaceVariant.copy(alpha = if (isLight) 0.78f else 0.74f)
        val elevatedSurface = scheme.surfaceVariant.copy(alpha = if (isLight) 0.96f else 0.94f)
        val bricks = listOf(
            scheme.primary,
            scheme.secondary,
            scheme.tertiary,
            scheme.inversePrimary,
            scheme.primary.copy(alpha = 0.85f)
        )

        return MaterialYou.copy(
            bgTop = bgTop,
            bgBottom = bgBottom,
            surfaceCard = cardSurface,
            surfaceElevated = elevatedSurface,
            accentPrimary = scheme.primary,
            accentSecondary = scheme.tertiary,
            accentTertiary = scheme.secondary,
            gridColor = scheme.primary.copy(alpha = if (isLight) 0.12f else 0.16f),
            borderGlow = scheme.primary,
            paddleCore = if (isLight) scheme.onBackground else Color.White,
            paddleEdge = scheme.primary,
            ballCore = if (isLight) scheme.onBackground else Color.White,
            ballGlow = scheme.primary,
            fireballColor = scheme.error,
            shieldColor = scheme.tertiary,
            brickPalette = bricks,
            armorColor = scheme.outline,
            explosiveColor = scheme.error,
            bonusColor = scheme.tertiary,
            regenColor = scheme.secondary,
            isLight = isLight,
            textPrimary = scheme.onBackground,
            textSecondary = scheme.onSurfaceVariant,
            cardBorder = scheme.outline.copy(alpha = if (isLight) 0.32f else 0.38f),
            onAccentPrimary = scheme.onPrimary
        )
    }

    private fun fallbackMaterialScheme(isSystemDark: Boolean): ColorScheme = if (isSystemDark) {
        darkColorScheme(
            primary = Color(0xFFA8C7FA),
            onPrimary = Color(0xFF062E6F),
            primaryContainer = Color(0xFF0842A0),
            secondary = Color(0xFF8AB4F8),
            tertiary = Color(0xFFE5B8F4),
            inversePrimary = Color(0xFF0B57D0),
            background = Color(0xFF121318),
            onBackground = Color(0xFFE3E2E6),
            surface = Color(0xFF1A1C24),
            onSurface = Color(0xFFE3E2E6),
            surfaceVariant = Color(0xFF282B36),
            onSurfaceVariant = Color(0xFFC4C6D0),
            outline = Color(0xFF8E9099),
            error = Color(0xFFF2B8B5)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF0B57D0),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD3E3FD),
            secondary = Color(0xFF00639B),
            tertiary = Color(0xFF7D5260),
            inversePrimary = Color(0xFFA8C7FA),
            background = Color(0xFFF8F9FA),
            onBackground = Color(0xFF1B1B1F),
            surface = Color(0xFFEEF2F9),
            onSurface = Color(0xFF1B1B1F),
            surfaceVariant = Color(0xFFE1E5EF),
            onSurfaceVariant = Color(0xFF44474F),
            outline = Color(0xFF74777F),
            error = Color(0xFFB3261E)
        )
    }
}
