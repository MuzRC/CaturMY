package com.muzrc.caturmy.mario.worlds.world6.w6_8

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-8: EKSPRES JAMBATAN MAGMA (Maraton 5 Minit • ~1,260 Kolum • 4 Checkpoint)
 * Gelombang bahang dorong +5.2 + dek keluli licin 0.45x + BGM Bos ke-8 (MARATHON_BOSS)!
 */
internal object Stage6_8Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Stesen Jambatan Besi
        var c = b.segStartPlaza(0)
        c = b.segSprintHops(c, hops = 5)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 2, 4, 3))
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 1 + ZON 2: Rentasan Kawah Berapi
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSprintHops(c, hops = 5)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))

        // CHECKPOINT 2 + ZON 3: Terowong Rel Keluli
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 46)
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)

        // CHECKPOINT 3 + ZON 4: Pecutan Gelombang Bahang
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSprintHops(c, hops = 5)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 4, 3))
        c = b.segMultiTierTerrace(c, lengthCols = 52)

        // CHECKPOINT 4 + ZON 5: Laluan Terakhir Menuju Gerbang Abadi
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSprintHops(c, hops = 4)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 52,
            code = MarioLevels.codeForIndex(52),
            title = "Ekspres Jambatan Magma",
            subtitle = "Maraton 5 minit: gelombang bahang +5.2, keluli licin 0.45x & 4 CP!",
            theme = MarioLevelTheme.MAGMA_BRIDGE_EXPR,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                windAccel = 5.2f,
                frictionScale = 0.45f,
                enemySpeedScale = 1.62f,
                timeLimitSeconds = 600f,
                badgeLabel = "Ekspres Magma • 4 CP"
            ),
            checkpointCols = b.checkpoints
        )
    }
}
