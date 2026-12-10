package com.muzrc.caturmy.mario.worlds.world5

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World5Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel1(),   // 5-1 Bumbung Shinobi (~3m • 2 CP)
        buildLevel2(),   // 5-2 Terowong Rel Lombong (~3m • 2 CP)
        buildLevel3(),   // 5-3 Sarkas Tengah Malam (~3m • 2 CP)
        buildLevel4(),   // 5-4 Bandar Magnet (~3m • 2 CP)
        buildLevel5(),   // 5-5 Puncak Aurora Kutub (Mini Bos Penjaga Aurora 15 HP • 3 CP)
        buildLevel6(),   // 5-6 Pekan Blok Mainan (~3m • 2 CP)
        buildLevel7(),   // 5-7 Ribut Pasir Jam Pasir (~3m • 2 CP)
        buildLevel8(),   // 5-8 Reaktor Teras Suria (~3m • 2 CP)
        buildLevel9()    // 5-9 Istana Maharaja Kosmos (Big Bos Maharaja Kosmos 20 HP • 3 CP)
    )

    // =========================================================================
    // WORLD 5-1: BUMBUNG SHINOBI (~3 Minit • 762 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel1(): MarioLevelDef {
        val totalCols = 762
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSprintHops(c, hops = 4)                                // -> 79
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 131
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 172
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 218
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 249
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 267 (CP1 @ 255)
        c = b.segSplitBridge(c, spans = 4)                              // -> 318
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 4))           // -> 362
        c = b.segSprintHops(c, hops = 4)                                // -> 413
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 465
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 498
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 516 (CP2 @ 504)
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 564
        c = b.segSplitBridge(c, spans = 4)                              // -> 615
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 663
        c = b.segSprintHops(c, hops = 4)                                // -> 714
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 36,
            code = codeForIndex(36),
            title = "Bumbung Shinobi",
            subtitle = "Larian lincah di atas bumbung istana malam di bawah bulan purnama!",
            theme = MarioLevelTheme.SHINOBI_ROOFTOPS,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.86f,
                windAccel = 1.8f,
                enemySpeedScale = 1.32f,
                timeLimitSeconds = 390f,
                badgeLabel = "Lincah Shinobi • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 5-2: TEROWONG REL LOMBONG (~3 Minit • 760 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel2(): MarioLevelDef {
        val totalCols = 760
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 84
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2))           // -> 128
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 176
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 217
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 248
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 266 (CP1 @ 254)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 322
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 374
        c = b.segSplitBridge(c, spans = 4)                              // -> 425
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 471
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4))                 // -> 497
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 515 (CP2 @ 503)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 571
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 612
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 2))           // -> 656
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 708
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 37,
            code = codeForIndex(37),
            title = "Terowong Rel Lombong",
            subtitle = "Gua lombong besi dalam dengan landasan sempit & musuh agresif!",
            theme = MarioLevelTheme.MINE_RAIL_TUNNEL,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.68f,
                enemySpeedScale = 1.35f,
                timeLimitSeconds = 390f,
                badgeLabel = "Rel Lombong • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 5-3: SARKAS TENGAH MALAM (~3 Minit • 764 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel3(): MarioLevelDef {
        val totalCols = 764
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSplitBridge(c, spans = 4)                              // -> 79
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 131
        c = b.segSprintHops(c, hops = 4)                                // -> 182
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 217
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 248
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 266 (CP1 @ 254)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))           // -> 310
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 358
        c = b.segSplitBridge(c, spans = 4)                              // -> 409
        c = b.segSprintHops(c, hops = 4)                                // -> 460
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 495
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 513 (CP2 @ 501)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 565
        c = b.segKoopaAlley(c, lengthCols = 48)                         // -> 613
        c = b.segSplitBridge(c, spans = 4)                              // -> 664
        c = b.segSprintHops(c, hops = 4)                                // -> 715
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 38,
            code = codeForIndex(38),
            title = "Sarkas Tengah Malam",
            subtitle = "Khemah sarkas neon berirama dengan lompatan akrobatik tinggi!",
            theme = MarioLevelTheme.MIDNIGHT_CIRCUS,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.78f,
                enemySpeedScale = 1.36f,
                timeLimitSeconds = 390f,
                badgeLabel = "Akrobatik • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 5-4: BANDAR MAGNET (~3 Minit • 764 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel4(): MarioLevelDef {
        val totalCols = 764
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 2))           // -> 72
        c = b.segSplitBridge(c, spans = 4)                              // -> 123
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 179
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 220
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4))                 // -> 246
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 264 (CP1 @ 252)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 316
        c = b.segSprintHops(c, hops = 4)                                // -> 367
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 415
        c = b.segSplitBridge(c, spans = 4)                              // -> 466
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 497
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 515 (CP2 @ 503)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 571
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 619
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 4))           // -> 663
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 711
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 39,
            code = codeForIndex(39),
            title = "Bandar Magnet",
            subtitle = "Medan elektromagnet berat & tarikan daya di bandar logam!",
            theme = MarioLevelTheme.MAGNETIC_CITY,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.08f,
                frictionScale = 0.72f,
                enemySpeedScale = 1.38f,
                timeLimitSeconds = 390f,
                badgeLabel = "Medan Magnet • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 5-5: PUNCAK AURORA KUTUB (MINI BOS: PENJAGA AURORA 15 HP • 3 CP • 766 Kolum)
    // =========================================================================
    private fun buildLevel5(): MarioLevelDef {
        val totalCols = 766
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 80
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 110
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 166
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true) // -> 202
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 248
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 266 (CP1 @ 254)
        c = b.segSplitBridge(c, spans = 4)                              // -> 317
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 4))           // -> 361
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 413
        c = b.segSprintHops(c, hops = 4)                                // -> 464
        c = b.segPyramidValley(c, steps = 5, pitWidth = 2)              // -> 496
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 514 (CP2 @ 502)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 570
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true) // -> 606
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 654
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 687

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Penjaga Aurora",
            maxHp = 15,
            visualStyle = BossVisualStyle.FROST_TITAN,
            primaryColorArgb = 0xFF00838F,
            accentColorArgb = 0xFF69F0AE,
            isBigBoss = false,
            arenaWidth = 24
        )                                                               // -> 729 (CP3 @ 691)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 5)

        return MarioLevelDef(
            index = 40,
            code = codeForIndex(40),
            title = "Puncak Aurora Kutub",
            subtitle = "Glasier licin kutub utara & Mini Bos Penjaga Aurora (15 HP)!",
            theme = MarioLevelTheme.POLAR_AURORA_PEAKS,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.34f,
                windAccel = -2.2f,
                enemySpeedScale = 1.36f,
                timeLimitSeconds = 390f,
                badgeLabel = "Mini Bos • Aurora"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }

    // =========================================================================
    // WORLD 5-6: PEKAN BLOK MAINAN (~3 Minit • 760 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel6(): MarioLevelDef {
        val totalCols = 760
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 58
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 110
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 2))           // -> 154
        c = b.segSplitBridge(c, spans = 4)                              // -> 205
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 251
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 269 (CP1 @ 257)
        c = b.segSprintHops(c, hops = 4)                                // -> 320
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 361
        c = b.segMultiTierTerrace(c, lengthCols = 52)                   // -> 413
        c = b.segSplitBridge(c, spans = 4)                              // -> 464
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 497
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 515 (CP2 @ 503)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 2))           // -> 559
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 607
        c = b.segMultiTierTerrace(c, lengthCols = 52)                   // -> 659
        c = b.segSprintHops(c, hops = 4)                                // -> 710
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 41,
            code = codeForIndex(41),
            title = "Pekan Blok Mainan",
            subtitle = "Menara kubus mainan berwarna-warni & rentak lompatan pantas!",
            theme = MarioLevelTheme.TOY_BLOCK_TOWN,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.88f,
                enemySpeedScale = 1.38f,
                timeLimitSeconds = 390f,
                badgeLabel = "Blok Mainan • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 5-7: RIBUT PASIR JAM PASIR (~3 Minit • 764 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel7(): MarioLevelDef {
        val totalCols = 764
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 61
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 102
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 154
        c = b.segKoopaAlley(c, lengthCols = 48)                         // -> 202
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 3))           // -> 246
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 264 (CP1 @ 252)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 320
        c = b.segSplitBridge(c, spans = 4)                              // -> 371
        c = b.segSprintHops(c, hops = 4)                                // -> 422
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 463
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 496
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 514 (CP2 @ 502)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 566
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 614
        c = b.segSplitBridge(c, spans = 4)                              // -> 665
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 706
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 42,
            code = codeForIndex(42),
            title = "Ribut Pasir Jam Pasir",
            subtitle = "Gurun masa berputar dengan badai pasir deras menentang larian!",
            theme = MarioLevelTheme.HOURGLASS_SANDSTORM,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                windAccel = -3.4f,
                enemySpeedScale = 1.40f,
                timeLimitSeconds = 390f,
                badgeLabel = "Badai Pasir • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 5-8: REAKTOR TERAS SURIA (~3 Minit • 764 Kolum • 2 CP)
    // =========================================================================
    private fun buildLevel8(): MarioLevelDef {
        val totalCols = 764
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSprintHops(c, hops = 4)                                // -> 79
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 135
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 183
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 229
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4))                 // -> 255
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 273 (CP1 @ 261)
        c = b.segSplitBridge(c, spans = 4)                              // -> 324
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 376
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 4))           // -> 420
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 461
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 494
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 512 (CP2 @ 500)
        c = b.segSprintHops(c, hops = 5)                                // -> 575
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 623
        c = b.segSplitBridge(c, spans = 4)                              // -> 674
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 709
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 43,
            code = codeForIndex(43),
            title = "Reaktor Teras Suria",
            subtitle = "Jambatan plasma panas membara sebelum istana Maharaja Kosmos!",
            theme = MarioLevelTheme.SOLAR_CORE_REACTOR,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.02f,
                windAccel = 2.5f,
                enemySpeedScale = 1.44f,
                timeLimitSeconds = 390f,
                badgeLabel = "Teras Suria • 3m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 5-9: ISTANA MAHARAJA KOSMOS (BIG BOS: MAHARAJA KOSMOS 20 HP • 3 CP • 770 Kolum)
    // =========================================================================
    private fun buildLevel9(): MarioLevelDef {
        val totalCols = 770
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 76
        c = b.segSplitBridge(c, spans = 4)                              // -> 127
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 168
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 220
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 253
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 271 (CP1 @ 259)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 327
        c = b.segSprintHops(c, hops = 4)                                // -> 378
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 4))           // -> 422
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 468
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 501
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 519 (CP2 @ 507)
        c = b.segSplitBridge(c, spans = 4)                              // -> 570
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 611
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)// -> 661
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 692

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Maharaja Kosmos",
            maxHp = 20,
            visualStyle = BossVisualStyle.COSMIC_EMPEROR,
            primaryColorArgb = 0xFF4A148C,
            accentColorArgb = 0xFFFFD740,
            isBigBoss = true,
            arenaWidth = 26
        )                                                               // -> 736 (CP3 @ 696)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 6)

        return MarioLevelDef(
            index = 44,
            code = codeForIndex(44),
            title = "Istana Maharaja Kosmos",
            subtitle = "Penamat World 5: Big Bos Maharaja Kosmos (20 HP) di takhta cakerawala!",
            theme = MarioLevelTheme.COSMIC_EMPEROR_PALACE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.78f,
                frictionScale = 0.78f,
                enemySpeedScale = 1.46f,
                timeLimitSeconds = 390f,
                badgeLabel = "Bos Besar • Kosmos"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }
}
