package com.example.engine

import kotlin.random.Random

data class LevelDefinition(
    val meta: LevelMetadata,
    val bricks: List<Brick>
)

object LevelCatalog {

    private val chapters = listOf(
        "Genèse Néon",
        "Écho d'Arkanoid",
        "Hypernova 2026",
        "Nexus Quantique",
        "Abysse Stellaire",
        "Singularité 2026",
        "Tempête Solaire",
        "Labyrinthe Cryo",
        "Forge d'Obsidienne",
        "Odyssée Astrale",
        "Faille Dimensionnelle",
        "Apothéose Prisme"
    )

    private data class RawLevel(
        val name: String,
        val isBoss: Boolean = false,
        val speed: Float,
        val rows: List<String>
    )

    private val rawLevels: List<RawLevel> = listOf(
        // --- CHAPITRE 1 : GENÈSE NÉON (1-10) ---
        RawLevel(
            name = "Aube Arcade",
            speed = 650f,
            rows = listOf(
                "1111111111",
                "111B11B111",
                "1111111111",
                "1121111211",
                "..111111.."
            )
        ),
        RawLevel(
            name = "Double Prisme",
            speed = 665f,
            rows = listOf(
                "..11..11..",
                ".12211221.",
                "12E2112E21",
                ".12B11B21.",
                "..11..11.."
            )
        ),
        RawLevel(
            name = "Chevrons Cyber",
            speed = 680f,
            rows = listOf(
                "1........1",
                "12......21",
                "121....121",
                ".12B..B21.",
                "..12EE21..",
                "...1221..."
            )
        ),
        RawLevel(
            name = "Portes d'Arkanoid",
            speed = 695f,
            rows = listOf(
                "2222222222",
                "2..B22B..2",
                "2.112211.2",
                "2.1E22E1.2",
                "X.11..11.X",
                "X........X"
            )
        ),
        RawLevel(
            name = "Cœur Explosif",
            speed = 710f,
            rows = listOf(
                ".22222222.",
                "2111BB1112",
                "21EE22EE12",
                "211E22E112",
                "2111111112",
                ".222..222."
            )
        ),
        RawLevel(
            name = "Tunnel Lumineux",
            speed = 720f,
            rows = listOf(
                "2222BB2222",
                "X11....11X",
                "X12.MM.21X",
                "X11....11X",
                "X1E.MM.E1X",
                "222....222"
            )
        ),
        RawLevel(
            name = "Spirale d'Énergie",
            speed = 735f,
            rows = listOf(
                "2222222222",
                "2........2",
                "2.11R11E.2",
                "2.1....1.2",
                "2.1.BB.1.2",
                "2.111111.2",
                "222....222"
            )
        ),
        RawLevel(
            name = "Pluie d'Étoiles",
            speed = 745f,
            rows = listOf(
                "B.2..E..2B",
                ".2.2.2.2..",
                "1.1.B.1.1.",
                ".2.E.2.E.2",
                "2.M....M.2",
                ".1.1111.1."
            )
        ),
        RawLevel(
            name = "Forteresse d'Acier",
            speed = 755f,
            rows = listOf(
                ".222BB222.",
                "211E22E112",
                "2122222212",
                "XX11MM11XX",
                "2..1111..2",
                "2.B....B.2"
            )
        ),
        RawLevel(
            name = "Cœur Sentinelle",
            isBoss = true,
            speed = 765f,
            rows = listOf(
                "222....222",
                "2E..CC..E2",
                "2..SSSS..2",
                "1B.1111.B1",
                ".1.M..M.1."
            )
        ),

        // --- CHAPITRE 2 : ÉCHO D'ARKANOID (11-20) ---
        RawLevel(
            name = "Vaisseau Vaus",
            speed = 775f,
            rows = listOf(
                "..2....2..",
                "...2..2...",
                "..222222..",
                ".22E22E22.",
                "2222BB2222",
                "2.222222.2",
                "2.2....2.2"
            )
        ),
        RawLevel(
            name = "Boucliers Croisés",
            speed = 785f,
            rows = listOf(
                "21......12",
                ".21.BB.12.",
                "..2E22E2..",
                "...3223...",
                "..2E22E2..",
                ".21.MM.12.",
                "21......12"
            )
        ),
        RawLevel(
            name = "Cascade DX-Ball",
            speed = 795f,
            rows = listOf(
                "E22B22B22E",
                "2E222222E2",
                "22E2BB2E22",
                "222E22E222",
                "1122EE2211",
                ".111..111."
            )
        ),
        RawLevel(
            name = "Damier Vivant",
            speed = 805f,
            rows = listOf(
                "2.R.2.R.2.",
                ".2.B.2.B.2",
                "2.E.3.E.2.",
                ".2.2.2.2.2",
                "R.1.M.1.R.",
                ".1.1.1.1.1"
            )
        ),
        RawLevel(
            name = "Double Réacteur",
            speed = 815f,
            rows = listOf(
                "3333..3333",
                "3EB3..3BE3",
                "3223..3223",
                "3333MM3333",
                ".22.11.22.",
                "..1B..B1.."
            )
        ),
        RawLevel(
            name = "Flèche Solaire",
            speed = 825f,
            rows = listOf(
                "1111331111",
                ".222EE222.",
                "..22BB22..",
                "...2332...",
                "....22....",
                "..M....M.."
            )
        ),
        RawLevel(
            name = "Bastion Blindé",
            speed = 835f,
            rows = listOf(
                "333BBBB333",
                "3E222222E3",
                "3233R33323",
                "X22222222X",
                "X.X.11.X.X",
                "....MM...."
            )
        ),
        RawLevel(
            name = "Couloir Laser",
            speed = 845f,
            rows = listOf(
                "2X2B22B2X2",
                "2X22E222X2",
                "2X222222X2",
                "2.2R22R2.2",
                "1.22BB22.1",
                "1..1111..1"
            )
        ),
        RawLevel(
            name = "Miroir Régénérant",
            speed = 855f,
            rows = listOf(
                "R22....22R",
                "2R2B..B2R2",
                "223E22E322",
                "2R222222R2",
                "R2.M..M.2R",
                "...1111..."
            )
        ),
        RawLevel(
            name = "Noyau Magma",
            isBoss = true,
            speed = 865f,
            rows = listOf(
                "32E....E23",
                "3..CCCC..3",
                "2.SSSSSS.2",
                "2B.2EE2.B2",
                ".1M....M1."
            )
        ),

        // --- CHAPITRE 3 : HYPERNOVA 2026 (21-30) ---
        RawLevel(
            name = "Matrice Quantique",
            speed = 875f,
            rows = listOf(
                "323B33B323",
                "2M22E222M2",
                "3233333323",
                "22R2MM2R22",
                "3222BB2223",
                ".22111122."
            )
        ),
        RawLevel(
            name = "Anneaux Concentriques",
            speed = 885f,
            rows = listOf(
                ".33333333.",
                "3222BB2223",
                "32XEEEE223",
                "3223443223",
                "3222222223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Piliers Mobiles",
            speed = 895f,
            rows = listOf(
                "3.3.3.3.3.",
                "2.E.B.E.2.",
                "M.M.M.M.M.",
                "2.3.R.3.2.",
                "M.M.M.M.M.",
                "1.B.2.B.1."
            )
        ),
        RawLevel(
            name = "Tempête de Chaîne",
            speed = 905f,
            rows = listOf(
                "3E3EBB3E3E",
                "E33333333E",
                "33E2332E33",
                "X22E22E22X",
                "22B2MM2B22",
                ".222..222."
            )
        ),
        RawLevel(
            name = "Cathédrale de Verre",
            speed = 915f,
            rows = listOf(
                "4...33...4",
                "33..EE..33",
                "323.BB.323",
                "3223333223",
                "222R22R222",
                "2X22..22X2"
            )
        ),
        RawLevel(
            name = "Vortex Cinétique",
            speed = 925f,
            rows = listOf(
                "3332222111",
                ".33E22B11.",
                "..333221..",
                "112233E33.",
                "111B222333",
                ".M..22..M."
            )
        ),
        RawLevel(
            name = "Citadelle d'Obsidienne",
            speed = 935f,
            rows = listOf(
                "444BBBB444",
                "43E3333E34",
                "4334RR4334",
                "X33333333X",
                "X.22MM22.X",
                "..21..12.."
            )
        ),
        RawLevel(
            name = "Sablier Infernal",
            speed = 945f,
            rows = listOf(
                "4333BB3334",
                ".33E22E33.",
                "..323323..",
                "...3EE3...",
                "..22MM22..",
                ".22B22B22.",
                "2222..2222"
            )
        ),
        RawLevel(
            name = "Ascension Finale",
            speed = 955f,
            rows = listOf(
                "....44....",
                "...3EE3...",
                "..3B33B3..",
                ".3R3223R3.",
                "3322MM2233",
                "X22E22E22X",
                "2221111222"
            )
        ),
        RawLevel(
            name = "Oméga Prisme",
            isBoss = true,
            speed = 975f,
            rows = listOf(
                "4E..CC..E4",
                "4.SSSSSS.4",
                "3B.3EE3.B3",
                "3.M.RR.M.3",
                "X22....22X",
                ".22B..B22."
            )
        ),

        // --- CHAPITRE 4 : NEXUS QUANTIQUE (31-40) ---
        RawLevel(
            name = "Portail Quantique",
            speed = 980f,
            rows = listOf(
                "33XBBBBX33",
                "322E33E223",
                "32M2222M23",
                "222R33R222",
                "22E2222E22",
                ".221..122."
            )
        ),
        RawLevel(
            name = "Double Hélice",
            speed = 985f,
            rows = listOf(
                "32......23",
                ".3E.BB.E3.",
                "..323323..",
                "..2M33M2..",
                ".32E..E23.",
                "32..BB..23"
            )
        ),
        RawLevel(
            name = "Grille Photonique",
            speed = 990f,
            rows = listOf(
                "3X3B33B3X3",
                "32E2332E23",
                "3222MM2223",
                "2R222222R2",
                "22E2BB2E22",
                "222....222"
            )
        ),
        RawLevel(
            name = "Chambre des Échos",
            speed = 995f,
            rows = listOf(
                "4332BB2334",
                "3X2E22E2X3",
                "3223443223",
                "22M2222M22",
                "212R22R212",
                ".222..222."
            )
        ),
        RawLevel(
            name = "Croiseur Orbital",
            speed = 1000f,
            rows = listOf(
                "...4444...",
                "..33EE33..",
                ".33BBBB33.",
                "322M33M223",
                "222.22.222",
                "21..EE..12"
            )
        ),
        RawLevel(
            name = "Labyrinthe Ionique",
            speed = 1005f,
            rows = listOf(
                "3333BB3333",
                "X22E33E22X",
                "32R2222R23",
                "322M22M223",
                "X222EE222X",
                "222B..B222"
            )
        ),
        RawLevel(
            name = "Réacteur Pulsé",
            speed = 1010f,
            rows = listOf(
                "44.3BB3.44",
                "4E332233E4",
                "332E44E233",
                "322R22R223",
                "22M2222M22",
                ".222..222."
            )
        ),
        RawLevel(
            name = "Boucliers d'Émeraude",
            speed = 1015f,
            rows = listOf(
                "333X33X333",
                "3B22EE22B3",
                "32R3333R23",
                "222M22M222",
                "2E22BB22E2",
                ".22222222."
            )
        ),
        RawLevel(
            name = "Chute Magnétique",
            speed = 1020f,
            rows = listOf(
                "432EBB2E34",
                "3322332233",
                "22M3443M22",
                "222R22R222",
                "X2E2222E2X",
                ".22B..B22."
            )
        ),
        RawLevel(
            name = "Titan Quantique",
            isBoss = true,
            speed = 1030f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "3B3E22E3B3",
                "3.M.RR.M.3",
                "X22B..B22X",
                ".22222222."
            )
        ),

        // --- CHAPITRE 5 : ABYSSE STELLAIRE (41-50) ---
        RawLevel(
            name = "Fosse Stellaire",
            speed = 1035f,
            rows = listOf(
                "433B33B334",
                "32E2442E23",
                "322M22M223",
                "X322EE223X",
                "22R2222R22",
                ".222BB222."
            )
        ),
        RawLevel(
            name = "Nébuleuse Pourpre",
            speed = 1040f,
            rows = listOf(
                "33E3BB3E33",
                "3432222343",
                "332R33R233",
                "22M2EE2M22",
                "2222BB2222",
                ".221..122."
            )
        ),
        RawLevel(
            name = "Croix de Plasma",
            speed = 1045f,
            rows = listOf(
                "33..44..33",
                "3E.3BB3.E3",
                "433E22E334",
                "322M33M223",
                "32R2222R23",
                "22..BB..22"
            )
        ),
        RawLevel(
            name = "Pluie de Météores",
            speed = 1050f,
            rows = listOf(
                "4.E.BB.E.4",
                ".3.3443.3.",
                "3.M.22.M.3",
                ".2.R33R.2.",
                "3.E.BB.E.3",
                "22.2222.22"
            )
        ),
        RawLevel(
            name = "Bastion Solaire",
            speed = 1055f,
            rows = listOf(
                "444EBB3444",
                "4333443334",
                "X32E22E23X",
                "32M3RR3M23",
                "2222BB2222",
                ".222..222."
            )
        ),
        RawLevel(
            name = "Dédale Astral",
            speed = 1060f,
            rows = listOf(
                "43X3BB3X34",
                "322E33E223",
                "3M224422M3",
                "22R2EE2R22",
                "X222BB222X",
                ".22222222."
            )
        ),
        RawLevel(
            name = "Anneau de Feu",
            speed = 1065f,
            rows = listOf(
                ".44EEEE44.",
                "433B22B334",
                "32E3443E23",
                "322M22M223",
                "32R2BB2R23",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Mirage Cyber",
            speed = 1070f,
            rows = listOf(
                "4332EE2334",
                "3M2B33B2M3",
                "32R2442R23",
                "22E2222E22",
                "3X2M33M2X3",
                "222B..B222"
            )
        ),
        RawLevel(
            name = "Prisme Fracturé",
            speed = 1075f,
            rows = listOf(
                "443BBBB344",
                "4E334433E4",
                "32M2EE2M23",
                "322R33R223",
                "X2E2222E2X",
                ".322..223."
            )
        ),
        RawLevel(
            name = "Léviathan Solaire",
            isBoss = true,
            speed = 1085f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4B3E44E3B4",
                "3M.R22R.M3",
                "X32B..B23X",
                ".22E22E22."
            )
        ),

        // --- CHAPITRE 6 : SINGULARITÉ 2026 (51-60) ---
        RawLevel(
            name = "Horizon des Événements",
            speed = 1090f,
            rows = listOf(
                "44XBBBBX44",
                "43E3443E34",
                "32M3223M23",
                "32R2EE2R23",
                "3222BB2223",
                ".322..223."
            )
        ),
        RawLevel(
            name = "Puits Gravitationnel",
            speed = 1095f,
            rows = listOf(
                "433E44E334",
                "43B3223B34",
                "322M44M223",
                "3X2R22R2X3",
                "22E2BB2E22",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Matrice Oméga",
            speed = 1100f,
            rows = listOf(
                "4E4B33B4E4",
                "332E44E233",
                "3M332233M3",
                "32R2EE2R23",
                "X22B33B22X",
                ".322..223."
            )
        ),
        RawLevel(
            name = "Déflagration Cosmique",
            speed = 1105f,
            rows = listOf(
                "4E4EBB4E4E",
                "4334444334",
                "32M3EE3M23",
                "3X2R22R2X3",
                "22B2332B22",
                ".32E..E23."
            )
        ),
        RawLevel(
            name = "Sanctuaire Infini",
            speed = 1110f,
            rows = listOf(
                "444BBBB444",
                "4X3E44E3X4",
                "332R33R233",
                "32M2EE2M23",
                "2223BB3222",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Pulsar Binaire",
            speed = 1115f,
            rows = listOf(
                "43E3..3E34",
                "4B34..43B4",
                "32M3EE3M23",
                "322R44R223",
                "X2E2BB2E2X",
                ".322..223."
            )
        ),
        RawLevel(
            name = "Forteresse Suprême",
            speed = 1120f,
            rows = listOf(
                "443BBBB344",
                "4E344443E4",
                "X32R33R23X",
                "32M2EE2M23",
                "322B33B223",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Cascade Photonique",
            speed = 1125f,
            rows = listOf(
                "4E43BB34E4",
                "432E44E234",
                "32M3223M23",
                "32R2EE2R23",
                "X32B33B23X",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Antichambre Ultime",
            speed = 1135f,
            rows = listOf(
                "44EBBBB444",
                "4334EE4334",
                "X3M3443M3X",
                "32R2EE2R23",
                "322B33B223",
                ".33222233."
            )
        ),
        RawLevel(
            name = "Cœur Singulier",
            isBoss = true,
            speed = 1150f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4B4E44E4B4",
                "3M.R33R.M3",
                "X32B..B23X",
                ".33E22E33."
            )
        ),

        // --- CHAPITRE 7 : TEMPÊTE SOLAIRE (61-70) ---
        RawLevel(
            name = "Éruption Solaire",
            speed = 1154f,
            rows = listOf(
                "4E4BBBB4E4",
                "433E44E334",
                "3M332233M3",
                "32R2EE2R23",
                "X322BB223X",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Couronne Ardente",
            speed = 1158f,
            rows = listOf(
                ".44EEEE44.",
                "43B4444B34",
                "32M3333M23",
                "3R22EE22R3",
                "322B..B223",
                "X33222233X"
            )
        ),
        RawLevel(
            name = "Rayonnement X",
            speed = 1162f,
            rows = listOf(
                "4X3B33B3X4",
                "43E2442E34",
                "322M22M223",
                "32R2EE2R23",
                "X322BB223X",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Flamme Jumelle",
            speed = 1166f,
            rows = listOf(
                "44E3..3E44",
                "4B34..43B4",
                "33M3EE3M33",
                "322R44R223",
                "32E2BB2E23",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Faisceau Magma",
            speed = 1170f,
            rows = listOf(
                "444BBBB444",
                "4X34EE43X4",
                "33M3333M33",
                "32R2442R23",
                "X22EBB22EX",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Orage Magnétique",
            speed = 1174f,
            rows = listOf(
                "4E34BB43E4",
                "332E44E233",
                "3M33R333M3",
                "3222EE2223",
                "X32B..B23X",
                ".33222233."
            )
        ),
        RawLevel(
            name = "Brasier Astral",
            speed = 1178f,
            rows = listOf(
                "433EEEE334",
                "44B3443B44",
                "32M3223M23",
                "3R22BB22R3",
                "X32E22E23X",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Canyon de Feu",
            speed = 1182f,
            rows = listOf(
                "44XBBBBX44",
                "433E44E334",
                "X3M3223M3X",
                "32R2EE2R23",
                "322B33B223",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Protubérance",
            speed = 1186f,
            rows = listOf(
                "4E434434E4",
                "433B22B334",
                "3M2E44E2M3",
                "32R2BB2R23",
                "X322EE223X",
                ".33322333."
            )
        ),
        RawLevel(
            name = "Archonte Solaire",
            isBoss = true,
            speed = 1194f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4B4E44E4B4",
                "3M.R44R.M3",
                "X33B..B33X",
                ".33E22E33."
            )
        ),

        // --- CHAPITRE 8 : LABYRINTHE CRYO (71-80) ---
        RawLevel(
            name = "Givre Éternel",
            speed = 1198f,
            rows = listOf(
                "443XBBX344",
                "43E3443E34",
                "32M3223M23",
                "3X2R22R2X3",
                "322EBB22E3",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Prisme Boréal",
            speed = 1202f,
            rows = listOf(
                "4E4BBBB4E4",
                "3X3E44E3X3",
                "33M3333M33",
                "322R22R223",
                "X2E2BB2E2X",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Cathédrale Glacée",
            speed = 1206f,
            rows = listOf(
                "4...44...4",
                "43.EBB3.34",
                "43M3443M34",
                "X32R22R23X",
                "322E33E223",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Miroir de Glace",
            speed = 1210f,
            rows = listOf(
                "4R4BBBB4R4",
                "433E44E334",
                "X2M3223M2X",
                "322E33E223",
                "3R22BB22R3",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Cascade Polaire",
            speed = 1214f,
            rows = listOf(
                "44E3443E44",
                "43B3223B34",
                "X3M3EE3M3X",
                "322R44R223",
                "3222BB2223",
                ".33E..E33."
            )
        ),
        RawLevel(
            name = "Bastion Cryo",
            speed = 1218f,
            rows = listOf(
                "444XBBX444",
                "4E344443E4",
                "33M3R33M33",
                "X22E22E22X",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Éclats d'Azur",
            speed = 1222f,
            rows = listOf(
                "4E.4BB4.E4",
                "4333443334",
                "3M2E33E2M3",
                "32R2222R23",
                "X322BB223X",
                ".33E..E33."
            )
        ),
        RawLevel(
            name = "Tunnel Subzéro",
            speed = 1226f,
            rows = listOf(
                "444BBBB444",
                "X32E44E23X",
                "X3M3223M3X",
                "X22R33R22X",
                "322EBB22E3",
                ".332..233."
            )
        ),
        RawLevel(
            name = "Tempête de Cristal",
            speed = 1230f,
            rows = listOf(
                "4E4EBB4E4E",
                "4334444334",
                "3M3R22R3M3",
                "X22E33E22X",
                "322B44B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Colosse Cryogénique",
            isBoss = true,
            speed = 1238f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4R4E44E4R4",
                "3M.SBB.S.3",
                "X33B22B33X",
                ".33E33E33."
            )
        ),

        // --- CHAPITRE 9 : FORGE D'OBSIDIENNE (81-90) ---
        RawLevel(
            name = "Enclume Noire",
            speed = 1242f,
            rows = listOf(
                "4444BB4444",
                "4X3E44E3X4",
                "43M3333M34",
                "32R2EE2R23",
                "X22B33B22X",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Creuset de Lave",
            speed = 1246f,
            rows = listOf(
                "4E4XBBX4E4",
                "4334444334",
                "3M2E33E2M3",
                "32R2442R23",
                "X322BB223X",
                ".33E..E33."
            )
        ),
        RawLevel(
            name = "Marteau d'Acier",
            speed = 1250f,
            rows = listOf(
                "444EEEE444",
                "44B4444B44",
                "X3M3223M3X",
                "322R44R223",
                "322EBB22E3",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Muraille d'Airain",
            speed = 1254f,
            rows = listOf(
                "4X4BBBB4X4",
                "433E44E334",
                "43M3R33M34",
                "X222EE222X",
                "322B44B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Réacteur Basalte",
            speed = 1258f,
            rows = listOf(
                "44E3BB3E44",
                "4334444334",
                "X2M3EE3M2X",
                "32R2442R23",
                "3222BB2223",
                ".33E..E33."
            )
        ),
        RawLevel(
            name = "Dôme Volcanique",
            speed = 1262f,
            rows = listOf(
                ".444BB444.",
                "43E4444E34",
                "43M3R33M34",
                "X322EE223X",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Cœur de Basalte",
            speed = 1266f,
            rows = listOf(
                "44XBBBBX44",
                "4E344443E4",
                "33M3EE3M33",
                "3X2R44R2X3",
                "3222BB2223",
                ".33E..E33."
            )
        ),
        RawLevel(
            name = "Fonderie Oméga",
            speed = 1270f,
            rows = listOf(
                "4E4EBB4E4E",
                "4334444334",
                "X3M3R33M3X",
                "322E44E223",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Avant-Garde Titan",
            speed = 1274f,
            rows = listOf(
                "444XBBX444",
                "43E4444E34",
                "4M3R33R3M4",
                "X322EE223X",
                "322B44B223",
                ".33322333."
            )
        ),
        RawLevel(
            name = "Golem d'Obsidienne",
            isBoss = true,
            speed = 1280f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4X4E44E4X4",
                "4M.RBB.R.4",
                "X33S22S33X",
                ".33E33E33."
            )
        ),

        // --- CHAPITRE 10 : ODYSSÉE ASTRALE (91-100) ---
        RawLevel(
            name = "Sillage Astral",
            speed = 1284f,
            rows = listOf(
                "44EBBBB4E4",
                "4334444334",
                "X3M3EE3M3X",
                "32R2442R23",
                "3222BB2223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Constellation",
            speed = 1288f,
            rows = listOf(
                "4.E.BB.E.4",
                ".4.4444.4.",
                "4.M.EE.M.4",
                ".3.R44R.3.",
                "X.2.BB.2.X",
                ".33322333."
            )
        ),
        RawLevel(
            name = "Vaisseau Impérial",
            speed = 1292f,
            rows = listOf(
                "...4444...",
                "..44EE44..",
                ".44BBBB44.",
                "43M3443M34",
                "X32RBB2R3X",
                ".332EE233."
            )
        ),
        RawLevel(
            name = "Chambre des Étoiles",
            speed = 1296f,
            rows = listOf(
                "44XBBBBX44",
                "43E4444E34",
                "33M3R33M33",
                "X22E44E22X",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Anneau de Saturne",
            speed = 1300f,
            rows = listOf(
                ".444BB444.",
                "433E44E334",
                "4X2M22M2X4",
                "33R2EE2R33",
                "3222BB2223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Comète Bleue",
            speed = 1304f,
            rows = listOf(
                "4444BBBB44",
                "43E4444E34",
                "3M3R33R3M3",
                "X22E44E22X",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Nexus Stellaire",
            speed = 1308f,
            rows = listOf(
                "4E4XBBX4E4",
                "4334EE4334",
                "3M3R44R3M3",
                "X22E22E22X",
                "322B44B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Voile Galactique",
            speed = 1312f,
            rows = listOf(
                "444BBBB444",
                "4E344443E4",
                "X3M3EE3M3X",
                "32R2442R23",
                "322EBB22E3",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Citadelle Céleste",
            speed = 1316f,
            rows = listOf(
                "44E4BB4E44",
                "4X344443X4",
                "43M3R33M34",
                "X32E44E23X",
                "322B33B223",
                ".33322333."
            )
        ),
        RawLevel(
            name = "Impératrice Astrale",
            isBoss = true,
            speed = 1322f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4B4C44C4B4",
                "4M.SSSS.M4",
                "X3R4BB4R3X",
                ".33E33E33."
            )
        ),

        // --- CHAPITRE 11 : FAILLE DIMENSIONNELLE (101-110) ---
        RawLevel(
            name = "Brèche Quantique",
            speed = 1326f,
            rows = listOf(
                "44XBBBBX44",
                "4E344443E4",
                "43M3R33M34",
                "X32E44E23X",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Paradoxe Néon",
            speed = 1330f,
            rows = listOf(
                "4E4XBBX4E4",
                "4334444334",
                "X3M3EE3M3X",
                "32R2442R23",
                "322EBB22E3",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Spirale Inverse",
            speed = 1334f,
            rows = listOf(
                "444EEEE444",
                "4X3B44B3X4",
                "43M3443M34",
                "X32R33R23X",
                "322EBB22E3",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Vortex Oméga",
            speed = 1338f,
            rows = listOf(
                "4E44BB44E4",
                "43X4444X34",
                "33M3EE3M33",
                "X2R2442R2X",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Prisme Brisé",
            speed = 1342f,
            rows = listOf(
                "44E3BB3E44",
                "4X344443X4",
                "43M3R33M34",
                "X22E44E22X",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Matrice Fractale",
            speed = 1346f,
            rows = listOf(
                "4X4BBBB4X4",
                "43E4444E34",
                "33M3EE3M33",
                "X32R44R23X",
                "322EBB22E3",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Chambre du Vide",
            speed = 1350f,
            rows = listOf(
                "444XBBX444",
                "4E34EE43E4",
                "X3M3443M3X",
                "42R2442R24",
                "322B33B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Écho du Néant",
            speed = 1354f,
            rows = listOf(
                "4E4EBB4E4E",
                "4334444334",
                "4X2M44M2X4",
                "32R2EE2R23",
                "X22B33B22X",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Seuil de l'Abîme",
            speed = 1358f,
            rows = listOf(
                "444XBBX444",
                "43E4444E34",
                "4M3R44R3M4",
                "X32E44E23X",
                "322B33B223",
                ".33322333."
            )
        ),
        RawLevel(
            name = "Gardien de la Faille",
            isBoss = true,
            speed = 1364f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4X4C44C4X4",
                "4M.SSSS.M4",
                "X4R4BB4R4X",
                ".33E44E33."
            )
        ),

        // --- CHAPITRE 12 : APOTHÉOSE PRISME (111-120) ---
        RawLevel(
            name = "Aube Transcendante",
            speed = 1368f,
            rows = listOf(
                "44XBBBBX44",
                "4E344443E4",
                "43M3443M34",
                "X3R2EE2R3X",
                "322B44B223",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Sanctuaire Prisme",
            speed = 1372f,
            rows = listOf(
                "4E44BB44E4",
                "4X34EE43X4",
                "43M3443M34",
                "X32R44R23X",
                "322EBB22E3",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Couronne Suprême",
            speed = 1376f,
            rows = listOf(
                "444EEEE444",
                "44B4444B44",
                "X3M3443M3X",
                "42R2442R24",
                "X22EBB22EX",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Hyper-Matrice",
            speed = 1380f,
            rows = listOf(
                "4X4BBBB4X4",
                "4E344443E4",
                "43M3R33M34",
                "X32E44E23X",
                "422B44B224",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Éclipse Finale",
            speed = 1384f,
            rows = listOf(
                "44E4BB4E44",
                "4X344443X4",
                "43M3EE3M34",
                "X3R2442R3X",
                "422B44B224",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Cataclysme Cyber",
            speed = 1388f,
            rows = listOf(
                "4E4XBBX4E4",
                "4434EE4344",
                "X3M3443M3X",
                "43R2442R34",
                "X22EBB22EX",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Citadelle Éternelle",
            speed = 1392f,
            rows = listOf(
                "444XBBX444",
                "4E344443E4",
                "4X3M44M3X4",
                "42R2EE2R24",
                "X32B44B23X",
                ".333..333."
            )
        ),
        RawLevel(
            name = "Supernova Ultime",
            speed = 1396f,
            rows = listOf(
                "4E4EBB4E4E",
                "4434444344",
                "X3M3EE3M3X",
                "43R2442R34",
                "X22B44B22X",
                ".33E..E33."
            )
        ),
        RawLevel(
            name = "Porte de l'Infini",
            speed = 1400f,
            rows = listOf(
                "444XBBX444",
                "4E444444E4",
                "4X3M44M3X4",
                "43R2EE2R34",
                "X32B44B23X",
                ".33344333."
            )
        ),
        RawLevel(
            name = "Noyau Transcendant",
            isBoss = true,
            speed = 1410f,
            rows = listOf(
                "4E.CCCC.E4",
                "4.SSSSSS.4",
                "4X4C44C4X4",
                "4M.SSSS.M4",
                "X4R4BB4R4X",
                "433E44E334"
            )
        )
    )

    val allMetadata: List<LevelMetadata> by lazy {
        rawLevels.mapIndexed { idx, raw ->
            val levelNum = idx + 1
            val chapterIdx = (idx / 10).coerceIn(0, 11)
            val breakableCount = raw.rows.sumOf { row ->
                row.count { it != '.' && it != 'X' }
            }.coerceAtLeast(1)
            val basePts = breakableCount * 100
            LevelMetadata(
                number = levelNum,
                chapter = chapterIdx + 1,
                chapterTitle = chapters[chapterIdx],
                name = raw.name,
                isBoss = raw.isBoss,
                baseSpeed = raw.speed,
                starThresholds = Triple(
                    (basePts * 0.40f).toInt(),
                    (basePts * 0.95f).toInt(),
                    (basePts * 1.35f).toInt()
                )
            )
        }
    }

    fun getLevel(levelNumber: Int): LevelDefinition {
        val index = (levelNumber - 1).coerceIn(0, rawLevels.lastIndex)
        val raw = rawLevels[index]
        val meta = allMetadata[index]
        val bricks = parseGrid(raw.rows, levelNumber)
        return LevelDefinition(meta = meta, bricks = bricks)
    }

    fun generateEndlessWave(wave: Int, rnd: Random): LevelDefinition {
        val isBoss = wave % 5 == 0
        val speed = (680f + wave * 24f).coerceAtMost(1040f)
        val meta = LevelMetadata(
            number = wave,
            chapter = ((wave - 1) / 5) + 1,
            chapterTitle = "Mode Arcade Infini",
            name = if (isBoss) "Mini-Boss Vague $wave" else "Vague Cyber #$wave",
            isBoss = isBoss,
            baseSpeed = speed,
            starThresholds = Triple(1000, 3000, 6000)
        )

        val rowsCount = if (isBoss) 5 else (5 + (wave % 3)).coerceAtMost(7)
        val cols = 10
        val grid = MutableList(rowsCount) { CharArray(cols) { '.' } }

        if (isBoss) {
            grid[0] = "3E..CC..E3".toCharArray()
            grid[1] = "3.SSSSSS.3".toCharArray()
            grid[2] = "2B.2EE2.B2".toCharArray()
            grid[3] = "2..M..M..2".toCharArray()
            grid[4] = ".11.BB.11.".toCharArray()
        } else {
            val pattern = wave % 4
            for (r in 0 until rowsCount) {
                for (c in 0 until cols / 2) {
                    val active = when (pattern) {
                        0 -> (r + c) % 2 == 0 || r == 0
                        1 -> c >= r / 2 && c < 5
                        2 -> r % 2 == 0 || c == 0 || c == 4
                        else -> rnd.nextFloat() < 0.72f
                    }
                    if (!active) continue

                    val roll = rnd.nextFloat()
                    val hpTier = when {
                        wave >= 8 && roll < 0.16f -> '4'
                        wave >= 4 && roll < 0.34f -> '3'
                        roll < 0.62f -> '2'
                        else -> '1'
                    }
                    val special = when {
                        rnd.nextFloat() < 0.08f -> 'E'
                        rnd.nextFloat() < 0.09f -> 'B'
                        wave >= 3 && rnd.nextFloat() < 0.08f -> 'M'
                        wave >= 5 && rnd.nextFloat() < 0.06f -> 'R'
                        else -> hpTier
                    }
                    grid[r][c] = special
                    grid[r][cols - 1 - c] = special
                }
            }
        }

        val bricks = parseGrid(grid.map { it.concatToString() }, wave * 100)
        return LevelDefinition(meta = meta, bricks = bricks)
    }

    private fun parseGrid(rows: List<String>, seedOffset: Int): List<Brick> {
        val marginX = 28f
        val gapX = 8f
        val gapY = 10f
        val cols = 10
        val usableWidth = GameConstants.WORLD_WIDTH - marginX * 2f
        val brickWidth = (usableWidth - gapX * (cols - 1)) / cols
        val brickHeight = 40f
        val startY = 118f

        val list = mutableListOf<Brick>()
        var idCounter = 1 + seedOffset * 200

        rows.forEachIndexed { rIdx, row ->
            row.take(cols).forEachIndexed { cIdx, ch ->
                if (ch == '.') return@forEachIndexed
                val x = marginX + cIdx * (brickWidth + gapX)
                val y = startY + rIdx * (brickHeight + gapY)

                val (type, hp, vx) = when (ch) {
                    '1' -> Triple(BrickType.STANDARD, 1, 0f)
                    '2' -> Triple(BrickType.MULTI_HIT, 2, 0f)
                    '3' -> Triple(BrickType.MULTI_HIT, 3, 0f)
                    '4' -> Triple(BrickType.MULTI_HIT, 4, 0f)
                    'X' -> Triple(BrickType.INDESTRUCTIBLE, 999, 0f)
                    'E' -> Triple(BrickType.EXPLOSIVE, 1, 0f)
                    'M' -> Triple(BrickType.MOVING, 2, if ((rIdx + cIdx) % 2 == 0) 115f else -115f)
                    'R' -> Triple(BrickType.REGENERATING, 2, 0f)
                    'B' -> Triple(BrickType.BONUS_GUARANTEED, 1, 0f)
                    'C' -> Triple(BrickType.BOSS_CORE, 14 + (seedOffset / 10) * 6, if (cIdx < 5) 75f else -75f)
                    'S' -> Triple(BrickType.BOSS_SHIELD, 3, if (rIdx % 2 == 0) 110f else -110f)
                    else -> Triple(BrickType.STANDARD, 1, 0f)
                }

                val width = if (type == BrickType.BOSS_CORE) brickWidth * 1.35f else brickWidth
                val height = if (type == BrickType.BOSS_CORE) brickHeight * 1.25f else brickHeight
                val adjustedX = if (type == BrickType.BOSS_CORE) x - (width - brickWidth) * 0.5f else x

                list.add(
                    Brick(
                        id = idCounter++,
                        x = adjustedX.coerceIn(24f, GameConstants.WORLD_WIDTH - width - 24f),
                        y = y,
                        width = width,
                        height = height,
                        type = type,
                        hp = hp,
                        maxHp = hp,
                        colorIndex = (rIdx + cIdx / 2) % 5,
                        vx = vx,
                        minX = if (type == BrickType.MOVING) (x - 95f).coerceAtLeast(24f) else 36f,
                        maxX = if (type == BrickType.MOVING) (x + brickWidth + 95f).coerceAtMost(GameConstants.WORLD_WIDTH - 24f) else GameConstants.WORLD_WIDTH - 36f
                    )
                )
            }
        }
        return list
    }
}
