package com.muzrc.caturmy.mario.worlds.world6.w6_9

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.world6.World6StageModule

internal object Stage6_9Module : World6StageModule {

    override val theme: MarioLevelTheme = MarioLevelTheme.ETERNAL_THRONE
    override val shortSummary: String = "Singgahsana Abadi Big Bos (6-9 • 24 HP)"

    override fun buildLevel(): MarioLevelDef = Stage6_9Level.build()

    override fun themeAccent(): Color = Stage6_9Visuals.accentColor
    override fun castleColor(): Color = Stage6_9Visuals.castleColor
    override fun brickColor(): Color = Stage6_9Visuals.brickColor
    override fun hardBlockColor(): Color = Stage6_9Visuals.hardBlockColor

    override fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_9Visuals) { drawParallax(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        with(Stage6_9Visuals) { drawFloorHazard(camX, tilePx, animTime) }
    }

    override fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        with(Stage6_9Visuals) { drawGroundTile(px, py, s) }
    }

    override fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = with(Stage6_9Visuals) { drawAmbientParticle(px, py, s, col, alpha) }

    override fun spawnAmbientParticles(
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = Stage6_9Effects.spawnAmbientParticles(phys, cameraX, out)

    override fun brickShardColor(): Long = Stage6_9Effects.brickShardColor
    override fun skidDustColor(): Long = Stage6_9Effects.skidDustColor
}
