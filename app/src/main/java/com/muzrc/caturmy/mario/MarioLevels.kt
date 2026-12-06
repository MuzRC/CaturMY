package com.muzrc.caturmy.mario

object MarioLevels {

    const val ROWS = 14 // Row 0..13 (Row 12 & 13 = lantai utama)
    const val LEVELS_PER_WORLD = 9
    const val TOTAL_LEVELS = 45

    fun codeForIndex(index: Int): String {
        val safe = index.coerceAtLeast(0)
        val world = (safe / LEVELS_PER_WORLD) + 1
        val stage = (safe % LEVELS_PER_WORLD) + 1
        return "$world-$stage"
    }

    val allLevels: List<MarioLevelDef> by lazy {
        listOf(
            buildLevel1(),   // 1-1 Padang Hijau
            buildLevel2(),   // 1-2 Gua Bawah Tanah
            buildLevel3(),   // 1-3 Kubu Lava
            buildLevel4(),   // 1-4 Jambatan Awan
            buildLevel5(),   // 1-5 Gurun Piramid
            buildLevel6(),   // 1-6 Dunia Salji
            buildLevel7(),   // 1-7 Gua Kristal Gelap
            buildLevel8(),   // 1-8 Hutan Rimba Malam
            buildLevel9(),   // 1-9 Istana Lava Akhir (Penamat World 1)
            buildLevel10(),  // 2-1 Dasar Lautan Dalam
            buildLevel11(),  // 2-2 Stesen Angkasa
            buildLevel12(),  // 2-3 Kubu Naga Gelap
            buildLevel13(),  // 2-4 Bandar Neon Siber
            buildLevel14(),  // 2-5 Kilang Gear Tembaga
            buildLevel15(),  // 2-6 Paya Asid Berkabut
            buildLevel16(),  // 2-7 Menara Ribut Petir
            buildLevel17(),  // 2-8 Taman Sakura Senja
            buildLevel18(),  // 2-9 Teras Galaksi Akhir (Penamat World 2)
            buildLevel19(),  // 3-1 Lembah Buluh Berkabus
            buildLevel20(),  // 3-2 Kuil Emas Purba
            buildLevel21(),  // 3-3 Kampung Gula-Gula
            buildLevel22(),  // 3-4 Kapal Hantu Lanun
            buildLevel23(),  // 3-5 Puncak Gunung Berapi
            buildLevel24(),  // 3-6 Gua Berlian Ais
            buildLevel25(),  // 3-7 Zon Sifar Masa
            buildLevel26(),  // 3-8 Jambatan Langit Emas
            buildLevel27(),  // 3-9 Takhta Maharaja Bayang (Penamat World 3)
            buildLevel28(),  // 4-1 Taman Cendawan Bercahaya (Medium)
            buildLevel29(),  // 4-2 Lembah Fosil Dino (Medium)
            buildLevel30(),  // 4-3 Jejambat Kereta Api Awan (Medium)
            buildLevel31(),  // 4-4 Runtuhan Atlantis Purba (Medium)
            buildLevel32(),  // 4-5 Makmal Elektrik Tesla (Medium)
            buildLevel33(),  // 4-6 Dunia Kertas Origami (Medium)
            buildLevel34(),  // 4-7 Perpustakaan Sihir Terapung (Medium)
            buildLevel35(),  // 4-8 Armada Kapal Udara (Medium)
            buildLevel36(),  // 4-9 Kubu Omega Dimensi (Penamat World 4 • Medium)
            buildLevel37(),  // 5-1 Bumbung Kampung Shinobi (Medium-Pro)
            buildLevel38(),  // 5-2 Terowong Lombong Rel (Medium-Pro)
            buildLevel39(),  // 5-3 Taman Sarkas Tengah Malam (Medium-Pro)
            buildLevel40(),  // 5-4 Kota Magnetik Terbalik (Medium-Pro)
            buildLevel41(),  // 5-5 Banjaran Aurora Kutub (Medium-Pro)
            buildLevel42(),  // 5-6 Bandar Blok Mainan (Medium-Pro)
            buildLevel43(),  // 5-7 Gurun Jam Pasir Ribut (Medium-Pro)
            buildLevel44(),  // 5-8 Reaktor Teras Matahari (Medium-Pro)
            buildLevel45()   // 5-9 Istana Maharaja Kosmos (Penamat World 5 • Medium-Pro)
        )
    }

    fun getLevel(index: Int): MarioLevelDef {
        return allLevels[index.coerceIn(0, allLevels.lastIndex)]
    }

    private fun createEmptyGrid(cols: Int): Array<Array<TileType>> {
        return Array(ROWS) { Array(cols) { TileType.EMPTY } }
    }

    private fun fillGround(grid: Array<Array<TileType>>, fromCol: Int, toCol: Int) {
        val maxC = grid[0].size - 1
        for (c in fromCol.coerceAtLeast(0)..toCol.coerceAtMost(maxC)) {
            grid[ROWS - 2][c] = TileType.GROUND
            grid[ROWS - 1][c] = TileType.GROUND
        }
    }

    private fun placePipe(grid: Array<Array<TileType>>, col: Int, heightTiles: Int) {
        val topRow = (ROWS - 2 - heightTiles).coerceAtLeast(2)
        if (col + 1 >= grid[0].size) return
        grid[topRow][col] = TileType.PIPE_TL
        grid[topRow][col + 1] = TileType.PIPE_TR
        for (r in (topRow + 1) until (ROWS - 2)) {
            grid[r][col] = TileType.PIPE_BL
            grid[r][col + 1] = TileType.PIPE_BR
        }
    }

    private fun placeStairs(grid: Array<Array<TileType>>, startCol: Int, steps: Int, ascending: Boolean) {
        for (i in 0 until steps) {
            val h = if (ascending) i + 1 else steps - i
            val c = startCol + i
            if (c !in 0 until grid[0].size) continue
            for (k in 1..h) {
                val r = ROWS - 2 - k
                if (r >= 0) grid[r][c] = TileType.HARD_BLOCK
            }
        }
    }

    private fun placePlatform(
        grid: Array<Array<TileType>>,
        row: Int,
        fromCol: Int,
        toCol: Int,
        tile: TileType = TileType.HARD_BLOCK
    ) {
        if (row !in 0 until ROWS) return
        val maxC = grid[0].size - 1
        for (c in fromCol.coerceAtLeast(0)..toCol.coerceAtMost(maxC)) {
            grid[row][c] = tile
        }
    }

    // =========================================================================
    // WORLD 1-1: PADANG HIJAU
    // =========================================================================
    private fun buildLevel1(): MarioLevelDef {
        val cols = 135
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 46)
        fillGround(g, 50, 74)
        fillGround(g, 78, 102)
        fillGround(g, 106, cols - 1)

        g[8][10] = TileType.QUESTION_COIN
        g[8][14] = TileType.BRICK
        g[8][15] = TileType.QUESTION_POWER
        g[8][16] = TileType.BRICK
        g[8][17] = TileType.QUESTION_COIN
        g[8][18] = TileType.BRICK
        g[4][16] = TileType.QUESTION_COIN

        enemies.add(Triple(16, 11, EnemyKind.GOOMBA))

        placePipe(g, 24, 2)
        placePipe(g, 33, 3)
        enemies.add(Triple(29, 11, EnemyKind.GOOMBA))
        placePipe(g, 41, 4)
        enemies.add(Triple(38, 11, EnemyKind.KOOPA))

        coins.add(47 to 8); coins.add(48 to 7); coins.add(49 to 8)

        g[8][54] = TileType.BRICK
        g[8][55] = TileType.QUESTION_POWER
        g[8][56] = TileType.BRICK
        for (c in 58..64) g[5][c] = TileType.BRICK
        for (c in 59..63) coins.add(c to 4)

        enemies.add(Triple(57, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(61, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(68, 11, EnemyKind.KOOPA))

        g[8][67] = TileType.QUESTION_COIN
        g[8][69] = TileType.QUESTION_COIN
        g[8][71] = TileType.QUESTION_COIN
        g[5][69] = TileType.QUESTION_COIN

        coins.add(75 to 8); coins.add(76 to 7); coins.add(77 to 8)

        placeStairs(g, 81, 4, ascending = true)
        placeStairs(g, 87, 4, ascending = false)
        enemies.add(Triple(94, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(97, 11, EnemyKind.KOOPA))
        placePipe(g, 99, 2)

        g[8][108] = TileType.BRICK
        g[8][109] = TileType.QUESTION_COIN
        g[8][110] = TileType.BRICK
        placeStairs(g, 113, 7, ascending = true)
        val flagCol = 124
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 0,
            code = codeForIndex(0),
            title = "Padang Hijau",
            subtitle = "Larian klasik, paip hijau & cendawan kuasa",
            theme = MarioLevelTheme.OVERWORLD,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(badgeLabel = "Fizik Klasik")
        )
    }

    // =========================================================================
    // WORLD 1-2: GUA BAWAH TANAH
    // =========================================================================
    private fun buildLevel2(): MarioLevelDef {
        val cols = 140
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        for (c in 5..116) {
            g[0][c] = TileType.BRICK
            g[1][c] = TileType.BRICK
        }

        fillGround(g, 0, 38)
        fillGround(g, 42, 68)
        fillGround(g, 72, 95)
        fillGround(g, 99, cols - 1)

        g[8][9] = TileType.QUESTION_POWER
        g[8][10] = TileType.QUESTION_COIN
        g[8][11] = TileType.QUESTION_COIN
        g[8][12] = TileType.QUESTION_COIN
        enemies.add(Triple(15, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(18, 11, EnemyKind.KOOPA))

        placeStairs(g, 21, 3, ascending = true)
        for (c in 26..32) {
            g[7][c] = TileType.BRICK
            coins.add(c to 6)
        }
        enemies.add(Triple(30, 11, EnemyKind.GOOMBA))
        placePipe(g, 35, 3)

        g[8][40] = TileType.BRICK
        coins.add(40 to 6)

        for (c in 45..53) g[8][c] = TileType.BRICK
        for (c in 46..52) coins.add(c to 7)
        g[5][49] = TileType.QUESTION_POWER
        enemies.add(Triple(48, 11, EnemyKind.KOOPA))
        enemies.add(Triple(55, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(59, 11, EnemyKind.GOOMBA))

        placePipe(g, 62, 2)
        placePipe(g, 66, 3)

        g[9][70] = TileType.HARD_BLOCK
        coins.add(70 to 7)

        for (c in 76..84) g[8][c] = TileType.BRICK
        g[8][80] = TileType.QUESTION_COIN
        enemies.add(Triple(79, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(83, 11, EnemyKind.KOOPA))
        enemies.add(Triple(89, 11, EnemyKind.GOOMBA))
        placePipe(g, 92, 4)

        coins.add(96 to 8); coins.add(97 to 7); coins.add(98 to 8)
        for (c in 103..108) {
            g[8][c] = TileType.BRICK
            coins.add(c to 7)
        }
        placeStairs(g, 118, 7, ascending = true)
        val flagCol = 129
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 1,
            code = codeForIndex(1),
            title = "Gua Bawah Tanah",
            subtitle = "Terowong gelap, syiling melimpah & Koopa",
            theme = MarioLevelTheme.UNDERGROUND,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(badgeLabel = "Fizik Klasik")
        )
    }

    // =========================================================================
    // WORLD 1-3: KUBU LAVA
    // =========================================================================
    private fun buildLevel3(): MarioLevelDef {
        val cols = 145
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 22)
        fillGround(g, 27, 46)
        fillGround(g, 52, 70)
        fillGround(g, 76, 94)
        fillGround(g, 100, 116)
        fillGround(g, 120, cols - 1)

        g[8][9] = TileType.HARD_BLOCK
        g[8][10] = TileType.QUESTION_POWER
        g[8][11] = TileType.HARD_BLOCK
        enemies.add(Triple(15, 11, EnemyKind.KOOPA))
        placePipe(g, 19, 2)

        g[9][24] = TileType.HARD_BLOCK
        g[9][25] = TileType.HARD_BLOCK
        coins.add(24 to 7); coins.add(25 to 7)

        for (c in 31..39) g[8][c] = TileType.BRICK
        g[8][35] = TileType.QUESTION_COIN
        enemies.add(Triple(33, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(37, 11, EnemyKind.KOOPA))
        enemies.add(Triple(42, 11, EnemyKind.GOOMBA))
        g[5][35] = TileType.QUESTION_COIN

        g[9][48] = TileType.HARD_BLOCK
        g[7][50] = TileType.HARD_BLOCK
        coins.add(48 to 7); coins.add(50 to 5)

        placePipe(g, 55, 3)
        g[8][60] = TileType.QUESTION_POWER
        g[8][62] = TileType.QUESTION_COIN
        enemies.add(Triple(63, 11, EnemyKind.KOOPA))
        enemies.add(Triple(67, 11, EnemyKind.GOOMBA))

        g[8][72] = TileType.HARD_BLOCK
        g[8][74] = TileType.HARD_BLOCK
        coins.add(72 to 6); coins.add(73 to 5); coins.add(74 to 6)

        placeStairs(g, 78, 4, ascending = true)
        placeStairs(g, 84, 4, ascending = false)
        enemies.add(Triple(90, 11, EnemyKind.KOOPA))
        enemies.add(Triple(92, 11, EnemyKind.GOOMBA))

        g[9][96] = TileType.HARD_BLOCK
        g[8][98] = TileType.HARD_BLOCK
        coins.add(96 to 7); coins.add(98 to 6)

        for (c in 104..111) {
            g[7][c] = TileType.BRICK
            coins.add(c to 6)
        }
        enemies.add(Triple(107, 11, EnemyKind.KOOPA))
        enemies.add(Triple(112, 11, EnemyKind.GOOMBA))

        g[9][118] = TileType.HARD_BLOCK
        coins.add(118 to 7)

        placeStairs(g, 123, 7, ascending = true)
        val flagCol = 134
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 2,
            code = codeForIndex(2),
            title = "Kubu Lava",
            subtitle = "Jambatan lava berapi, Koopa & cabaran batu",
            theme = MarioLevelTheme.LAVA_CASTLE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(badgeLabel = "Fizik Klasik")
        )
    }

    // =========================================================================
    // WORLD 1-4: JAMBATAN AWAN (Graviti Ringan)
    // =========================================================================
    private fun buildLevel4(): MarioLevelDef {
        val cols = 150
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 18)
        fillGround(g, 52, 66)
        fillGround(g, 98, 110)
        fillGround(g, 128, cols - 1)

        g[8][8] = TileType.BRICK
        g[8][9] = TileType.QUESTION_POWER
        g[8][10] = TileType.BRICK
        enemies.add(Triple(14, 11, EnemyKind.GOOMBA))

        placePlatform(g, 10, 21, 25, TileType.HARD_BLOCK)
        for (c in 22..24) coins.add(c to 8)

        placePlatform(g, 8, 28, 34, TileType.BRICK)
        g[8][31] = TileType.QUESTION_COIN
        enemies.add(Triple(32, 7, EnemyKind.KOOPA))
        for (c in 29..33) coins.add(c to 6)

        placePlatform(g, 6, 37, 42, TileType.HARD_BLOCK)
        for (c in 38..41) coins.add(c to 4)
        enemies.add(Triple(40, 5, EnemyKind.GOOMBA))

        placePlatform(g, 9, 45, 49, TileType.HARD_BLOCK)
        coins.add(46 to 7); coins.add(47 to 6); coins.add(48 to 7)

        placePipe(g, 55, 2)
        g[8][59] = TileType.QUESTION_POWER
        g[8][60] = TileType.QUESTION_COIN
        enemies.add(Triple(61, 11, EnemyKind.KOOPA))
        enemies.add(Triple(64, 11, EnemyKind.GOOMBA))

        placePlatform(g, 10, 69, 74, TileType.HARD_BLOCK)
        enemies.add(Triple(72, 9, EnemyKind.GOOMBA))

        placePlatform(g, 6, 73, 79, TileType.BRICK)
        for (c in 74..78) coins.add(c to 4)

        placePlatform(g, 9, 78, 84, TileType.HARD_BLOCK)
        enemies.add(Triple(81, 8, EnemyKind.KOOPA))

        placePlatform(g, 7, 87, 94, TileType.BRICK)
        g[7][90] = TileType.QUESTION_COIN
        g[7][91] = TileType.QUESTION_COIN
        enemies.add(Triple(92, 6, EnemyKind.GOOMBA))
        for (c in 88..93) coins.add(c to 5)

        placePipe(g, 101, 3)
        enemies.add(Triple(106, 11, EnemyKind.KOOPA))
        g[8][106] = TileType.QUESTION_COIN

        placePlatform(g, 10, 113, 116, TileType.HARD_BLOCK)
        coins.add(114 to 8); coins.add(115 to 8)
        placePlatform(g, 8, 119, 122, TileType.HARD_BLOCK)
        coins.add(120 to 6); coins.add(121 to 6)
        placePlatform(g, 10, 124, 126, TileType.HARD_BLOCK)

        placeStairs(g, 131, 6, ascending = true)
        val flagCol = 140
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 3,
            code = codeForIndex(3),
            title = "Jambatan Awan",
            subtitle = "Pelantar langit tinggi dengan lompatan graviti ringan",
            theme = MarioLevelTheme.SKY_CLOUD,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.78f,
                enemySpeedScale = 1.05f,
                badgeLabel = "Graviti Ringan"
            )
        )
    }

    // =========================================================================
    // WORLD 1-5: GURUN PIRAMID (Angin Gurun)
    // =========================================================================
    private fun buildLevel5(): MarioLevelDef {
        val cols = 155
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 34)
        fillGround(g, 38, 66)
        fillGround(g, 70, 96)
        fillGround(g, 100, 126)
        fillGround(g, 130, cols - 1)

        g[8][8] = TileType.QUESTION_COIN
        g[8][10] = TileType.BRICK
        g[8][11] = TileType.QUESTION_POWER
        g[8][12] = TileType.BRICK
        enemies.add(Triple(15, 11, EnemyKind.GOOMBA))

        placeStairs(g, 18, 4, ascending = true)
        placeStairs(g, 22, 4, ascending = false)
        coins.add(21 to 6); coins.add(22 to 6)
        enemies.add(Triple(28, 11, EnemyKind.KOOPA))
        placePipe(g, 31, 3)

        coins.add(35 to 8); coins.add(36 to 7); coins.add(37 to 8)

        for (c in 42..50) g[8][c] = TileType.BRICK
        g[8][46] = TileType.QUESTION_COIN
        for (c in 43..49) coins.add(c to 6)
        enemies.add(Triple(45, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(49, 11, EnemyKind.KOOPA))
        enemies.add(Triple(54, 11, EnemyKind.GOOMBA))

        placePipe(g, 56, 4)
        g[7][61] = TileType.QUESTION_POWER
        enemies.add(Triple(62, 11, EnemyKind.KOOPA))

        g[9][68] = TileType.HARD_BLOCK
        coins.add(68 to 7)

        placeStairs(g, 73, 5, ascending = true)
        placePlatform(g, 7, 78, 82, TileType.HARD_BLOCK)
        for (c in 78..82) coins.add(c to 5)
        enemies.add(Triple(80, 6, EnemyKind.KOOPA))
        placeStairs(g, 83, 5, ascending = false)

        enemies.add(Triple(90, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(93, 11, EnemyKind.KOOPA))

        coins.add(97 to 8); coins.add(98 to 7); coins.add(99 to 8)

        placePipe(g, 103, 2)
        placePipe(g, 109, 3)
        enemies.add(Triple(106, 11, EnemyKind.GOOMBA))
        g[7][114] = TileType.QUESTION_COIN
        g[7][116] = TileType.QUESTION_POWER
        g[7][118] = TileType.QUESTION_COIN
        enemies.add(Triple(117, 11, EnemyKind.KOOPA))
        enemies.add(Triple(122, 11, EnemyKind.GOOMBA))
        placePipe(g, 124, 3)

        g[9][128] = TileType.HARD_BLOCK
        coins.add(128 to 7)

        placeStairs(g, 134, 7, ascending = true)
        val flagCol = 144
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 4,
            code = codeForIndex(4),
            title = "Gurun Piramid",
            subtitle = "Angin gurun bertiup, tangga piramid & paip tinggi",
            theme = MarioLevelTheme.DESERT_PYRAMID,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = -5.2f,
                enemySpeedScale = 1.15f,
                badgeLabel = "Angin Gurun"
            )
        )
    }

    // =========================================================================
    // WORLD 1-6: DUNIA SALJI (Lantai Ais Licin)
    // =========================================================================
    private fun buildLevel6(): MarioLevelDef {
        val cols = 155
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 28)
        fillGround(g, 32, 56)
        fillGround(g, 60, 84)
        fillGround(g, 88, 114)
        fillGround(g, 118, cols - 1)

        g[8][9] = TileType.QUESTION_POWER
        g[8][10] = TileType.BRICK
        g[8][11] = TileType.QUESTION_COIN
        enemies.add(Triple(16, 11, EnemyKind.GOOMBA))
        placePipe(g, 22, 2)
        enemies.add(Triple(25, 11, EnemyKind.KOOPA))

        coins.add(29 to 8); coins.add(30 to 7); coins.add(31 to 8)

        placePlatform(g, 8, 36, 44, TileType.BRICK)
        for (c in 37..43) coins.add(c to 6)
        enemies.add(Triple(40, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(43, 11, EnemyKind.KOOPA))
        placeStairs(g, 48, 3, ascending = true)
        placeStairs(g, 52, 3, ascending = false)

        coins.add(57 to 8); coins.add(58 to 7); coins.add(59 to 8)

        placePipe(g, 63, 3)
        g[8][68] = TileType.BRICK
        g[8][69] = TileType.QUESTION_POWER
        g[8][70] = TileType.BRICK
        g[5][69] = TileType.QUESTION_COIN
        enemies.add(Triple(73, 11, EnemyKind.KOOPA))
        enemies.add(Triple(77, 11, EnemyKind.GOOMBA))
        placePipe(g, 80, 3)

        g[9][86] = TileType.HARD_BLOCK
        coins.add(86 to 7)

        placePlatform(g, 9, 92, 98, TileType.HARD_BLOCK)
        enemies.add(Triple(95, 8, EnemyKind.KOOPA))
        placePlatform(g, 6, 100, 106, TileType.BRICK)
        for (c in 101..105) coins.add(c to 4)
        enemies.add(Triple(103, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(108, 11, EnemyKind.KOOPA))
        placePipe(g, 111, 2)

        coins.add(115 to 8); coins.add(116 to 7); coins.add(117 to 8)

        g[8][122] = TileType.QUESTION_COIN
        g[8][124] = TileType.QUESTION_COIN
        enemies.add(Triple(126, 11, EnemyKind.KOOPA))
        placeStairs(g, 132, 7, ascending = true)
        val flagCol = 143
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 5,
            code = codeForIndex(5),
            title = "Dunia Salji",
            subtitle = "Lantai ais licin — kawal brek & momentum lompatan!",
            theme = MarioLevelTheme.SNOW_ICE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.24f,
                enemySpeedScale = 1.18f,
                badgeLabel = "Lantai Ais Licin"
            )
        )
    }

    // =========================================================================
    // WORLD 1-7: GUA KRISTAL GELAP (Musuh Agresif)
    // =========================================================================
    private fun buildLevel7(): MarioLevelDef {
        val cols = 160
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        for (c in 6..134) {
            g[0][c] = TileType.BRICK
            g[1][c] = TileType.BRICK
        }

        fillGround(g, 0, 26)
        fillGround(g, 30, 52)
        fillGround(g, 56, 78)
        fillGround(g, 82, 108)
        fillGround(g, 112, 134)
        fillGround(g, 138, cols - 1)

        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.QUESTION_COIN
        g[8][10] = TileType.BRICK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        enemies.add(Triple(19, 11, EnemyKind.GOOMBA))
        placePipe(g, 23, 3)

        g[9][28] = TileType.HARD_BLOCK
        coins.add(28 to 7)

        placePlatform(g, 7, 33, 45, TileType.BRICK)
        g[7][39] = TileType.QUESTION_COIN
        for (c in 34..44) coins.add(c to 5)
        enemies.add(Triple(36, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(41, 11, EnemyKind.KOOPA))
        enemies.add(Triple(47, 11, EnemyKind.GOOMBA))
        placePipe(g, 49, 2)

        g[8][54] = TileType.HARD_BLOCK
        coins.add(54 to 6)

        placePipe(g, 59, 3)
        g[8][64] = TileType.BRICK
        g[8][65] = TileType.QUESTION_POWER
        g[8][66] = TileType.BRICK
        enemies.add(Triple(67, 11, EnemyKind.KOOPA))
        enemies.add(Triple(71, 11, EnemyKind.GOOMBA))
        placePipe(g, 75, 4)

        g[9][80] = TileType.HARD_BLOCK
        coins.add(80 to 7)

        placeStairs(g, 84, 3, ascending = true)
        placePlatform(g, 8, 89, 97, TileType.BRICK)
        g[8][93] = TileType.QUESTION_COIN
        enemies.add(Triple(92, 7, EnemyKind.KOOPA))
        enemies.add(Triple(95, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(101, 11, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.GOOMBA))

        g[9][110] = TileType.HARD_BLOCK
        coins.add(110 to 7)

        for (c in 116..126) {
            g[7][c] = TileType.BRICK
            if (c % 2 == 0) coins.add(c to 5)
        }
        enemies.add(Triple(119, 11, EnemyKind.KOOPA))
        enemies.add(Triple(124, 11, EnemyKind.GOOMBA))
        placePipe(g, 130, 3)

        coins.add(135 to 8); coins.add(136 to 7); coins.add(137 to 8)

        placeStairs(g, 141, 7, ascending = true)
        val flagCol = 151
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 6,
            code = codeForIndex(6),
            title = "Gua Kristal Gelap",
            subtitle = "Terowong kristal ungu dengan rondaan musuh agresif",
            theme = MarioLevelTheme.CRYSTAL_CAVERN,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.38f,
                badgeLabel = "Musuh Agresif"
            )
        )
    }

    // =========================================================================
    // WORLD 1-8: HUTAN RIMBA MALAM (Rimba Rimbun)
    // =========================================================================
    private fun buildLevel8(): MarioLevelDef {
        val cols = 162
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 24)
        fillGround(g, 28, 52)
        fillGround(g, 57, 82)
        fillGround(g, 87, 112)
        fillGround(g, 117, 138)
        fillGround(g, 142, cols - 1)

        g[8][8] = TileType.BRICK
        g[8][9] = TileType.QUESTION_POWER
        g[8][10] = TileType.QUESTION_COIN
        g[8][11] = TileType.BRICK
        enemies.add(Triple(14, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(19, 11, EnemyKind.KOOPA))
        placePipe(g, 21, 3)

        coins.add(25 to 8); coins.add(26 to 7); coins.add(27 to 8)

        placePlatform(g, 9, 31, 36, TileType.HARD_BLOCK)
        placePlatform(g, 6, 37, 44, TileType.BRICK)
        g[6][40] = TileType.QUESTION_COIN
        for (c in 38..43) coins.add(c to 4)
        enemies.add(Triple(35, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(41, 5, EnemyKind.KOOPA))
        enemies.add(Triple(45, 11, EnemyKind.KOOPA))
        placePipe(g, 48, 3)

        placePlatform(g, 9, 54, 55, TileType.HARD_BLOCK)
        coins.add(54 to 7); coins.add(55 to 7)

        g[8][61] = TileType.BRICK
        g[8][62] = TileType.QUESTION_POWER
        g[8][63] = TileType.BRICK
        placePlatform(g, 5, 65, 72, TileType.BRICK)
        for (c in 66..71) coins.add(c to 3)
        enemies.add(Triple(64, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(69, 11, EnemyKind.KOOPA))
        enemies.add(Triple(74, 11, EnemyKind.GOOMBA))
        placeStairs(g, 76, 4, ascending = true)

        placePlatform(g, 7, 83, 85, TileType.HARD_BLOCK)
        coins.add(83 to 5); coins.add(84 to 5); coins.add(85 to 5)

        placePipe(g, 90, 2)
        placePipe(g, 96, 4)
        enemies.add(Triple(93, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(101, 11, EnemyKind.KOOPA))
        enemies.add(Triple(105, 11, EnemyKind.KOOPA))
        g[8][102] = TileType.QUESTION_COIN
        g[8][104] = TileType.QUESTION_COIN
        placePipe(g, 108, 3)

        placePlatform(g, 8, 114, 115, TileType.HARD_BLOCK)
        coins.add(114 to 6); coins.add(115 to 6)

        placePlatform(g, 8, 121, 130, TileType.BRICK)
        g[8][125] = TileType.QUESTION_POWER
        for (c in 122..129) coins.add(c to 6)
        enemies.add(Triple(123, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(128, 7, EnemyKind.KOOPA))
        enemies.add(Triple(133, 11, EnemyKind.KOOPA))

        coins.add(139 to 8); coins.add(140 to 7); coins.add(141 to 8)

        placeStairs(g, 144, 7, ascending = true)
        val flagCol = 154
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 7,
            code = codeForIndex(7),
            title = "Hutan Rimba Malam",
            subtitle = "Kanopi pokok bertingkat, kelip-kelip & lompatan rimba",
            theme = MarioLevelTheme.JUNGLE_NIGHT,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.88f,
                enemySpeedScale = 1.28f,
                badgeLabel = "Rimba Rimbun"
            )
        )
    }

    // =========================================================================
    // WORLD 1-9: ISTANA LAVA AKHIR (Penamat World 1 • 240s)
    // =========================================================================
    private fun buildLevel9(): MarioLevelDef {
        val cols = 172
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        for (c in 12..60) g[0][c] = TileType.HARD_BLOCK
        for (c in 80..136) g[0][c] = TileType.HARD_BLOCK

        fillGround(g, 0, 18)
        fillGround(g, 24, 42)
        fillGround(g, 48, 66)
        fillGround(g, 74, 92)
        fillGround(g, 99, 118)
        fillGround(g, 126, 142)
        fillGround(g, 148, cols - 1)

        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        placePipe(g, 16, 2)

        g[9][20] = TileType.HARD_BLOCK
        g[8][22] = TileType.HARD_BLOCK
        coins.add(20 to 7); coins.add(22 to 6)

        for (c in 27..35) g[8][c] = TileType.BRICK
        g[8][31] = TileType.QUESTION_COIN
        enemies.add(Triple(29, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(34, 11, EnemyKind.KOOPA))
        enemies.add(Triple(38, 11, EnemyKind.GOOMBA))
        placePipe(g, 40, 3)

        g[9][44] = TileType.HARD_BLOCK
        g[7][46] = TileType.HARD_BLOCK
        coins.add(44 to 7); coins.add(46 to 5)

        g[8][52] = TileType.QUESTION_POWER
        g[8][54] = TileType.QUESTION_COIN
        enemies.add(Triple(55, 11, EnemyKind.KOOPA))
        enemies.add(Triple(59, 11, EnemyKind.KOOPA))
        enemies.add(Triple(63, 11, EnemyKind.GOOMBA))

        g[9][68] = TileType.HARD_BLOCK
        g[8][70] = TileType.HARD_BLOCK
        g[9][72] = TileType.HARD_BLOCK
        coins.add(68 to 7); coins.add(70 to 6); coins.add(72 to 7)

        placeStairs(g, 76, 4, ascending = true)
        placeStairs(g, 82, 4, ascending = false)
        enemies.add(Triple(88, 11, EnemyKind.KOOPA))
        enemies.add(Triple(90, 11, EnemyKind.GOOMBA))

        g[9][94] = TileType.HARD_BLOCK
        g[7][96] = TileType.HARD_BLOCK
        g[8][97] = TileType.HARD_BLOCK
        coins.add(94 to 7); coins.add(96 to 5)

        placePipe(g, 101, 3)
        g[8][106] = TileType.HARD_BLOCK
        g[8][107] = TileType.QUESTION_POWER
        g[8][108] = TileType.HARD_BLOCK
        for (c in 110..115) {
            g[7][c] = TileType.BRICK
            coins.add(c to 5)
        }
        enemies.add(Triple(111, 11, EnemyKind.KOOPA))
        enemies.add(Triple(115, 11, EnemyKind.GOOMBA))

        g[9][120] = TileType.HARD_BLOCK
        g[8][122] = TileType.HARD_BLOCK
        g[9][124] = TileType.HARD_BLOCK
        coins.add(120 to 7); coins.add(122 to 6); coins.add(124 to 7)

        placePipe(g, 129, 3)
        enemies.add(Triple(134, 11, EnemyKind.KOOPA))
        enemies.add(Triple(137, 11, EnemyKind.KOOPA))
        enemies.add(Triple(140, 11, EnemyKind.GOOMBA))

        g[9][144] = TileType.HARD_BLOCK
        g[8][146] = TileType.HARD_BLOCK
        coins.add(144 to 7); coins.add(146 to 6)

        placeStairs(g, 151, 8, ascending = true)
        val flagCol = 162
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 8,
            code = codeForIndex(8),
            title = "Istana Lava Akhir",
            subtitle = "Penamat World 1: 6 jurang lava, musuh pantas & masa 240s!",
            theme = MarioLevelTheme.FINAL_FORTRESS,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.45f,
                timeLimitSeconds = 240f,
                badgeLabel = "Penamat W1 • 240s"
            )
        )
    }

    // =========================================================================
    // WORLD 2-1: DASAR LAUTAN DALAM (Tekanan Air)
    // =========================================================================
    private fun buildLevel10(): MarioLevelDef {
        val cols = 165
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 22)
        fillGround(g, 28, 48)
        fillGround(g, 55, 76)
        fillGround(g, 83, 105)
        fillGround(g, 112, 136)
        fillGround(g, 142, cols - 1)

        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.QUESTION_COIN
        g[8][10] = TileType.BRICK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        placePipe(g, 18, 2)

        placePlatform(g, 9, 24, 26, TileType.HARD_BLOCK)
        for (c in 24..26) coins.add(c to 7)

        placePlatform(g, 8, 32, 42, TileType.BRICK)
        placePlatform(g, 4, 34, 40, TileType.HARD_BLOCK)
        for (c in 35..39) coins.add(c to 2)
        enemies.add(Triple(35, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(39, 7, EnemyKind.KOOPA))
        enemies.add(Triple(44, 11, EnemyKind.KOOPA))

        placePlatform(g, 9, 50, 51, TileType.HARD_BLOCK)
        placePlatform(g, 6, 52, 53, TileType.HARD_BLOCK)
        coins.add(50 to 7); coins.add(52 to 4); coins.add(53 to 4)

        placePipe(g, 58, 3)
        g[7][63] = TileType.BRICK
        g[7][64] = TileType.QUESTION_POWER
        g[7][65] = TileType.BRICK
        enemies.add(Triple(66, 11, EnemyKind.KOOPA))
        enemies.add(Triple(70, 11, EnemyKind.GOOMBA))
        placePipe(g, 73, 4)

        placePlatform(g, 8, 78, 80, TileType.HARD_BLOCK)
        coins.add(78 to 6); coins.add(79 to 5); coins.add(80 to 6)

        placeStairs(g, 86, 4, ascending = true)
        placePlatform(g, 5, 92, 99, TileType.BRICK)
        g[5][95] = TileType.QUESTION_COIN
        for (c in 93..98) coins.add(c to 3)
        enemies.add(Triple(94, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(97, 4, EnemyKind.KOOPA))
        enemies.add(Triple(101, 11, EnemyKind.KOOPA))

        placePlatform(g, 9, 107, 108, TileType.HARD_BLOCK)
        placePlatform(g, 7, 109, 110, TileType.HARD_BLOCK)
        coins.add(107 to 7); coins.add(109 to 5)

        placePlatform(g, 8, 116, 126, TileType.BRICK)
        g[8][121] = TileType.QUESTION_COIN
        for (c in 117..125) coins.add(c to 6)
        enemies.add(Triple(119, 11, EnemyKind.KOOPA))
        enemies.add(Triple(124, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(130, 11, EnemyKind.KOOPA))
        placePipe(g, 132, 3)

        placePlatform(g, 8, 138, 140, TileType.HARD_BLOCK)
        coins.add(138 to 6); coins.add(139 to 5); coins.add(140 to 6)

        placeStairs(g, 145, 7, ascending = true)
        val flagCol = 155
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 9,
            code = codeForIndex(9),
            title = "Dasar Lautan Dalam",
            subtitle = "Tekanan air melayang — lompat luas merentas parit karang",
            theme = MarioLevelTheme.DEEP_OCEAN,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.58f,
                frictionScale = 0.65f,
                enemySpeedScale = 0.92f,
                badgeLabel = "Tekanan Air"
            )
        )
    }

    // =========================================================================
    // WORLD 2-2: STESEN ANGKASA (Graviti Bulan + Melodi Galaksi Baru!)
    // =========================================================================
    private fun buildLevel11(): MarioLevelDef {
        val cols = 168
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 25, 42)
        fillGround(g, 62, 78)
        fillGround(g, 98, 114)
        fillGround(g, 134, 146)
        fillGround(g, 150, cols - 1)

        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        placePipe(g, 17, 2)

        placePlatform(g, 9, 22, 23, TileType.HARD_BLOCK)
        coins.add(22 to 7); coins.add(23 to 7)

        placePlatform(g, 7, 28, 36, TileType.BRICK)
        g[7][32] = TileType.QUESTION_COIN
        for (c in 29..35) coins.add(c to 5)
        enemies.add(Triple(31, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(35, 11, EnemyKind.KOOPA))
        enemies.add(Triple(39, 11, EnemyKind.GOOMBA))

        placePlatform(g, 9, 45, 48, TileType.HARD_BLOCK)
        coins.add(46 to 7); coins.add(47 to 7)
        placePlatform(g, 6, 51, 55, TileType.BRICK)
        enemies.add(Triple(53, 5, EnemyKind.KOOPA))
        for (c in 52..54) coins.add(c to 4)
        placePlatform(g, 8, 57, 60, TileType.HARD_BLOCK)
        coins.add(58 to 6); coins.add(59 to 6)

        placePipe(g, 65, 3)
        g[8][70] = TileType.QUESTION_POWER
        g[8][71] = TileType.QUESTION_COIN
        enemies.add(Triple(72, 11, EnemyKind.KOOPA))
        enemies.add(Triple(75, 11, EnemyKind.GOOMBA))

        placePlatform(g, 10, 81, 84, TileType.HARD_BLOCK)
        placePlatform(g, 5, 84, 89, TileType.BRICK)
        for (c in 85..88) coins.add(c to 3)
        placePlatform(g, 8, 87, 91, TileType.HARD_BLOCK)
        enemies.add(Triple(89, 7, EnemyKind.GOOMBA))
        placePlatform(g, 6, 93, 96, TileType.HARD_BLOCK)
        coins.add(94 to 4); coins.add(95 to 4)

        placePipe(g, 101, 3)
        g[7][106] = TileType.BRICK
        g[7][107] = TileType.QUESTION_COIN
        g[7][108] = TileType.BRICK
        enemies.add(Triple(106, 11, EnemyKind.KOOPA))
        enemies.add(Triple(111, 11, EnemyKind.GOOMBA))

        placePlatform(g, 9, 117, 120, TileType.HARD_BLOCK)
        coins.add(118 to 7); coins.add(119 to 7)
        placePlatform(g, 7, 123, 127, TileType.BRICK)
        g[7][125] = TileType.QUESTION_POWER
        enemies.add(Triple(125, 6, EnemyKind.KOOPA))
        placePlatform(g, 9, 129, 132, TileType.HARD_BLOCK)
        coins.add(130 to 7); coins.add(131 to 7)

        enemies.add(Triple(138, 11, EnemyKind.KOOPA))
        enemies.add(Triple(142, 11, EnemyKind.GOOMBA))
        placePlatform(g, 8, 147, 148, TileType.HARD_BLOCK)
        coins.add(147 to 6); coins.add(148 to 6)

        placeStairs(g, 152, 6, ascending = true)
        val flagCol = 161
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 10,
            code = codeForIndex(10),
            title = "Stesen Angkasa",
            subtitle = "Graviti bulan melayang, tarikan kosmik & dek satelit",
            theme = MarioLevelTheme.SPACE_STATION,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.66f,
                windAccel = -3.8f,
                enemySpeedScale = 1.32f,
                badgeLabel = "Graviti Bulan"
            )
        )
    }

    // =========================================================================
    // WORLD 2-3: KUBU NAGA GELAP (Cabaran Legenda • 220s)
    // =========================================================================
    private fun buildLevel12(): MarioLevelDef {
        val cols = 185
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        for (c in 10..56) g[0][c] = TileType.HARD_BLOCK
        for (c in 76..126) g[0][c] = TileType.HARD_BLOCK
        for (c in 140..162) g[0][c] = TileType.HARD_BLOCK

        fillGround(g, 0, 17)
        fillGround(g, 24, 41)
        fillGround(g, 48, 66)
        fillGround(g, 74, 92)
        fillGround(g, 100, 118)
        fillGround(g, 126, 144)
        fillGround(g, 152, 164)
        fillGround(g, 168, cols - 1)

        g[8][6] = TileType.HARD_BLOCK
        g[8][7] = TileType.QUESTION_POWER
        g[8][8] = TileType.HARD_BLOCK
        enemies.add(Triple(12, 11, EnemyKind.KOOPA))
        placePipe(g, 15, 2)

        g[9][19] = TileType.HARD_BLOCK
        g[8][21] = TileType.HARD_BLOCK
        g[9][22] = TileType.HARD_BLOCK
        coins.add(19 to 7); coins.add(21 to 6)

        placePlatform(g, 8, 27, 35, TileType.BRICK)
        g[8][31] = TileType.QUESTION_COIN
        enemies.add(Triple(28, 11, EnemyKind.KOOPA))
        enemies.add(Triple(33, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(37, 11, EnemyKind.KOOPA))
        placePipe(g, 39, 3)

        g[9][43] = TileType.HARD_BLOCK
        g[7][45] = TileType.HARD_BLOCK
        g[8][46] = TileType.HARD_BLOCK
        coins.add(43 to 7); coins.add(45 to 5)

        g[8][51] = TileType.HARD_BLOCK
        g[8][52] = TileType.QUESTION_POWER
        g[8][53] = TileType.HARD_BLOCK
        g[5][52] = TileType.QUESTION_COIN
        enemies.add(Triple(55, 11, EnemyKind.KOOPA))
        enemies.add(Triple(59, 11, EnemyKind.KOOPA))
        enemies.add(Triple(63, 11, EnemyKind.GOOMBA))

        g[9][68] = TileType.HARD_BLOCK
        g[8][70] = TileType.HARD_BLOCK
        g[9][72] = TileType.HARD_BLOCK
        coins.add(68 to 7); coins.add(70 to 6); coins.add(72 to 7)

        placeStairs(g, 76, 4, ascending = true)
        placeStairs(g, 82, 4, ascending = false)
        enemies.add(Triple(87, 11, EnemyKind.KOOPA))
        enemies.add(Triple(90, 11, EnemyKind.KOOPA))

        g[9][94] = TileType.HARD_BLOCK
        g[7][96] = TileType.HARD_BLOCK
        g[8][98] = TileType.HARD_BLOCK
        coins.add(94 to 7); coins.add(96 to 5); coins.add(98 to 6)

        placePipe(g, 102, 3)
        g[8][107] = TileType.HARD_BLOCK
        g[8][108] = TileType.QUESTION_POWER
        g[8][109] = TileType.HARD_BLOCK
        placePlatform(g, 6, 111, 116, TileType.BRICK)
        for (c in 111..116) coins.add(c to 4)
        enemies.add(Triple(111, 11, EnemyKind.KOOPA))
        enemies.add(Triple(115, 11, EnemyKind.GOOMBA))

        g[9][120] = TileType.HARD_BLOCK
        g[8][122] = TileType.HARD_BLOCK
        g[9][124] = TileType.HARD_BLOCK
        coins.add(120 to 7); coins.add(122 to 6); coins.add(124 to 7)

        placePipe(g, 128, 3)
        enemies.add(Triple(133, 11, EnemyKind.KOOPA))
        enemies.add(Triple(136, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(139, 11, EnemyKind.KOOPA))
        placePipe(g, 141, 4)

        g[9][146] = TileType.HARD_BLOCK
        g[7][148] = TileType.HARD_BLOCK
        g[8][150] = TileType.HARD_BLOCK
        coins.add(146 to 7); coins.add(148 to 5); coins.add(150 to 6)

        for (c in 154..161) {
            g[8][c] = TileType.BRICK
            if (c % 2 == 0) coins.add(c to 6)
        }
        enemies.add(Triple(156, 11, EnemyKind.KOOPA))
        enemies.add(Triple(160, 11, EnemyKind.KOOPA))
        enemies.add(Triple(163, 11, EnemyKind.GOOMBA))

        g[9][166] = TileType.HARD_BLOCK
        coins.add(166 to 7)

        placeStairs(g, 170, 6, ascending = true)
        val flagCol = 178
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 11,
            code = codeForIndex(11),
            title = "Kubu Naga Gelap",
            subtitle = "7 jurang magma, batu licin & masa ketat 220s!",
            theme = MarioLevelTheme.DRAGON_FORTRESS,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.58f,
                enemySpeedScale = 1.55f,
                timeLimitSeconds = 220f,
                badgeLabel = "Cabaran Legenda • 220s"
            )
        )
    }

    // =========================================================================
    // WORLD 2-4: BANDAR NEON SIBER (Pecutan Neon - Angin Dorongan Belakang!)
    // =========================================================================
    private fun buildLevel13(): MarioLevelDef {
        val cols = 170
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 26)
        fillGround(g, 31, 56)
        fillGround(g, 62, 86)
        fillGround(g, 92, 118)
        fillGround(g, 124, 146)
        fillGround(g, 151, cols - 1)

        g[8][8] = TileType.BRICK
        g[8][9] = TileType.QUESTION_POWER
        g[8][10] = TileType.QUESTION_COIN
        g[8][11] = TileType.BRICK
        enemies.add(Triple(15, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(19, 11, EnemyKind.KOOPA))
        placePipe(g, 23, 2)

        placePlatform(g, 9, 28, 29, TileType.HARD_BLOCK)
        coins.add(28 to 7); coins.add(29 to 7)

        placePlatform(g, 8, 35, 44, TileType.BRICK)
        g[8][39] = TileType.QUESTION_COIN
        placePlatform(g, 5, 42, 50, TileType.HARD_BLOCK)
        for (c in 43..49) coins.add(c to 3)
        enemies.add(Triple(38, 11, EnemyKind.KOOPA))
        enemies.add(Triple(46, 4, EnemyKind.GOOMBA))
        enemies.add(Triple(49, 11, EnemyKind.KOOPA))
        placePipe(g, 53, 3)

        placePlatform(g, 8, 58, 60, TileType.HARD_BLOCK)
        coins.add(58 to 6); coins.add(59 to 5); coins.add(60 to 6)

        g[8][66] = TileType.HARD_BLOCK
        g[8][67] = TileType.QUESTION_POWER
        g[8][68] = TileType.HARD_BLOCK
        placeStairs(g, 71, 4, ascending = true)
        placeStairs(g, 75, 4, ascending = false)
        enemies.add(Triple(81, 11, EnemyKind.KOOPA))
        enemies.add(Triple(84, 11, EnemyKind.GOOMBA))

        placePlatform(g, 9, 88, 90, TileType.HARD_BLOCK)
        coins.add(88 to 7); coins.add(89 to 6); coins.add(90 to 7)

        placePipe(g, 95, 3)
        placePipe(g, 102, 4)
        enemies.add(Triple(99, 11, EnemyKind.GOOMBA))
        placePlatform(g, 7, 106, 114, TileType.BRICK)
        g[7][110] = TileType.QUESTION_COIN
        for (c in 107..113) coins.add(c to 5)
        enemies.add(Triple(109, 11, EnemyKind.KOOPA))
        enemies.add(Triple(115, 11, EnemyKind.KOOPA))

        placePlatform(g, 8, 120, 122, TileType.HARD_BLOCK)
        coins.add(120 to 6); coins.add(121 to 5); coins.add(122 to 6)

        placePlatform(g, 8, 128, 138, TileType.BRICK)
        g[8][133] = TileType.QUESTION_POWER
        for (c in 129..137) coins.add(c to 6)
        enemies.add(Triple(131, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(137, 11, EnemyKind.KOOPA))
        placePipe(g, 142, 3)

        coins.add(147 to 8); coins.add(148 to 7); coins.add(149 to 7); coins.add(150 to 8)

        placeStairs(g, 154, 7, ascending = true)
        val flagCol = 163
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 12,
            code = codeForIndex(12),
            title = "Bandar Neon Siber",
            subtitle = "Pecutan angin belakang di lebuh raya neon malam!",
            theme = MarioLevelTheme.CYBER_CITY,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = 3.6f,
                enemySpeedScale = 1.35f,
                badgeLabel = "Pecutan Neon"
            )
        )
    }

    // =========================================================================
    // WORLD 2-5: KILANG GEAR TEMBAGA (Graviti Berat - Lompatan Padat!)
    // =========================================================================
    private fun buildLevel14(): MarioLevelDef {
        val cols = 166
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        for (c in 8..138) g[0][c] = TileType.HARD_BLOCK

        fillGround(g, 0, 26)
        fillGround(g, 30, 54)
        fillGround(g, 58, 84)
        fillGround(g, 88, 114)
        fillGround(g, 118, 140)
        fillGround(g, 144, cols - 1)

        g[9][8] = TileType.BRICK
        g[9][9] = TileType.QUESTION_POWER
        g[9][10] = TileType.BRICK
        enemies.add(Triple(15, 11, EnemyKind.KOOPA))
        placePipe(g, 20, 2)
        enemies.add(Triple(24, 11, EnemyKind.GOOMBA))

        g[10][28] = TileType.HARD_BLOCK
        coins.add(28 to 8)

        placePlatform(g, 9, 34, 42, TileType.BRICK)
        g[9][38] = TileType.QUESTION_COIN
        placePlatform(g, 6, 40, 48, TileType.HARD_BLOCK)
        for (c in 41..47) coins.add(c to 4)
        enemies.add(Triple(37, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(44, 5, EnemyKind.KOOPA))
        enemies.add(Triple(49, 11, EnemyKind.KOOPA))
        placePipe(g, 51, 3)

        g[10][56] = TileType.HARD_BLOCK
        coins.add(56 to 8)

        placeStairs(g, 61, 3, ascending = true)
        placePlatform(g, 8, 66, 73, TileType.BRICK)
        g[8][69] = TileType.QUESTION_POWER
        g[8][70] = TileType.QUESTION_COIN
        enemies.add(Triple(68, 11, EnemyKind.KOOPA))
        enemies.add(Triple(74, 11, EnemyKind.GOOMBA))
        placePipe(g, 77, 2)
        placePipe(g, 81, 3)

        g[10][86] = TileType.HARD_BLOCK
        coins.add(86 to 8)

        placePlatform(g, 9, 91, 99, TileType.BRICK)
        for (c in 92..98) coins.add(c to 7)
        enemies.add(Triple(94, 8, EnemyKind.GOOMBA))
        enemies.add(Triple(97, 11, EnemyKind.KOOPA))
        placeStairs(g, 102, 3, ascending = true)
        placeStairs(g, 106, 3, ascending = false)
        enemies.add(Triple(111, 11, EnemyKind.KOOPA))

        g[10][116] = TileType.HARD_BLOCK
        coins.add(116 to 8)

        placePlatform(g, 9, 122, 132, TileType.BRICK)
        g[9][127] = TileType.QUESTION_COIN
        for (c in 123..131) coins.add(c to 7)
        enemies.add(Triple(125, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(131, 11, EnemyKind.KOOPA))
        placePipe(g, 136, 3)

        g[10][142] = TileType.HARD_BLOCK
        coins.add(142 to 8)

        placeStairs(g, 147, 6, ascending = true)
        val flagCol = 156
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 13,
            code = codeForIndex(13),
            title = "Kilang Gear Tembaga",
            subtitle = "Graviti berat 1.14x — lompatan padat di kilang wap gangsa",
            theme = MarioLevelTheme.CLOCKWORK_FACTORY,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.14f,
                enemySpeedScale = 1.30f,
                badgeLabel = "Graviti Berat"
            )
        )
    }

    // =========================================================================
    // WORLD 2-6: PAYA ASID BERKABUT (Lumut Licin + Tasik Asid Hijau)
    // =========================================================================
    private fun buildLevel15(): MarioLevelDef {
        val cols = 168
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 22)
        fillGround(g, 27, 48)
        fillGround(g, 54, 76)
        fillGround(g, 82, 104)
        fillGround(g, 110, 134)
        fillGround(g, 140, cols - 1)

        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.BRICK
        enemies.add(Triple(14, 11, EnemyKind.GOOMBA))
        placePipe(g, 18, 3)

        placePlatform(g, 9, 24, 25, TileType.HARD_BLOCK)
        coins.add(24 to 7); coins.add(25 to 7)

        placePlatform(g, 8, 31, 41, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        for (c in 32..40) coins.add(c to 6)
        enemies.add(Triple(34, 11, EnemyKind.KOOPA))
        enemies.add(Triple(39, 7, EnemyKind.GOOMBA))
        enemies.add(Triple(43, 11, EnemyKind.KOOPA))
        placePipe(g, 45, 2)

        g[9][50] = TileType.HARD_BLOCK
        g[8][52] = TileType.HARD_BLOCK
        coins.add(50 to 7); coins.add(52 to 6)

        placePipe(g, 57, 3)
        g[8][62] = TileType.HARD_BLOCK
        g[8][63] = TileType.QUESTION_POWER
        g[8][64] = TileType.HARD_BLOCK
        enemies.add(Triple(66, 11, EnemyKind.KOOPA))
        enemies.add(Triple(70, 11, EnemyKind.GOOMBA))
        placePipe(g, 73, 4)

        placePlatform(g, 9, 78, 80, TileType.HARD_BLOCK)
        coins.add(78 to 7); coins.add(79 to 6); coins.add(80 to 7)

        placeStairs(g, 85, 3, ascending = true)
        placePlatform(g, 7, 90, 98, TileType.BRICK)
        g[7][94] = TileType.QUESTION_COIN
        for (c in 91..97) coins.add(c to 5)
        enemies.add(Triple(92, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(96, 6, EnemyKind.KOOPA))
        enemies.add(Triple(101, 11, EnemyKind.KOOPA))

        g[9][106] = TileType.HARD_BLOCK
        g[8][108] = TileType.HARD_BLOCK
        coins.add(106 to 7); coins.add(108 to 6)

        placePipe(g, 113, 2)
        placePlatform(g, 8, 118, 126, TileType.BRICK)
        g[8][122] = TileType.QUESTION_COIN
        for (c in 119..125) coins.add(c to 6)
        enemies.add(Triple(120, 11, EnemyKind.KOOPA))
        enemies.add(Triple(126, 11, EnemyKind.GOOMBA))
        placePipe(g, 130, 3)

        placePlatform(g, 9, 136, 138, TileType.HARD_BLOCK)
        coins.add(136 to 7); coins.add(137 to 6); coins.add(138 to 7)

        placeStairs(g, 144, 7, ascending = true)
        val flagCol = 154
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 14,
            code = codeForIndex(14),
            title = "Paya Asid Berkabut",
            subtitle = "Lantai lumut licin atas tasik asid hijau bergelembung",
            theme = MarioLevelTheme.ACID_SWAMP,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.35f,
                enemySpeedScale = 1.34f,
                badgeLabel = "Lumut Licin"
            )
        )
    }

    // =========================================================================
    // WORLD 2-7: MENARA RIBUT PETIR (Ribut Taufan • Angin Lawan Kuat + 230s)
    // =========================================================================
    private fun buildLevel16(): MarioLevelDef {
        val cols = 172
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 22)
        fillGround(g, 27, 48)
        fillGround(g, 54, 76)
        fillGround(g, 82, 106)
        fillGround(g, 112, 138)
        fillGround(g, 144, cols - 1)

        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        placePipe(g, 18, 3)

        placePlatform(g, 9, 24, 25, TileType.HARD_BLOCK)
        coins.add(24 to 7); coins.add(25 to 7)

        placeStairs(g, 30, 4, ascending = true)
        placeStairs(g, 35, 4, ascending = false)
        enemies.add(Triple(41, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(44, 11, EnemyKind.KOOPA))
        g[7][42] = TileType.QUESTION_COIN

        g[9][50] = TileType.HARD_BLOCK
        g[8][52] = TileType.HARD_BLOCK
        coins.add(50 to 7); coins.add(52 to 6)

        placePipe(g, 57, 3)
        g[8][62] = TileType.BRICK
        g[8][63] = TileType.QUESTION_POWER
        g[8][64] = TileType.BRICK
        placePlatform(g, 5, 65, 71, TileType.BRICK)
        for (c in 66..70) coins.add(c to 3)
        enemies.add(Triple(66, 11, EnemyKind.KOOPA))
        enemies.add(Triple(71, 11, EnemyKind.KOOPA))

        placePlatform(g, 8, 78, 80, TileType.HARD_BLOCK)
        coins.add(78 to 6); coins.add(79 to 5); coins.add(80 to 6)

        placePlatform(g, 8, 86, 96, TileType.BRICK)
        g[8][91] = TileType.QUESTION_COIN
        for (c in 87..95) coins.add(c to 6)
        enemies.add(Triple(88, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(93, 7, EnemyKind.KOOPA))
        enemies.add(Triple(98, 11, EnemyKind.KOOPA))
        placePipe(g, 102, 4)

        g[9][108] = TileType.HARD_BLOCK
        g[8][110] = TileType.HARD_BLOCK
        coins.add(108 to 7); coins.add(110 to 6)

        placePipe(g, 115, 2)
        placePlatform(g, 7, 120, 129, TileType.BRICK)
        g[7][124] = TileType.QUESTION_POWER
        for (c in 121..128) coins.add(c to 5)
        enemies.add(Triple(122, 11, EnemyKind.KOOPA))
        enemies.add(Triple(128, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(133, 11, EnemyKind.KOOPA))

        placePlatform(g, 9, 140, 142, TileType.HARD_BLOCK)
        coins.add(140 to 7); coins.add(141 to 6); coins.add(142 to 7)

        placeStairs(g, 148, 7, ascending = true)
        val flagCol = 158
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 15,
            code = codeForIndex(15),
            title = "Menara Ribut Petir",
            subtitle = "Hujan ribut, angin taufan kencang & masa 230s!",
            theme = MarioLevelTheme.THUNDER_TOWER,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = -6.0f,
                frictionScale = 0.55f,
                enemySpeedScale = 1.40f,
                timeLimitSeconds = 230f,
                badgeLabel = "Ribut Taufan • 230s"
            )
        )
    }

    // =========================================================================
    // WORLD 2-8: TAMAN SAKURA SENJA (Bayu Senja - Graviti Ringan + Angin Lembut)
    // =========================================================================
    private fun buildLevel17(): MarioLevelDef {
        val cols = 174
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 44, 62)
        fillGround(g, 88, 106)
        fillGround(g, 132, 148)
        fillGround(g, 154, cols - 1)

        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.QUESTION_COIN
        g[8][10] = TileType.BRICK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        placePipe(g, 17, 2)

        placePlatform(g, 9, 23, 27, TileType.HARD_BLOCK)
        for (c in 24..26) coins.add(c to 7)
        placePlatform(g, 7, 30, 35, TileType.BRICK)
        g[7][32] = TileType.QUESTION_COIN
        enemies.add(Triple(33, 6, EnemyKind.GOOMBA))
        placePlatform(g, 9, 38, 41, TileType.HARD_BLOCK)
        for (c in 38..41) coins.add(c to 7)

        placePipe(g, 47, 3)
        g[8][52] = TileType.QUESTION_POWER
        g[8][54] = TileType.QUESTION_COIN
        enemies.add(Triple(53, 11, EnemyKind.KOOPA))
        enemies.add(Triple(58, 11, EnemyKind.GOOMBA))

        placePlatform(g, 10, 65, 70, TileType.HARD_BLOCK)
        placePlatform(g, 5, 69, 75, TileType.BRICK)
        for (c in 70..74) coins.add(c to 3)
        placePlatform(g, 8, 74, 79, TileType.HARD_BLOCK)
        enemies.add(Triple(76, 7, EnemyKind.KOOPA))
        placePlatform(g, 6, 81, 85, TileType.HARD_BLOCK)
        for (c in 82..84) coins.add(c to 4)

        placeStairs(g, 90, 4, ascending = true)
        placeStairs(g, 94, 4, ascending = false)
        enemies.add(Triple(100, 11, EnemyKind.KOOPA))
        enemies.add(Triple(103, 11, EnemyKind.GOOMBA))

        placePlatform(g, 9, 109, 113, TileType.HARD_BLOCK)
        coins.add(110 to 7); coins.add(112 to 7)
        placePlatform(g, 7, 116, 122, TileType.BRICK)
        g[7][119] = TileType.QUESTION_POWER
        enemies.add(Triple(119, 6, EnemyKind.KOOPA))
        for (c in 117..121) coins.add(c to 5)
        placePlatform(g, 9, 125, 129, TileType.HARD_BLOCK)
        for (c in 126..128) coins.add(c to 7)

        placePipe(g, 135, 3)
        enemies.add(Triple(140, 11, EnemyKind.KOOPA))
        enemies.add(Triple(144, 11, EnemyKind.GOOMBA))
        placePlatform(g, 8, 150, 152, TileType.HARD_BLOCK)
        coins.add(150 to 6); coins.add(151 to 5); coins.add(152 to 6)

        placeStairs(g, 157, 7, ascending = true)
        val flagCol = 166
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 16,
            code = codeForIndex(16),
            title = "Taman Sakura Senja",
            subtitle = "Bayu senja, kelopak sakura & pelantar pagoda terapung",
            theme = MarioLevelTheme.SAKURA_GARDEN,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.82f,
                windAccel = 3.0f,
                enemySpeedScale = 1.38f,
                badgeLabel = "Bayu Senja"
            )
        )
    }

    // =========================================================================
    // WORLD 2-9: TERAS GALAKSI AKHIR (Ujian Agung • 200s + Melodi Galaksi!)
    // =========================================================================
    private fun buildLevel18(): MarioLevelDef {
        val cols = 192
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 18)
        fillGround(g, 25, 42)
        fillGround(g, 50, 68)
        fillGround(g, 76, 94)
        fillGround(g, 102, 120)
        fillGround(g, 128, 146)
        fillGround(g, 154, 168)
        fillGround(g, 174, cols - 1)

        g[8][6] = TileType.HARD_BLOCK
        g[8][7] = TileType.QUESTION_POWER
        g[8][8] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        placePipe(g, 15, 2)

        g[9][20] = TileType.HARD_BLOCK
        g[7][22] = TileType.HARD_BLOCK
        g[8][23] = TileType.HARD_BLOCK
        coins.add(20 to 7); coins.add(22 to 5)

        placePlatform(g, 8, 28, 36, TileType.BRICK)
        g[8][32] = TileType.QUESTION_COIN
        enemies.add(Triple(29, 11, EnemyKind.KOOPA))
        enemies.add(Triple(34, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(38, 11, EnemyKind.KOOPA))
        placePipe(g, 40, 3)

        g[9][44] = TileType.HARD_BLOCK
        g[7][46] = TileType.HARD_BLOCK
        g[9][48] = TileType.HARD_BLOCK
        coins.add(44 to 7); coins.add(46 to 5); coins.add(48 to 7)

        g[8][53] = TileType.HARD_BLOCK
        g[8][54] = TileType.QUESTION_POWER
        g[8][55] = TileType.HARD_BLOCK
        g[5][54] = TileType.QUESTION_COIN
        enemies.add(Triple(57, 11, EnemyKind.KOOPA))
        enemies.add(Triple(61, 11, EnemyKind.KOOPA))
        enemies.add(Triple(65, 11, EnemyKind.GOOMBA))

        g[9][70] = TileType.HARD_BLOCK
        g[7][72] = TileType.HARD_BLOCK
        g[8][74] = TileType.HARD_BLOCK
        coins.add(70 to 7); coins.add(72 to 5); coins.add(74 to 6)

        placeStairs(g, 78, 4, ascending = true)
        placeStairs(g, 84, 4, ascending = false)
        enemies.add(Triple(89, 11, EnemyKind.KOOPA))
        enemies.add(Triple(92, 11, EnemyKind.KOOPA))

        g[9][96] = TileType.HARD_BLOCK
        g[7][98] = TileType.HARD_BLOCK
        g[8][100] = TileType.HARD_BLOCK
        coins.add(96 to 7); coins.add(98 to 5); coins.add(100 to 6)

        placePipe(g, 104, 3)
        g[8][109] = TileType.HARD_BLOCK
        g[8][110] = TileType.QUESTION_POWER
        g[8][111] = TileType.HARD_BLOCK
        placePlatform(g, 6, 113, 118, TileType.BRICK)
        for (c in 113..118) coins.add(c to 4)
        enemies.add(Triple(113, 11, EnemyKind.KOOPA))
        enemies.add(Triple(117, 11, EnemyKind.GOOMBA))

        g[9][122] = TileType.HARD_BLOCK
        g[8][124] = TileType.HARD_BLOCK
        g[9][126] = TileType.HARD_BLOCK
        coins.add(122 to 7); coins.add(124 to 6); coins.add(126 to 7)

        placePipe(g, 130, 3)
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        enemies.add(Triple(138, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(141, 11, EnemyKind.KOOPA))
        placePipe(g, 143, 4)

        g[9][148] = TileType.HARD_BLOCK
        g[7][150] = TileType.HARD_BLOCK
        g[8][152] = TileType.HARD_BLOCK
        coins.add(148 to 7); coins.add(150 to 5); coins.add(152 to 6)

        placePlatform(g, 8, 156, 165, TileType.BRICK)
        for (c in 157..164) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(158, 11, EnemyKind.KOOPA))
        enemies.add(Triple(162, 11, EnemyKind.KOOPA))
        enemies.add(Triple(166, 11, EnemyKind.GOOMBA))

        g[9][170] = TileType.HARD_BLOCK
        g[8][172] = TileType.HARD_BLOCK
        coins.add(170 to 7); coins.add(172 to 6)

        placeStairs(g, 176, 6, ascending = true)
        val flagCol = 184
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 17,
            code = codeForIndex(17),
            title = "Teras Galaksi Akhir",
            subtitle = "Ujian Agung World 2: kristal licin, musuh kilat & masa 200s!",
            theme = MarioLevelTheme.GALAXY_CORE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.85f,
                frictionScale = 0.42f,
                enemySpeedScale = 1.62f,
                timeLimitSeconds = 200f,
                badgeLabel = "Ujian Agung • 200s"
            )
        )
    }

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

    // =========================================================================
    // WORLD 5-1: BUMBUNG KAMPUNG SHINOBI (Medium-Pro • Lincah Shinobi • 230s)
    // =========================================================================
    private fun buildLevel37(): MarioLevelDef {
        val cols = 188
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 21)
        fillGround(g, 27, 48)
        fillGround(g, 55, 76)
        fillGround(g, 83, 106)
        fillGround(g, 113, 136)
        fillGround(g, 143, 166)
        fillGround(g, 172, cols - 1)

        // Kuasa 1 (gerbang kampung shinobi)
        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.QUESTION_COIN
        g[8][10] = TileType.BRICK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(16, 11, EnemyKind.GOOMBA))
        placePipe(g, 18, 3)

        // Jurang bumbung 1 (pijakan genting sempit)
        placePlatform(g, 9, 23, 24, TileType.HARD_BLOCK)
        coins.add(23 to 7); coins.add(24 to 7)

        // Bumbung bertingkat shinobi
        placePlatform(g, 8, 30, 39, TileType.BRICK)
        g[8][34] = TileType.QUESTION_COIN
        placePlatform(g, 5, 36, 44, TileType.HARD_BLOCK)
        for (c in 37..43) coins.add(c to 3)
        enemies.add(Triple(31, 11, EnemyKind.KOOPA))
        enemies.add(Triple(35, 7, EnemyKind.KOOPA))
        enemies.add(Triple(40, 4, EnemyKind.GOOMBA))
        enemies.add(Triple(45, 11, EnemyKind.KOOPA))

        // Jurang bumbung 2
        g[9][50] = TileType.HARD_BLOCK
        g[7][52] = TileType.HARD_BLOCK
        g[8][53] = TileType.HARD_BLOCK
        coins.add(50 to 7); coins.add(52 to 5)

        // Menara tanglung & paip ketat
        placePipe(g, 58, 3)
        placePipe(g, 64, 4)
        enemies.add(Triple(61, 11, EnemyKind.KOOPA))
        enemies.add(Triple(68, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(72, 11, EnemyKind.KOOPA))
        g[7][70] = TileType.QUESTION_COIN

        // Jurang bumbung 3
        placePlatform(g, 8, 78, 80, TileType.HARD_BLOCK)
        for (c in 78..80) coins.add(c to 6)

        // Kuasa 2 (pertengahan) + tangga dojo
        g[8][87] = TileType.HARD_BLOCK
        g[8][88] = TileType.QUESTION_POWER
        g[8][89] = TileType.HARD_BLOCK
        placeStairs(g, 92, 4, ascending = true)
        placeStairs(g, 97, 4, ascending = false)
        enemies.add(Triple(90, 11, EnemyKind.KOOPA))
        enemies.add(Triple(102, 11, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.GOOMBA))

        // Jurang bumbung 4
        g[9][108] = TileType.HARD_BLOCK
        g[7][110] = TileType.HARD_BLOCK
        coins.add(108 to 7); coins.add(110 to 5)

        // Atap larian pecut malam
        placePlatform(g, 7, 117, 128, TileType.BRICK)
        g[7][122] = TileType.QUESTION_COIN
        for (c in 118..127) if (c % 2 == 0) coins.add(c to 5)
        enemies.add(Triple(119, 11, EnemyKind.KOOPA))
        enemies.add(Triple(123, 6, EnemyKind.KOOPA))
        enemies.add(Triple(128, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(132, 11, EnemyKind.KOOPA))
        placePipe(g, 133, 3)

        // Jurang bumbung 5
        placePlatform(g, 8, 138, 140, TileType.HARD_BLOCK)
        coins.add(138 to 6); coins.add(139 to 5); coins.add(140 to 6)

        // Benteng pengawal malam terakhir
        placePipe(g, 146, 3)
        enemies.add(Triple(151, 11, EnemyKind.KOOPA))
        enemies.add(Triple(155, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(159, 11, EnemyKind.KOOPA))
        enemies.add(Triple(163, 11, EnemyKind.KOOPA))

        placePlatform(g, 9, 168, 170, TileType.HARD_BLOCK)
        coins.add(168 to 7); coins.add(169 to 6); coins.add(170 to 7)

        placeStairs(g, 175, 6, ascending = true)
        val flagCol = 183
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 36,
            code = codeForIndex(36),
            title = "Bumbung Kampung Shinobi",
            subtitle = "Medium-Pro: lompatan atap sempit, graviti ringan & 19 pengawal",
            theme = MarioLevelTheme.SHINOBI_ROOFTOPS,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.84f,
                enemySpeedScale = 1.52f,
                timeLimitSeconds = 230f,
                badgeLabel = "Lincah Shinobi • 230s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-2: TEROWONG LOMBONG REL (Medium-Pro • Rel Licin • 225s)
    // =========================================================================
    private fun buildLevel38(): MarioLevelDef {
        val cols = 190
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Siling balak terowong lombong
        for (c in 6..162) g[0][c] = TileType.HARD_BLOCK

        // Jurang 4-5 petak dengan pijakan rel (selamat untuk graviti 1.08x + licin 0.42x)
        fillGround(g, 0, 23)
        fillGround(g, 28, 52)
        fillGround(g, 57, 81)
        fillGround(g, 86, 111)
        fillGround(g, 116, 141)
        fillGround(g, 146, 169)
        fillGround(g, 174, cols - 1)

        // Kuasa 1 (mulut terowong)
        g[9][7] = TileType.HARD_BLOCK
        g[9][8] = TileType.QUESTION_POWER
        g[9][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))
        placePipe(g, 20, 2)

        // Jurang rel 1
        g[10][25] = TileType.HARD_BLOCK
        g[10][26] = TileType.HARD_BLOCK
        coins.add(25 to 8); coins.add(26 to 8)

        // Sektor gerabak bijih 1
        placePlatform(g, 8, 31, 41, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        for (c in 32..40) coins.add(c to 6)
        enemies.add(Triple(33, 11, EnemyKind.KOOPA))
        enemies.add(Triple(37, 7, EnemyKind.KOOPA))
        enemies.add(Triple(42, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(46, 11, EnemyKind.KOOPA))
        placePipe(g, 49, 3)

        // Jurang rel 2
        g[10][54] = TileType.HARD_BLOCK
        g[9][55] = TileType.HARD_BLOCK
        coins.add(54 to 8); coins.add(55 to 7)

        // Koridor lombong emas
        placePipe(g, 60, 2)
        placePipe(g, 66, 3)
        enemies.add(Triple(63, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(70, 11, EnemyKind.KOOPA))
        enemies.add(Triple(74, 11, EnemyKind.KOOPA))
        enemies.add(Triple(78, 11, EnemyKind.GOOMBA))
        g[8][72] = TileType.QUESTION_COIN

        // Jurang rel 3
        g[10][83] = TileType.HARD_BLOCK
        g[10][84] = TileType.HARD_BLOCK
        coins.add(83 to 8); coins.add(84 to 8)

        // Kuasa 2 (pertengahan) + tangga balak
        g[9][90] = TileType.HARD_BLOCK
        g[9][91] = TileType.QUESTION_POWER
        g[9][92] = TileType.HARD_BLOCK
        placeStairs(g, 95, 3, ascending = true)
        placeStairs(g, 99, 3, ascending = false)
        enemies.add(Triple(94, 11, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.KOOPA))
        enemies.add(Triple(108, 11, EnemyKind.GOOMBA))

        // Jurang rel 4
        g[10][113] = TileType.HARD_BLOCK
        g[9][114] = TileType.HARD_BLOCK
        coins.add(113 to 8); coins.add(114 to 7)

        // Terowong bijih dalam
        placePlatform(g, 8, 120, 132, TileType.BRICK)
        g[8][126] = TileType.QUESTION_COIN
        for (c in 121..131) if (c % 2 == 1) coins.add(c to 6)
        enemies.add(Triple(122, 11, EnemyKind.KOOPA))
        enemies.add(Triple(127, 7, EnemyKind.KOOPA))
        enemies.add(Triple(132, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(136, 11, EnemyKind.KOOPA))
        placePipe(g, 138, 3)

        // Jurang rel 5
        g[10][143] = TileType.HARD_BLOCK
        g[10][144] = TileType.HARD_BLOCK
        coins.add(143 to 8); coins.add(144 to 8)

        // Laluan keluar lombong
        placePipe(g, 150, 3)
        enemies.add(Triple(155, 11, EnemyKind.KOOPA))
        enemies.add(Triple(159, 11, EnemyKind.KOOPA))
        enemies.add(Triple(163, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(166, 11, EnemyKind.KOOPA))

        g[10][171] = TileType.HARD_BLOCK
        g[10][172] = TileType.HARD_BLOCK
        coins.add(171 to 8); coins.add(172 to 8)

        placeStairs(g, 177, 6, ascending = true)
        val flagCol = 185
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 37,
            code = codeForIndex(37),
            title = "Terowong Lombong Rel",
            subtitle = "Medium-Pro: rel licin 0.42x, graviti 1.08x & 20 pengawal lombong",
            theme = MarioLevelTheme.MINE_RAIL_TUNNEL,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.08f,
                frictionScale = 0.42f,
                enemySpeedScale = 1.55f,
                timeLimitSeconds = 225f,
                badgeLabel = "Rel Licin • 225s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-3: TAMAN SARKAS TENGAH MALAM (Medium-Pro • Lantunan Sarkas • 220s)
    // =========================================================================
    private fun buildLevel39(): MarioLevelDef {
        val cols = 192
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 42, 60)
        fillGround(g, 84, 104)
        fillGround(g, 128, 148)
        fillGround(g, 170, cols - 1)

        // Kuasa 1 (pintu khemah sarkas)
        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.BRICK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))

        // Pentas sarkas terapung 1 (graviti 0.76x + angin dorong +4.2)
        placePlatform(g, 10, 23, 26, TileType.HARD_BLOCK)
        coins.add(24 to 8); coins.add(25 to 8)
        placePlatform(g, 6, 29, 34, TileType.BRICK)
        g[6][31] = TileType.QUESTION_COIN
        enemies.add(Triple(31, 5, EnemyKind.KOOPA))
        placePlatform(g, 9, 36, 39, TileType.HARD_BLOCK)
        coins.add(37 to 7); coins.add(38 to 7)

        // Gelanggang tengah 1
        placePipe(g, 45, 3)
        enemies.add(Triple(49, 11, EnemyKind.KOOPA))
        enemies.add(Triple(53, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(57, 11, EnemyKind.KOOPA))
        g[8][52] = TileType.QUESTION_COIN

        // Pentas sarkas terapung 2
        placePlatform(g, 9, 63, 66, TileType.HARD_BLOCK)
        coins.add(64 to 7); coins.add(65 to 7)
        placePlatform(g, 5, 69, 75, TileType.BRICK)
        for (c in 70..74) coins.add(c to 3)
        enemies.add(Triple(71, 4, EnemyKind.KOOPA))
        enemies.add(Triple(74, 4, EnemyKind.GOOMBA))
        placePlatform(g, 8, 78, 81, TileType.HARD_BLOCK)
        coins.add(79 to 6); coins.add(80 to 6)

        // Gelanggang tengah 2 + Kuasa 2 (pertengahan)
        g[8][88] = TileType.HARD_BLOCK
        g[8][89] = TileType.QUESTION_POWER
        g[8][90] = TileType.HARD_BLOCK
        placeStairs(g, 93, 4, ascending = true)
        placeStairs(g, 98, 4, ascending = false)
        enemies.add(Triple(91, 11, EnemyKind.KOOPA))
        enemies.add(Triple(102, 11, EnemyKind.KOOPA))

        // Pentas sarkas terapung 3
        placePlatform(g, 10, 107, 110, TileType.HARD_BLOCK)
        coins.add(108 to 8); coins.add(109 to 8)
        placePlatform(g, 6, 113, 119, TileType.BRICK)
        g[6][116] = TileType.QUESTION_COIN
        enemies.add(Triple(115, 5, EnemyKind.KOOPA))
        enemies.add(Triple(118, 5, EnemyKind.GOOMBA))
        placePlatform(g, 9, 122, 125, TileType.HARD_BLOCK)
        coins.add(123 to 7); coins.add(124 to 7)

        // Gelanggang tengah 3
        placePipe(g, 131, 3)
        placePipe(g, 138, 4)
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        enemies.add(Triple(142, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(145, 11, EnemyKind.KOOPA))

        // Pentas akrobatik akhir
        placePlatform(g, 9, 151, 154, TileType.HARD_BLOCK)
        coins.add(152 to 7); coins.add(153 to 7)
        placePlatform(g, 6, 157, 162, TileType.BRICK)
        for (c in 158..161) coins.add(c to 4)
        enemies.add(Triple(159, 5, EnemyKind.KOOPA))
        placePlatform(g, 8, 164, 167, TileType.HARD_BLOCK)
        coins.add(165 to 6); coins.add(166 to 6)

        enemies.add(Triple(173, 11, EnemyKind.KOOPA))
        enemies.add(Triple(175, 11, EnemyKind.GOOMBA))
        placeStairs(g, 177, 7, ascending = true)
        val flagCol = 186
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 38,
            code = codeForIndex(38),
            title = "Taman Sarkas Tengah Malam",
            subtitle = "Medium-Pro: graviti sarkas 0.76x, angin dorong +4.2 & 20 musuh",
            theme = MarioLevelTheme.MIDNIGHT_CIRCUS,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.76f,
                windAccel = 4.2f,
                enemySpeedScale = 1.58f,
                timeLimitSeconds = 220f,
                badgeLabel = "Lantunan Sarkas • 220s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-4: KOTA MAGNETIK TERBALIK (Medium-Pro • Tarikan Magnet • 215s)
    // =========================================================================
    private fun buildLevel40(): MarioLevelDef {
        val cols = 194
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 22)
        fillGround(g, 28, 50)
        fillGround(g, 56, 79)
        fillGround(g, 85, 109)
        fillGround(g, 115, 139)
        fillGround(g, 145, 168)
        fillGround(g, 174, cols - 1)

        // Kuasa 1 (pintu kota magnet)
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))
        placePipe(g, 19, 3)

        // Jurang magnet 1
        placePlatform(g, 9, 24, 26, TileType.HARD_BLOCK)
        coins.add(24 to 7); coins.add(25 to 6); coins.add(26 to 7)

        // Sektor kutub utara
        placePlatform(g, 8, 31, 41, TileType.BRICK)
        g[8][36] = TileType.QUESTION_COIN
        for (c in 32..40) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(33, 11, EnemyKind.KOOPA))
        enemies.add(Triple(37, 7, EnemyKind.KOOPA))
        enemies.add(Triple(42, 11, EnemyKind.GOOMBA))
        placePipe(g, 46, 3)

        // Jurang magnet 2
        g[9][52] = TileType.HARD_BLOCK
        g[8][54] = TileType.HARD_BLOCK
        coins.add(52 to 7); coins.add(54 to 6)

        // Lorong elektromagnet
        placePipe(g, 59, 3)
        placePipe(g, 66, 4)
        enemies.add(Triple(63, 11, EnemyKind.KOOPA))
        enemies.add(Triple(70, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(74, 11, EnemyKind.KOOPA))
        enemies.add(Triple(77, 11, EnemyKind.KOOPA))
        g[7][72] = TileType.QUESTION_COIN

        // Jurang magnet 3
        placePlatform(g, 9, 81, 83, TileType.HARD_BLOCK)
        coins.add(81 to 7); coins.add(82 to 6); coins.add(83 to 7)

        // Kuasa 2 (pertengahan) + menara kutub
        g[8][89] = TileType.HARD_BLOCK
        g[8][90] = TileType.QUESTION_POWER
        g[8][91] = TileType.HARD_BLOCK
        placeStairs(g, 94, 4, ascending = true)
        placeStairs(g, 99, 4, ascending = false)
        enemies.add(Triple(92, 11, EnemyKind.KOOPA))
        enemies.add(Triple(104, 11, EnemyKind.KOOPA))
        enemies.add(Triple(107, 11, EnemyKind.GOOMBA))

        // Jurang magnet 4
        g[9][111] = TileType.HARD_BLOCK
        g[7][113] = TileType.HARD_BLOCK
        coins.add(111 to 7); coins.add(113 to 5)

        // Dataran keluli licin 0.40x + tarikan -5.2
        placePlatform(g, 7, 119, 131, TileType.BRICK)
        g[7][125] = TileType.QUESTION_COIN
        for (c in 120..130) if (c % 2 == 1) coins.add(c to 5)
        enemies.add(Triple(121, 11, EnemyKind.KOOPA))
        enemies.add(Triple(126, 6, EnemyKind.KOOPA))
        enemies.add(Triple(131, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        placePipe(g, 136, 3)

        // Jurang magnet 5
        placePlatform(g, 8, 141, 143, TileType.HARD_BLOCK)
        coins.add(141 to 6); coins.add(142 to 5); coins.add(143 to 6)

        // Zon gegelung akhir
        placePipe(g, 149, 3)
        enemies.add(Triple(154, 11, EnemyKind.KOOPA))
        enemies.add(Triple(158, 11, EnemyKind.KOOPA))
        enemies.add(Triple(162, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(165, 11, EnemyKind.KOOPA))

        placePlatform(g, 9, 170, 172, TileType.HARD_BLOCK)
        coins.add(170 to 7); coins.add(171 to 6); coins.add(172 to 7)

        placeStairs(g, 178, 7, ascending = true)
        val flagCol = 188
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 39,
            code = codeForIndex(39),
            title = "Kota Magnetik Terbalik",
            subtitle = "Medium-Pro: tarikan magnet -5.2, keluli licin 0.40x & 215s!",
            theme = MarioLevelTheme.MAGNETIC_CITY,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = -5.2f,
                frictionScale = 0.40f,
                enemySpeedScale = 1.60f,
                timeLimitSeconds = 215f,
                badgeLabel = "Tarikan Magnet • 215s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-5: BANJARAN AURORA KUTUB (Medium-Pro • Ais Aurora • BGM Bos ke-7!)
    // =========================================================================
    private fun buildLevel41(): MarioLevelDef {
        val cols = 196
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 24)
        fillGround(g, 29, 53)
        fillGround(g, 58, 82)
        fillGround(g, 87, 112)
        fillGround(g, 117, 142)
        fillGround(g, 147, 171)
        fillGround(g, 176, cols - 1)

        // Kuasa 1 (puncak glasier)
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(14, 11, EnemyKind.KOOPA))
        enemies.add(Triple(18, 11, EnemyKind.GOOMBA))
        placePipe(g, 21, 2)

        // Jurang glasier 1 (selamat untuk ais 0.28x + angin -4.6)
        placePlatform(g, 9, 26, 27, TileType.HARD_BLOCK)
        coins.add(26 to 7); coins.add(27 to 7)

        // Permatang aurora 1
        placePlatform(g, 8, 33, 43, TileType.BRICK)
        g[8][38] = TileType.QUESTION_COIN
        for (c in 34..42) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(35, 11, EnemyKind.KOOPA))
        enemies.add(Triple(39, 7, EnemyKind.KOOPA))
        enemies.add(Triple(44, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(48, 11, EnemyKind.KOOPA))
        placePipe(g, 50, 3)

        // Jurang glasier 2
        placePlatform(g, 9, 55, 56, TileType.HARD_BLOCK)
        coins.add(55 to 7); coins.add(56 to 7)

        // Lereng ais berkembar
        placePipe(g, 61, 3)
        placePipe(g, 68, 4)
        enemies.add(Triple(65, 11, EnemyKind.KOOPA))
        enemies.add(Triple(72, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(76, 11, EnemyKind.KOOPA))
        enemies.add(Triple(79, 11, EnemyKind.KOOPA))
        g[7][74] = TileType.QUESTION_COIN

        // Jurang glasier 3
        placePlatform(g, 9, 84, 85, TileType.HARD_BLOCK)
        coins.add(84 to 7); coins.add(85 to 7)

        // Kuasa 2 (pertengahan) + tangga ais
        g[8][91] = TileType.HARD_BLOCK
        g[8][92] = TileType.QUESTION_POWER
        g[8][93] = TileType.HARD_BLOCK
        placeStairs(g, 96, 4, ascending = true)
        placeStairs(g, 101, 4, ascending = false)
        enemies.add(Triple(94, 11, EnemyKind.KOOPA))
        enemies.add(Triple(106, 11, EnemyKind.KOOPA))
        enemies.add(Triple(109, 11, EnemyKind.GOOMBA))

        // Jurang glasier 4
        placePlatform(g, 9, 114, 115, TileType.HARD_BLOCK)
        coins.add(114 to 7); coins.add(115 to 7)

        // Jambatan cermin kutub
        placePlatform(g, 7, 121, 134, TileType.BRICK)
        g[7][127] = TileType.QUESTION_COIN
        for (c in 122..133) if (c % 2 == 1) coins.add(c to 5)
        enemies.add(Triple(123, 11, EnemyKind.KOOPA))
        enemies.add(Triple(128, 6, EnemyKind.KOOPA))
        enemies.add(Triple(133, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(137, 11, EnemyKind.KOOPA))
        placePipe(g, 139, 3)

        // Jurang glasier 5
        placePlatform(g, 9, 144, 145, TileType.HARD_BLOCK)
        coins.add(144 to 7); coins.add(145 to 7)

        // Kemuncak aurora akhir
        placePipe(g, 151, 3)
        enemies.add(Triple(156, 11, EnemyKind.KOOPA))
        enemies.add(Triple(160, 11, EnemyKind.KOOPA))
        enemies.add(Triple(164, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(168, 11, EnemyKind.KOOPA))

        placePlatform(g, 9, 173, 174, TileType.HARD_BLOCK)
        coins.add(173 to 7); coins.add(174 to 7)

        placeStairs(g, 179, 7, ascending = true)
        val flagCol = 190
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 40,
            code = codeForIndex(40),
            title = "Banjaran Aurora Kutub",
            subtitle = "Medium-Pro: ais licin 0.28x, angin kutub -4.6 & masa 210s!",
            theme = MarioLevelTheme.POLAR_AURORA_PEAKS,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.28f,
                windAccel = -4.6f,
                enemySpeedScale = 1.62f,
                timeLimitSeconds = 210f,
                badgeLabel = "Ais Aurora • 210s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-6: BANDAR BLOK MAINAN (Medium-Pro • Pecutan Blok • 210s)
    // =========================================================================
    private fun buildLevel42(): MarioLevelDef {
        val cols = 196
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 20)
        fillGround(g, 42, 60)
        fillGround(g, 84, 104)
        fillGround(g, 128, 148)
        fillGround(g, 172, cols - 1)

        // Kuasa 1 (gerbang blok mainan)
        g[8][7] = TileType.BRICK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.BRICK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))

        // Menara blok terapung 1 (graviti 0.78x + angin tolak +5.0)
        placePlatform(g, 10, 23, 26, TileType.HARD_BLOCK)
        coins.add(24 to 8); coins.add(25 to 8)
        placePlatform(g, 7, 29, 34, TileType.BRICK)
        g[7][31] = TileType.QUESTION_COIN
        enemies.add(Triple(31, 6, EnemyKind.KOOPA))
        placePlatform(g, 9, 36, 39, TileType.HARD_BLOCK)
        coins.add(37 to 7); coins.add(38 to 7)

        // Pulau blok 1
        placePipe(g, 45, 3)
        enemies.add(Triple(49, 11, EnemyKind.KOOPA))
        enemies.add(Triple(53, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(57, 11, EnemyKind.KOOPA))
        g[8][52] = TileType.QUESTION_COIN

        // Menara blok terapung 2
        placePlatform(g, 9, 63, 66, TileType.HARD_BLOCK)
        coins.add(64 to 7); coins.add(65 to 7)
        placePlatform(g, 6, 69, 75, TileType.BRICK)
        for (c in 70..74) coins.add(c to 4)
        enemies.add(Triple(71, 5, EnemyKind.KOOPA))
        enemies.add(Triple(74, 5, EnemyKind.KOOPA))
        placePlatform(g, 8, 78, 81, TileType.HARD_BLOCK)
        coins.add(79 to 6); coins.add(80 to 6)

        // Pulau blok 2 + Kuasa 2 (pertengahan)
        g[8][88] = TileType.HARD_BLOCK
        g[8][89] = TileType.QUESTION_POWER
        g[8][90] = TileType.HARD_BLOCK
        placeStairs(g, 93, 4, ascending = true)
        placeStairs(g, 98, 4, ascending = false)
        enemies.add(Triple(91, 11, EnemyKind.KOOPA))
        enemies.add(Triple(102, 11, EnemyKind.KOOPA))

        // Menara blok terapung 3
        placePlatform(g, 10, 107, 110, TileType.HARD_BLOCK)
        coins.add(108 to 8); coins.add(109 to 8)
        placePlatform(g, 6, 113, 119, TileType.BRICK)
        g[6][116] = TileType.QUESTION_COIN
        enemies.add(Triple(115, 5, EnemyKind.GOOMBA))
        enemies.add(Triple(118, 5, EnemyKind.KOOPA))
        placePlatform(g, 9, 122, 125, TileType.HARD_BLOCK)
        coins.add(123 to 7); coins.add(124 to 7)

        // Pulau blok 3
        placePipe(g, 131, 3)
        placePipe(g, 138, 4)
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        enemies.add(Triple(142, 11, EnemyKind.KOOPA))
        enemies.add(Triple(145, 11, EnemyKind.GOOMBA))

        // Jambatan blok warna terakhir
        placePlatform(g, 9, 151, 154, TileType.HARD_BLOCK)
        coins.add(152 to 7); coins.add(153 to 7)
        placePlatform(g, 6, 157, 162, TileType.BRICK)
        for (c in 158..161) coins.add(c to 4)
        enemies.add(Triple(159, 5, EnemyKind.KOOPA))
        enemies.add(Triple(161, 5, EnemyKind.GOOMBA))
        placePlatform(g, 8, 165, 169, TileType.HARD_BLOCK)
        coins.add(166 to 6); coins.add(168 to 6)

        enemies.add(Triple(175, 11, EnemyKind.KOOPA))
        enemies.add(Triple(178, 11, EnemyKind.KOOPA))
        placeStairs(g, 181, 7, ascending = true)
        val flagCol = 190
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 41,
            code = codeForIndex(41),
            title = "Bandar Blok Mainan",
            subtitle = "Medium-Pro: pecutan angin +5.0, pijakan blok kecil & 210s!",
            theme = MarioLevelTheme.TOY_BLOCK_TOWN,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.78f,
                windAccel = 5.0f,
                enemySpeedScale = 1.64f,
                timeLimitSeconds = 210f,
                badgeLabel = "Pecutan Blok • 210s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-7: GURUN JAM PASIR RIBUT (Medium-Pro • Ribut Pasir -6.2 • 200s)
    // =========================================================================
    private fun buildLevel43(): MarioLevelDef {
        val cols = 198
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Pulau gurun dengan jurang 5 petak + pijakan tengah mesra angin lawan -6.2
        fillGround(g, 0, 21)
        fillGround(g, 27, 49)
        fillGround(g, 55, 78)
        fillGround(g, 84, 107)
        fillGround(g, 113, 137)
        fillGround(g, 143, 167)
        fillGround(g, 173, cols - 1)

        // Kuasa 1 (pos gurun)
        g[8][7] = TileType.HARD_BLOCK
        g[8][8] = TileType.QUESTION_POWER
        g[8][9] = TileType.HARD_BLOCK
        enemies.add(Triple(13, 11, EnemyKind.KOOPA))
        enemies.add(Triple(17, 11, EnemyKind.GOOMBA))
        placePipe(g, 19, 2)

        // Jurang pasir 1
        placePlatform(g, 9, 23, 25, TileType.HARD_BLOCK)
        coins.add(23 to 7); coins.add(24 to 6); coins.add(25 to 7)

        // Bukit jam pasir 1
        placePlatform(g, 8, 30, 40, TileType.BRICK)
        g[8][35] = TileType.QUESTION_COIN
        enemies.add(Triple(32, 11, EnemyKind.KOOPA))
        enemies.add(Triple(36, 7, EnemyKind.KOOPA))
        enemies.add(Triple(41, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(45, 11, EnemyKind.KOOPA))
        placePipe(g, 47, 3)

        // Jurang pasir 2
        placePlatform(g, 9, 51, 53, TileType.HARD_BLOCK)
        coins.add(51 to 7); coins.add(52 to 6); coins.add(53 to 7)

        // Kubu ribut pasir
        placePipe(g, 58, 3)
        placePipe(g, 65, 4)
        enemies.add(Triple(62, 11, EnemyKind.KOOPA))
        enemies.add(Triple(69, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(73, 11, EnemyKind.KOOPA))
        enemies.add(Triple(76, 11, EnemyKind.KOOPA))
        g[7][71] = TileType.QUESTION_COIN

        // Jurang pasir 3
        placePlatform(g, 9, 80, 82, TileType.HARD_BLOCK)
        coins.add(80 to 7); coins.add(81 to 6); coins.add(82 to 7)

        // Kuasa 2 (pertengahan) + tangga piramid ribut
        g[8][88] = TileType.HARD_BLOCK
        g[8][89] = TileType.QUESTION_POWER
        g[8][90] = TileType.HARD_BLOCK
        placeStairs(g, 93, 4, ascending = true)
        placeStairs(g, 98, 4, ascending = false)
        enemies.add(Triple(91, 11, EnemyKind.KOOPA))
        enemies.add(Triple(103, 11, EnemyKind.KOOPA))
        enemies.add(Triple(105, 11, EnemyKind.GOOMBA))

        // Jurang pasir 4
        placePlatform(g, 9, 109, 111, TileType.HARD_BLOCK)
        coins.add(109 to 7); coins.add(110 to 6); coins.add(111 to 7)

        // Dataran pasir deras
        placePlatform(g, 7, 117, 129, TileType.BRICK)
        g[7][123] = TileType.QUESTION_COIN
        for (c in 118..128) if (c % 2 == 0) coins.add(c to 5)
        enemies.add(Triple(119, 11, EnemyKind.KOOPA))
        enemies.add(Triple(124, 6, EnemyKind.KOOPA))
        enemies.add(Triple(129, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(133, 11, EnemyKind.KOOPA))
        placePipe(g, 134, 3)

        // Jurang pasir 5
        placePlatform(g, 8, 139, 141, TileType.HARD_BLOCK)
        coins.add(139 to 6); coins.add(140 to 5); coins.add(141 to 6)

        // Pertahanan ribut terakhir
        placePipe(g, 147, 3)
        enemies.add(Triple(152, 11, EnemyKind.KOOPA))
        enemies.add(Triple(156, 11, EnemyKind.KOOPA))
        enemies.add(Triple(160, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(164, 11, EnemyKind.KOOPA))

        placePlatform(g, 9, 169, 171, TileType.HARD_BLOCK)
        coins.add(169 to 7); coins.add(170 to 6); coins.add(171 to 7)

        placeStairs(g, 178, 7, ascending = true)
        val flagCol = 190
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 42,
            code = codeForIndex(42),
            title = "Gurun Jam Pasir Ribut",
            subtitle = "Medium-Pro: angin ribut paling kuat -6.2, 22 musuh & 200s!",
            theme = MarioLevelTheme.HOURGLASS_SANDSTORM,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = -6.2f,
                enemySpeedScale = 1.66f,
                timeLimitSeconds = 200f,
                badgeLabel = "Ribut Pasir • 200s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-8: REAKTOR TERAS MATAHARI (Medium-Pro • Gelombang Suria • BGM Bos ke-7!)
    // =========================================================================
    private fun buildLevel44(): MarioLevelDef {
        val cols = 202
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        fillGround(g, 0, 19)
        fillGround(g, 25, 46)
        fillGround(g, 53, 74)
        fillGround(g, 81, 103)
        fillGround(g, 110, 132)
        fillGround(g, 139, 161)
        fillGround(g, 168, 181)
        fillGround(g, 187, cols - 1)

        // Kuasa 1 (pintu reaktor)
        g[8][6] = TileType.HARD_BLOCK
        g[8][7] = TileType.QUESTION_POWER
        g[8][8] = TileType.HARD_BLOCK
        enemies.add(Triple(12, 11, EnemyKind.KOOPA))
        enemies.add(Triple(15, 11, EnemyKind.GOOMBA))
        placePipe(g, 17, 2)

        // Jurang plasma suria 1
        g[9][21] = TileType.HARD_BLOCK
        g[8][23] = TileType.HARD_BLOCK
        coins.add(21 to 7); coins.add(23 to 6)

        // Sektor suar suria 1
        placePlatform(g, 8, 28, 38, TileType.BRICK)
        g[8][33] = TileType.QUESTION_COIN
        enemies.add(Triple(30, 11, EnemyKind.KOOPA))
        enemies.add(Triple(34, 7, EnemyKind.KOOPA))
        enemies.add(Triple(39, 11, EnemyKind.GOOMBA))
        placePipe(g, 42, 3)

        // Jurang plasma suria 2
        g[9][48] = TileType.HARD_BLOCK
        g[7][50] = TileType.HARD_BLOCK
        g[9][51] = TileType.HARD_BLOCK
        coins.add(48 to 7); coins.add(50 to 5)

        // Koridor teras panas
        placePipe(g, 56, 3)
        placePipe(g, 63, 4)
        enemies.add(Triple(60, 11, EnemyKind.KOOPA))
        enemies.add(Triple(67, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(71, 11, EnemyKind.KOOPA))
        g[7][68] = TileType.QUESTION_COIN

        // Jurang plasma suria 3
        g[9][76] = TileType.HARD_BLOCK
        g[8][78] = TileType.HARD_BLOCK
        g[9][79] = TileType.HARD_BLOCK
        coins.add(76 to 7); coins.add(78 to 6)

        // Kuasa 2 (pertengahan) + tangga reaktor
        g[8][85] = TileType.HARD_BLOCK
        g[8][86] = TileType.QUESTION_POWER
        g[8][87] = TileType.HARD_BLOCK
        placeStairs(g, 90, 4, ascending = true)
        placeStairs(g, 95, 4, ascending = false)
        enemies.add(Triple(88, 11, EnemyKind.KOOPA))
        enemies.add(Triple(99, 11, EnemyKind.KOOPA))
        enemies.add(Triple(101, 11, EnemyKind.GOOMBA))

        // Jurang plasma suria 4
        g[9][105] = TileType.HARD_BLOCK
        g[7][107] = TileType.HARD_BLOCK
        g[8][108] = TileType.HARD_BLOCK
        coins.add(105 to 7); coins.add(107 to 5)

        // Jambatan gelombang suria (+5.4 dorong + 0.40x licin)
        placePlatform(g, 7, 114, 125, TileType.BRICK)
        g[7][119] = TileType.QUESTION_COIN
        for (c in 115..124) if (c % 2 == 0) coins.add(c to 5)
        enemies.add(Triple(115, 11, EnemyKind.KOOPA))
        enemies.add(Triple(120, 6, EnemyKind.KOOPA))
        enemies.add(Triple(124, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(128, 11, EnemyKind.KOOPA))
        placePipe(g, 130, 3)

        // Jurang plasma suria 5
        g[9][134] = TileType.HARD_BLOCK
        g[8][136] = TileType.HARD_BLOCK
        g[9][137] = TileType.HARD_BLOCK
        coins.add(134 to 7); coins.add(136 to 6)

        // Sektor penyejuk reaktor
        placePipe(g, 142, 3)
        enemies.add(Triple(147, 11, EnemyKind.KOOPA))
        enemies.add(Triple(151, 11, EnemyKind.KOOPA))
        enemies.add(Triple(155, 11, EnemyKind.GOOMBA))
        placePipe(g, 158, 4)

        // Jurang plasma suria 6
        g[9][163] = TileType.HARD_BLOCK
        g[7][165] = TileType.HARD_BLOCK
        g[8][166] = TileType.HARD_BLOCK
        coins.add(163 to 7); coins.add(165 to 5)

        // Bilik teras akhir
        enemies.add(Triple(171, 11, EnemyKind.KOOPA))
        enemies.add(Triple(175, 11, EnemyKind.KOOPA))
        enemies.add(Triple(179, 11, EnemyKind.GOOMBA))

        g[9][183] = TileType.HARD_BLOCK
        g[8][185] = TileType.HARD_BLOCK
        coins.add(183 to 7); coins.add(185 to 6)

        placeStairs(g, 189, 6, ascending = true)
        val flagCol = 197
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 43,
            code = codeForIndex(43),
            title = "Reaktor Teras Matahari",
            subtitle = "Medium-Pro: gelombang suria +5.4, 7 jurang plasma & 190s!",
            theme = MarioLevelTheme.SOLAR_CORE_REACTOR,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                windAccel = 5.4f,
                frictionScale = 0.40f,
                enemySpeedScale = 1.74f,
                timeLimitSeconds = 190f,
                badgeLabel = "Gelombang Suria • 190s"
            )
        )
    }

    // =========================================================================
    // WORLD 5-9: ISTANA MAHARAJA KOSMOS (Penamat W5 • Medium-Pro • 175s • BGM Bos ke-7!)
    // =========================================================================
    private fun buildLevel45(): MarioLevelDef {
        val cols = 214
        val g = createEmptyGrid(cols)
        val coins = mutableListOf<Pair<Int, Int>>()
        val enemies = mutableListOf<Triple<Int, Int, EnemyKind>>()

        // Siling istana kosmos berselang
        for (c in 10..54) g[0][c] = TileType.HARD_BLOCK
        for (c in 78..130) g[0][c] = TileType.HARD_BLOCK
        for (c in 154..188) g[0][c] = TileType.HARD_BLOCK

        // 9 pulau kristal kosmos atas jurang lohong hitam
        fillGround(g, 0, 18)
        fillGround(g, 24, 42)
        fillGround(g, 49, 67)
        fillGround(g, 74, 93)
        fillGround(g, 100, 120)
        fillGround(g, 127, 146)
        fillGround(g, 153, 172)
        fillGround(g, 179, 192)
        fillGround(g, 197, cols - 1)

        // Kuasa 1 (gerbang kosmos)
        g[9][6] = TileType.HARD_BLOCK
        g[9][7] = TileType.QUESTION_POWER
        g[9][8] = TileType.HARD_BLOCK
        enemies.add(Triple(12, 11, EnemyKind.KOOPA))
        placePipe(g, 15, 2)

        // Jurang lohong hitam 1 (selamat untuk graviti 1.08x + angin -4.2)
        g[10][20] = TileType.HARD_BLOCK
        g[9][22] = TileType.HARD_BLOCK
        coins.add(20 to 8); coins.add(22 to 7)

        // Sektor pengawal kosmos 1
        placePlatform(g, 8, 27, 36, TileType.BRICK)
        g[8][32] = TileType.QUESTION_COIN
        enemies.add(Triple(28, 11, EnemyKind.KOOPA))
        enemies.add(Triple(32, 7, EnemyKind.KOOPA))
        enemies.add(Triple(36, 11, EnemyKind.GOOMBA))
        placePipe(g, 39, 3)

        // Jurang lohong hitam 2
        g[10][44] = TileType.HARD_BLOCK
        g[9][46] = TileType.HARD_BLOCK
        g[10][47] = TileType.HARD_BLOCK
        coins.add(44 to 8); coins.add(46 to 7)

        // Sektor pengawal kosmos 2
        placePipe(g, 52, 3)
        enemies.add(Triple(56, 11, EnemyKind.KOOPA))
        enemies.add(Triple(60, 11, EnemyKind.KOOPA))
        enemies.add(Triple(64, 11, EnemyKind.GOOMBA))
        g[8][58] = TileType.QUESTION_COIN

        // Jurang lohong hitam 3
        g[10][69] = TileType.HARD_BLOCK
        g[9][71] = TileType.HARD_BLOCK
        g[10][72] = TileType.HARD_BLOCK
        coins.add(69 to 8); coins.add(71 to 7)

        // Tangga graviti kosmos
        placeStairs(g, 77, 4, ascending = true)
        placeStairs(g, 82, 4, ascending = false)
        enemies.add(Triple(87, 11, EnemyKind.KOOPA))
        enemies.add(Triple(90, 11, EnemyKind.KOOPA))
        enemies.add(Triple(92, 11, EnemyKind.GOOMBA))

        // Jurang lohong hitam 4
        g[10][95] = TileType.HARD_BLOCK
        g[9][97] = TileType.HARD_BLOCK
        g[10][98] = TileType.HARD_BLOCK
        coins.add(95 to 8); coins.add(97 to 7)

        // Kuasa 2 (pertengahan terakhir!) + balai kosmos
        placePipe(g, 103, 3)
        g[9][108] = TileType.HARD_BLOCK
        g[9][109] = TileType.QUESTION_POWER
        g[9][110] = TileType.HARD_BLOCK
        placePlatform(g, 6, 112, 117, TileType.BRICK)
        for (c in 112..117) coins.add(c to 4)
        enemies.add(Triple(112, 11, EnemyKind.KOOPA))
        enemies.add(Triple(115, 11, EnemyKind.KOOPA))
        enemies.add(Triple(118, 11, EnemyKind.GOOMBA))

        // Jurang lohong hitam 5
        g[10][122] = TileType.HARD_BLOCK
        g[9][124] = TileType.HARD_BLOCK
        g[10][125] = TileType.HARD_BLOCK
        coins.add(122 to 8); coins.add(124 to 7)

        // Benteng elit Maharaja Kosmos
        placePipe(g, 130, 3)
        enemies.add(Triple(135, 11, EnemyKind.KOOPA))
        enemies.add(Triple(138, 11, EnemyKind.GOOMBA))
        enemies.add(Triple(141, 11, EnemyKind.KOOPA))
        placePipe(g, 143, 4)

        // Jurang lohong hitam 6
        g[10][148] = TileType.HARD_BLOCK
        g[9][150] = TileType.HARD_BLOCK
        g[10][151] = TileType.HARD_BLOCK
        coins.add(148 to 8); coins.add(150 to 7)

        // Dewan singgahsana bintang
        placePlatform(g, 8, 156, 168, TileType.BRICK)
        for (c in 157..167) if (c % 2 == 0) coins.add(c to 6)
        enemies.add(Triple(157, 11, EnemyKind.KOOPA))
        enemies.add(Triple(161, 7, EnemyKind.KOOPA))
        enemies.add(Triple(165, 11, EnemyKind.KOOPA))
        enemies.add(Triple(169, 11, EnemyKind.GOOMBA))

        // Jurang lohong hitam 7
        g[10][174] = TileType.HARD_BLOCK
        g[9][176] = TileType.HARD_BLOCK
        g[10][177] = TileType.HARD_BLOCK
        coins.add(174 to 8); coins.add(176 to 7)

        // Barisan pengawal elit terakhir
        enemies.add(Triple(181, 11, EnemyKind.KOOPA))
        enemies.add(Triple(184, 11, EnemyKind.KOOPA))
        enemies.add(Triple(187, 11, EnemyKind.KOOPA))
        enemies.add(Triple(190, 11, EnemyKind.GOOMBA))

        // Lompatan terakhir ke tiang bendera penamat World 5
        g[10][194] = TileType.HARD_BLOCK
        g[9][195] = TileType.HARD_BLOCK
        coins.add(194 to 8); coins.add(195 to 7)

        placeStairs(g, 199, 6, ascending = true)
        val flagCol = 208
        g[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 44,
            code = codeForIndex(44),
            title = "Istana Maharaja Kosmos",
            subtitle = "Penamat W5 (Medium-Pro): 8 jurang lohong hitam, musuh kilat & 175s!",
            theme = MarioLevelTheme.COSMIC_EMPEROR_PALACE,
            widthCols = cols,
            heightRows = ROWS,
            flagCol = flagCol,
            tiles = g.map { it.toList() },
            initialCoins = coins,
            initialEnemies = enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.08f,
                frictionScale = 0.38f,
                windAccel = -4.2f,
                enemySpeedScale = 1.88f,
                timeLimitSeconds = 175f,
                badgeLabel = "Penamat W5 • 175s"
            )
        )
    }
}
