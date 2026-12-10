package com.muzrc.caturmy.mario.worlds.world6.w6_2

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-2: KOTA KACA PATRI (Maraton 5 Minit • ~1,260 Kolum • 4 Checkpoint)
 * Lantai marmar licin 0.55x di bawah gerbang katedral kaca warna-warni.
 */
internal object Stage6_2Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Serambi Katedral Mozek
        var c = b.segStartPlaza(0)
        c = b.segCavernOverhang(c, lengthCols = 54)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 2))
        c = b.segSplitBridge(c, spans = 3)
        c = b.segKoopaAlley(c, lengthCols = 46)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 1 + ZON 2: Galeri Kaca Delima
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 2, 3, 4, 2))
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 2 + ZON 3: Menara Prisma Nilam
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSprintHops(c, hops = 5)
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segSplitBridge(c, spans = 3)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 3 + ZON 4: Dewan Kaca Bercahaya
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 4, 3, 4))
        c = b.segSplitBridge(c, spans = 4)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 4 + ZON 5: Pecutan Marmar ke Menara Loceng
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segKoopaAlley(c, lengthCols = 46)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSprintHops(c, hops = 5)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true)

        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 46,
            code = MarioLevels.codeForIndex(46),
            title = "Kota Kaca Patri",
            subtitle = "Maraton 5 minit: gerbang katedral warna-warni, marmar licin & 4 CP!",
            theme = MarioLevelTheme.STAINED_GLASS_CITY,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                frictionScale = 0.55f,
                enemySpeedScale = 1.44f,
                timeLimitSeconds = 600f,
                badgeLabel = "Marmar Kaca • 4 CP"
            ),
            checkpointCols = b.checkpoints
        )
    }
}
