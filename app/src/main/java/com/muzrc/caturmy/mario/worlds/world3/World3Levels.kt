package com.muzrc.caturmy.mario.worlds.world3

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.ROWS
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World3Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel19(),  // 3-1 Lembah Buluh Berkabus
        buildLevel20(),  // 3-2 Kuil Emas Purba
        buildLevel21(),  // 3-3 Kampung Gula-Gula
        buildLevel22(),  // 3-4 Kapal Hantu Lanun
        buildLevel23(),  // 3-5 Puncak Gunung Berapi
        buildLevel24(),  // 3-6 Gua Berlian Ais
        buildLevel25(),  // 3-7 Zon Sifar Masa
        buildLevel26(),  // 3-8 Jambatan Langit Emas
        buildLevel27()   // 3-9 Takhta Maharaja Bayang (Penamat World 3)
    )

    // =========================================================================
    // WORLD 3-1: LEMBAH BULUH BERKABUS (Lompatan Lincah)
    // =========================================================================
    private fun buildLevel19(): MarioLevelDef {
        val cols = 170
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 24)
        fillGround(g, 29, 52)
        fillGround(g, 58, 82)
        fillGround(g, 88, 114)
        fillGround(g, 120, 144)
        fillGround(g, 150, cols - 1)

        // Gerbang lembah buluh
        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.QUESTION_COIN
        g[8][10] = TileType.BRICK
        enemies.add(Triple(15, 11, EnemyKind.GOOMBA))
        placePipe(g, 19, 3)

        // Pelantar buluh atas jurang 1
        placePlatform(g, 9, 25, 27, TileType.HARD_BLOCK)
        for (c in 25..27) coins.add(c to 7)

        // Laluan kanopi buluh 2 tingkat
        placePlatform(g, 8, 33, 42, TileType.BRICK)
        g[8][37] = TileType.QUESTION_COIN
        placePlatform(g, 5, 39, 47, TileType.HARD_BLOCK)
        for (c in 40..46) coins.add(c to 3)
        enemies.add(Triple(36, 11, EnemyKind.KOOPA))
        enemies.add(Triple(43, 4, EnemyKind.GOOMBA))
        enemies.add(Triple(48, 11, EnemyKind.KOOPA))
        placePipe(g, 50, 2)

        // Jurang kabus 2
        placePlatform(g, 9, 54, 55, TileType.HARD_BLOCK)
        placePlatform(g, 7, 56, 57, TileType.HARD_BLOCK)
        coins.add(54 to 7); coins.add(56 to 5)

        // Zon tangga buluh + kuasa kedua
        g[8][62] = TileType.BRICK
        g[8][63] = TileType.QUESTION_POWER
        g[8][64] = TileType.BRICK
        placeStairs(g, 67, 4, ascending = true)
        placeStairs(g, 72, 4, ascending = false)
        enemies.add(Triple(78, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(80, 11, EnemyKind.KOOPA))

        // Jurang kabus 3
        placePlatform(g, 8, 84, 86, TileType.HARD_BLOCK)
        for (c in 84..86) coins.add(c to 6)

        // Rumpun paip & jambatan tinggi
        placePipe(g, 91, 3)
        placePipe(g, 97, 4)
        enemies.add(Triple(94, 11, EnemyKind.GOOMBA))
        placePlatform(g, 6, 101, 109, TileType.BRICK)
        g[6][105] = TileType.QUESTION_COIN
        for (c in 102..108) coins.add(c to 4)
        enemies.add(Triple(105, 11, EnemyKind.KOOPA))
        enemies.add(Triple(111, 11, EnemyKind.GOOMBA))

        // Jurang kabus 4
        placePlatform(g, 9, 116, 118, TileType.HARD_BLOCK)
        coins.add(116 to 7); coins.add(117 to 6); coins.add(118 to 7)

        // Larian pecut akhir lembah buluh
        placePlatform(g, 8, 124, 134, TileType.BRICK)
        g[8][129] = TileType.QUESTION_POWER
        for (c in 125..133) coins.add(c to 6)
        enemies.add(Triple(127, 11, EnemyKind.KOOPA))
        enemies.add(Triple(133, 11, EnemyKind.GOOMBA))
        placePipe(g, 139, 3)

        placePlatform(g, 8, 146, 148, TileType.HARD_BLOCK)
        coins.add(146 to 6); coins.add(147 to 5); coins.add(148 to 6)

        placeStairs(g, 153, 7, ascending = true)
        val flagCol = 163
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 18,
            code = codeForIndex(18),
            title = "Lembah Buluh Berkabus",
            subtitle = "Lompatan lincah merentas batang buluh & kabus pagi zamrud",
            theme = MarioLevelTheme.BAMBOO_VALLEY,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.86f,
                enemySpeedScale = 1.30f,
                badgeLabel = "Lompatan Lincah"
            )
        )
    }

    // =========================================================================
    // WORLD 3-2: KUIL EMAS PURBA (Beban Kuil - Graviti Sedikit Berat 1.08x)
    // =========================================================================
    private fun buildLevel20(): MarioLevelDef {
        val cols = 172
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Siling batu kuil purba
        for (c in 8..144) g[0][c] = TileType.HARD_BLOCK

        // Jurang direka tepat (3-4 petak) mesra graviti 1.08x
        fillGround(g, 0, 26)
        fillGround(g, 30, 56)
        fillGround(g, 60, 86)
        fillGround(g, 90, 118)
        fillGround(g, 122, 146)
        fillGround(g, 150, cols - 1)

        // Dewan pintu masuk kuil
        g[9][8] = TileType.HARD_BLOCK
        g[9][9] = TileType.QUESTION_POWER
        g[9][10] = TileType.QUESTION_COIN
        g[9][11] = TileType.HARD_BLOCK
        enemies.add(Triple(15, 11, EnemyKind.KOOPA))
        placePipe(g, 20, 2)
        enemies.add(Triple(24, 11, EnemyKind.GOOMBA))

        // Jurang batu 1
        g[10][28] = TileType.HARD_BLOCK
        coins.add(28 to 8)

        // Tangga piramid dalam kuil + bilik harta karun syiling
        placeStairs(g, 33, 3, ascending = true)
        placePlatform(g, 8, 37, 46, TileType.BRICK)
        for (c in 38..45) coins.add(c to 6)
        g[8][42] = TileType.QUESTION_COIN
        enemies.add(Triple(40, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(44, 7, EnemyKind.KOOPA))
        enemies.add(Triple(49, 11, EnemyKind.KOOPA))
        placePipe(g, 52, 3)

        // Jurang batu 2
        g[10][58] = TileType.HARD_BLOCK
        coins.add(58 to 8)

        // Koridor obor biru & kuasa kedua
        g[9][64] = TileType.BRICK
        g[9][65] = TileType.QUESTION_POWER
        g[9][66] = TileType.BRICK
        placePlatform(g, 6, 68, 76, TileType.HARD_BLOCK)
        for (c in 69..75) coins.add(c to 4)
        enemies.add(Triple(69, 11, EnemyKind.KOOPA))
        enemies.add(Triple(74, 11, EnemyKind.GOOMBA))
        placePipe(g, 79, 2)
        placePipe(g, 83, 3)

        // Jurang batu 3
        g[10][88] = TileType.HARD_BLOCK
        coins.add(88 to 8)

        // Dewan tiang emas berkembar
        placePlatform(g, 9, 94, 103, TileType.BRICK)
        for (c in 95..102) coins.add(c to 7)
        enemies.add(Triple(97, 8, EnemyKind.GOOMBA))
        enemies.add(Triple(101, 11, EnemyKind.KOOPA))
        placeStairs(g, 106, 3, ascending = true)
        placeStairs(g, 110, 3, ascending = false)
        enemies.add(Triple(115, 11, EnemyKind.KOOPA))

        // Jurang batu 4
        g[10][120] = TileType.HARD_BLOCK
        coins.add(120 to 8)

        // Ruang kebal emas akhir
        placePlatform(g, 8, 126, 136, TileType.BRICK)
        g[8][131] = TileType.QUESTION_COIN
        for (c in 127..135) coins.add(c to 6)
        enemies.add(Triple(129, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        placePipe(g, 141, 3)

        g[10][148] = TileType.HARD_BLOCK
        coins.add(148 to 8)

        placeStairs(g, 153, 7, ascending = true)
        val flagCol = 163
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 19,
            code = codeForIndex(19),
            title = "Kuil Emas Purba",
            subtitle = "Beban kuil purba 1.08x, obor biru & deretan syiling emas",
            theme = MarioLevelTheme.GOLDEN_TEMPLE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.08f,
                enemySpeedScale = 1.32f,
                badgeLabel = "Beban Kuil"
            )
        )
    }

    // =========================================================================
    // WORLD 3-3: KAMPUNG GULA-GULA (Lantai Karamel - Graviti Ringan + Licin)
    // =========================================================================
    private fun buildLevel21(): MarioLevelDef {
        val cols = 172
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 22)
        fillGround(g, 28, 52)
        fillGround(g, 58, 82)
        fillGround(g, 88, 114)
        fillGround(g, 120, 144)
        fillGround(g, 150, cols - 1)

        // Permulaan kampung manis
        g[8][8] = TileType.BRICK
        g[8][9] = TileType.QUESTION_POWER
        g[8][10] = TileType.QUESTION_COIN
        g[8][11] = TileType.BRICK
        enemies.add(Triple(15, 11, EnemyKind.GOOMBA))
        placePipe(g, 19, 2)

        // Wafer terapung 1
        placePlatform(g, 9, 24, 26, TileType.HARD_BLOCK)
        for (c in 24..26) coins.add(c to 7)

        // Bukit kek bertingkat
        placePlatform(g, 8, 32, 41, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        placePlatform(g, 5, 38, 46, TileType.HARD_BLOCK)
        for (c in 39..45) coins.add(c to 3)
        enemies.add(Triple(35, 11, EnemyKind.KOOPA))
        enemies.add(Triple(42, 4, EnemyKind.GOOMBA))
        enemies.add(Triple(47, 11, EnemyKind.KOOPA))
        placePipe(g, 49, 3)

        // Wafer terapung 2
        placePlatform(g, 8, 54, 56, TileType.HARD_BLOCK)
        coins.add(54 to 6); coins.add(55 to 5); coins.add(56 to 6)

        // Zon biskut karamel + kuasa kedua
        g[8][62] = TileType.HARD_BLOCK
        g[8][63] = TileType.QUESTION_POWER
        g[8][64] = TileType.HARD_BLOCK
        placeStairs(g, 67, 4, ascending = true)
        placeStairs(g, 72, 4, ascending = false)
        enemies.add(Triple(78, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(80, 11, EnemyKind.KOOPA))

        // Wafer terapung 3
        placePlatform(g, 9, 84, 86, TileType.HARD_BLOCK)
        for (c in 84..86) coins.add(c to 7)

        // Lorong paip pudina & pelantar tinggi
        placePipe(g, 91, 3)
        placePipe(g, 98, 4)
        enemies.add(Triple(95, 11, EnemyKind.GOOMBA))
        placePlatform(g, 6, 102, 110, TileType.BRICK)
        g[6][106] = TileType.QUESTION_COIN
        for (c in 103..109) coins.add(c to 4)
        enemies.add(Triple(105, 11, EnemyKind.KOOPA))
        enemies.add(Triple(111, 11, EnemyKind.KOOPA))

        // Wafer terapung 4
        placePlatform(g, 8, 116, 118, TileType.HARD_BLOCK)
        coins.add(116 to 6); coins.add(117 to 5); coins.add(118 to 6)

        // Dataran manik akhir
        placePlatform(g, 8, 125, 136, TileType.BRICK)
        g[8][130] = TileType.QUESTION_POWER
        for (c in 126..135) coins.add(c to 6)
        enemies.add(Triple(128, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        placePipe(g, 140, 3)

        placePlatform(g, 9, 146, 148, TileType.HARD_BLOCK)
        coins.add(146 to 7); coins.add(147 to 6); coins.add(148 to 7)

        placeStairs(g, 153, 7, ascending = true)
        val flagCol = 163
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 20,
            code = codeForIndex(20),
            title = "Kampung Gula-Gula",
            subtitle = "Lantai karamel licin & lompatan melayang di dunia pastel",
            theme = MarioLevelTheme.CANDY_VILLAGE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.84f,
                frictionScale = 0.40f,
                enemySpeedScale = 1.32f,
                badgeLabel = "Lantai Karamel"
            )
        )
    }

    // =========================================================================
    // WORLD 3-4: KAPAL HANTU LANUN (Bayu Gelora - Angin Lawan + Dek Basah)
    // =========================================================================
    private fun buildLevel22(): MarioLevelDef {
        val cols = 176
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Dek-dek kapal lanun di atas laut malam bergelora
        fillGround(g, 0, 22)
        fillGround(g, 28, 50)
        fillGround(g, 56, 80)
        fillGround(g, 86, 112)
        fillGround(g, 118, 144)
        fillGround(g, 150, cols - 1)

        // Haluan kapal permulaan
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        placePipe(g, 18, 2)

        // Papan titi antara kapal 1
        placePlatform(g, 9, 24, 26, TileType.HARD_BLOCK)
        coins.add(24 to 7); coins.add(25 to 6); coins.add(26 to 7)

        // Dek meriam 1
        placePlatform(g, 8, 32, 42, TileType.BRICK)
        g[8][37] = TileType.QUESTION_COIN
        for (c in 33..41) coins.add(c to 6)
        enemies.add(Triple(35, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(40, 7, EnemyKind.KOOPA))
        enemies.add(Triple(44, 11, EnemyKind.KOOPA))
        placePipe(g, 47, 3)

        // Papan titi antara kapal 2
        g[9][52] = TileType.HARD_BLOCK
        g[8][54] = TileType.HARD_BLOCK
        coins.add(52 to 7); coins.add(54 to 6)

        // Kabin kapten + kuasa kedua
        placePipe(g, 59, 3)
        g[8][64] = TileType.BRICK
        g[8][65] = TileType.QUESTION_POWER
        g[8][66] = TileType.BRICK
        placePlatform(g, 5, 68, 75, TileType.BRICK)
        for (c in 69..74) coins.add(c to 3)
        enemies.add(Triple(68, 11, EnemyKind.KOOPA))
        enemies.add(Triple(74, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(77, 11, EnemyKind.KOOPA))

        // Papan titi antara kapal 3
        placePlatform(g, 8, 82, 84, TileType.HARD_BLOCK)
        coins.add(82 to 6); coins.add(83 to 5); coins.add(84 to 6)

        // Tiang layar tengah
        placeStairs(g, 89, 4, ascending = true)
        placeStairs(g, 94, 4, ascending = false)
        enemies.add(Triple(100, 11, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.GOOMBA))
        placePipe(g, 108, 4)

        // Papan titi antara kapal 4
        g[9][114] = TileType.HARD_BLOCK
        g[8][116] = TileType.HARD_BLOCK
        coins.add(114 to 7); coins.add(116 to 6)

        // Buritan kapal hantu
        placePlatform(g, 7, 122, 134, TileType.BRICK)
        g[7][128] = TileType.QUESTION_COIN
        for (c in 123..133) if (c % 2 == 1) coins.add(c to 5)
        enemies.add(Triple(125, 11, EnemyKind.KOOPA))
        enemies.add(Triple(131, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(137, 11, EnemyKind.KOOPA))
        placePipe(g, 140, 3)

        // Jambatan terakhir ke pulau bendera
        placePlatform(g, 9, 146, 148, TileType.HARD_BLOCK)
        coins.add(146 to 7); coins.add(147 to 6); coins.add(148 to 7)

        placeStairs(g, 154, 7, ascending = true)
        val flagCol = 165
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 21,
            code = codeForIndex(21),
            title = "Kapal Hantu Lanun",
            subtitle = "Angin laut gelora, dek kayu basah & tanglung hantu hijau",
            theme = MarioLevelTheme.GHOST_SHIP,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = -4.5f,
                frictionScale = 0.48f,
                enemySpeedScale = 1.36f,
                badgeLabel = "Bayu Gelora"
            )
        )
    }

    // =========================================================================
    // WORLD 3-5: PUNCAK GUNUNG BERAPI (Bahang Letusan • 230s + Melodi Bos!)
    // =========================================================================
    private fun buildLevel23(): MarioLevelDef {
        val cols = 180
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 19)
        fillGround(g, 25, 44)
        fillGround(g, 51, 70)
        fillGround(g, 77, 96)
        fillGround(g, 103, 124)
        fillGround(g, 131, 152)
        fillGround(g, 158, cols - 1)

        // Kawah permulaan + kuasa awal
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        placePipe(g, 16, 2)

        // Sungai lahar 1
        g[9][21] = TileType.HARD_BLOCK
        g[8][23] = TileType.HARD_BLOCK
        coins.add(21 to 7); coins.add(23 to 6)

        // Rabung basalt 1
        placePlatform(g, 8, 28, 37, TileType.BRICK)
        g[8][33] = TileType.QUESTION_COIN
        enemies.add(Triple(30, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(35, 11, EnemyKind.KOOPA))
        enemies.add(Triple(39, 11, EnemyKind.KOOPA))
        placePipe(g, 41, 3)

        // Sungai lahar 2
        g[9][46] = TileType.HARD_BLOCK
        g[7][48] = TileType.HARD_BLOCK
        g[9][49] = TileType.HARD_BLOCK
        coins.add(46 to 7); coins.add(48 to 5)

        // Kawah tengah + kuasa kedua
        g[8][54] = TileType.HARD_BLOCK
        g[8][55] = TileType.QUESTION_POWER
        g[8][56] = TileType.HARD_BLOCK
        g[5][55] = TileType.QUESTION_COIN
        enemies.add(Triple(58, 11, EnemyKind.KOOPA))
        enemies.add(Triple(63, 11, EnemyKind.KOOPA))
        enemies.add(Triple(67, 11, EnemyKind.GOOMBA))

        // Sungai lahar 3
        g[9][72] = TileType.HARD_BLOCK
        g[8][74] = TileType.HARD_BLOCK
        g[9][75] = TileType.HARD_BLOCK
        coins.add(72 to 7); coins.add(74 to 6)

        // Tangga lereng gunung berapi
        placeStairs(g, 79, 4, ascending = true)
        placeStairs(g, 85, 4, ascending = false)
        enemies.add(Triple(91, 11, EnemyKind.KOOPA))
        enemies.add(Triple(94, 11, EnemyKind.KOOPA))

        // Sungai lahar 4
        g[9][98] = TileType.HARD_BLOCK
        g[7][100] = TileType.HARD_BLOCK
        g[8][101] = TileType.HARD_BLOCK
        coins.add(98 to 7); coins.add(100 to 5)

        // Kubu magma + kuasa ketiga
        placePipe(g, 106, 3)
        g[8][111] = TileType.HARD_BLOCK
        g[8][112] = TileType.QUESTION_POWER
        g[8][113] = TileType.HARD_BLOCK
        placePlatform(g, 6, 115, 121, TileType.BRICK)
        for (c in 115..121) coins.add(c to 4)
        enemies.add(Triple(115, 11, EnemyKind.KOOPA))
        enemies.add(Triple(120, 11, EnemyKind.GOOMBA))

        // Sungai lahar 5
        g[9][126] = TileType.HARD_BLOCK
        g[8][128] = TileType.HARD_BLOCK
        g[9][129] = TileType.HARD_BLOCK
        coins.add(126 to 7); coins.add(128 to 6)

        // Puncak kawah akhir
        placePipe(g, 134, 3)
        enemies.add(Triple(139, 11, EnemyKind.KOOPA))
        enemies.add(Triple(143, 11, EnemyKind.KOOPA))
        enemies.add(Triple(147, 11, EnemyKind.GOOMBA))
        placePipe(g, 149, 4)

        // Sungai lahar terakhir
        g[9][154] = TileType.HARD_BLOCK
        g[8][156] = TileType.HARD_BLOCK
        coins.add(154 to 7); coins.add(156 to 6)

        placeStairs(g, 161, 7, ascending = true)
        val flagCol = 171
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 22,
            code = codeForIndex(22),
            title = "Puncak Gunung Berapi",
            subtitle = "Bahang letusan, 6 sungai lahar, hujan abu panas & masa 230s!",
            theme = MarioLevelTheme.VOLCANO_PEAK,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.45f,
                timeLimitSeconds = 230f,
                badgeLabel = "Bahang Letusan • 230s"
            )
        )
    }

    // =========================================================================
    // WORLD 3-6: GUA BERLIAN AIS (Ais Cermin - Lantai Paling Licin 0.20x!)
    // =========================================================================
    private fun buildLevel24(): MarioLevelDef {
        val cols = 174
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Siling gua ais bersinar
        for (c in 6..146) {
            g[0][c] = TileType.HARD_BLOCK
            if (c % 5 == 0) g[1][c] = TileType.BRICK
        }

        fillGround(g, 0, 26)
        fillGround(g, 30, 56)
        fillGround(g, 60, 86)
        fillGround(g, 90, 118)
        fillGround(g, 122, 148)
        fillGround(g, 152, cols - 1)

        // Pintu gua ais
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.BRICK
        g[8][10] = TileType.QUESTION_COIN
        enemies.add(Triple(15, 11, EnemyKind.KOOPA))
        placePipe(g, 20, 2)
        enemies.add(Triple(24, 11, EnemyKind.GOOMBA))

        // Jurang ais 1 (3 petak selamat untuk brek ais cermin)
        coins.add(27 to 8); coins.add(28 to 7); coins.add(29 to 8)

        // Dewan kristal berlian 1
        placePlatform(g, 8, 34, 44, TileType.BRICK)
        g[8][39] = TileType.QUESTION_COIN
        for (c in 35..43) coins.add(c to 6)
        enemies.add(Triple(37, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(42, 7, EnemyKind.KOOPA))
        placeStairs(g, 47, 3, ascending = true)
        placeStairs(g, 51, 3, ascending = false)

        // Jurang ais 2
        g[9][58] = TileType.HARD_BLOCK
        coins.add(58 to 7)

        // Terowong berlian + kuasa kedua
        placePipe(g, 63, 3)
        g[8][68] = TileType.BRICK
        g[8][69] = TileType.QUESTION_POWER
        g[8][70] = TileType.BRICK
        g[5][69] = TileType.QUESTION_COIN
        enemies.add(Triple(73, 11, EnemyKind.KOOPA))
        enemies.add(Triple(78, 11, EnemyKind.GOOMBA))
        placePipe(g, 82, 3)

        // Jurang ais 3
        g[9][88] = TileType.HARD_BLOCK
        coins.add(88 to 7)

        // Laluan ais berkembar
        placePlatform(g, 9, 94, 102, TileType.HARD_BLOCK)
        enemies.add(Triple(98, 8, EnemyKind.KOOPA))
        placePlatform(g, 6, 103, 110, TileType.BRICK)
        for (c in 104..109) coins.add(c to 4)
        enemies.add(Triple(105, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(111, 11, EnemyKind.KOOPA))
        placePipe(g, 114, 2)

        // Jurang ais 4
        coins.add(119 to 8); coins.add(120 to 7); coins.add(121 to 8)

        // Dewan cermin ais terakhir
        placePlatform(g, 8, 126, 138, TileType.BRICK)
        for (c in 127..137) if (c % 2 == 1) coins.add(c to 6)
        enemies.add(Triple(130, 11, EnemyKind.KOOPA))
        enemies.add(Triple(136, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(142, 11, EnemyKind.KOOPA))
        placePipe(g, 145, 3)

        g[9][150] = TileType.HARD_BLOCK
        coins.add(150 to 7)

        placeStairs(g, 155, 7, ascending = true)
        val flagCol = 165
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 23,
            code = codeForIndex(23),
            title = "Gua Berlian Ais",
            subtitle = "Ais cermin paling licin 0.20x dengan rondaan musuh pantas!",
            theme = MarioLevelTheme.DIAMOND_ICE_CAVE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.20f,
                enemySpeedScale = 1.42f,
                badgeLabel = "Ais Cermin"
            )
        )
    }

    // =========================================================================
    // WORLD 3-7: ZON SIFAR MASA (Tarikan Dimensi - Graviti 0.68x + Angin +4.2)
    // =========================================================================
    private fun buildLevel25(): MarioLevelDef {
        val cols = 178
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 42, 60)
        fillGround(g, 84, 102)
        fillGround(g, 126, 144)
        fillGround(g, 158, cols - 1)

        // Portal masa permulaan
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        placePipe(g, 17, 2)

        // Serpihan jam terapung 1 (lompatan jauh dengan graviti rendah + angin dorong)
        placePlatform(g, 9, 23, 27, TileType.HARD_BLOCK)
        for (c in 24..26) coins.add(c to 7)
        placePlatform(g, 6, 30, 35, TileType.BRICK)
        g[6][32] = TileType.QUESTION_COIN
        enemies.add(Triple(33, 5, EnemyKind.KOOPA))
        placePlatform(g, 9, 37, 40, TileType.HARD_BLOCK)
        for (c in 38..39) coins.add(c to 7)

        // Pulau dimensi 1
        placePipe(g, 45, 3)
        g[8][50] = TileType.QUESTION_POWER
        g[8][52] = TileType.QUESTION_COIN
        enemies.add(Triple(53, 11, EnemyKind.KOOPA))
        enemies.add(Triple(57, 11, EnemyKind.GOOMBA))

        // Serpihan jam terapung 2 (laluan dua aras)
        placePlatform(g, 10, 63, 67, TileType.HARD_BLOCK)
        placePlatform(g, 5, 67, 73, TileType.BRICK)
        for (c in 68..72) coins.add(c to 3)
        placePlatform(g, 8, 72, 76, TileType.HARD_BLOCK)
        enemies.add(Triple(74, 7, EnemyKind.GOOMBA))
        placePlatform(g, 6, 78, 82, TileType.HARD_BLOCK)
        for (c in 79..81) coins.add(c to 4)

        // Pulau dimensi 2
        placeStairs(g, 87, 4, ascending = true)
        placeStairs(g, 92, 4, ascending = false)
        enemies.add(Triple(98, 11, EnemyKind.KOOPA))
        enemies.add(Triple(100, 11, EnemyKind.GOOMBA))

        // Serpihan jam terapung 3
        placePlatform(g, 9, 105, 109, TileType.HARD_BLOCK)
        coins.add(106 to 7); coins.add(108 to 7)
        placePlatform(g, 6, 112, 118, TileType.BRICK)
        g[6][115] = TileType.QUESTION_POWER
        enemies.add(Triple(115, 5, EnemyKind.KOOPA))
        for (c in 113..117) coins.add(c to 4)
        placePlatform(g, 9, 120, 124, TileType.HARD_BLOCK)
        for (c in 121..123) coins.add(c to 7)

        // Pulau dimensi 3
        placePipe(g, 129, 3)
        g[8][135] = TileType.QUESTION_COIN
        enemies.add(Triple(136, 11, EnemyKind.KOOPA))
        enemies.add(Triple(140, 11, EnemyKind.GOOMBA))

        // Jambatan portal akhir
        placePlatform(g, 8, 147, 150, TileType.HARD_BLOCK)
        coins.add(148 to 6); coins.add(149 to 6)
        placePlatform(g, 7, 153, 156, TileType.HARD_BLOCK)
        coins.add(154 to 5); coins.add(155 to 5)

        placeStairs(g, 161, 7, ascending = true)
        val flagCol = 170
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 24,
            code = codeForIndex(24),
            title = "Zon Sifar Masa",
            subtitle = "Graviti melayang 0.68x + tolakan portal masa & jam gergasi",
            theme = MarioLevelTheme.TIME_ZERO_ZONE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.68f,
                windAccel = 4.2f,
                enemySpeedScale = 1.40f,
                badgeLabel = "Tarikan Dimensi"
            )
        )
    }

    // =========================================================================
    // WORLD 3-8: JAMBATAN LANGIT EMAS (Ujian Kayangan + Melodi Bos!)
    // =========================================================================
    private fun buildLevel26(): MarioLevelDef {
        val cols = 182
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 18)
        fillGround(g, 42, 58)
        fillGround(g, 84, 100)
        fillGround(g, 126, 142)
        fillGround(g, 162, cols - 1)

        // Gerbang kayangan emas
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        placePipe(g, 15, 2)

        // Pelantar kayangan tinggi 1
        placePlatform(g, 10, 21, 25, TileType.HARD_BLOCK)
        for (c in 22..24) coins.add(c to 8)
        placePlatform(g, 7, 28, 34, TileType.BRICK)
        g[7][31] = TileType.QUESTION_COIN
        enemies.add(Triple(31, 6, EnemyKind.KOOPA))
        placePlatform(g, 9, 36, 40, TileType.HARD_BLOCK)
        for (c in 37..39) coins.add(c to 7)

        // Kota awan tengah 1
        placePipe(g, 45, 3)
        g[8][50] = TileType.QUESTION_POWER
        g[8][52] = TileType.QUESTION_COIN
        enemies.add(Triple(51, 11, EnemyKind.KOOPA))
        enemies.add(Triple(55, 11, EnemyKind.GOOMBA))

        // Pelantar kayangan tinggi 2
        placePlatform(g, 9, 61, 65, TileType.HARD_BLOCK)
        coins.add(62 to 7); coins.add(64 to 7)
        placePlatform(g, 6, 68, 74, TileType.BRICK)
        g[6][71] = TileType.QUESTION_COIN
        enemies.add(Triple(71, 5, EnemyKind.KOOPA))
        for (c in 69..73) coins.add(c to 4)
        placePlatform(g, 8, 77, 81, TileType.HARD_BLOCK)
        for (c in 78..80) coins.add(c to 6)

        // Kota awan tengah 2
        placeStairs(g, 86, 4, ascending = true)
        placeStairs(g, 91, 4, ascending = false)
        enemies.add(Triple(96, 11, EnemyKind.KOOPA))
        enemies.add(Triple(98, 11, EnemyKind.KOOPA))

        // Pelantar kayangan tinggi 3
        placePlatform(g, 10, 103, 107, TileType.HARD_BLOCK)
        placePlatform(g, 7, 110, 116, TileType.BRICK)
        g[7][113] = TileType.QUESTION_POWER
        enemies.add(Triple(113, 6, EnemyKind.KOOPA))
        for (c in 111..115) coins.add(c to 5)
        placePlatform(g, 9, 119, 123, TileType.HARD_BLOCK)
        for (c in 120..122) coins.add(c to 7)

        // Kota awan tengah 3
        placePipe(g, 129, 3)
        enemies.add(Triple(134, 11, EnemyKind.KOOPA))
        enemies.add(Triple(138, 11, EnemyKind.GOOMBA))

        // Jambatan emas terakhir merentas awan senja
        placePlatform(g, 9, 145, 149, TileType.HARD_BLOCK)
        for (c in 146..148) coins.add(c to 7)
        placePlatform(g, 7, 152, 155, TileType.HARD_BLOCK)
        coins.add(153 to 5); coins.add(154 to 5)
        placePlatform(g, 9, 157, 160, TileType.HARD_BLOCK)
        coins.add(158 to 7); coins.add(159 to 7)

        placeStairs(g, 165, 7, ascending = true)
        val flagCol = 174
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 25,
            code = codeForIndex(25),
            title = "Jambatan Langit Emas",
            subtitle = "Ujian kayangan atas lautan awan senja dengan angin lawan!",
            theme = MarioLevelTheme.GOLDEN_SKY_BRIDGE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.76f,
                windAccel = -4.2f,
                enemySpeedScale = 1.48f,
                badgeLabel = "Ujian Kayangan"
            )
        )
    }

    // =========================================================================
    // WORLD 3-9: TAKHTA MAHARAJA BAYANG (Penamat World 3 • 190s + Melodi Bos!)
    // =========================================================================
    private fun buildLevel27(): MarioLevelDef {
        val cols = 198
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Siling istana bayang berselang
        for (c in 10..54) g[0][c] = TileType.HARD_BLOCK
        for (c in 76..124) g[0][c] = TileType.HARD_BLOCK
        for (c in 144..172) g[0][c] = TileType.HARD_BLOCK

        // 8 pulau istana atas jurang api bayang
        fillGround(g, 0, 17)
        fillGround(g, 24, 41)
        fillGround(g, 49, 67)
        fillGround(g, 75, 93)
        fillGround(g, 101, 119)
        fillGround(g, 127, 145)
        fillGround(g, 153, 170)
        fillGround(g, 178, cols - 1)

        // Gerbang istana bayang + kuasa awal
        g[8][6] = TileType.HARD_BLOCK
        g[8][7] = TileType.QUESTION_POWER
        g[8][8] = TileType.HARD_BLOCK
        enemies.add(Triple(12, 11, EnemyKind.KOOPA))
        placePipe(g, 15, 2)

        // Jurang bayang 1
        g[9][19] = TileType.HARD_BLOCK
        g[7][21] = TileType.HARD_BLOCK
        g[8][22] = TileType.HARD_BLOCK
        coins.add(19 to 7); coins.add(21 to 5)

        // Sektor pengawal bayang 1
        placePlatform(g, 8, 27, 35, TileType.BRICK)
        g[8][31] = TileType.QUESTION_COIN
        enemies.add(Triple(28, 11, EnemyKind.KOOPA))
        enemies.add(Triple(33, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(37, 11, EnemyKind.KOOPA))
        placePipe(g, 39, 3)

        // Jurang bayang 2
        g[9][43] = TileType.HARD_BLOCK
        g[7][45] = TileType.HARD_BLOCK
        g[9][47] = TileType.HARD_BLOCK
        coins.add(43 to 7); coins.add(45 to 5); coins.add(47 to 7)

        // Sektor pengawal bayang 2 + kuasa kedua
        g[8][52] = TileType.HARD_BLOCK
        g[8][53] = TileType.QUESTION_POWER
        g[8][54] = TileType.HARD_BLOCK
        g[5][53] = TileType.QUESTION_COIN
        enemies.add(Triple(56, 11, EnemyKind.KOOPA))
        enemies.add(Triple(60, 11, EnemyKind.KOOPA))
        enemies.add(Triple(64, 11, EnemyKind.GOOMBA))

        // Jurang bayang 3
        g[9][69] = TileType.HARD_BLOCK
        g[7][71] = TileType.HARD_BLOCK
        g[8][73] = TileType.HARD_BLOCK
        coins.add(69 to 7); coins.add(71 to 5); coins.add(73 to 6)

        // Tangga gerhana merah
        placeStairs(g, 77, 4, ascending = true)
        placeStairs(g, 83, 4, ascending = false)
        enemies.add(Triple(88, 11, EnemyKind.KOOPA))
        enemies.add(Triple(91, 11, EnemyKind.KOOPA))

        // Jurang bayang 4
        g[9][95] = TileType.HARD_BLOCK
        g[7][97] = TileType.HARD_BLOCK
        g[8][99] = TileType.HARD_BLOCK
        coins.add(95 to 7); coins.add(97 to 5); coins.add(99 to 6)

        // Dewan kuasa api terakhir
        placePipe(g, 103, 3)
        g[8][108] = TileType.HARD_BLOCK
        g[8][109] = TileType.QUESTION_POWER
        g[8][110] = TileType.HARD_BLOCK
        placePlatform(g, 6, 112, 117, TileType.BRICK)
        for (c in 112..117) coins.add(c to 4)
        enemies.add(Triple(112, 11, EnemyKind.KOOPA))
        enemies.add(Triple(116, 11, EnemyKind.GOOMBA))

        // Jurang bayang 5
        g[9][121] = TileType.HARD_BLOCK
        g[8][123] = TileType.HARD_BLOCK
        g[9][125] = TileType.HARD_BLOCK
        coins.add(121 to 7); coins.add(123 to 6); coins.add(125 to 7)

        // Benteng elit bayang
        placePipe(g, 129, 3)
        enemies.add(Triple(134, 11, EnemyKind.KOOPA))
        enemies.add(Triple(137, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(140, 11, EnemyKind.KOOPA))
        placePipe(g, 142, 4)

        // Jurang bayang 6
        g[9][147] = TileType.HARD_BLOCK
        g[7][149] = TileType.HARD_BLOCK
        g[8][151] = TileType.HARD_BLOCK
        coins.add(147 to 7); coins.add(149 to 5); coins.add(151 to 6)

        // Balai takhta Maharaja Bayang
        placePlatform(g, 8, 155, 166, TileType.BRICK)
        for (c in 156..165) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(157, 11, EnemyKind.KOOPA))
        enemies.add(Triple(161, 11, EnemyKind.KOOPA))
        enemies.add(Triple(165, 11, EnemyKind.KOOPA))
        enemies.add(Triple(168, 11, EnemyKind.GOOMBA))

        // Jurang terakhir ke tiang bendera kemenangan World 3
        g[9][172] = TileType.HARD_BLOCK
        g[7][174] = TileType.HARD_BLOCK
        g[8][176] = TileType.HARD_BLOCK
        coins.add(172 to 7); coins.add(174 to 5); coins.add(176 to 6)

        placeStairs(g, 180, 7, ascending = true)
        val flagCol = 190
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 26,
            code = codeForIndex(26),
            title = "Takhta Maharaja Bayang",
            subtitle = "Penamat World 3: 7 jurang bayang, musuh kilat & masa 190s!",
            theme = MarioLevelTheme.SHADOW_THRONE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.50f,
                enemySpeedScale = 1.68f,
                timeLimitSeconds = 190f,
                badgeLabel = "Penamat W3 • 190s"
            )
        )
    }

}
