package com.muzrc.caturmy.mario.worlds.world6.w6_7

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-7: KUBU ALKIMIA KRISTAL (Maraton 5 Minit • ~1,260 Kolum • 4 Checkpoint)
 * Lantai kaca makmal licin 0.35x dengan musuh pantas 1.58x di atas kawah eliksir!
 */
internal object Stage6_7Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Bilik Penyulingan Awal
        var c = b.segStartPlaza(0)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 2))
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 1 + ZON 2: Dewan Kelalang Zamrud
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segMultiTierTerrace(c, lengthCols = 54)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 2, 4, 3, 2))
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 2 + ZON 3: Bulatan Transmutasi
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSprintHops(c, hops = 4)
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSplitBridge(c, spans = 3)

        // CHECKPOINT 3 + ZON 4: Terowong Kawah Eliksir
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))
        c = b.segSplitBridge(c, spans = 3)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 4 + ZON 5: Pecutan Kaca Licin ke Menara Alkimia
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSprintHops(c, hops = 4)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true)

        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 51,
            code = MarioLevels.codeForIndex(51),
            title = "Kubu Alkimia Kristal",
            subtitle = "Maraton 5 minit: lantai kaca licin 0.35x, kelalang eliksir & 4 CP!",
            theme = MarioLevelTheme.ALCHEMY_FORTRESS,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.35f,
                enemySpeedScale = 1.58f,
                timeLimitSeconds = 600f,
                badgeLabel = "Kaca Alkimia • 4 CP"
            ),
            checkpointCols = b.checkpoints
        )
    }
}
