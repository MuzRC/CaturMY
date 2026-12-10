package com.muzrc.caturmy.mario.worlds.world3

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World3Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel1(),   // 3-1 Lembah Buluh (~2m • 1 CP)
        buildLevel2(),   // 3-2 Kuil Emas (~2m • 1 CP)
        buildLevel3(),   // 3-3 Kampung Gula-Gula (~2m • 1 CP)
        buildLevel4(),   // 3-4 Kapal Hantu (~2m • 1 CP)
        buildLevel5(),   // 3-5 Puncak Gunung Berapi (Mini Bos Raksasa Magma 12 HP • 2 CP)
        buildLevel6(),   // 3-6 Gua Ais Berlian (~2m • 1 CP)
        buildLevel7(),   // 3-7 Zon Masa Sifar (~2m • 1 CP)
        buildLevel8(),   // 3-8 Jambatan Langit Emas (~2m • 1 CP)
        buildLevel9()    // 3-9 Takhta Bayang (Big Bos Maharaja Bayang 16 HP • 2 CP)
    )

    // =========================================================================
    // WORLD 3-1: LEMBAH BULUH (~2 Minit • 510 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel1(): MarioLevelDef {
        val totalCols = 510
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2, 3))           // -> 72
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 124
        c = b.segSprintHops(c, hops = 4)                                // -> 175
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 216
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 247
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 265 (CP1 @ 253)
        c = b.segSplitBridge(c, spans = 4)                              // -> 316
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 364
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2))           // -> 408
        c = b.segMultiTierTerrace(c, lengthCols = 52)                   // -> 460
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 18,
            code = codeForIndex(18),
            title = "Lembah Buluh",
            subtitle = "Hutan buluh berkabus dengan tiupan bayu menolak ke hadapan!",
            theme = MarioLevelTheme.BAMBOO_VALLEY,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.90f,
                windAccel = 1.4f,
                enemySpeedScale = 1.15f,
                timeLimitSeconds = 270f,
                badgeLabel = "Bayu Buluh • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 3-2: KUIL EMAS (~2 Minit • 512 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel2(): MarioLevelDef {
        val totalCols = 512
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 84
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 115
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 3))           // -> 159
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 207
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 248
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 266 (CP1 @ 254)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 318
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 374
        c = b.segSplitBridge(c, spans = 4)                              // -> 425
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 458
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 19,
            code = codeForIndex(19),
            title = "Kuil Emas",
            subtitle = "Dewan harta karun purba & lorong tangga batu bersalut emas!",
            theme = MarioLevelTheme.GOLDEN_TEMPLE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.22f,
                timeLimitSeconds = 270f,
                badgeLabel = "Kuil Purba • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 3-3: KAMPUNG GULA-GULA (~2 Minit • 510 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel3(): MarioLevelDef {
        val totalCols = 510
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSprintHops(c, hops = 4)                                // -> 79
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)// -> 129
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true) // -> 165
        c = b.segSplitBridge(c, spans = 4)                              // -> 216
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 246
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 264 (CP1 @ 252)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 2))           // -> 308
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 356
        c = b.segMultiTierTerrace(c, lengthCols = 52)                   // -> 408
        c = b.segSprintHops(c, hops = 4)                                // -> 459
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 20,
            code = codeForIndex(20),
            title = "Kampung Gula-Gula",
            subtitle = "Lantai berkrim licin & lompatan melantun merentas jambatan manisan!",
            theme = MarioLevelTheme.CANDY_VILLAGE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.80f,
                frictionScale = 0.76f,
                enemySpeedScale = 1.18f,
                timeLimitSeconds = 270f,
                badgeLabel = "Lantun Manis • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 3-4: KAPAL HANTU (~2 Minit • 514 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel4(): MarioLevelDef {
        val totalCols = 514
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 76
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 132
        c = b.segSplitBridge(c, spans = 4)                              // -> 183
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)      // -> 229
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3))                 // -> 255
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 273 (CP1 @ 261)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 325
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 366
        c = b.segSprintHops(c, hops = 4)                                // -> 417
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 463
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 21,
            code = codeForIndex(21),
            title = "Kapal Hantu",
            subtitle = "Dek kayu basah & hembusan angin gelap di lautan berkabus!",
            theme = MarioLevelTheme.GHOST_SHIP,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.65f,
                windAccel = -2.2f,
                enemySpeedScale = 1.26f,
                timeLimitSeconds = 270f,
                badgeLabel = "Angin Hantu • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 3-5: PUNCAK GUNUNG BERAPI (MINI BOS: RAKSASA MAGMA 12 HP • 2 CP • 516 Kolum)
    // =========================================================================
    private fun buildLevel5(): MarioLevelDef {
        val totalCols = 516
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 59
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 100
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 152
        c = b.segKoopaAlley(c, lengthCols = 46)                         // -> 198
        c = b.segSplitBridge(c, spans = 4)                              // -> 249
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 267 (CP1 @ 255)
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 323
        c = b.segSprintHops(c, hops = 4)                                // -> 374
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true) // -> 409
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 442

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Raksasa Magma",
            maxHp = 12,
            visualStyle = BossVisualStyle.VOLCANO_TITAN,
            primaryColorArgb = 0xFFB71C1C,
            accentColorArgb = 0xFFFFAB00,
            isBigBoss = false,
            arenaWidth = 24
        )                                                               // -> 484 (CP2 @ 446)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 5)

        return MarioLevelDef(
            index = 22,
            code = codeForIndex(22),
            title = "Puncak Gunung Berapi",
            subtitle = "Letusan kawah & Mini Bos Raksasa Magma (12 HP) di puncak berapi!",
            theme = MarioLevelTheme.VOLCANO_PEAK,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.05f,
                windAccel = -2.4f,
                enemySpeedScale = 1.28f,
                timeLimitSeconds = 270f,
                badgeLabel = "Mini Bos • Magma"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }

    // =========================================================================
    // WORLD 3-6: GUA AIS BERLIAN (~2 Minit • 512 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel6(): MarioLevelDef {
        val totalCols = 512
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 80
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 136
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 3))           // -> 180
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true) // -> 216
        c = b.segPyramidValley(c, steps = 5, pitWidth = 2)              // -> 248
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 266 (CP1 @ 254)
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 314
        c = b.segSplitBridge(c, spans = 4)                              // -> 365
        c = b.segCavernOverhang(c, lengthCols = 54)                     // -> 419
        c = b.segSprintHops(c, hops = 3)                                // -> 460
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 23,
            code = codeForIndex(23),
            title = "Gua Ais Berlian",
            subtitle = "Lantai kristal beku ultra-licin di dasar terowong berlian!",
            theme = MarioLevelTheme.DIAMOND_ICE_CAVE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.30f,
                enemySpeedScale = 1.28f,
                timeLimitSeconds = 270f,
                badgeLabel = "Ais Berlian • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 3-7: ZON MASA SIFAR (~2 Minit • 514 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel7(): MarioLevelDef {
        val totalCols = 514
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSplitBridge(c, spans = 4)                              // -> 79
        c = b.segSteppingRavine(c, islands = 5, gapSize = 3, withEnemies = true) // -> 127
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 179
        c = b.segSprintHops(c, hops = 4)                                // -> 230
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4))                 // -> 256
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 274 (CP1 @ 262)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)              // -> 305
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 346
        c = b.segSplitBridge(c, spans = 4)                              // -> 397
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 449
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 24,
            code = codeForIndex(24),
            title = "Zon Masa Sifar",
            subtitle = "Dimensi graviti sifar dengan musuh pantas merentas ruang masa!",
            theme = MarioLevelTheme.TIME_ZERO_ZONE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.62f,
                enemySpeedScale = 1.32f,
                timeLimitSeconds = 270f,
                badgeLabel = "Graviti Sifar • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 3-8: JAMBATAN LANGIT EMAS (~2 Minit • 516 Kolum • 1 CP)
    // =========================================================================
    private fun buildLevel8(): MarioLevelDef {
        val totalCols = 516
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segSprintHops(c, hops = 4)                                // -> 79
        c = b.segSplitBridge(c, spans = 4)                              // -> 130
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 2))           // -> 174
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 215
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 248
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 266 (CP1 @ 254)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)// -> 318
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 366
        c = b.segSplitBridge(c, spans = 4)                              // -> 417
        c = b.segSprintHops(c, hops = 4)                                // -> 468
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 25,
            code = codeForIndex(25),
            title = "Jambatan Langit Emas",
            subtitle = "Larian pecut di atas awan keemasan dengan angin taufan deras!",
            theme = MarioLevelTheme.GOLDEN_SKY_BRIDGE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.78f,
                windAccel = 2.6f,
                enemySpeedScale = 1.34f,
                timeLimitSeconds = 270f,
                badgeLabel = "Angin Langit • 2m"
            ),
            checkpointCols = b.checkpoints
        )
    }

    // =========================================================================
    // WORLD 3-9: TAKHTA BAYANG (BIG BOS: MAHARAJA BAYANG 16 HP • 2 CP • 520 Kolum)
    // =========================================================================
    private fun buildLevel9(): MarioLevelDef {
        val totalCols = 520
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)                                      // -> 28
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)      // -> 76
        c = b.segCavernOverhang(c, lengthCols = 56)                     // -> 132
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 173
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)// -> 223
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)              // -> 253
        c = b.segCheckpointIsland(c, withPowerUp = true)                // -> 271 (CP1 @ 259)
        c = b.segSplitBridge(c, spans = 4)                              // -> 322
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 3, 4))           // -> 366
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true) // -> 407
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)              // -> 440

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Maharaja Bayang",
            maxHp = 16,
            visualStyle = BossVisualStyle.SHADOW_EMPEROR,
            primaryColorArgb = 0xFF311B92,
            accentColorArgb = 0xFFE040FB,
            isBigBoss = true,
            arenaWidth = 26
        )                                                               // -> 484 (CP2 @ 444)
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 6)

        return MarioLevelDef(
            index = 26,
            code = codeForIndex(26),
            title = "Takhta Bayang",
            subtitle = "Penamat World 3: Big Bos Maharaja Bayang (16 HP) di istana kegelapan!",
            theme = MarioLevelTheme.SHADOW_THRONE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.04f,
                frictionScale = 0.74f,
                enemySpeedScale = 1.38f,
                timeLimitSeconds = 270f,
                badgeLabel = "Bos Besar • Bayang"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }
}
