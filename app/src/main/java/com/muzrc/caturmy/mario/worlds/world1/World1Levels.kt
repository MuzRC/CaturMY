package com.muzrc.caturmy.mario.worlds.world1

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.MarioLevels.codeForIndex

internal object World1Levels {

    fun buildLevels(): List<MarioLevelDef> = listOf(
        buildLevel1(),   // 1-1 Padang Hijau (~1m)
        buildLevel2(),   // 1-2 Gua Bawah Tanah (~1m)
        buildLevel3(),   // 1-3 Kubu Lava (~1m)
        buildLevel4(),   // 1-4 Jambatan Awan (~1m)
        buildLevel5(),   // 1-5 Gurun Piramid (Mini Bos Golem Piramid 8 HP + 1 CP)
        buildLevel6(),   // 1-6 Dunia Salji (~1m)
        buildLevel7(),   // 1-7 Gua Kristal Gelap (~1m)
        buildLevel8(),   // 1-8 Hutan Rimba Malam (~1m)
        buildLevel9()    // 1-9 Istana Lava Akhir (Big Bos Raja Lava 12 HP + 1 CP)
    )

    // =========================================================================
    // WORLD 1-1: PADANG HIJAU (~1 Minit • 252 Kolum)
    // =========================================================================
    private fun buildLevel1(): MarioLevelDef {
        val totalCols = 252
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2))
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)
        c = b.segSprintHops(c, hops = 3)
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 0,
            code = codeForIndex(0),
            title = "Padang Hijau",
            subtitle = "Pengembaraan klasik 1 minit merentas paip hijau & bukit piramid!",
            theme = MarioLevelTheme.OVERWORLD,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                timeLimitSeconds = 150f,
                badgeLabel = "Klasik • 1m"
            )
        )
    }

    // =========================================================================
    // WORLD 1-2: GUA BAWAH TANAH (~1 Minit • 254 Kolum)
    // =========================================================================
    private fun buildLevel2(): MarioLevelDef {
        val totalCols = 254
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4))
        c = b.segCavernOverhang(c, lengthCols = 54)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 2, withEnemies = true)
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 1,
            code = codeForIndex(1),
            title = "Gua Bawah Tanah",
            subtitle = "Terowong batu kristal biru & lorong cengkerang Koopa!",
            theme = MarioLevelTheme.UNDERGROUND,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.08f,
                timeLimitSeconds = 150f,
                badgeLabel = "Gua Biru • 1m"
            )
        )
    }

    // =========================================================================
    // WORLD 1-3: KUBU LAVA (~1 Minit • 256 Kolum)
    // =========================================================================
    private fun buildLevel3(): MarioLevelDef {
        val totalCols = 256
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segSplitBridge(c, spans = 3)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 2,
            code = codeForIndex(2),
            title = "Kubu Lava",
            subtitle = "Jambatan batu besi di atas lautan magma menyala!",
            theme = MarioLevelTheme.LAVA_CASTLE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.12f,
                timeLimitSeconds = 150f,
                badgeLabel = "Kubu Lava • 1m"
            )
        )
    }

    // =========================================================================
    // WORLD 1-4: JAMBATAN AWAN (~1 Minit • 256 Kolum • Graviti Ringan)
    // =========================================================================
    private fun buildLevel4(): MarioLevelDef {
        val totalCols = 256
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segSprintHops(c, hops = 4)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segSplitBridge(c, spans = 3)
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 3,
            code = codeForIndex(3),
            title = "Jambatan Awan",
            subtitle = "Lompatan tinggi melayang ringan di puncak awan biru!",
            theme = MarioLevelTheme.SKY_CLOUD,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.72f,
                enemySpeedScale = 1.10f,
                timeLimitSeconds = 150f,
                badgeLabel = "Graviti Ringan"
            )
        )
    }

    // =========================================================================
    // WORLD 1-5: GURUN PIRAMID (MINI BOS: GOLEM PIRAMID 8 HP + 1 CP • 260 Kolum)
    // =========================================================================
    private fun buildLevel5(): MarioLevelDef {
        val totalCols = 260
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)
        c = b.segMultiTierTerrace(c, lengthCols = 50, bonusPower = true)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 2, withEnemies = true)
        c = b.segKoopaAlley(c, lengthCols = 44)

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Golem Piramid",
            maxHp = 8,
            visualStyle = BossVisualStyle.PYRAMID_GOLEM,
            primaryColorArgb = 0xFFC98A3A,
            accentColorArgb = 0xFFFFD54F,
            isBigBoss = false,
            arenaWidth = 24
        )
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 5)

        return MarioLevelDef(
            index = 4,
            code = codeForIndex(4),
            title = "Gurun Piramid",
            subtitle = "Ribut pasir & Mini Bos Golem Piramid (8 HP) menjaga kuil purba!",
            theme = MarioLevelTheme.DESERT_PYRAMID,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                windAccel = -2.6f,
                enemySpeedScale = 1.15f,
                timeLimitSeconds = 150f,
                badgeLabel = "Mini Bos • Angin"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }

    // =========================================================================
    // WORLD 1-6: DUNIA SALJI (~1 Minit • 254 Kolum • Ais Licin)
    // =========================================================================
    private fun buildLevel6(): MarioLevelDef {
        val totalCols = 254
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)
        c = b.segKoopaAlley(c, lengthCols = 46)
        c = b.segSprintHops(c, hops = 3)
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 5,
            code = codeForIndex(5),
            title = "Dunia Salji",
            subtitle = "Lantai ais glasier licin & aurora kutub utara!",
            theme = MarioLevelTheme.SNOW_ICE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.34f,
                enemySpeedScale = 1.18f,
                timeLimitSeconds = 150f,
                badgeLabel = "Ais Licin"
            )
        )
    }

    // =========================================================================
    // WORLD 1-7: GUA KRISTAL GELAP (~1 Minit • 256 Kolum • Musuh Agresif)
    // =========================================================================
    private fun buildLevel7(): MarioLevelDef {
        val totalCols = 256
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true)
        c = b.segCavernOverhang(c, lengthCols = 54)
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)
        c = b.segSplitBridge(c, spans = 3)
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 6,
            code = codeForIndex(6),
            title = "Gua Kristal Gelap",
            subtitle = "Gua amethyst bercahaya dengan musuh pantas & agresif!",
            theme = MarioLevelTheme.CRYSTAL_CAVERN,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                enemySpeedScale = 1.32f,
                timeLimitSeconds = 150f,
                badgeLabel = "Musuh Agresif"
            )
        )
    }

    // =========================================================================
    // WORLD 1-8: HUTAN RIMBA MALAM (~1 Minit • 258 Kolum • Rimba Malam)
    // =========================================================================
    private fun buildLevel8(): MarioLevelDef {
        val totalCols = 258
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segMultiTierTerrace(c, lengthCols = 52, bonusPower = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3))
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 7,
            code = codeForIndex(7),
            title = "Hutan Rimba Malam",
            subtitle = "Kelip-kelip malam & kanopi rimba tebal sebelum istana akhir!",
            theme = MarioLevelTheme.JUNGLE_NIGHT,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.92f,
                enemySpeedScale = 1.25f,
                timeLimitSeconds = 150f,
                badgeLabel = "Rimba Malam"
            )
        )
    }

    // =========================================================================
    // WORLD 1-9: ISTANA LAVA AKHIR (BIG BOS: RAJA LAVA 12 HP + 1 CP • 264 Kolum)
    // =========================================================================
    private fun buildLevel9(): MarioLevelDef {
        val totalCols = 264
        val b = MarioSegmentBuilder(totalCols)
        var c = b.segStartPlaza(0)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true)
        c = b.segKoopaAlley(c, lengthCols = 46, bonusPower = true)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)
        c = b.segMultiTierTerrace(c, lengthCols = 48)

        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Raja Lava",
            maxHp = 12,
            visualStyle = BossVisualStyle.LAVA_KING,
            primaryColorArgb = 0xFF8C1D04,
            accentColorArgb = 0xFFFFD54F,
            isBigBoss = true,
            arenaWidth = 26
        )
        val flagCol = b.segBossVictoryRun(afterBossCol, stairsSteps = 6)

        return MarioLevelDef(
            index = 8,
            code = codeForIndex(8),
            title = "Istana Lava Akhir",
            subtitle = "Penamat World 1: Big Bos Raja Lava (12 HP) di takhta magma!",
            theme = MarioLevelTheme.FINAL_FORTRESS,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.04f,
                frictionScale = 0.78f,
                enemySpeedScale = 1.32f,
                timeLimitSeconds = 150f,
                badgeLabel = "Bos Besar • Lava"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }
}
