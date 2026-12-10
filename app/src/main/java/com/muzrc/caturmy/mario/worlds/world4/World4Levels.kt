package com.muzrc.caturmy.mario.worlds.world4

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World4Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel1(),   // 4-1 Taman Cendawan Bercahaya (~3m • 2 CP)
        buildLevel2(),   // 4-2 Lembah Fosil Dino (~3m • 2 CP)
        buildLevel3(),   // 4-3 Jejambat Rel Awan (~3m • 2 CP)
        buildLevel4(),   // 4-4 Runtuhan Atlantis (~3m • 2 CP)
        buildLevel5(),   // 4-5 Makmal Tesla (Mini Bos Teras Tesla 14 HP • 3 CP)
        buildLevel6(),   // 4-6 Dunia Origami (~3m • 2 CP)
        buildLevel7(),   // 4-7 Perpustakaan Terapung (~3m • 2 CP)
        buildLevel8(),   // 4-8 Armada Kapal Udara (~3m • 2 CP)
        buildLevel9()    // 4-9 Kubu Omega (Big Bos Jeneral Omega 18 HP • 3 CP)
    )

    // =========================================================================
    // WORLD 4-1: TAMAN CENDAWAN BERCAHAYA (~3 Minit • 760 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel1(): MarioLevelDef {
        val totalCols = 760
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2, 3))           // -> 72
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 124
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 165
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 213
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 244
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 262 (CP1 @ 250)
        c = b.segSplitBridge(c, spans = 4)                              // -> 313
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 369
        c = b.segSprintHops(c, hops = 4)                                // -> 420
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)// -> 470
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3))                 // -> 496
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 514 (CP2 @ 502)
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 562
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 610
        c = b.segSplitBridge(c, spans = 4)                              // -> 661
        c = b.segSprintHops(c, hops = 4)                                // -> 712
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 27,
            code = codeForIndex(27),
            title = "Taman Cendawan Bercahaya",
            subtitle = "Hutan cendawan neon bercahaya dengan lompatan spora ringan!",
            theme = MarioLevelTheme.GLOW_MUSHROOM_GARDEN,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.84f,
                enemySpeedScale = 1.22f,
                timeLimitSeconds = 390f,
                badgeLabel = "Spora Neon • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 4-2: LEMBAH FOSIL DINO (~3 Minit • 762 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel2(): MarioLevelDef {
        val totalCols = 762
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 59
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 115
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 3))           // -> 159
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 211
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 246
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 264 (CP1 @ 252)
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 312
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 345
        c = b.segSplitBridge(c, spans = 4)                              // -> 396
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 452
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 498
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 516 (CP2 @ 504)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 568
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 609
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))           // -> 653
        c = b.segSprintHops(c, hops = 4)                                // -> 704
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 28,
            code = codeForIndex(28),
            title = "Lembah Fosil Dino",
            subtitle = "Gaung purba rangka dinosaur & gua batu kapur berdebu!",
            theme = MarioLevelTheme.DINO_FOSSIL_VALLEY,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.04f,
                enemySpeedScale = 1.26f,
                timeLimitSeconds = 390f,
                badgeLabel = "Gaung Fosil • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 4-3: JEJAMBAT REL AWAN (~3 Minit • 762 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel3(): MarioLevelDef {
        val totalCols = 762
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSprintHops(c, hops = 4)                                // -> 79
        c = b.segSplitBridge(c, spans = 4)                              // -> 130
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 171
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)// -> 221
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3))                 // -> 247
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 265 (CP1 @ 253)
        c = b.segSprintHops(c, hops = 5)                                // -> 328
        c = b.segSplitBridge(c, spans = 4)                              // -> 379
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 410
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 456
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 497
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 515 (CP2 @ 503)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 567
        c = b.segSplitBridge(c, spans = 4)                              // -> 618
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 3))           // -> 662
        c = b.segSprintHops(c, hops = 4)                                // -> 713
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 29,
            code = codeForIndex(29),
            title = "Jejambat Rel Awan",
            subtitle = "Larian pecut di atas landasan langit dengan tolakan angin kencang!",
            theme = MarioLevelTheme.CLOUD_RAIL_VIADUCT,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.78f,
                windAccel = 2.4f,
                enemySpeedScale = 1.28f,
                timeLimitSeconds = 390f,
                badgeLabel = "Rel Awan • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 4-4: RUNTUHAN ATLANTIS (~3 Minit • 760 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel4(): MarioLevelDef {
        val totalCols = 760
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 84
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 125
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2))           // -> 169
        c = b.segSplitBridge(c, spans = 4)                              // -> 220
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 250
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 268 (CP1 @ 256)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 320
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 376
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 424
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 465
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 498
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 516 (CP2 @ 504)
        c = b.segSplitBridge(c, spans = 4)                              // -> 567
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 2))           // -> 611
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 663
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 709
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 30,
            code = codeForIndex(30),
            title = "Runtuhan Atlantis",
            subtitle = "Kota tenggelam purba dengan apungan graviti dasar laut!",
            theme = MarioLevelTheme.ATLANTIS_RUINS,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.68f,
                frictionScale = 0.78f,
                enemySpeedScale = 1.24f,
                timeLimitSeconds = 390f,
                badgeLabel = "Atlantis • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 4-5: MAKMAL TESLA (MINI BOS: TERAS TESLA 14 HP • 3 CP • 764 Kolum)
    // =========================================================================
    private fun buildLevel5(): MarioLevelDef {
        val totalCols = 764
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 3))           // -> 72
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 124
        c = b.segSprintHops(c, hops = 4)                                // -> 175
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 221
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4))                 // -> 247
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 265 (CP1 @ 253)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 321
        c = b.segSplitBridge(c, spans = 4)                              // -> 372
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 413
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 465
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 496
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 514 (CP2 @ 502)
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 562
        c = b.segSprintHops(c, hops = 4)                                // -> 613
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 654
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 687

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Teras Tesla",
            maxHp = 14,
            visualStyle = BossVisualStyle.TESLA_CORE,
            primaryColorArgb = 0xFF006064,
            accentColorArgb = 0xFF00E5FF,
            isBigBoss = false,
            arenaWidth = 24
        )                                                               // -> 729 (CP3 @ 691)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 5)

        return MarioLevelDef(
            index = 31,
            code = codeForIndex(31),
            title = "Makmal Tesla",
            subtitle = "Gegelung voltan tinggi & Mini Bos Teras Tesla (14 HP)!",
            theme = MarioLevelTheme.TESLA_LAB,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.72f,
                enemySpeedScale = 1.32f,
                timeLimitSeconds = 390f,
                badgeLabel = "Mini Bos • Tesla"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }

    // =========================================================================
    // WORLD 4-6: DUNIA ORIGAMI (~3 Minit • 760 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel6(): MarioLevelDef {
        val totalCols = 760
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 58
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 110
        c = b.segSplitBridge(c, spans = 4)                              // -> 161
        c = b.segSprintHops(c, hops = 4)                                // -> 212
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 247
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 265 (CP1 @ 253)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2))           // -> 309
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 357
        c = b.segMultiTierTerrace(c, lengthCols = 52)                   // -> 409
        c = b.segSplitBridge(c, spans = 4)                              // -> 460
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 495
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 513 (CP2 @ 501)
        c = b.segSprintHops(c, hops = 4)                                // -> 564
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 597
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 653
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 701
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 32,
            code = codeForIndex(32),
            title = "Dunia Origami",
            subtitle = "Bukit lipatan kertas ringan melayang ditiup angin lembut!",
            theme = MarioLevelTheme.ORIGAMI_WORLD,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.76f,
                windAccel = 1.6f,
                enemySpeedScale = 1.30f,
                timeLimitSeconds = 390f,
                badgeLabel = "Origami • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 4-7: PERPUSTAKAAN TERAPUNG (~3 Minit • 764 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel7(): MarioLevelDef {
        val totalCols = 764
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSplitBridge(c, spans = 4)                              // -> 79
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 127
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 179
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 225
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3))                 // -> 251
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 269 (CP1 @ 257)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 325
        c = b.segSplitBridge(c, spans = 4)                              // -> 376
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 407
        c = b.segSprintHops(c, hops = 4)                                // -> 458
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 499
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 517 (CP2 @ 505)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 569
        c = b.segSplitBridge(c, spans = 4)                              // -> 620
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 4))           // -> 664
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 710
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 33,
            code = codeForIndex(33),
            title = "Perpustakaan Terapung",
            subtitle = "Rak buku magis melayang di ruang graviti rendah!",
            theme = MarioLevelTheme.FLOATING_LIBRARY,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.65f,
                enemySpeedScale = 1.34f,
                timeLimitSeconds = 390f,
                badgeLabel = "Graviti Magis • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 4-8: ARMADA KAPAL UDARA (~3 Minit • 764 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel8(): MarioLevelDef {
        val totalCols = 764
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSprintHops(c, hops = 4)                                // -> 79
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 2))           // -> 123
        c = b.segSplitBridge(c, spans = 4)                              // -> 174
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 220
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 251
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 269 (CP1 @ 257)
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 317
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 369
        c = b.segSprintHops(c, hops = 4)                                // -> 420
        c = b.segSplitBridge(c, spans = 4)                              // -> 471
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4))                 // -> 497
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 515 (CP2 @ 503)
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 563
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 604
        c = b.segMultiTierTerrace(c, lengthCols = 52)                   // -> 656
        c = b.segSprintHops(c, hops = 4)                                // -> 707
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 34,
            code = codeForIndex(34),
            title = "Armada Kapal Udara",
            subtitle = "Serbuan merentas dek kapal perang langit menentang angin ribut!",
            theme = MarioLevelTheme.AIRSHIP_ARMADA,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                windAccel = -3.2f,
                enemySpeedScale = 1.38f,
                timeLimitSeconds = 390f,
                badgeLabel = "Armada Ribut • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 4-9: KUBU OMEGA (BIG BOS: JENERAL OMEGA 18 HP • 3 CP • 768 Kolum)
    // =========================================================================
    private fun buildLevel9(): MarioLevelDef {
        val totalCols = 768
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 76
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 132
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 173
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 225
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4))                 // -> 251
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 269 (CP1 @ 257)
        c = b.segSplitBridge(c, spans = 4)                              // -> 320
        c = b.segSprintHops(c, hops = 4)                                // -> 371
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 4))           // -> 415
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 463
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 496
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 514 (CP2 @ 502)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 570
        c = b.segSplitBridge(c, spans = 4)                              // -> 621
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 656
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 689

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Jeneral Omega",
            maxHp = 18,
            visualStyle = BossVisualStyle.OMEGA_GENERAL,
            primaryColorArgb = 0xFF263238,
            accentColorArgb = 0xFFFF5252,
            isBigBoss = true,
            arenaWidth = 26
        )                                                               // -> 733 (CP3 @ 693)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 6)

        return MarioLevelDef(
            index = 35,
            code = codeForIndex(35),
            title = "Kubu Omega",
            subtitle = "Penamat World 4: Big Bos Jeneral Omega (18 HP) di markas besi!",
            theme = MarioLevelTheme.OMEGA_CITADEL,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.05f,
                frictionScale = 0.72f,
                enemySpeedScale = 1.42f,
                timeLimitSeconds = 390f,
                badgeLabel = "Bos Besar • Omega"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }
}
