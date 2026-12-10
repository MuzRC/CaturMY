package com.muzrc.caturmy.mario.worlds.world6.w6_2

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.world6.World6StageModule

internal object Stage6_2Module : World6StageModule {

    override val theme: MarioLevelTheme = MarioLevelTheme.STAINED_GLASS_CITY
    override val shortSummary: String = "Kota Kaca Patri (6-2 • 4 CP)"

    override fun buildLevel(): MarioLevelDef = Stage6_2Level.build()

    override fun themeAccent(): Color = Stage6_2Visuals.accentColor
    override fun castleColor(): Color = Stage6_2Visuals.castleColor
    override fun brickColor(): Color = Stage6_2Visuals.brickColor
    override fun hardBlockColor(): Color = Stage6_2Visuals.hardBlockColor

    override fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_2Visuals) { drawParallax(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_2Visuals) { drawFloorHazard(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        with(Stage6_2Visuals) { drawGroundTile(px, py, s) }
    }

    override fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = with(Stage6_2Visuals) { drawAmbientParticle(px, py, s, col, alpha) }

    override fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = Stage6_2Effects.spawnAmbientParticles(phys, cameraX, out)

    override fun brickShardColor(): Long = Stage6_2Effects.brickShardColor
    override fun skidDustColor(): Long = Stage6_2Effects.skidDustColor
}
