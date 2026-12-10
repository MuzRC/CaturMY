package com.muzrc.caturmy.mario.worlds.world1

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.ROWS
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World1Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel1(),   // 1-1 Padang Hijau
        buildLevel2(),   // 1-2 Gua Bawah Tanah
        buildLevel3(),   // 1-3 Kubu Lava
        buildLevel4(),   // 1-4 Jambatan Awan
        buildLevel5(),   // 1-5 Gurun Piramid
        buildLevel6(),   // 1-6 Dunia Salji
        buildLevel7(),   // 1-7 Gua Kristal Gelap
        buildLevel8(),   // 1-8 Hutan Rimba Malam
        buildLevel9()    // 1-9 Istana Lava Akhir (Penamat World 1)
    )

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

}
