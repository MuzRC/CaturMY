package com.muzrc.caturmy.mario.worlds.world6.w6_9

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-9: SINGGAHSANA ABADI (Penamat Agung World 6 • Maraton 5 Minit + BIG BOS 24 HP)
 * Ujian Agung Maraton (graviti 1.05x, lantai obsidian licin 0.40x, angin lawan -4.5),
 * 4 zon mencabar + Arena Bos Besar Maharaja Abadi (24 HP asas) dengan 2 fasa pertempuran!
 * Jumlah 4 Checkpoint (CP4 tepat di pintu masuk Arena Bos Besar bersama kotak kuasa).
 */
internal object Stage6_9Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Gerbang Cakerawala Emas (~0..288)
        var c = b.segStartPlaza(0)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)
        c = b.segKoopaAlley(c, lengthCols = 46)

        // CHECKPOINT 1 + ZON 2: Jambatan Gelang Masa (~294..604)
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segSprintHops(c, hops = 5)
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 2, 4, 3, 4))
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)

        // CHECKPOINT 2 + ZON 3: Dewan Kilat Obsidian (~610..908)
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segSprintHops(c, hops = 4)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))

        // CHECKPOINT 3 + ZON 4: Laluan Diraja Menuju Singgahsana (~914..1182)
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segMultiTierTerrace(c, lengthCols = 54)

        // CHECKPOINT 4 (Pra-Bos Besar) + ARENA BIG BOS: MAHARAJA ABADI (24 HP Asas)
        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Maharaja Abadi",
            maxHp = 24,
            visualStyle = BossVisualStyle.ETERNAL_MONARCH,
            primaryColorArgb = 0xFF1A142E,
            accentColorArgb = 0xFFFFD54F,
            isBigBoss = true,
            arenaWidth = 28
        )

        // Jambatan Kemenangan Abadi (tanpa musuh rawak selepas Big Boss tumbang)
        fillGround(b.grid, afterBossCol, totalCols - 1)
        b.addCoinArc(afterBossCol + 1, 7, 5)
        val stairsStart = (afterBossCol + 7).coerceAtMost(totalCols - 22)
        placeStairs(b.grid, stairsStart, 6, ascending = true)
        val flagCol = (stairsStart + 10).coerceAtMost(totalCols - 10)
        b.grid[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 53,
            code = MarioLevels.codeForIndex(53),
            title = "Singgahsana Abadi",
            subtitle = "Penamat World 6: Big Bos Maharaja Abadi (24 HP), ujian agung & 4 CP!",
            theme = MarioLevelTheme.ETERNAL_THRONE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.05f,
                frictionScale = 0.40f,
                windAccel = -4.5f,
                enemySpeedScale = 1.66f,
                timeLimitSeconds = 600f,
                badgeLabel = "Bos Besar • 4 CP"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }
}
