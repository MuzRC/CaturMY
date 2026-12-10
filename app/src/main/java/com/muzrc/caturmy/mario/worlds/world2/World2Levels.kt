package com.muzrc.caturmy.mario.worlds.world2

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World2Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel1(),   // 2-1 Lautan Dalam (~2m • 1 CP)
        buildLevel2(),   // 2-2 Stesen Angkasa (~2m • 1 CP)
        buildLevel3(),   // 2-3 Kubu Naga (~2m • 1 CP)
        buildLevel4(),   // 2-4 Bandar Siber (~2m • 1 CP)
        buildLevel5(),   // 2-5 Kilang Jam Tembaga (Mini Bos Jentera Tembaga 10 HP • 2 CP)
        buildLevel6(),   // 2-6 Paya Asid (~2m • 1 CP)
        buildLevel7(),   // 2-7 Menara Guruh (~2m • 1 CP)
        buildLevel8(),   // 2-8 Taman Sakura (~2m • 1 CP)
        buildLevel9()    // 2-9 Teras Galaksi (Big Bos Penjaga Galaksi 14 HP • 2 CP)
    )

    // =========================================================================
    // WORLD 2-1: LAUTAN DALAM (~2 Minit • 510 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel1(): MarioLevelDef {
        val totalCols = 510
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2, 3))           // -> 72
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 124
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 165
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 221
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 251
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 269 (CP1 @ 257)
        c = b.segSplitBridge(c, spans = 4)                              // -> 320
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 368
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 409
        c = b.segSprintHops(c, hops = 4)                                // -> 460
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 9,
            code = codeForIndex(9),
            title = "Lautan Dalam",
            subtitle = "Terumbu karang dasar laut dengan apungan graviti ringan!",
            theme = MarioLevelTheme.DEEP_OCEAN,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.68f,
                frictionScale = 0.85f,
                enemySpeedScale = 1.05f,
                timeLimitSeconds = 270f,
                badgeLabel = "Dalam Laut • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 2-2: STESEN ANGKASA (~2 Minit • 510 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel2(): MarioLevelDef {
        val totalCols = 510
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 69
        c = b.segSplitBridge(c, spans = 4)                              // -> 120
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 172
        c = b.segSprintHops(c, hops = 4)                                // -> 223
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 254
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 272 (CP1 @ 260)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2))           // -> 316
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 364
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)// -> 414
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 460
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 10,
            code = codeForIndex(10),
            title = "Stesen Angkasa",
            subtitle = "Lompatan jauh bergraviti rendah di orbit satelit!",
            theme = MarioLevelTheme.SPACE_STATION,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.64f,
                enemySpeedScale = 1.12f,
                timeLimitSeconds = 270f,
                badgeLabel = "Graviti Orbit • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 2-3: KUBU NAGA (~2 Minit • 516 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel3(): MarioLevelDef {
        val totalCols = 516
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 76
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 132
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 173
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 204
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 2))           // -> 248
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 266 (CP1 @ 254)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 318
        c = b.segSplitBridge(c, spans = 4)                              // -> 369
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 415
        c = b.segSprintHops(c, hops = 4)                                // -> 466
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 11,
            code = codeForIndex(11),
            title = "Kubu Naga",
            subtitle = "Benteng batu berbara dengan rondaan Koopa tanpa henti!",
            theme = MarioLevelTheme.DRAGON_FORTRESS,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.04f,
                enemySpeedScale = 1.18f,
                timeLimitSeconds = 270f,
                badgeLabel = "Kubu Naga • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 2-4: BANDAR SIBER (~2 Minit • 512 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel4(): MarioLevelDef {
        val totalCols = 512
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSprintHops(c, hops = 4)                                // -> 79
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 131
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 3))           // -> 175
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 216
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 247
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 265 (CP1 @ 253)
        c = b.segSplitBridge(c, spans = 4)                              // -> 316
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 364
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 420
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 461
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 12,
            code = codeForIndex(12),
            title = "Bandar Siber",
            subtitle = "Menara neon futuristik dengan rentak larian siber pantas!",
            theme = MarioLevelTheme.CYBER_CITY,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.72f,
                enemySpeedScale = 1.24f,
                timeLimitSeconds = 270f,
                badgeLabel = "Laju Neon • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 2-5: KILANG JAM TEMBAGA (MINI BOS: JENTERA TEMBAGA 10 HP • 2 CP • 514 Kolum)
    // =========================================================================
    private fun buildLevel5(): MarioLevelDef {
        val totalCols = 514
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 2))           // -> 72
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 128
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 180
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 226
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 256
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 274 (CP1 @ 262)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 315
        c = b.segSplitBridge(c, spans = 4)                              // -> 366
        c = b.segKoopaAlley(c, lengthCols = 44, bonusPower = false)     // -> 410
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 440

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Jentera Tembaga",
            maxHp = 10,
            visualStyle = BossVisualStyle.CLOCKWORK_MECH,
            primaryColorArgb = 0xFFB86B2E,
            accentColorArgb = 0xFFFFD54F,
            isBigBoss = false,
            arenaWidth = 24
        )                                                               // -> 482 (CP2 @ 444)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 5)

        return MarioLevelDef(
            index = 13,
            code = codeForIndex(13),
            title = "Kilang Jam Tembaga",
            subtitle = "Gear wap gergasi & Mini Bos Jentera Tembaga (10 HP)!",
            theme = MarioLevelTheme.CLOCKWORK_FACTORY,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.20f,
                timeLimitSeconds = 270f,
                badgeLabel = "Mini Bos • Kilang"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }

    // =========================================================================
    // WORLD 2-6: PAYA ASID (~2 Minit • 514 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel6(): MarioLevelDef {
        val totalCols = 514
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 76
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2))           // -> 120
        c = b.segSplitBridge(c, spans = 4)                              // -> 171
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)// -> 221
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 252
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 270 (CP1 @ 258)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 326
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 367
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 413
        c = b.segSprintHops(c, hops = 4)                                // -> 464
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 14,
            code = codeForIndex(14),
            title = "Paya Asid",
            subtitle = "Pelantar berlumut licin di atas kolam asid hijau beracun!",
            theme = MarioLevelTheme.ACID_SWAMP,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.52f,
                enemySpeedScale = 1.22f,
                timeLimitSeconds = 270f,
                badgeLabel = "Paya Licin • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 2-7: MENARA GURUH (~2 Minit • 512 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel7(): MarioLevelDef {
        val totalCols = 512
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 59
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 111
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 152
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 198
        c = b.segSplitBridge(c, spans = 4)                              // -> 249
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 267 (CP1 @ 255)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 4))           // -> 311
        c = b.segSprintHops(c, hops = 4)                                // -> 362
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 414
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 460
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 15,
            code = codeForIndex(15),
            title = "Menara Guruh",
            subtitle = "Angin ribut kencang & kilat sabung-menyabung di puncak menara!",
            theme = MarioLevelTheme.THUNDER_TOWER,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                windAccel = -3.1f,
                enemySpeedScale = 1.26f,
                timeLimitSeconds = 270f,
                badgeLabel = "Ribut Guruh • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 2-8: TAMAN SAKURA (~2 Minit • 514 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel8(): MarioLevelDef {
        val totalCols = 514
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2, 4))           // -> 72
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 124
        c = b.segSprintHops(c, hops = 4)                                // -> 175
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 205
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 246
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 264 (CP1 @ 252)
        c = b.segSplitBridge(c, spans = 4)                              // -> 315
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 363
        c = b.segMultiTierTerrace(c, lengthCols = 50)                   // -> 413
        c = b.segSprintHops(c, hops = 4)                                // -> 464
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 16,
            code = codeForIndex(16),
            title = "Taman Sakura",
            subtitle = "Tiupan bayu kelopak sakura menolak larian pantas ke hadapan!",
            theme = MarioLevelTheme.SAKURA_GARDEN,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.88f,
                windAccel = 1.8f,
                enemySpeedScale = 1.24f,
                timeLimitSeconds = 270f,
                badgeLabel = "Angin Sakura • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 2-9: TERAS GALAKSI (BIG BOS: PENJAGA GALAKSI 14 HP • 2 CP • 518 Kolum)
    // =========================================================================
    private fun buildLevel9(): MarioLevelDef {
        val totalCols = 518
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 69
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 121
        c = b.segSplitBridge(c, spans = 4)                              // -> 172
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 218
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 249
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 267 (CP1 @ 255)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 323
        c = b.segSprintHops(c, hops = 4)                                // -> 374
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 409
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 440

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Penjaga Galaksi",
            maxHp = 14,
            visualStyle = BossVisualStyle.GALAXY_GUARDIAN,
            primaryColorArgb = 0xFF3949AB,
            accentColorArgb = 0xFF00E5FF,
            isBigBoss = true,
            arenaWidth = 26
        )                                                               // -> 484 (CP2 @ 444)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 6)

        return MarioLevelDef(
            index = 17,
            code = codeForIndex(17),
            title = "Teras Galaksi",
            subtitle = "Penamat World 2: Big Bos Penjaga Galaksi (14 HP) di teras bintang!",
            theme = MarioLevelTheme.GALAXY_CORE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.76f,
                enemySpeedScale = 1.32f,
                timeLimitSeconds = 270f,
                badgeLabel = "Bos Besar • Galaksi"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }
}