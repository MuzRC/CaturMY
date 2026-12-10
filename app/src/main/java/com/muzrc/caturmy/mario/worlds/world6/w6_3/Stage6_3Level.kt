package com.muzrc.caturmy.mario.worlds.world6.w6_3

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-3: BUKIT KINCIR ANGIN SENJA (Maraton 5 Minit • ~1,260 Kolum • 4 Checkpoint)
 * Padang emas senja dengan dorongan angin belakang +4.5 untuk larian pecut berirama!
 */
internal object Stage6_3Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Lembah Kincir Permulaan
        var c = b.segStartPlaza(0)
        c = b.segSprintHops(c, hops = 5)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2, 4))
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 1 + ZON 2: Permatang Angin Emas
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)
        c = b.segSprintHops(c, hops = 5)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 3))

        // CHECKPOINT 2 + ZON 3: Padang Kincir Gergasi
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segSplitBridge(c, spans = 3)
        c = b.segKoopaAlley(c, lengthCols = 46)
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)

        // CHECKPOINT 3 + ZON 4: Laluan Pecut Senja
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSprintHops(c, hops = 5)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 3, 2))
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPyramidValley(c, steps = 3, pitWidth = 3)

        // CHECKPOINT 4 + ZON 5: Pecutan Terakhir Merentas Bukit Emas
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSprintHops(c, hops = 5)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 47,
            code = MarioLevels.codeForIndex(47),
            title = "Bukit Kincir Angin Senja",
            subtitle = "Maraton 5 minit: kincir angin berputar, angin dorong +4.5 & 4 CP!",
            theme = MarioLevelTheme.SUNSET_WINDMILL,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                windAccel = 4.5f,
                enemySpeedScale = 1.46f,
                timeLimitSeconds = 600f,
                badgeLabel = "Angin Kincir • 4 CP"
            ),
            checkpointCols = b.checkpoints
        )
    }
}
