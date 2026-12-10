package com.muzrc.caturmy.mario.worlds.world4

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.MarioWorldPack

internal object World4Pack : MarioWorldPack {

    override val worldNumber: Int = 4

    override val themes: Set<MarioLevelTheme> = setOf(
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN,
        MarioLevelTheme.DINO_FOSSIL_VALLEY,
        MarioLevelTheme.CLOUD_RAIL_VIADUCT,
        MarioLevelTheme.ATLANTIS_RUINS,
        MarioLevelTheme.TESLA_LAB,
        MarioLevelTheme.ORIGAMI_WORLD,
        MarioLevelTheme.FLOATING_LIBRARY,
        MarioLevelTheme.AIRSHIP_ARMADA,
        MarioLevelTheme.OMEGA_CITADEL
    )

    override val settingsSummary: String =
        "World 4 (4-1..4-9 • ~3m • 2 CP): Taman Cendawan (4-1), Rel Awan (4-3), Mini Bos Teras Tesla 14HP (4-5), Armada Udara (4-8), Big Bos Jeneral Omega 18HP (4-9)"

    override fun buildLevels(): List<MarioLevelDef> = World4Levels.buildLevels()

    override fun themeAccent(theme: MarioLevelTheme): Color = world4ThemeAccent(theme)
    override fun castleColor(theme: MarioLevelTheme): Color = world4CastleColor(theme)
    override fun brickColor(theme: MarioLevelTheme): Color = world4BrickColor(theme)
    override fun hardBlockColor(theme: MarioLevelTheme): Color = world4HardBlockColor(theme)

    override fun DrawScope.drawParallaxBackground(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld4Parallax(theme, camX, tilePx, animTime)

    override fun DrawScope.drawFloorHazard(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld4FloorHazard(theme, camX, tilePx, animTime)

    override fun DrawScope.drawGroundTile(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float
    ) = drawWorld4GroundTile(theme, px, py, s)

    override fun DrawScope.drawAmbientParticle(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = drawWorld4AmbientParticle(theme, px, py, s, col, alpha)

    override fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = spawnWorld4AmbientParticles(theme, phys, cameraX, out)

    override fun brickShardColor(theme: MarioLevelTheme): Long = world4BrickShardColor(theme)

    override fun skidDustColor(theme: MarioLevelTheme): Long = when (theme) {
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> 0xFFB9F6CA
        MarioLevelTheme.DINO_FOSSIL_VALLEY -> 0xFFD7CCC8
        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> 0xFFFFFFFF
        MarioLevelTheme.ATLANTIS_RUINS -> 0xFF80DEEA
        MarioLevelTheme.TESLA_LAB -> 0xFF84FFFF
        MarioLevelTheme.ORIGAMI_WORLD -> 0xFFFFF9C4
        MarioLevelTheme.FLOATING_LIBRARY -> 0xFFE1BEE7
        MarioLevelTheme.AIRSHIP_ARMADA -> 0xFFCFD8DC
        MarioLevelTheme.OMEGA_CITADEL -> 0xFFFF8A80
        else -> 0xFFE0E0E0
    }
}
