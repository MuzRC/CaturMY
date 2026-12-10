package com.muzrc.caturmy.mario.worlds.world1

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.MarioWorldPack

internal object World1Pack : MarioWorldPack {

    override val worldNumber: Int = 1

    override val themes: Set<MarioLevelTheme> = setOf(
        MarioLevelTheme.OVERWORLD,
        MarioLevelTheme.UNDERGROUND,
        MarioLevelTheme.LAVA_CASTLE,
        MarioLevelTheme.SKY_CLOUD,
        MarioLevelTheme.DESERT_PYRAMID,
        MarioLevelTheme.SNOW_ICE,
        MarioLevelTheme.CRYSTAL_CAVERN,
        MarioLevelTheme.JUNGLE_NIGHT,
        MarioLevelTheme.FINAL_FORTRESS
    )

    override val settingsSummary: String =
        "World 1 (1-1..1-9 • ~1m): Graviti Ringan (1-4), Mini Bos Piramid 8HP (1-5), Ais Licin (1-6), Musuh Agresif (1-7), Rimba (1-8), Big Bos Raja Lava 12HP (1-9)"

    override fun buildLevels(): List<MarioLevelDef> = World1Levels.buildLevels()

    override fun themeAccent(theme: MarioLevelTheme): Color = world1ThemeAccent(theme)
    override fun castleColor(theme: MarioLevelTheme): Color = world1CastleColor(theme)
    override fun brickColor(theme: MarioLevelTheme): Color = world1BrickColor(theme)
    override fun hardBlockColor(theme: MarioLevelTheme): Color = world1HardBlockColor(theme)

    override fun DrawScope.drawParallaxBackground(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld1Parallax(theme, camX, tilePx, animTime)

    override fun DrawScope.drawFloorHazard(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld1FloorHazard(theme, camX, tilePx, animTime)

    override fun DrawScope.drawGroundTile(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float
    ) = drawWorld1GroundTile(theme, px, py, s)

    override fun DrawScope.drawAmbientParticle(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = drawWorld1AmbientParticle(theme, px, py, s, col, alpha)

    override fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = spawnWorld1AmbientParticles(theme, phys, cameraX, out)

    override fun brickShardColor(theme: MarioLevelTheme): Long = world1BrickShardColor(theme)
    override fun skidDustColor(theme: MarioLevelTheme): Long = world1SkidDustColor(theme)
}
