package com.muzrc.caturmy.mario

object MarioLevels {

    const val ROWS = 14 // Row 0..13 (Row 12 & 13 = lantai utama)
    const val LEVELS_PER_WORLD = 9
    const val TOTAL_LEVELS = 18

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
            buildLevel18()   // 2-9 Teras Galaksi Akhir (Penamat World 2)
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
}
