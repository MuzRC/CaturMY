package com.muzrc.caturmy.mario.worlds.world6

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle

/**
 * Kontrak piawai bagi setiap subfolder tahap World 6 (w6_1, w6_2, ..., w6_9).
 */
internal interface World6StageModule {
    val theme: MarioLevelTheme
    val shortSummary: String

    fun buildLevel(): MarioLevelDef

    fun themeAccent(): Color
    fun castleColor(): Color
    fun brickColor(): Color
    fun hardBlockColor(): Color

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float)
    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {}
    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float)

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = false

    fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {}

    fun brickShardColor(): Long
    fun skidDustColor(): Long = 0xFFE0E0E0
}
