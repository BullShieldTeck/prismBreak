package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GameThemes

enum class BadgeTier(val label: String, val borderColor: Color) {
    BRONZE("Bronze", Color(0xFFCD7F32)),
    SILVER("Argent", Color(0xFFE2E8F0)),
    GOLD("Or", Color(0xFFFFD166)),
    PRISM("Prisme", Color(0xFF00F0FF))
}

enum class BadgeIconKind {
    SHARD_IMPACT,
    TARGET_CROSSHAIR,
    HAMMER_BLAST,
    FLAME_CHEVRON,
    LIGHTNING_TWIN,
    ROYAL_CROWN,
    COMBO_ORBIT,
    CROSSED_BLADES,
    STAR_TRIAD,
    PRISM_DIAMOND,
    INFINITY_CORE,
    ARCHITECT_PRISM,
    NOVA_BURST,
    CHAPTER_GATE,
    GALAXY_MEDAL,
    SOLAR_HALO,
    TITAN_SHIELD,
    CAPSULE_CORE,
    CRYSTAL_HEX,
    CENTURY_CREST,
    APOTHEOSIS_CROWN,
    STAR_CONSTELLATION,
    PRISM_ECLIPSE,
    DUAL_HALBERDS,
    PALETTE_PRISM,
    THEME_CROWN,
    SPECTRAL_SEAL,
    ETERNAL_PRISM
}

data class GameBadge(
    val id: String,
    val title: String,
    val description: String,
    val tier: BadgeTier,
    val iconKind: BadgeIconKind,
    val progressText: (PlayerProgress) -> String,
    val isUnlocked: (PlayerProgress) -> Boolean
)

object BadgeCatalog {
    val all: List<GameBadge> = listOf(
        GameBadge(
            id = "first_break",
            title = "Premier Impact",
            description = "Briser 50 briques au total",
            tier = BadgeTier.BRONZE,
            iconKind = BadgeIconKind.SHARD_IMPACT,
            progressText = { "${it.totalBricksBroken.coerceAtMost(50)} / 50" },
            isUnlocked = { it.totalBricksBroken >= 50 }
        ),
        GameBadge(
            id = "brick_hunter",
            title = "Chasseur de Briques",
            description = "Briser 1 000 briques au total",
            tier = BadgeTier.SILVER,
            iconKind = BadgeIconKind.TARGET_CROSSHAIR,
            progressText = { "${it.totalBricksBroken.coerceAtMost(1000)} / 1000" },
            isUnlocked = { it.totalBricksBroken >= 1000 }
        ),
        GameBadge(
            id = "demolisher",
            title = "Démolisseur Suprême",
            description = "Briser 5 000 briques au total",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.HAMMER_BLAST,
            progressText = { "${it.totalBricksBroken.coerceAtMost(5000)} / 5000" },
            isUnlocked = { it.totalBricksBroken >= 5000 }
        ),
        GameBadge(
            id = "titan_slayer",
            title = "Briseur de 10 000",
            description = "Briser 10 000 briques au total",
            tier = BadgeTier.PRISM,
            iconKind = BadgeIconKind.NOVA_BURST,
            progressText = { "${it.totalBricksBroken.coerceAtMost(10000)} / 10000" },
            isUnlocked = { it.totalBricksBroken >= 10000 }
        ),
        GameBadge(
            id = "streak_3",
            title = "Élan 3 Jours",
            description = "Jouer 3 jours consécutifs",
            tier = BadgeTier.BRONZE,
            iconKind = BadgeIconKind.FLAME_CHEVRON,
            progressText = { "${it.bestStreakDays.coerceAtMost(3)} / 3 j" },
            isUnlocked = { it.bestStreakDays >= 3 }
        ),
        GameBadge(
            id = "streak_7",
            title = "Fidélité 7 Jours",
            description = "Jouer 7 jours consécutifs",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.LIGHTNING_TWIN,
            progressText = { "${it.bestStreakDays.coerceAtMost(7)} / 7 j" },
            isUnlocked = { it.bestStreakDays >= 7 }
        ),
        GameBadge(
            id = "streak_30",
            title = "Légende 30 Jours",
            description = "Jouer 30 jours consécutifs",
            tier = BadgeTier.PRISM,
            iconKind = BadgeIconKind.ROYAL_CROWN,
            progressText = { "${it.bestStreakDays.coerceAtMost(30)} / 30 j" },
            isUnlocked = { it.bestStreakDays >= 30 }
        ),
        GameBadge(
            id = "combo_master",
            title = "Maître du Combo",
            description = "Réaliser un combo x8 en partie",
            tier = BadgeTier.SILVER,
            iconKind = BadgeIconKind.COMBO_ORBIT,
            progressText = { "x${it.maxComboEver.coerceAtMost(8)} / x8" },
            isUnlocked = { it.maxComboEver >= 8 }
        ),
        GameBadge(
            id = "power_collector",
            title = "Aimant à Capsules",
            description = "Capturer 100 bonus en partie",
            tier = BadgeTier.SILVER,
            iconKind = BadgeIconKind.CAPSULE_CORE,
            progressText = { "${it.totalPowerUpsCollected.coerceAtMost(100)} / 100" },
            isUnlocked = { it.totalPowerUpsCollected >= 100 }
        ),
        GameBadge(
            id = "boss_slayer",
            title = "Tueur de Boss",
            description = "Vaincre au moins un Boss",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.CROSSED_BLADES,
            progressText = { "${it.bossesDefeated.coerceAtMost(1)} / 1" },
            isUnlocked = { it.bossesDefeated >= 1 }
        ),
        GameBadge(
            id = "boss_legend",
            title = "Chasseur de Titans",
            description = "Vaincre 6 Boss en Campagne ou Infini",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.TITAN_SHIELD,
            progressText = { "${it.bossesDefeated.coerceAtMost(6)} / 6" },
            isUnlocked = { it.bossesDefeated >= 6 }
        ),
        GameBadge(
            id = "boss_emperor",
            title = "Empereur des Arènes",
            description = "Vaincre 12 Boss en Campagne ou Infini",
            tier = BadgeTier.PRISM,
            iconKind = BadgeIconKind.DUAL_HALBERDS,
            progressText = { "${it.bossesDefeated.coerceAtMost(12)} / 12" },
            isUnlocked = { it.bossesDefeated >= 12 }
        ),
        GameBadge(
            id = "campaign_40",
            title = "Maître du Nexus",
            description = "Atteindre le Chapitre V (Niveau 41)",
            tier = BadgeTier.SILVER,
            iconKind = BadgeIconKind.CHAPTER_GATE,
            progressText = { "Niv. ${it.highestUnlockedLevel.coerceAtMost(41)} / 41" },
            isUnlocked = { it.highestUnlockedLevel >= 41 }
        ),
        GameBadge(
            id = "campaign_60",
            title = "Conquérant Singulier",
            description = "Terminer le niveau 60 de Campagne",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.GALAXY_MEDAL,
            progressText = { "${(it.levelStars[60] ?: 0).coerceAtMost(1)} / 1" },
            isUnlocked = { (it.levelStars[60] ?: 0) >= 1 }
        ),
        GameBadge(
            id = "campaign_80",
            title = "Conquérant d'Obsidienne",
            description = "Atteindre le Chapitre IX (Niveau 81)",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.CRYSTAL_HEX,
            progressText = { "Niv. ${it.highestUnlockedLevel.coerceAtMost(81)} / 81" },
            isUnlocked = { it.highestUnlockedLevel >= 81 }
        ),
        GameBadge(
            id = "campaign_100",
            title = "Centurion Prisme",
            description = "Vaincre le Boss du Niveau 100",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.CENTURY_CREST,
            progressText = { "${(it.levelStars[100] ?: 0).coerceAtMost(1)} / 1" },
            isUnlocked = { (it.levelStars[100] ?: 0) >= 1 }
        ),
        GameBadge(
            id = "campaign_120",
            title = "Maître des 12 Chapitres",
            description = "Terminer les 120 niveaux de Campagne",
            tier = BadgeTier.PRISM,
            iconKind = BadgeIconKind.APOTHEOSIS_CROWN,
            progressText = { "${(it.levelStars[120] ?: 0).coerceAtMost(1)} / 1" },
            isUnlocked = { (it.levelStars[120] ?: 0) >= 1 }
        ),
        GameBadge(
            id = "star_collector",
            title = "Étoile Montante",
            description = "Obtenir 30 étoiles en Campagne",
            tier = BadgeTier.SILVER,
            iconKind = BadgeIconKind.STAR_TRIAD,
            progressText = { "${it.totalStars.coerceAtMost(30)} / 30 ★" },
            isUnlocked = { it.totalStars >= 30 }
        ),
        GameBadge(
            id = "perfectionist",
            title = "Virtuose 90 Étoiles",
            description = "Obtenir 90 étoiles en Campagne",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.PRISM_DIAMOND,
            progressText = { "${it.totalStars.coerceAtMost(90)} / 90 ★" },
            isUnlocked = { it.totalStars >= 90 }
        ),
        GameBadge(
            id = "supreme_stars",
            title = "Constellation 180",
            description = "Obtenir 180 étoiles en Campagne",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.SOLAR_HALO,
            progressText = { "${it.totalStars.coerceAtMost(180)} / 180 ★" },
            isUnlocked = { it.totalStars >= 180 }
        ),
        GameBadge(
            id = "stars_270",
            title = "Maître des Astres",
            description = "Obtenir 270 étoiles en Campagne",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.STAR_CONSTELLATION,
            progressText = { "${it.totalStars.coerceAtMost(270)} / 270 ★" },
            isUnlocked = { it.totalStars >= 270 }
        ),
        GameBadge(
            id = "stars_360",
            title = "Perfection Absolue 360",
            description = "Obtenir les 360 étoiles de Campagne",
            tier = BadgeTier.PRISM,
            iconKind = BadgeIconKind.PRISM_ECLIPSE,
            progressText = { "${it.totalStars.coerceAtMost(360)} / 360 ★" },
            isUnlocked = { it.totalStars >= 360 }
        ),
        GameBadge(
            id = "endless_survivor",
            title = "Survivant Infini",
            description = "Atteindre la vague 10 en Arcade Infini",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.INFINITY_CORE,
            progressText = { "Vague ${it.endlessBestWave.coerceAtMost(10)} / 10" },
            isUnlocked = { it.endlessBestWave >= 10 }
        ),
        GameBadge(
            id = "theme_architect",
            title = "Architecte Créatif",
            description = "Créer un thème personnalisé",
            tier = BadgeTier.BRONZE,
            iconKind = BadgeIconKind.ARCHITECT_PRISM,
            progressText = { "${it.customThemesCreated.coerceAtMost(1)} / 1" },
            isUnlocked = { it.customThemesCreated >= 1 }
        ),
        GameBadge(
            id = "themes_6",
            title = "Éveil Chromatique",
            description = "Débloquer 6 thèmes visuels grâce aux étoiles",
            tier = BadgeTier.BRONZE,
            iconKind = BadgeIconKind.PALETTE_PRISM,
            progressText = { "${GameThemes.unlockedByStarsCount(it.totalStars).coerceAtMost(6)} / 6" },
            isUnlocked = { GameThemes.unlockedByStarsCount(it.totalStars) >= 6 }
        ),
        GameBadge(
            id = "themes_9",
            title = "Galerie Stellaire",
            description = "Débloquer 9 thèmes visuels grâce aux étoiles",
            tier = BadgeTier.SILVER,
            iconKind = BadgeIconKind.THEME_CROWN,
            progressText = { "${GameThemes.unlockedByStarsCount(it.totalStars).coerceAtMost(9)} / 9" },
            isUnlocked = { GameThemes.unlockedByStarsCount(it.totalStars) >= 9 }
        ),
        GameBadge(
            id = "themes_12",
            title = "Conservateur d'Arènes",
            description = "Débloquer 12 thèmes visuels grâce aux étoiles",
            tier = BadgeTier.GOLD,
            iconKind = BadgeIconKind.SPECTRAL_SEAL,
            progressText = { "${GameThemes.unlockedByStarsCount(it.totalStars).coerceAtMost(12)} / 12" },
            isUnlocked = { GameThemes.unlockedByStarsCount(it.totalStars) >= 12 }
        ),
        GameBadge(
            id = "themes_14",
            title = "Panthéon Chromatique",
            description = "Débloquer tous les ${GameThemes.all.size} thèmes intégrés (360 ★)",
            tier = BadgeTier.PRISM,
            iconKind = BadgeIconKind.ETERNAL_PRISM,
            progressText = { "${GameThemes.unlockedByStarsCount(it.totalStars).coerceAtMost(GameThemes.all.size)} / ${GameThemes.all.size}" },
            isUnlocked = { GameThemes.unlockedByStarsCount(it.totalStars) >= GameThemes.all.size }
        )
    )

    fun unlockedIds(progress: PlayerProgress): Set<String> {
        return all.filter { it.isUnlocked(progress) }.map { it.id }.toSet()
    }
}
