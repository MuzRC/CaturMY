package com.muzrc.caturmy.mario.worlds.world5

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.MarioWorldPack

internal object World5Pack : MarioWorldPack {

    override val worldNumber: Int = 5

    override val themes: Set<MarioLevelTheme> = setOf(
        MarioLevelTheme.SHINOBI_ROOFTOPS,
        MarioLevelTheme.MINE_RAIL_TUNNEL,
        MarioLevelTheme.MIDNIGHT_CIRCUS,
        MarioLevelTheme.MAGNETIC_CITY,
        MarioLevelTheme.POLAR_AURORA_PEAKS,
        MarioLevelTheme.TOY_BLOCK_TOWN,
        MarioLevelTheme.HOURGLASS_SANDSTORM,
        MarioLevelTheme.SOLAR_CORE_REACTOR,
        MarioLevelTheme.COSMIC_EMPEROR_PALACE
    )

    override val settingsSummary: String =
        "World 5 (5-1..5-9 • ~3m • 2 CP): Bumbung Shinobi (5-1), Bandar Magnet (5-4), Mini Bos Penjaga Aurora 15HP (5-5), Reaktor Suria (5-8), Big Bos Maharaja Kosmos 20HP (5-9)"

    override fun buildLevels(): List<MarioLevelDef> = World5Levels.buildLevels()

    override fun themeAccent(theme: MarioLevelTheme): Color = world5ThemeAccent(theme)
    override fun castleColor(theme: MarioLevelTheme): Color = world5CastleColor(theme)
    override fun brickColor(theme: MarioLevelTheme): Color = world5BrickColor(theme)
    override fun hardBlockColor(theme: MarioLevelTheme): Color = world5HardBlockColor(theme)

    override fun DrawScope.drawParallaxBackground(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld5Parallax(theme, camX, tilePx, animTime)

    override fun DrawScope.drawFloorHazard(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld5FloorHazard(theme, camX, tilePx, animTime)

    override fun DrawScope.drawGroundTile(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float
    ) = drawWorld5GroundTile(theme, px, py, s)

    override fun DrawScope.drawAmbientParticle(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = drawWorld5AmbientParticle(theme, px, py, s, col, alpha)

    override fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = spawnWorld5AmbientParticles(theme, phys, cameraX, out)

    override fun brickShardColor(theme: MarioLevelTheme): Long = world5BrickShardColor(theme)

    override fun skidDustColor(theme: MarioLevelTheme): Long = when (theme) {
        MarioLevelTheme.SHINOBI_ROOFTOPS -> 0xFFB0BEC5
        MarioLevelTheme.MINE_RAIL_TUNNEL -> 0xFFBCAAA4
        MarioLevelTheme.MIDNIGHT_CIRCUS -> 0xFFFF80AB
        MarioLevelTheme.MAGNETIC_CITY -> 0xFF80D8FF
        MarioLevelTheme.POLAR_AURORA_PEAKS -> 0xFFB9F6CA
        MarioLevelTheme.TOY_BLOCK_TOWN -> 0xFFFFF59D
        MarioLevelTheme.HOURGLASS_SANDSTORM -> 0xFFFFE082
        MarioLevelTheme.SOLAR_CORE_REACTOR -> 0xFFFFAB40
        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> 0xFFEA80FC
        else -> 0xFFE0E0E0
    }
}
