package com.muzrc.caturmy.mario.worlds.world4

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.ROWS
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World4Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel28(),  // 4-1 Taman Cendawan Bercahaya (Medium)
        buildLevel29(),  // 4-2 Lembah Fosil Dino (Medium)
        buildLevel30(),  // 4-3 Jejambat Kereta Api Awan (Medium)
        buildLevel31(),  // 4-4 Runtuhan Atlantis Purba (Medium)
        buildLevel32(),  // 4-5 Makmal Elektrik Tesla (Medium)
        buildLevel33(),  // 4-6 Dunia Kertas Origami (Medium)
        buildLevel34(),  // 4-7 Perpustakaan Sihir Terapung (Medium)
        buildLevel35(),  // 4-8 Armada Kapal Udara (Medium)
        buildLevel36()   // 4-9 Kubu Omega Dimensi (Penamat World 4 • Medium)
    )

    // =========================================================================
    // WORLD 4-1: TAMAN CENDAWAN BERCAHAYA (Medium • Lantunan Spora • 240s)
    // =========================================================================
    private fun buildLevel28(): MarioLevelDef {
        val cols = 180
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 22)
        fillGround(g, 28, 49)
        fillGround(g, 56, 78)
        fillGround(g, 85, 108)
        fillGround(g, 115, 138)
        fillGround(g, 145, 160)
        fillGround(g, 165, cols - 1)

        // Kuasa 1 (awal)
        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.QUESTION_COIN
        g[8][10] = TileType.BRICK
        enemies.add(Triple(13, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(17, 11, EnemyKind.KOOPA))
        placePipe(g, 19, 3)

        // Jurang spora 1 (pijakan sempit 2 blok)
        placePlatform(g, 9, 24, 25, TileType.HARD_BLOCK)
        coins.add(24 to 7); coins.add(25 to 7)

        // Kanopi cendawan neon bertingkat
        placePlatform(g, 8, 32, 41, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        placePlatform(g, 5, 38, 46, TileType.HARD_BLOCK)
        for (c in 39..45) coins.add(c to 3)
        enemies.add(Triple(33, 11, EnemyKind.KOOPA))
        enemies.add(Triple(37, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(42, 4, EnemyKind.KOOPA))
        enemies.add(Triple(46, 11, EnemyKind.GOOMBA))

        // Jurang spora 2 (2 pijakan kecil)
        g[9][51] = TileType.HARD_BLOCK
        g[7][53] = TileType.HARD_BLOCK
        g[8][54] = TileType.HARD_BLOCK
        coins.add(51 to 7); coins.add(53 to 5)

        // Zon paip berkembar & tangga cendawan
        placePipe(g, 59, 3)
        placePipe(g, 65, 4)
        enemies.add(Triple(62, 11, EnemyKind.KOOPA))
        enemies.add(Triple(70, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(74, 11, EnemyKind.KOOPA))
        g[8][71] = TileType.QUESTION_COIN
        g[8][73] = TileType.QUESTION_COIN

        // Jurang spora 3
        placePlatform(g, 8, 80, 82, TileType.HARD_BLOCK)
        for (c in 80..82) coins.add(c to 6)

        // Kuasa 2 (pertengahan) + rondaan ketat
        g[8][89] = TileType.HARD_BLOCK
        g[8][90] = TileType.QUESTION_POWER
        g[8][91] = TileType.HARD_BLOCK
        placeStairs(g, 94, 4, ascending = true)
        placeStairs(g, 99, 4, ascending = false)
        enemies.add(Triple(92, 11, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(106, 11, EnemyKind.KOOPA))

        // Jurang spora 4
        g[9][110] = TileType.HARD_BLOCK
        g[7][112] = TileType.HARD_BLOCK
        coins.add(110 to 7); coins.add(112 to 5)

        // Lorong pelantar sempit tinggi
        placePlatform(g, 8, 118, 128, TileType.BRICK)
        g[8][123] = TileType.QUESTION_COIN
        for (c in 119..127) if (c % 2 == 1) coins.add(c to 6)
        enemies.add(Triple(120, 11, EnemyKind.KOOPA))
        enemies.add(Triple(124, 7, EnemyKind.KOOPA))
        enemies.add(Triple(129, 11, EnemyKind.GOOMBA))
        placePipe(g, 134, 4)

        // Jurang spora 5
        placePlatform(g, 8, 140, 142, TileType.HARD_BLOCK)
        coins.add(140 to 6); coins.add(141 to 5); coins.add(142 to 6)

        // Sektor akhir tanpa kotak kuasa
        enemies.add(Triple(149, 11, EnemyKind.KOOPA))
        enemies.add(Triple(154, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(157, 11, EnemyKind.KOOPA))
        placePlatform(g, 9, 162, 163, TileType.HARD_BLOCK)
        coins.add(162 to 7); coins.add(163 to 7)

        placeStairs(g, 167, 6, ascending = true)
        val flagCol = 175
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 27,
            code = codeForIndex(27),
            title = "Taman Cendawan Bercahaya",
            subtitle = "Medium: pijakan spora sempit, graviti ringan & 16 pengawal",
            theme = MarioLevelTheme.GLOW_MUSHROOM_GARDEN,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.80f,
                enemySpeedScale = 1.42f,
                timeLimitSeconds = 240f,
                badgeLabel = "Lantunan Spora • 240s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-2: LEMBAH FOSIL DINO (Medium • Beban Prasejarah 1.12x • 240s)
    // =========================================================================
    private fun buildLevel29(): MarioLevelDef {
        val cols = 182
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Jurang 4 petak dengan pijakan tengah (adil & mencabar untuk graviti 1.12x)
        fillGround(g, 0, 24)
        fillGround(g, 29, 53)
        fillGround(g, 58, 82)
        fillGround(g, 87, 112)
        fillGround(g, 117, 141)
        fillGround(g, 146, 164)
        fillGround(g, 169, cols - 1)

        // Kuasa 1 (awal)
        g[9][7] = TileType.BRICK
        g[9][8] = TileType.QUESTION_POWER
        g[9][9] = TileType.BRICK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))
        placePipe(g, 20, 2)

        // Jurang fosil 1
        g[10][26] = TileType.HARD_BLOCK
        g[10][27] = TileType.HARD_BLOCK
        coins.add(26 to 8); coins.add(27 to 8)

        // Tangga tebing merah & pelantar rendah mesra graviti berat
        placeStairs(g, 32, 3, ascending = true)
        placePlatform(g, 8, 36, 44, TileType.BRICK)
        g[8][40] = TileType.QUESTION_COIN
        for (c in 37..43) coins.add(c to 6)
        enemies.add(Triple(38, 11, EnemyKind.KOOPA))
        enemies.add(Triple(41, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(46, 11, EnemyKind.KOOPA))
        placePipe(g, 49, 3)

        // Jurang fosil 2
        g[10][55] = TileType.HARD_BLOCK
        g[9][56] = TileType.HARD_BLOCK
        coins.add(55 to 8); coins.add(56 to 7)

        // Koridor tulang dino
        placePlatform(g, 9, 61, 70, TileType.BRICK)
        placePlatform(g, 6, 66, 74, TileType.HARD_BLOCK)
        for (c in 67..73) coins.add(c to 4)
        enemies.add(Triple(63, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(68, 8, EnemyKind.KOOPA))
        enemies.add(Triple(73, 11, EnemyKind.KOOPA))
        enemies.add(Triple(77, 11, EnemyKind.GOOMBA))
        placePipe(g, 79, 2)

        // Jurang fosil 3
        g[10][84] = TileType.HARD_BLOCK
        g[10][85] = TileType.HARD_BLOCK
        coins.add(84 to 8); coins.add(85 to 8)

        // Kuasa 2 (pertengahan) + dua tangga tebing
        g[9][91] = TileType.HARD_BLOCK
        g[9][92] = TileType.QUESTION_POWER
        g[9][93] = TileType.HARD_BLOCK
        placeStairs(g, 96, 3, ascending = true)
        placeStairs(g, 100, 3, ascending = false)
        enemies.add(Triple(95, 11, EnemyKind.KOOPA))
        enemies.add(Triple(105, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(109, 11, EnemyKind.KOOPA))

        // Jurang fosil 4
        g[10][114] = TileType.HARD_BLOCK
        g[9][115] = TileType.HARD_BLOCK
        coins.add(114 to 8); coins.add(115 to 7)

        // Zon paip prasejarah ketat
        placePipe(g, 120, 2)
        placePipe(g, 126, 3)
        enemies.add(Triple(123, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(131, 11, EnemyKind.KOOPA))
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        placePipe(g, 138, 3)

        // Jurang fosil 5
        g[10][143] = TileType.HARD_BLOCK
        g[10][144] = TileType.HARD_BLOCK
        coins.add(143 to 8); coins.add(144 to 8)

        // Serangan tebing akhir
        placePlatform(g, 9, 149, 159, TileType.BRICK)
        g[9][154] = TileType.QUESTION_COIN
        enemies.add(Triple(151, 11, EnemyKind.KOOPA))
        enemies.add(Triple(156, 8, EnemyKind.GOOMBA))
        enemies.add(Triple(160, 11, EnemyKind.KOOPA))

        g[10][166] = TileType.HARD_BLOCK
        g[10][167] = TileType.HARD_BLOCK
        coins.add(166 to 8); coins.add(167 to 8)

        placeStairs(g, 171, 5, ascending = true)
        val flagCol = 178
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 28,
            code = codeForIndex(28),
            title = "Lembah Fosil Dino",
            subtitle = "Medium: graviti berat 1.12x, tangga tebing & kawalan lompatan tepat",
            theme = MarioLevelTheme.DINO_FOSSIL_VALLEY,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.12f,
                enemySpeedScale = 1.45f,
                timeLimitSeconds = 240f,
                badgeLabel = "Beban Prasejarah • 240s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-3: JEJAMBAT KERETA API AWAN (Medium • Pecutan Ekspres • BGM Bos!)
    // =========================================================================
    private fun buildLevel30(): MarioLevelDef {
        val cols = 186
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Gerabak & dek jejambat kereta api atas awan
        fillGround(g, 0, 22)
        fillGround(g, 28, 50)
        fillGround(g, 57, 79)
        fillGround(g, 86, 109)
        fillGround(g, 116, 140)
        fillGround(g, 147, 165)
        fillGround(g, 171, cols - 1)

        // Kuasa 1 (stesen permulaan)
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        enemies.add(Triple(18, 11, EnemyKind.GOOMBA))
        placePipe(g, 20, 2)

        // Jurang gerabak 1
        placePlatform(g, 9, 24, 26, TileType.HARD_BLOCK)
        for (c in 24..26) coins.add(c to 7)

        // Bumbung gerabak ekspres 1
        placePlatform(g, 8, 31, 41, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        placePlatform(g, 5, 38, 46, TileType.HARD_BLOCK)
        for (c in 39..45) coins.add(c to 3)
        enemies.add(Triple(33, 11, EnemyKind.KOOPA))
        enemies.add(Triple(38, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(43, 11, EnemyKind.KOOPA))
        placePipe(g, 47, 3)

        // Jurang gerabak 2 (pijakan sempit — kawal brek angin belakang!)
        g[9][52] = TileType.HARD_BLOCK
        g[8][54] = TileType.HARD_BLOCK
        g[8][55] = TileType.HARD_BLOCK
        coins.add(52 to 7); coins.add(54 to 6)

        // Dek dandang wap
        placePipe(g, 60, 3)
        placePipe(g, 67, 4)
        enemies.add(Triple(64, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(71, 11, EnemyKind.KOOPA))
        enemies.add(Triple(75, 11, EnemyKind.KOOPA))
        g[7][72] = TileType.QUESTION_COIN

        // Jurang gerabak 3
        placePlatform(g, 8, 81, 83, TileType.HARD_BLOCK)
        coins.add(81 to 6); coins.add(82 to 5); coins.add(83 to 6)

        // Kuasa 2 (pertengahan) + tangga dandang
        g[8][90] = TileType.HARD_BLOCK
        g[8][91] = TileType.QUESTION_POWER
        g[8][92] = TileType.HARD_BLOCK
        placeStairs(g, 95, 4, ascending = true)
        placeStairs(g, 100, 4, ascending = false)
        enemies.add(Triple(94, 11, EnemyKind.KOOPA))
        enemies.add(Triple(105, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(107, 11, EnemyKind.KOOPA))

        // Jurang gerabak 4
        g[9][111] = TileType.HARD_BLOCK
        g[7][113] = TileType.HARD_BLOCK
        g[8][114] = TileType.HARD_BLOCK
        coins.add(111 to 7); coins.add(113 to 5)

        // Pecutan lorong besi licin
        placePlatform(g, 8, 120, 132, TileType.BRICK)
        for (c in 121..131) if (c % 2 == 1) coins.add(c to 6)
        enemies.add(Triple(122, 11, EnemyKind.KOOPA))
        enemies.add(Triple(126, 7, EnemyKind.KOOPA))
        enemies.add(Triple(131, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        placePipe(g, 137, 3)

        // Jurang gerabak 5
        placePlatform(g, 9, 142, 144, TileType.HARD_BLOCK)
        coins.add(142 to 7); coins.add(143 to 6); coins.add(144 to 7)

        // Lokomotif hadapan
        placePlatform(g, 7, 151, 160, TileType.BRICK)
        g[7][155] = TileType.QUESTION_COIN
        enemies.add(Triple(152, 11, EnemyKind.KOOPA))
        enemies.add(Triple(157, 11, EnemyKind.KOOPA))
        enemies.add(Triple(162, 11, EnemyKind.GOOMBA))

        // Lompatan ke stesen bendera
        placePlatform(g, 8, 167, 169, TileType.HARD_BLOCK)
        coins.add(167 to 6); coins.add(168 to 5); coins.add(169 to 6)

        placeStairs(g, 173, 6, ascending = true)
        val flagCol = 181
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 29,
            code = codeForIndex(29),
            title = "Jejambat Kereta Api Awan",
            subtitle = "Medium: angin dorong +4.8, lantai besi licin & masa 230s!",
            theme = MarioLevelTheme.CLOUD_RAIL_VIADUCT,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = 4.8f,
                frictionScale = 0.48f,
                enemySpeedScale = 1.48f,
                timeLimitSeconds = 230f,
                badgeLabel = "Pecutan Ekspres • 230s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-4: RUNTUHAN ATLANTIS PURBA (Medium • Arus Purba • 230s)
    // =========================================================================
    private fun buildLevel31(): MarioLevelDef {
        val cols = 186
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 27, 48)
        fillGround(g, 56, 77)
        fillGround(g, 85, 107)
        fillGround(g, 115, 138)
        fillGround(g, 146, 164)
        fillGround(g, 170, cols - 1)

        // Kuasa 1 (gerbang marmar Atlantis)
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))

        // Parit arus 1 (graviti air 0.60x memudahkan lompatan tinggi)
        placePlatform(g, 9, 22, 23, TileType.HARD_BLOCK)
        placePlatform(g, 7, 24, 25, TileType.HARD_BLOCK)
        coins.add(22 to 7); coins.add(24 to 5)

        // Dewan obelisk tenggelam
        placePlatform(g, 8, 31, 41, TileType.BRICK)
        placePlatform(g, 4, 34, 42, TileType.HARD_BLOCK)
        for (c in 35..41) coins.add(c to 2)
        enemies.add(Triple(33, 11, EnemyKind.KOOPA))
        enemies.add(Triple(37, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(42, 11, EnemyKind.KOOPA))
        placePipe(g, 45, 3)

        // Parit arus 2
        placePlatform(g, 9, 50, 51, TileType.HARD_BLOCK)
        placePlatform(g, 6, 53, 54, TileType.HARD_BLOCK)
        coins.add(50 to 7); coins.add(53 to 4); coins.add(54 to 4)

        // Koridor terumbu marmar
        placePipe(g, 59, 3)
        placePipe(g, 66, 4)
        enemies.add(Triple(63, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(70, 11, EnemyKind.KOOPA))
        enemies.add(Triple(74, 11, EnemyKind.KOOPA))
        g[7][71] = TileType.QUESTION_COIN

        // Parit arus 3
        placePlatform(g, 8, 79, 80, TileType.HARD_BLOCK)
        placePlatform(g, 6, 82, 83, TileType.HARD_BLOCK)
        coins.add(79 to 6); coins.add(82 to 4)

        // Kuasa 2 (pertengahan) + kuil terendam
        g[8][89] = TileType.HARD_BLOCK
        g[8][90] = TileType.QUESTION_POWER
        g[8][91] = TileType.HARD_BLOCK
        placeStairs(g, 94, 4, ascending = true)
        placePlatform(g, 5, 99, 105, TileType.BRICK)
        for (c in 100..104) coins.add(c to 3)
        enemies.add(Triple(92, 11, EnemyKind.KOOPA))
        enemies.add(Triple(101, 4, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.GOOMBA))

        // Parit arus 4
        placePlatform(g, 9, 109, 110, TileType.HARD_BLOCK)
        placePlatform(g, 7, 112, 113, TileType.HARD_BLOCK)
        coins.add(109 to 7); coins.add(112 to 5)

        // Laluan tiang retak
        placePlatform(g, 8, 119, 130, TileType.BRICK)
        g[8][124] = TileType.QUESTION_COIN
        for (c in 120..129) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(121, 11, EnemyKind.KOOPA))
        enemies.add(Triple(126, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(130, 11, EnemyKind.KOOPA))
        placePipe(g, 134, 4)

        // Parit arus 5
        placePlatform(g, 8, 140, 141, TileType.HARD_BLOCK)
        placePlatform(g, 6, 143, 144, TileType.HARD_BLOCK)
        coins.add(140 to 6); coins.add(143 to 4)

        // Medan akhir Atlantis
        enemies.add(Triple(149, 11, EnemyKind.KOOPA))
        enemies.add(Triple(154, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(158, 11, EnemyKind.KOOPA))
        enemies.add(Triple(161, 11, EnemyKind.KOOPA))
        placePlatform(g, 8, 166, 168, TileType.HARD_BLOCK)
        coins.add(166 to 6); coins.add(167 to 5); coins.add(168 to 6)

        placeStairs(g, 172, 6, ascending = true)
        val flagCol = 181
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 30,
            code = codeForIndex(30),
            title = "Runtuhan Atlantis Purba",
            subtitle = "Medium: graviti air 0.60x + arus lawan -3.0 & parit marmar",
            theme = MarioLevelTheme.ATLANTIS_RUINS,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.60f,
                frictionScale = 0.65f,
                windAccel = -3.0f,
                enemySpeedScale = 1.40f,
                timeLimitSeconds = 230f,
                badgeLabel = "Arus Purba • 230s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-5: MAKMAL ELEKTRIK TESLA (Medium • Medan Statik • 220s)
    // =========================================================================
    private fun buildLevel32(): MarioLevelDef {
        val cols = 190
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Siling makmal logam
        for (c in 8..74) g[0][c] = TileType.HARD_BLOCK
        for (c in 96..162) g[0][c] = TileType.HARD_BLOCK

        fillGround(g, 0, 22)
        fillGround(g, 28, 50)
        fillGround(g, 56, 79)
        fillGround(g, 85, 108)
        fillGround(g, 114, 138)
        fillGround(g, 144, 166)
        fillGround(g, 172, cols - 1)

        // Kuasa 1 (pintu makmal)
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))
        placePipe(g, 19, 3)

        // Jurang voltan 1
        placePlatform(g, 9, 24, 26, TileType.HARD_BLOCK)
        coins.add(24 to 7); coins.add(25 to 6); coins.add(26 to 7)

        // Sektor gegelung 1
        placePlatform(g, 8, 31, 42, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        for (c in 32..41) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(33, 11, EnemyKind.KOOPA))
        enemies.add(Triple(38, 7, EnemyKind.KOOPA))
        enemies.add(Triple(43, 11, EnemyKind.GOOMBA))
        placePipe(g, 46, 3)

        // Jurang voltan 2
        g[9][52] = TileType.HARD_BLOCK
        g[8][54] = TileType.HARD_BLOCK
        coins.add(52 to 7); coins.add(54 to 6)

        // Koridor arka elektrik
        placePipe(g, 59, 2)
        placePipe(g, 65, 4)
        enemies.add(Triple(62, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(69, 11, EnemyKind.KOOPA))
        enemies.add(Triple(73, 11, EnemyKind.KOOPA))
        enemies.add(Triple(76, 11, EnemyKind.GOOMBA))
        g[7][71] = TileType.QUESTION_COIN

        // Jurang voltan 3
        placePlatform(g, 9, 81, 83, TileType.HARD_BLOCK)
        coins.add(81 to 7); coins.add(82 to 6); coins.add(83 to 7)

        // Kuasa 2 (pertengahan) + menara penjana
        g[8][89] = TileType.HARD_BLOCK
        g[8][90] = TileType.QUESTION_POWER
        g[8][91] = TileType.HARD_BLOCK
        placeStairs(g, 94, 4, ascending = true)
        placeStairs(g, 99, 4, ascending = false)
        enemies.add(Triple(92, 11, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.KOOPA))
        enemies.add(Triple(106, 11, EnemyKind.GOOMBA))

        // Jurang voltan 4
        g[9][110] = TileType.HARD_BLOCK
        g[7][112] = TileType.HARD_BLOCK
        coins.add(110 to 7); coins.add(112 to 5)

        // Dek logam licin 0.36x
        placePlatform(g, 7, 118, 130, TileType.BRICK)
        g[7][124] = TileType.QUESTION_COIN
        for (c in 119..129) if (c % 2 == 1) coins.add(c to 5)
        enemies.add(Triple(120, 11, EnemyKind.KOOPA))
        enemies.add(Triple(125, 6, EnemyKind.KOOPA))
        enemies.add(Triple(129, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(133, 11, EnemyKind.KOOPA))
        placePipe(g, 135, 3)

        // Jurang voltan 5
        placePlatform(g, 8, 140, 142, TileType.HARD_BLOCK)
        coins.add(140 to 6); coins.add(141 to 5); coins.add(142 to 6)

        // Teras Tesla akhir
        placePipe(g, 147, 3)
        enemies.add(Triple(152, 11, EnemyKind.KOOPA))
        enemies.add(Triple(156, 11, EnemyKind.KOOPA))
        enemies.add(Triple(160, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(163, 11, EnemyKind.KOOPA))
        g[8][155] = TileType.QUESTION_COIN

        placePlatform(g, 9, 168, 170, TileType.HARD_BLOCK)
        coins.add(168 to 7); coins.add(169 to 6); coins.add(170 to 7)

        placeStairs(g, 175, 7, ascending = true)
        val flagCol = 185
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 31,
            code = codeForIndex(31),
            title = "Makmal Elektrik Tesla",
            subtitle = "Medium: lantai logam licin 0.36x, 20 pengawal & masa 220s!",
            theme = MarioLevelTheme.TESLA_LAB,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.36f,
                enemySpeedScale = 1.54f,
                timeLimitSeconds = 220f,
                badgeLabel = "Medan Statik • 220s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-6: DUNIA KERTAS ORIGAMI (Medium • Ringan Kertas • 220s)
    // =========================================================================
    private fun buildLevel33(): MarioLevelDef {
        val cols = 190
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 42, 60)
        fillGround(g, 84, 103)
        fillGround(g, 127, 146)
        fillGround(g, 168, cols - 1)

        // Kuasa 1 (awal)
        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.BRICK
        enemies.add(Triple(13, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(17, 11, EnemyKind.KOOPA))

        // Pelantar lipatan kertas 1 (graviti 0.64x + angin depan -5.0)
        placePlatform(g, 10, 23, 26, TileType.HARD_BLOCK)
        coins.add(24 to 8); coins.add(25 to 8)
        placePlatform(g, 7, 29, 34, TileType.BRICK)
        g[7][31] = TileType.QUESTION_COIN
        enemies.add(Triple(31, 6, EnemyKind.KOOPA))
        placePlatform(g, 9, 36, 39, TileType.HARD_BLOCK)
        coins.add(37 to 7); coins.add(38 to 7)

        // Pulau kertas 1
        placePipe(g, 45, 3)
        enemies.add(Triple(50, 11, EnemyKind.KOOPA))
        enemies.add(Triple(54, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(57, 11, EnemyKind.KOOPA))
        g[8][52] = TileType.QUESTION_COIN

        // Pelantar lipatan kertas 2
        placePlatform(g, 9, 63, 66, TileType.HARD_BLOCK)
        coins.add(64 to 7); coins.add(65 to 7)
        placePlatform(g, 6, 69, 75, TileType.BRICK)
        for (c in 70..74) coins.add(c to 4)
        enemies.add(Triple(71, 5, EnemyKind.KOOPA))
        enemies.add(Triple(74, 5, EnemyKind.GOOMBA))
        placePlatform(g, 8, 78, 81, TileType.HARD_BLOCK)
        coins.add(79 to 6); coins.add(80 to 6)

        // Pulau kertas 2 + Kuasa 2 (pertengahan)
        g[8][88] = TileType.HARD_BLOCK
        g[8][89] = TileType.QUESTION_POWER
        g[8][90] = TileType.HARD_BLOCK
        placeStairs(g, 93, 4, ascending = true)
        placeStairs(g, 97, 4, ascending = false)
        enemies.add(Triple(91, 11, EnemyKind.KOOPA))
        enemies.add(Triple(101, 11, EnemyKind.KOOPA))

        // Pelantar lipatan kertas 3
        placePlatform(g, 10, 106, 109, TileType.HARD_BLOCK)
        coins.add(107 to 8); coins.add(108 to 8)
        placePlatform(g, 7, 112, 118, TileType.BRICK)
        g[7][115] = TileType.QUESTION_COIN
        enemies.add(Triple(114, 6, EnemyKind.GOOMBA))
        enemies.add(Triple(117, 6, EnemyKind.KOOPA))
        placePlatform(g, 9, 121, 124, TileType.HARD_BLOCK)
        coins.add(122 to 7); coins.add(123 to 7)

        // Pulau kertas 3
        placePipe(g, 130, 3)
        placePipe(g, 136, 4)
        enemies.add(Triple(133, 11, EnemyKind.KOOPA))
        enemies.add(Triple(141, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(144, 11, EnemyKind.KOOPA))

        // Jambatan origami terakhir
        placePlatform(g, 9, 149, 152, TileType.HARD_BLOCK)
        coins.add(150 to 7); coins.add(151 to 7)
        placePlatform(g, 6, 155, 160, TileType.BRICK)
        for (c in 156..159) coins.add(c to 4)
        enemies.add(Triple(157, 5, EnemyKind.KOOPA))
        placePlatform(g, 8, 162, 165, TileType.HARD_BLOCK)
        coins.add(163 to 6); coins.add(164 to 6)

        enemies.add(Triple(171, 11, EnemyKind.KOOPA))
        placeStairs(g, 174, 7, ascending = true)
        val flagCol = 184
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 32,
            code = codeForIndex(32),
            title = "Dunia Kertas Origami",
            subtitle = "Medium: graviti kertas 0.64x + angin depan -5.0 & pelantar tinggi",
            theme = MarioLevelTheme.ORIGAMI_WORLD,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.64f,
                windAccel = -5.0f,
                enemySpeedScale = 1.50f,
                timeLimitSeconds = 220f,
                badgeLabel = "Ringan Kertas • 220s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-7: PERPUSTAKAAN SIHIR TERAPUNG (Medium • Graviti Sihir • 210s)
    // =========================================================================
    private fun buildLevel34(): MarioLevelDef {
        val cols = 194
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 27, 48)
        fillGround(g, 56, 78)
        fillGround(g, 86, 109)
        fillGround(g, 117, 141)
        fillGround(g, 149, 168)
        fillGround(g, 175, cols - 1)

        // Kuasa 1 (pintu dewan pustaka)
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))

        // Rak buku terapung 1
        placePlatform(g, 9, 22, 23, TileType.HARD_BLOCK)
        placePlatform(g, 7, 24, 25, TileType.HARD_BLOCK)
        coins.add(22 to 7); coins.add(24 to 5)

        // Sektor mantera 1
        placePlatform(g, 8, 31, 41, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        placePlatform(g, 5, 36, 44, TileType.HARD_BLOCK)
        for (c in 37..43) coins.add(c to 3)
        enemies.add(Triple(33, 11, EnemyKind.KOOPA))
        enemies.add(Triple(38, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(41, 4, EnemyKind.KOOPA))
        enemies.add(Triple(45, 11, EnemyKind.KOOPA))

        // Rak buku terapung 2
        g[9][50] = TileType.HARD_BLOCK
        g[7][52] = TileType.HARD_BLOCK
        g[8][54] = TileType.HARD_BLOCK
        coins.add(50 to 7); coins.add(52 to 5); coins.add(54 to 6)

        // Lorong lilin & paip
        placePipe(g, 59, 3)
        placePipe(g, 66, 4)
        enemies.add(Triple(63, 11, EnemyKind.KOOPA))
        enemies.add(Triple(70, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(74, 11, EnemyKind.KOOPA))
        g[7][72] = TileType.QUESTION_COIN

        // Rak buku terapung 3
        placePlatform(g, 8, 80, 81, TileType.HARD_BLOCK)
        placePlatform(g, 6, 83, 84, TileType.HARD_BLOCK)
        coins.add(80 to 6); coins.add(83 to 4)

        // Kuasa 2 (pertengahan) + tangga arkib
        g[8][90] = TileType.HARD_BLOCK
        g[8][91] = TileType.QUESTION_POWER
        g[8][92] = TileType.HARD_BLOCK
        placeStairs(g, 95, 4, ascending = true)
        placeStairs(g, 100, 4, ascending = false)
        enemies.add(Triple(93, 11, EnemyKind.KOOPA))
        enemies.add(Triple(105, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(107, 11, EnemyKind.KOOPA))

        // Rak buku terapung 4
        g[9][111] = TileType.HARD_BLOCK
        g[7][113] = TileType.HARD_BLOCK
        g[8][115] = TileType.HARD_BLOCK
        coins.add(111 to 7); coins.add(113 to 5); coins.add(115 to 6)

        // Dewan marmar licin 0.36x
        placePlatform(g, 7, 121, 133, TileType.BRICK)
        g[7][127] = TileType.QUESTION_COIN
        for (c in 122..132) if (c % 2 == 0) coins.add(c to 5)
        enemies.add(Triple(122, 11, EnemyKind.KOOPA))
        enemies.add(Triple(126, 6, EnemyKind.KOOPA))
        enemies.add(Triple(131, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        placePipe(g, 138, 3)

        // Rak buku terapung 5
        placePlatform(g, 9, 143, 144, TileType.HARD_BLOCK)
        placePlatform(g, 7, 146, 147, TileType.HARD_BLOCK)
        coins.add(143 to 7); coins.add(146 to 5)

        // Balai buku larangan akhir
        placePipe(g, 152, 3)
        enemies.add(Triple(156, 11, EnemyKind.KOOPA))
        enemies.add(Triple(160, 11, EnemyKind.KOOPA))
        enemies.add(Triple(163, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(166, 11, EnemyKind.KOOPA))

        g[9][170] = TileType.HARD_BLOCK
        g[7][172] = TileType.HARD_BLOCK
        coins.add(170 to 7); coins.add(172 to 5)

        placeStairs(g, 178, 7, ascending = true)
        val flagCol = 188
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 33,
            code = codeForIndex(33),
            title = "Perpustakaan Sihir Terapung",
            subtitle = "Medium: graviti sihir 0.74x, marmar licin 0.36x & masa 210s!",
            theme = MarioLevelTheme.FLOATING_LIBRARY,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.74f,
                frictionScale = 0.36f,
                enemySpeedScale = 1.56f,
                timeLimitSeconds = 210f,
                badgeLabel = "Graviti Sihir • 210s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-8: ARMADA KAPAL UDARA (Medium • Ribut Armada 200s • BGM Bos!)
    // =========================================================================
    private fun buildLevel35(): MarioLevelDef {
        val cols = 198
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Dek-dek kapal perang udara di langit ribut
        fillGround(g, 0, 19)
        fillGround(g, 25, 45)
        fillGround(g, 52, 72)
        fillGround(g, 79, 100)
        fillGround(g, 107, 129)
        fillGround(g, 136, 158)
        fillGround(g, 165, 177)
        fillGround(g, 182, cols - 1)

        // Kuasa 1 (kapal pengiring pertama)
        g[8][6] = TileType.HARD_BLOCK
        g[8][7] = TileType.QUESTION_POWER
        g[8][8] = TileType.HARD_BLOCK
        enemies.add(Triple(12, 11, EnemyKind.KOOPA))
        enemies.add(Triple(15, 11, EnemyKind.GOOMBA))
        placePipe(g, 17, 2)

        // Jurang udara 1
        g[9][21] = TileType.HARD_BLOCK
        g[8][23] = TileType.HARD_BLOCK
        coins.add(21 to 7); coins.add(23 to 6)

        // Kapal perang 2
        placePlatform(g, 8, 28, 37, TileType.BRICK)
        g[8][33] = TileType.QUESTION_COIN
        enemies.add(Triple(29, 11, EnemyKind.KOOPA))
        enemies.add(Triple(34, 7, EnemyKind.KOOPA))
        enemies.add(Triple(38, 11, EnemyKind.GOOMBA))
        placePipe(g, 41, 3)

        // Jurang udara 2
        g[9][47] = TileType.HARD_BLOCK
        g[7][49] = TileType.HARD_BLOCK
        g[9][50] = TileType.HARD_BLOCK
        coins.add(47 to 7); coins.add(49 to 5)

        // Kapal perang 3 (meriam berturut)
        placePipe(g, 55, 3)
        placePipe(g, 62, 4)
        enemies.add(Triple(59, 11, EnemyKind.KOOPA))
        enemies.add(Triple(66, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(70, 11, EnemyKind.KOOPA))
        g[7][67] = TileType.QUESTION_COIN

        // Jurang udara 3
        g[9][74] = TileType.HARD_BLOCK
        g[8][76] = TileType.HARD_BLOCK
        g[9][77] = TileType.HARD_BLOCK
        coins.add(74 to 7); coins.add(76 to 6)

        // Kapal induk + Kuasa 2 (pertengahan)
        g[8][83] = TileType.HARD_BLOCK
        g[8][84] = TileType.QUESTION_POWER
        g[8][85] = TileType.HARD_BLOCK
        placeStairs(g, 88, 4, ascending = true)
        placeStairs(g, 93, 4, ascending = false)
        enemies.add(Triple(86, 11, EnemyKind.KOOPA))
        enemies.add(Triple(97, 11, EnemyKind.KOOPA))
        enemies.add(Triple(99, 11, EnemyKind.GOOMBA))

        // Jurang udara 4
        g[9][102] = TileType.HARD_BLOCK
        g[7][104] = TileType.HARD_BLOCK
        g[8][105] = TileType.HARD_BLOCK
        coins.add(102 to 7); coins.add(104 to 5)

        // Kapal pengawal 5
        placePlatform(g, 7, 111, 122, TileType.BRICK)
        g[7][116] = TileType.QUESTION_COIN
        for (c in 112..121) if (c % 2 == 0) coins.add(c to 5)
        enemies.add(Triple(112, 11, EnemyKind.KOOPA))
        enemies.add(Triple(117, 6, EnemyKind.KOOPA))
        enemies.add(Triple(121, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(125, 11, EnemyKind.KOOPA))
        placePipe(g, 127, 3)

        // Jurang udara 5
        g[9][131] = TileType.HARD_BLOCK
        g[8][133] = TileType.HARD_BLOCK
        g[9][134] = TileType.HARD_BLOCK
        coins.add(131 to 7); coins.add(133 to 6)

        // Kapal pengawal 6
        placePipe(g, 139, 3)
        enemies.add(Triple(144, 11, EnemyKind.KOOPA))
        enemies.add(Triple(148, 11, EnemyKind.KOOPA))
        enemies.add(Triple(152, 11, EnemyKind.GOOMBA))
        placePipe(g, 155, 4)

        // Jurang udara 6
        g[9][160] = TileType.HARD_BLOCK
        g[7][162] = TileType.HARD_BLOCK
        g[8][163] = TileType.HARD_BLOCK
        coins.add(160 to 7); coins.add(162 to 5)

        // Anjungan komander armada
        enemies.add(Triple(168, 11, EnemyKind.KOOPA))
        enemies.add(Triple(171, 11, EnemyKind.KOOPA))
        enemies.add(Triple(175, 11, EnemyKind.GOOMBA))

        g[9][179] = TileType.HARD_BLOCK
        g[8][180] = TileType.HARD_BLOCK
        coins.add(179 to 7); coins.add(180 to 6)

        placeStairs(g, 184, 6, ascending = true)
        val flagCol = 192
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 34,
            code = codeForIndex(34),
            title = "Armada Kapal Udara",
            subtitle = "Medium: ribut armada -5.8, 7 jurang kapal & masa 200s!",
            theme = MarioLevelTheme.AIRSHIP_ARMADA,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = -5.8f,
                enemySpeedScale = 1.62f,
                timeLimitSeconds = 200f,
                badgeLabel = "Ribut Armada • 200s"
            )
        )
    }

    // =========================================================================
    // WORLD 4-9: KUBU OMEGA DIMENSI (Penamat World 4 • Medium • 180s • BGM Bos!)
    // =========================================================================
    private fun buildLevel36(): MarioLevelDef {
        val cols = 208
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Siling dimensi berselang
        for (c in 10..52) g[0][c] = TileType.HARD_BLOCK
        for (c in 76..126) g[0][c] = TileType.HARD_BLOCK
        for (c in 150..182) g[0][c] = TileType.HARD_BLOCK

        // 9 pulau kristal atas jurang plasma dimensi
        fillGround(g, 0, 17)
        fillGround(g, 23, 41)
        fillGround(g, 48, 66)
        fillGround(g, 73, 92)
        fillGround(g, 99, 118)
        fillGround(g, 125, 144)
        fillGround(g, 151, 169)
        fillGround(g, 176, 187)
        fillGround(g, 192, cols - 1)

        // Kuasa 1 (gerbang Omega)
        g[9][6] = TileType.HARD_BLOCK
        g[9][7] = TileType.QUESTION_POWER
        g[9][8] = TileType.HARD_BLOCK
        enemies.add(Triple(12, 11, EnemyKind.KOOPA))
        placePipe(g, 15, 2)

        // Jurang plasma 1 (mesra graviti 1.06x)
        g[10][19] = TileType.HARD_BLOCK
        g[9][21] = TileType.HARD_BLOCK
        coins.add(19 to 8); coins.add(21 to 7)

        // Sektor dimensi 1
        placePlatform(g, 8, 26, 35, TileType.BRICK)
        g[8][31] = TileType.QUESTION_COIN
        enemies.add(Triple(27, 11, EnemyKind.KOOPA))
        enemies.add(Triple(31, 7, EnemyKind.KOOPA))
        enemies.add(Triple(35, 11, EnemyKind.GOOMBA))
        placePipe(g, 38, 3)

        // Jurang plasma 2
        g[10][43] = TileType.HARD_BLOCK
        g[8][45] = TileType.HARD_BLOCK
        g[9][46] = TileType.HARD_BLOCK
        coins.add(43 to 8); coins.add(45 to 6)

        // Sektor dimensi 2
        placePipe(g, 51, 3)
        enemies.add(Triple(55, 11, EnemyKind.KOOPA))
        enemies.add(Triple(59, 11, EnemyKind.KOOPA))
        enemies.add(Triple(63, 11, EnemyKind.GOOMBA))
        g[8][57] = TileType.QUESTION_COIN

        // Jurang plasma 3
        g[10][68] = TileType.HARD_BLOCK
        g[9][70] = TileType.HARD_BLOCK
        g[10][71] = TileType.HARD_BLOCK
        coins.add(68 to 8); coins.add(70 to 7)

        // Sektor tangga dimensi
        placeStairs(g, 76, 4, ascending = true)
        placeStairs(g, 81, 4, ascending = false)
        enemies.add(Triple(86, 11, EnemyKind.KOOPA))
        enemies.add(Triple(89, 11, EnemyKind.KOOPA))
        enemies.add(Triple(91, 11, EnemyKind.GOOMBA))

        // Jurang plasma 4
        g[10][94] = TileType.HARD_BLOCK
        g[8][96] = TileType.HARD_BLOCK
        g[9][97] = TileType.HARD_BLOCK
        coins.add(94 to 8); coins.add(96 to 6)

        // Kuasa 2 (pertengahan terakhir!) + kubu plasma
        placePipe(g, 102, 3)
        g[9][107] = TileType.HARD_BLOCK
        g[9][108] = TileType.QUESTION_POWER
        g[9][109] = TileType.HARD_BLOCK
        placePlatform(g, 6, 111, 116, TileType.BRICK)
        for (c in 111..116) coins.add(c to 4)
        enemies.add(Triple(111, 11, EnemyKind.KOOPA))
        enemies.add(Triple(114, 11, EnemyKind.KOOPA))
        enemies.add(Triple(116, 11, EnemyKind.GOOMBA))

        // Jurang plasma 5
        g[10][120] = TileType.HARD_BLOCK
        g[9][122] = TileType.HARD_BLOCK
        g[10][123] = TileType.HARD_BLOCK
        coins.add(120 to 8); coins.add(122 to 7)

        // Benteng pertahanan Omega
        placePipe(g, 128, 3)
        enemies.add(Triple(133, 11, EnemyKind.KOOPA))
        enemies.add(Triple(136, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(139, 11, EnemyKind.KOOPA))
        placePipe(g, 141, 4)

        // Jurang plasma 6
        g[10][146] = TileType.HARD_BLOCK
        g[8][148] = TileType.HARD_BLOCK
        g[9][149] = TileType.HARD_BLOCK
        coins.add(146 to 8); coins.add(148 to 6)

        // Dewan teras Omega
        placePlatform(g, 8, 154, 165, TileType.BRICK)
        for (c in 155..164) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(155, 11, EnemyKind.KOOPA))
        enemies.add(Triple(159, 7, EnemyKind.KOOPA))
        enemies.add(Triple(163, 11, EnemyKind.KOOPA))
        enemies.add(Triple(167, 11, EnemyKind.GOOMBA))

        // Jurang plasma 7
        g[10][171] = TileType.HARD_BLOCK
        g[9][173] = TileType.HARD_BLOCK
        g[10][174] = TileType.HARD_BLOCK
        coins.add(171 to 8); coins.add(173 to 7)

        // Barisan pengawal terakhir
        enemies.add(Triple(178, 11, EnemyKind.KOOPA))
        enemies.add(Triple(181, 11, EnemyKind.KOOPA))
        enemies.add(Triple(184, 11, EnemyKind.KOOPA))
        enemies.add(Triple(186, 11, EnemyKind.GOOMBA))

        // Lompatan penamat ke tiang bendera World 4
        g[10][189] = TileType.HARD_BLOCK
        g[9][190] = TileType.HARD_BLOCK
        coins.add(189 to 8); coins.add(190 to 7)

        placeStairs(g, 194, 5, ascending = true)
        val flagCol = 202
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 35,
            code = codeForIndex(35),
            title = "Kubu Omega Dimensi",
            subtitle = "Penamat W4 (Medium): 8 jurang plasma, 25 musuh kilat & 180s!",
            theme = MarioLevelTheme.OMEGA_CITADEL,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.06f,
                frictionScale = 0.42f,
                enemySpeedScale = 1.80f,
                timeLimitSeconds = 180f,
                badgeLabel = "Penamat W4 • 180s"
            )
        )
    }

}
