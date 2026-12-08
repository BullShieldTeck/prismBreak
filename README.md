# PrismBreak — Édition 2026 v1

> Jeu d'arcade Casse-Briques Android moderne, **100 % hors ligne**, sans publicité, sans traceur et sans API externe — conçu en **Kotlin + Jetpack Compose** par **ekho.re**.

---

## Sommaire

- [Présentation joueur](#présentation-joueur)
  - [Modes de jeu](#modes-de-jeu)
  - [Bonus & Malus](#bonus--malus)
  - [Contrôles & Ergonomie](#contrôles--ergonomie)
  - [Thèmes visuels & Studio de création](#thèmes-visuels--studio-de-création)
  - [Système audio synthétisé (9 packs)](#système-audio-synthétisé-9-packs)
  - [Badges, Série quotidienne & Rappels](#badges-série-quotidienne--rappels)
- [Architecture technique (Développeurs)](#architecture-technique-développeurs)
  - [Stack & Versions](#stack--versions)
  - [Arborescence du projet](#arborescence-du-projet)
  - [Flux MVVM & Persistance](#flux-mvvm--persistance)
  - [Moteur physique & Boucle de jeu](#moteur-physique--boucle-de-jeu)
- [Guide d'extension pour contributeurs](#guide-dextension-pour-contributeurs)
  - [Ajouter un niveau ou un chapitre](#ajouter-un-niveau-ou-un-chapitre)
  - [Ajouter un thème visuel intégré](#ajouter-un-thème-visuel-intégré)
  - [Ajouter un badge](#ajouter-un-badge)
  - [Ajouter un bonus/malus ou un pack sonore](#ajouter-un-bonusmalus-ou-un-pack-sonore)
- [Compiler et tester](#compiler-et-tester)
- [Confidentialité & Crédits](#confidentialité--crédits)

---

## Présentation joueur

**PrismBreak** réinvente le casse-briques arcade avec une physique haute fréquence (sub-stepping anti-tunneling), des effets visuels dynamiques, 120 niveaux scénarisés, un mode Infini progressif et un éditeur complet de thèmes partageables.

### Modes de jeu

1. **Campagne (120 niveaux — 12 Chapitres — 360 étoiles)**
   - **12 chapitres thématiques** de 10 niveaux chacun, culminant tous les 10 niveaux par un **combat de Boss** doté d'une barre de vie dédiée (`BOSS_CORE`), de boucliers (`BOSS_SHIELD`) et de briques spéciales.
   - Jusqu'à **3 étoiles par niveau** selon les paliers de score, pour un total maximum de **360 ★**.
   - Difficulté évolutive : vitesse de balle progressive, proportion croissante de briques multi-coups, mobiles, régénérantes, explosives et indestructibles.
2. **Mode Arcade Infini**
   - Vagues générées de façon procédurale avec montée en difficulté continue et **Mini-Boss toutes les 5 vagues**.
   - Conservation du score, des vies et comptabilisation des records (meilleur score et vague maximale atteinte).

### Bonus & Malus

Pendant une partie, un bouton dédié (éclair dans le HUD ou via le menu Pause) permet de consulter à tout moment le **Guide des Bonus** (la partie se met automatiquement en pause pendant la lecture).

| Capsule | Type | Effet |
| --- | --- | --- |
| **Multi-Balles** | Bonus | Duplique les balles actives (jusqu'à 9 simultanées) |
| **Balle de Feu** | Bonus | Traverse les briques simples sans rebondir |
| **Barre XXL** | Bonus | Élargit temporairement la raquette |
| **Aimant** | Bonus | Capture la balle sur la barre puis relance au tap |
| **Lasers** | Bonus | Ajoute deux tourelles laser automatiques sur la barre |
| **Bombe Chaîne** | Bonus | Charges explosives à l'impact de la balle |
| **Bouclier Bas** | Bonus | Déploie une barrière temporaire sous la raquette |
| **Ralenti** | Bonus | Réduit temporairement la vitesse des balles |
| **Vie Extra** | Bonus | Ajoute +1 vie (jusqu'à 6 vies max) |
| **Barre Réduite** | Malus | Rétrécit la raquette (bonus de score compensatoire) |
| **Hyper Vitesse** | Malus | Accélère les balles (multiplicateur de score ×1,5) |

### Contrôles & Ergonomie

- **Mode Tactile (Doigt)** : glissement fluide sur l'arène ou sur la barre de contrôle inférieure ; un tap lance la balle ou déclenche les tirs.
- **Mode Inclinaison (Accéléromètre)** : inclinez le téléphone de gauche à droite pour piloter la raquette.
- **Réglages en direct pendant la pause** : le menu Pause permet de basculer instantanément entre **Doigt** et **Inclinaison** et d'ajuster la sensibilité de chacun sans quitter la partie.
- **Plein écran immersif** : gestion complète des encoches (`statusBarsPadding` / `displayCutoutPadding`), barre de retour ergonomique en bas d'écran et confirmations avant de quitter une partie ou l'application.

### Thèmes visuels & Studio de création

Le jeu inclut **14 thèmes visuels intégrés** avec arrière-plans animés procéduraux, palettes de briques et signatures sonores associées.

- **Disponibles dès l'ouverture (0 ★)** :
  1. **Néon Cyber 2026** *(thème par défaut)*
  2. **Obsidian Glass**
  3. **AMOLED Pur** *(noir absolu `#000000`)*
  4. **Clair Pur** *(fond blanc pur `#FFFFFF`, contrastes adaptés)*
- **Déblocables par paliers d'étoiles (jusqu'à 360 ★)** :
  5. **Synthwave 1986** — `6 ★`
  6. **Jungle Émeraude** — `18 ★`
  7. **Magma Pulse** — `36 ★`
  8. **Aurora Borealis** — `60 ★`
  9. **Sakura Nuit** — `95 ★`
  10. **Cryo Glacier** — `140 ★`
  11. **Tempête Solaire** — `190 ★`
  12. **Nébuleuse Astrale** — `245 ★`
  13. **Onyx Impérial** — `300 ★`
  14. **Prisme Absolu** — `360 ★`

> Un mode libre dans *Réglages* permet également d'essayer immédiatement les 14 thèmes intégrés.

**Créateur de thèmes personnalisés (`ThemeEditorScreen`)** :
- Choix du nom, des couleurs (fond, accents, barre, balle, briques) et du pack sonore.
- Import d'une **image de fond** ou d'un **dossier d'images** (dans ce cas, chaque niveau / vague infinie affiche une image aléatoire recadrée *center-crop* sans déformation).
- **Export / Import `.prismtheme.json`** : les images personnalisées sont embarquées en Base64 dans le fichier JSON pour partager facilement vos créations entre joueurs.
- Création illimitée et suppression avec boîte de confirmation.

### Système audio synthétisé (9 packs)

Aucun fichier MP3 embarqué : l'ensemble des effets est généré en temps réel en PCM 16-bit via `AudioTrack` (`SoundEngine`), avec 9 timbres sélectionnables globalement ou par thème :
- *Cyber Pur*, *Moderne 2026*, *Zen & Bambou* (gamme pentatonique), *Cristal Verre*, *Lo-Fi Velvet*, *Synthé Rétro 86*, *Analogique Chaud*, *Carillon Éthéré* et *Hyper Pulse*.

### Badges, Série quotidienne & Rappels

- **28 badges** classés en 4 rangs (*Bronze*, *Argent*, *Or*, *Prisme*) avec emblèmes hexagonaux vectoriels : briques brisées, combos, captures de bonus, victoires sur les Boss, progression Campagne (niveaux 41 à 120), paliers d'étoiles jusqu'à 360 ★, vague infinie, création de thème personnalisé, série de jours consécutifs et **paliers de thèmes débloqués (6, 9, 12 et 14 thèmes)**.
- **Popup animée de déblocage post-partie** : à l'issue de chaque partie, tout nouveau thème ou badge obtenu déclenche une fenêtre animée (rayons, particules, carillon festif, aperçu et bouton *Activer* direct pour les thèmes).
- **Série quotidienne & Notifications** : fenêtre d'accueil motivante avec fanfare à l'ouverture, suivi de la série actuelle / meilleure série, et **rappel Android local programmable** (`AlarmManager` + `BroadcastReceiver`) activable/désactivable avec heure personnalisable (19h00 par défaut).

---

## Architecture technique (Développeurs)

### Stack & Versions

- **Langage** : Kotlin (JVM Target 11)
- **UI** : Jetpack Compose + Material Design 3 + Material Icons Extended
- **Android SDK** : `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`
- **Persistance locale** : Jetpack DataStore Preferences (`GameRepository`) + stockage fichiers JSON/images internes (`CustomThemeStore`)
- **Tests** : JUnit 4 + Kotlin Coroutines Test + Robolectric + Compose UI Test
- **Réseau / Permissions** : Aucune permission réseau (`INTERNET` absent). Seules `VIBRATE`, `POST_NOTIFICATIONS` (optionnelle pour le rappel quotidien) et `RECEIVE_BOOT_COMPLETED` (reprogrammation d'alarme locale) sont utilisées.

### Arborescence du projet

```text
app/src/main/java/re/ekho/prismbreak/
├── MainActivity.kt                        # Point d'entrée, plein écran immersif, routage Compose
├── audio/
│   ├── HapticHelper.kt                    # Retours haptiques gradués (impacts, explosions)
│   ├── SoundEngine.kt                     # Synthétiseur PCM AudioTrack (9 timbres + fanfares)
│   └── TiltController.kt                  # Lecture accéléromètre pour le mode Inclinaison
├── data/
│   ├── BadgeCatalog.kt                    # Définition des 28 badges et conditions de déblocage
│   ├── CustomThemeStore.kt                # CRUD, images, export/import .prismtheme.json (Base64)
│   └── GameRepository.kt                  # DataStore Preferences, stats, étoiles, série quotidienne
├── engine/
│   ├── GameEngine.kt                      # Boucle physique 60/120Hz, collisions, boss, bonus
│   ├── GameModels.kt                      # Snapshots immuables, entités (Ball, Brick, Paddle...)
│   ├── LevelCatalog.kt                    # Générateur/catalogue des 120 niveaux + mode Infini
│   └── PowerUpType.kt                     # 11 types de capsules bonus/malus et métadonnées
├── notifications/
│   └── StreakReminderManager.kt           # Planification AlarmManager + canal notification local
└── ui/
    ├── MainViewModel.kt                   # Orchestration MVVM, StateFlows, statsMutex, unlocks
    ├── components/
    │   ├── AnimatedThemeBackground.kt     # 14 fonds animés Canvas (AMOLED, Clair, Prisme, etc.)
    │   ├── ArenaRenderer.kt               # Rendu Canvas de l'arène, balles, briques, effets
    │   ├── ErgonomicBottomBar.kt          # Barre de retour ergonomique en bas d'écran
    │   ├── GamingBadgeEmblem.kt           # Emblèmes hexagonaux vectoriels des 28 badges
    │   ├── PowerUpIconRenderer.kt         # Rendu vectoriel des capsules bonus/malus
    │   └── UnlockCelebrationDialog.kt     # Popup animée post-partie (thèmes & badges débloqués)
    ├── screens/
    │   ├── AboutScreen.kt                 # Crédits & Guide de jeu
    │   ├── GameScreen.kt                  # HUD fixe, Zone de jeu, Pause live, Modales
    │   ├── HomeScreen.kt                  # Accueil, popup série, confirmation de sortie
    │   ├── LevelSelectScreen.kt           # Sélection par chapitre (120 niveaux)
    │   ├── SettingsScreen.kt              # Contrôles, packs sonores, rappels, réinitialisation
    │   ├── SplashScreen.kt                # Écran de démarrage animé
    │   ├── StatsBadgesScreen.kt           # Tableau de statistiques + grille des 28 badges
    │   ├── ThemeEditorScreen.kt           # Éditeur complet de thèmes personnalisés
    │   └── ThemesScreen.kt                # Galerie des 14 thèmes + mes thèmes + import/export
    └── theme/
        ├── Color.kt                       # Couleurs de base (ex. DangerRed)
        ├── GameTheme.kt                   # Contrat GameTheme, 14 thèmes intégrés, palettes
        ├── Theme.kt                       # Bridge MaterialTheme <-> GameTheme (isLight/dark)
        └── Type.kt                        # Typographie Orbitron / Inter / JetBrains Mono
```

### Flux MVVM & Persistance

- `MainViewModel` expose des `StateFlow` immuables (`screen`, `progress`, `customThemes`, `activeTheme`, `activeBgBitmap`, `renderSnapshot`, `showStreakDialog`, `unlockCelebration`).
- **Séquentialité des statistiques (`statsMutex`)** : pendant une partie, `stepSimulation()` flushe périodiquement les briques brisées, combos max et bonus capturés dans `GameRepository` (DataStore). Un `Mutex` garantit que la capture de la baseline en début de partie (`captureRunBaseline()`) et la vérification de fin de partie (`evaluatePostGameUnlocks()`) ne subissent aucune condition de course.
- **Navigation sans fuite** : `AppScreen` (sealed interface) gère les transitions avec `BackHandler` dédié sur chaque écran secondaire.

### Moteur physique & Boucle de jeu

- Le monde logique utilise un repère fixe (`GameConstants.WORLD_WIDTH` × `GameConstants.WORLD_HEIGHT`), automatiquement mis à l'échelle par `GameArenaCanvas` dans un `BoxWithConstraints` : l'arène ne subit aucun décalage lié aux textes dynamiques (combos, timers, barre de Boss superposés en overlay).
- `step(dt)` borne `dt`, applique un **sub-stepping adaptatif** sur les balles rapides pour éviter le tunneling à travers les briques, gère la sauvegarde anti-rebond horizontal infini et nettoie automatiquement les traînées (`trail.clear()`) lorsque la balle est aimantée sur la barre.

---

## Guide d'extension pour contributeurs

### Ajouter un niveau ou un chapitre

1. Ouvrez `app/src/main/java/re/ekho/prismbreak/engine/LevelCatalog.kt`.
2. Complétez le catalogue de niveaux ou ajoutez un nouveau palier de chapitre (chaque niveau multiple de `10` active automatiquement `isBoss = true` et attend au moins une brique `BrickType.BOSS_CORE`).
3. Mettez à jour la borne `coerceAtMost(...)` dans `MainViewModel.playNextLevel()`, `GameRepository` (`HIGHEST_LEVEL`), `LevelSelectScreen` et le test `LevelCatalog` dans `GameEngineUnitTest.kt`.

### Ajouter un thème visuel intégré

1. Ajoutez une valeur dans `enum class ThemeBgStyle` dans `ui/theme/GameTheme.kt`.
2. Définissez votre `val MonTheme = GameTheme(...)` dans `GameThemes` en précisant `requiredStars`, `isLight` (et `textPrimary` / `textSecondary` / `onAccentPrimary` si thème clair), `brickPalette` et `soundTimbre`.
3. Ajoutez l'instance dans `GameThemes.all`.
4. Implémentez le fond animé correspondant dans `AnimatedThemeBackground.kt` (`when (theme.bgStyle)`).
5. Mettez à jour le test `GameEngineUnitTest.kt` vérifiant `GameThemes.all.size`.

### Ajouter un badge

1. Ajoutez une entrée dans `enum class BadgeIconKind` (`data/BadgeCatalog.kt`).
2. Dessinez l'icône vectorielle correspondante dans `drawEmblemGlyph()` (`ui/components/GamingBadgeEmblem.kt`).
3. Ajoutez le `GameBadge(...)` avec ses fonctions `progressText` et `isUnlocked` dans `BadgeCatalog.all` (vérifiez qu'un `PlayerProgress()` vierge ne le débloque pas par erreur).
4. Ajoutez la vérification dans `GameEngineUnitTest.kt`.

### Ajouter un bonus/malus ou un pack sonore

- **Bonus / Malus** : ajoutez l'entrée dans `PowerUpType.kt`, son icône Canvas dans `PowerUpIconRenderer.kt`, puis son comportement et son timer dans `GameEngine.applyPowerUp()` et `GameRenderSnapshot`.
- **Pack sonore** : ajoutez l'entrée dans `enum class SoundTimbre` (`GameTheme.kt`) puis son profil de synthèse d'onde dans `SoundEngine.kt` (`playPaddleHit`, `playWallHit`, `playBrickHit`, `playTone`).

---

## Compiler et tester

### Prérequis

- Android Studio (Koala / Ladybug ou plus récent) ou Gradle CLI
- JDK 11+
- Android SDK Platform 36 (`compileSdk = 36`)

### Commandes utiles

```bash
# Compiler l'APK Debug
./gradlew :app:assembleDebug

# Compiler l'APK Release signé (distribution — nécessite un keystore configuré)
./gradlew :app:assembleRelease

# Lancer tous les tests unitaires locaux (JVM + Robolectric)
./gradlew :app:testDebugUnitTest

# Vérifier le lint Android
./gradlew :app:lintDebug
```

---

## Confidentialité & Crédits

- **Créateur** : **EkHo — ekho.re**
- **Version** : Édition 2026 v1 (`applicationId = re.ekho.prismbreak`)
- **Politique zéro donnée** : aucune collecte, aucun SDK publicitaire, aucune connexion Internet requise. Toutes les sauvegardes (progression, statistiques, thèmes personnalisés et images importées) restent strictement locales sur l'appareil.