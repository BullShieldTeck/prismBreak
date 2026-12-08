package com.example.engine

import androidx.compose.ui.graphics.Color

enum class PowerUpType(
    val code: String,
    val label: String,
    val description: String,
    val isMalus: Boolean,
    val badgeColor: Color
) {
    MULTI_BALL(
        code = "x3",
        label = "Multi-Balles",
        description = "Divise et libère jusqu'à 3 balles simultanées dans l'arène.",
        isMalus = false,
        badgeColor = Color(0xFF00F0FF)
    ),
    FIREBALL(
        code = "FEU",
        label = "Balle de Feu",
        description = "Traverse toutes les briques sans rebondir et détruit même l'acier.",
        isMalus = false,
        badgeColor = Color(0xFFFF6D00)
    ),
    WIDE_PADDLE(
        code = "++",
        label = "Raquette Large",
        description = "Élargit temporairement la raquette pour sécuriser les renvois.",
        isMalus = false,
        badgeColor = Color(0xFF10B981)
    ),
    MAGNET(
        code = "AIM",
        label = "Aimant",
        description = "Capture la balle à l'impact. Touchez l'écran pour viser et relancer.",
        isMalus = false,
        badgeColor = Color(0xFFA855F7)
    ),
    LASER(
        code = "LAS",
        label = "Canons Laser",
        description = "Équipe la raquette de doubles canons plasma à tir automatique.",
        isMalus = false,
        badgeColor = Color(0xFFFF2E93)
    ),
    CHAIN_BOMB(
        code = "BOM",
        label = "Onde Explosive",
        description = "Les prochains impacts déclenchent une explosion de zone en chaîne.",
        isMalus = false,
        badgeColor = Color(0xFFFF4D6D)
    ),
    SHIELD(
        code = "BOU",
        label = "Bouclier Bas",
        description = "Active une barrière énergétique sous la raquette contre les chutes.",
        isMalus = false,
        badgeColor = Color(0xFF38BDF8)
    ),
    SLOW_BALL(
        code = "LEN",
        label = "Ralentissement",
        description = "Réduit la vitesse des balles pour des tirs chirurgicaux.",
        isMalus = false,
        badgeColor = Color(0xFF2DD4BF)
    ),
    EXTRA_LIFE(
        code = "+1",
        label = "Vie Bonus",
        description = "Ajoute immédiatement une balle de réserve supplémentaire.",
        isMalus = false,
        badgeColor = Color(0xFFFFD166)
    ),

    // Balanced Risk / Reward Malus
    SHRINK_PADDLE(
        code = "--",
        label = "Raquette Courte",
        description = "Malus : rétrécit temporairement votre raquette. Esquivez-la !",
        isMalus = true,
        badgeColor = Color(0xFFEF4444)
    ),
    SPEED_SURGE(
        code = "x1.5",
        label = "Hyper Vitesse",
        description = "Malus à risque : accélère la balle mais offre +50% de points.",
        isMalus = true,
        badgeColor = Color(0xFFF59E0B)
    )
}
