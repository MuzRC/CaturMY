package com.muzrc.caturmy.mario.worlds.world6.w6_5

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-5: KAPAL SELAM JURANG DALAM (Maraton 5 Minit + MINI BOS 16 HP)
 * Tekanan kabin ringan (graviti 0.72x), 4 zon maraton + Arena Mini Bos Nautilus Besi di hujung.
 * Jumlah 4 Checkpoint (CP4 berada tepat di pintu masuk Arena Bos bersama kotak kuasa).
 */
internal object Stage6_5Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Dek Haluan & Ruang Enjin Wap (~0..293)
        var c = b.segStartPlaza(0)
        c = b.segCavernOverhang(c, lengthCols = 54)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 2))
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)
        c = b.segKoopaAlley(c, lengthCols = 44)

        // CHECKPOINT 1 + ZON 2: Koridor Tingkap Jurang (~300..617)
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 2, 4, 3, 2))
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segSprintHops(c, hops = 4)

        // CHECKPOINT 2 + ZON 3: Bilik Sonar & Paip Tekanan (~624..918)
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))
        c = b.segSprintHops(c, hops = 4)

        // CHECKPOINT 3 + ZON 4: Laluan Reaktor Menuju Ruang Bos (~925..1182)
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segMultiTierTerrace(c, lengthCols = 54)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)
        c = b.segCavernOverhang(c, lengthCols = 56)

        // CHECKPOINT 4 (Pra-Bos) + ARENA MINI BOS: NAUTILUS BESI (16 HP Asas)
        val (afterBossCol, bossDef) = b.segBossArena(
            startCol = c,
            name = "Nautilus Besi",
            maxHp = 16,
            visualStyle = BossVisualStyle.SUBMARINE_MECH,
            primaryColorArgb = 0xFF006978,
            accentColorArgb = 0xFFFFCA28,
            isBigBoss = false,
            arenaWidth = 26
        )

        // Laluan Kemenangan Bersih (tanpa musuh rawak selepas bos tumbang)
        fillGround(b.grid, afterBossCol, totalCols - 1)
        b.addCoinArc(afterBossCol + 1, 7, 5)
        val stairsStart = (afterBossCol + 8).coerceAtMost(totalCols - 22)
        placeStairs(b.grid, stairsStart, 6, ascending = true)
        val flagCol = (stairsStart + 10).coerceAtMost(totalCols - 10)
        b.grid[11][flagCol] = TileType.HARD_BLOCK

        return MarioLevelDef(
            index = 49,
            code = MarioLevels.codeForIndex(49),
            title = "Kapal Selam Jurang Dalam",
            subtitle = "Maraton + Mini Bos Nautilus Besi (16 HP), graviti kabin 0.72x & 4 CP!",
            theme = MarioLevelTheme.ABYSS_SUBMARINE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.72f,
                enemySpeedScale = 1.50f,
                timeLimitSeconds = 600f,
                badgeLabel = "Mini Bos • 4 CP"
            ),
            checkpointCols = b.checkpoints,
            boss = bossDef
        )
    }
}
