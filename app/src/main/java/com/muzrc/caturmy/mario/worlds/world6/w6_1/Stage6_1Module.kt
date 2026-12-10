package com.muzrc.caturmy.mario.worlds.world6.w6_1

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.world6.World6StageModule

internal object Stage6_1Module : World6StageModule {

    override val theme: MarioLevelTheme = MarioLevelTheme.EMERALD_WATERFALL
    override val shortSummary: String = "Air Terjun Zamrud (6-1 • 4 CP)"

    override fun buildLevel(): MarioLevelDef = Stage6_1Level.build()

    override fun themeAccent(): Color = Stage6_1Visuals.accentColor
    override fun castleColor(): Color = Stage6_1Visuals.castleColor
    override fun brickColor(): Color = Stage6_1Visuals.brickColor
    override fun hardBlockColor(): Color = Stage6_1Visuals.hardBlockColor

    override fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_1Visuals) { drawParallax(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_1Visuals) { drawFloorHazard(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        with(Stage6_1Visuals) { drawGroundTile(px, py, s) }
    }

    override fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = with(Stage6_1Visuals) { drawAmbientParticle(px, py, s, col, alpha) }

    override fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = Stage6_1Effects.spawnAmbientParticles(phys, cameraX, out)

    override fun brickShardColor(): Long = Stage6_1Effects.brickShardColor
}
