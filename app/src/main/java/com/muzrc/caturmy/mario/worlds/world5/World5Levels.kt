package com.muzrc.caturmy.mario.worlds.world5

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.ROWS
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World5Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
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
