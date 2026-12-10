package com.muzrc.caturmy.mario.worlds.world6.w6_4

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-4: GUA SARANG LEBAH EMAS (Maraton 5 Minit • ~1,260 Kolum • 4 Checkpoint)
 * Graviti padat 1.08x + cengkaman madu 1.15x merentas terowong heksagon emas.
 */
internal object Stage6_4Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Pintu Sarang Madu
        var c = b.segStartPlaza(0)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2, 3))
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)

        // CHECKPOINT 1 + ZON 2: Terowong Lilin Emas
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segSplitBridge(c, spans = 3)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 2, 4, 3))

        // CHECKPOINT 2 + ZON 3: Kolam Madu Berbuai
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segSprintHops(c, hops = 5)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)
        c = b.segKoopaAlley(c, lengthCols = 46)

        // CHECKPOINT 3 + ZON 4: Ruang Heksagon Dalam
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2, 4))
        c = b.segSplitBridge(c, spans = 4)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 2, withEnemies = true)
        c = b.segPyramidValley(c, steps = 3, pitWidth = 2)

        // CHECKPOINT 4 + ZON 5: Pecutan Terakhir ke Singgahsana Ratu Lebah
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSprintHops(c, hops = 5)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 2)

        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 48,
            code = MarioLevels.codeForIndex(48),
            title = "Gua Sarang Lebah Emas",
            subtitle = "Maraton 5 minit: graviti padat 1.08x, cengkaman madu & 4 CP!",
            theme = MarioLevelTheme.GOLDEN_HIVE_CAVE,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 1.08f,
                frictionScale = 1.15f,
                enemySpeedScale = 1.48f,
                timeLimitSeconds = 600f,
                badgeLabel = "Graviti Madu • 4 CP"
            ),
            checkpointCols = b.checkpoints
        )
    }
}
