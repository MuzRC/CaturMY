package com.muzrc.caturmy.mario.worlds.world6.w6_1

import com.muzrc.caturmy.mario.*
import com.muzrc.caturmy.mario.worlds.world6.World6Builder

/**
 * WORLD 6-1: LEMBAH AIR TERJUN ZAMRUD (Edisi Maraton 5 Minit • ~1,260 Kolum • 4 Checkpoint)
 * Disusun kepada 5 Zon berbeza rentak (~1 minit setiap zon) dengan 1 Bendera Semakan
 * dan 1 Kotak Kuasa pada permulaan setiap zon.
 */
internal object Stage6_1Level {

    fun build(): MarioLevelDef {
        val totalCols = 1260
        val b = World6Builder(totalCols)

        // =====================================================================
        // ZON 1 (0..244): PINTU LEMBAH ZAMRUD
        // =====================================================================
        var c = b.segStartPlaza(0)                                          // 0..27
        c = b.segSteppingRavine(c, islands = 3, gapSize = 3, withEnemies = false) // ~28..64
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 2, 3))              // ~65..108
        c = b.segMultiTierTerrace(c, lengthCols = 52)                       // ~109..160
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)                  // ~161..195
        c = b.segSprintHops(c, hops = 4)                                    // ~196..244

        // =====================================================================
        // CHECKPOINT 1 (~kolum 250) + ZON 2 (~262..494): TERES AIR TERJUN BERTINGKAT
        // =====================================================================
        c = b.segCheckpointIsland(c, withPowerUp = true)                    // CP1 + Kuasa 2
        c = b.segMultiTierTerrace(c, lengthCols = 54)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPipeRun(c, pipeHeights = listOf(2, 3, 4, 3))
        c = b.segPyramidValley(c, steps = 4, pitWidth = 3)

        // =====================================================================
        // CHECKPOINT 2 (~kolum 500) + ZON 3 (~515..744): KORIDOR PAIP & JAMBATAN AIR
        // =====================================================================
        c = b.segCheckpointIsland(c, withPowerUp = true)                    // CP2 + Kuasa 3
        c = b.segPipeRun(c, pipeHeights = listOf(3, 2, 4, 3, 2))
        c = b.segSplitBridge(c, spans = 3)
        c = b.segKoopaAlley(c, lengthCols = 48, bonusPower = true)          // Kuasa Bonus!
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)
        c = b.segSprintHops(c, hops = 4)

        // =====================================================================
        // CHECKPOINT 3 (~kolum 750) + ZON 4 (~765..994): TEBING PELANGI TINGGI
        // =====================================================================
        c = b.segCheckpointIsland(c, withPowerUp = true)                    // CP3 + Kuasa 4
        c = b.segMultiTierTerrace(c, lengthCols = 54)
        c = b.segSplitBridge(c, spans = 4)
        c = b.segCavernOverhang(c, lengthCols = 56)
        c = b.segPyramidValley(c, steps = 5, pitWidth = 3)
        c = b.segPipeRun(c, pipeHeights = listOf(3, 4, 2, 4))

        // =====================================================================
        // CHECKPOINT 4 (~kolum 1000) + ZON 5 (~1015..1260): PECUTAN KLIMAKS KE ISTANA ZAMRUD
        // =====================================================================
        c = b.segCheckpointIsland(c, withPowerUp = true)                    // CP4 + Kuasa 5
        c = b.segSprintHops(c, hops = 5)
        c = b.segMultiTierTerrace(c, lengthCols = 52)
        c = b.segKoopaAlley(c, lengthCols = 46)
        c = b.segSteppingRavine(c, islands = 4, gapSize = 3, withEnemies = true)

        // Sambung laluan akhir & bina Tangga Kemenangan + Bendera + Istana
        val flagCol = b.segFinalApproach(c)

        return MarioLevelDef(
            index = 45,
            code = MarioLevels.codeForIndex(45),
            title = "Lembah Air Terjun Zamrud",
            subtitle = "Maraton 5 minit: 5 zon air terjun, 4 Checkpoint & jambatan lumut!",
            theme = MarioLevelTheme.EMERALD_WATERFALL,
            widthCols = totalCols,
            heightRows = MarioLevels.ROWS,
            flagCol = flagCol,
            tiles = b.grid.map { it.toList() },
            initialCoins = b.coins,
            initialEnemies = b.enemies,
            physics = MarioLevelPhysics(
                gravityScale = 0.94f,
                enemySpeedScale = 1.38f,
                timeLimitSeconds = 600f,
                badgeLabel = "Maraton 5m • 4 CP"
            ),
            checkpointCols = b.checkpoints
        )
    }
}
