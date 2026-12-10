package com.muzrc.caturmy.mario.worlds.world6.w6_3

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.world6.World6StageModule

internal object Stage6_3Module : World6StageModule {

    override val theme: MarioLevelTheme = MarioLevelTheme.SUNSET_WINDMILL
    override val shortSummary: String = "Kincir Angin Senja (6-3 • 4 CP)"

    override fun buildLevel(): MarioLevelDef = Stage6_3Level.build()

    override fun themeAccent(): Color = Stage6_3Visuals.accentColor
    override fun castleColor(): Color = Stage6_3Visuals.castleColor
    override fun brickColor(): Color = Stage6_3Visuals.brickColor
    override fun hardBlockColor(): Color = Stage6_3Visuals.hardBlockColor

    override fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_3Visuals) { drawParallax(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        with(Stage6_3Visuals) { drawGroundTile(px, py, s) }
    }

    override fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = with(Stage6_3Visuals) { drawAmbientParticle(px, py, s, col, alpha) }

    override fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = Stage6_3Effects.spawnAmbientParticles(phys, cameraX, out)

    override fun brickShardColor(): Long = Stage6_3Effects.brickShardColor
}
