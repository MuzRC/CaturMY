package com.muzrc.caturmy.mario.worlds.world6.w6_6

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-6: TERUMBU KARANG LANGIT (Maraton 5 Minit • ~1,260 Kolum • 4 Checkpoint)
 * Graviti melayang 0.68x + angin lawan -3.5 merentas pulau karang terapung atas awan.
 */
internal object Stage6_6Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // ZON 1: Dermaga Karang Awan
        var c = b.segStartPlaza(0)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 3))
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 1 + ZON 2: Taman Anemon Terapung
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSprintHops(c, hops = 5)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segKoopaAlley(c, lengthCols = 48)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // CHECKPOINT 2 + ZON 3: Lengkungan Karang Merah Jambu
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segMultiTierTerrace(c, lengthCols = 54, bonusPower = true)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 4, 3))
        c = b.segSplitBridge(c, spans = 4)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)

        // CHECKPOINT 3 + ZON 4: Arus Langit Ungu
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segKoopaAlley(c, lengthCols = 46)
        c = b.segSprintHops(c, hops = 4)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSplitBridge(c, spans = 3)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 2))

        // CHECKPOINT 4 + ZON 5: Pecutan Terumbu ke Menara Mutiara
        c = b.segCheckpointIsland(c, withPowerUp = true)
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = true)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segSprintHops(c, hops = 4)
        c = b.segKoopaAlley(c, lengthCols = 46)

        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 50,
            code = MarioLevels.codeForIndex(50),
            title = "Terumbu Karang Langit",
            subtitle = "Maraton 5 minit: graviti melayang 0.68x, angin -3.5 & karang awan!",
            theme = MarioLevelTheme.SKY_CORAL_REEF,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.68f,
                windAccel = -3.5f,
                enemySpeedScale = 1.54f,
                timeLimitSeconds = 600f,
                badgeLabel = "Karang Awan • 4 CP"
            ),
            checkpointCols = b.checkpoints
        )
    }
}
