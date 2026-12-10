package com.muzrc.caturmy.mario.worlds.world6.w6_5

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.world6.World6StageModule

internal object Stage6_5Module : World6StageModule {

    override val theme: MarioLevelTheme = MarioLevelTheme.ABYSS_SUBMARINE
    override val shortSummary: String = "Kapal Selam Mini Bos (6-5 • 16 HP)"

    override fun buildLevel(): MarioLevelDef = Stage6_5Level.build()

    override fun themeAccent(): Color = Stage6_5Visuals.accentColor
    override fun castleColor(): Color = Stage6_5Visuals.castleColor
    override fun brickColor(): Color = Stage6_5Visuals.brickColor
    override fun hardBlockColor(): Color = Stage6_5Visuals.hardBlockColor

    override fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_5Visuals) { drawParallax(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_5Visuals) { drawFloorHazard(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        with(Stage6_5Visuals) { drawGroundTile(px, py, s) }
    }

    override fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = with(Stage6_5Visuals) { drawAmbientParticle(px, py, s, col, alpha) }

    override fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = Stage6_5Effects.spawnAmbientParticles(phys, cameraX, out)

    override fun brickShardColor(): Long = Stage6_5Effects.brickShardColor
    override fun skidDustColor(): Long = Stage6_5Effects.skidDustColor
}
