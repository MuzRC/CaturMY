package com.muzrc.caturmy.mario.worlds.world3

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.MarioWorldPack

internal object World3Pack : MarioWorldPack {

    override val worldNumber: Int = 3

    override val themes: Set<MarioLevelTheme> = setOf(
        MarioLevelTheme.BAMBOO_VALLEY,
        MarioLevelTheme.GOLDEN_TEMPLE,
        MarioLevelTheme.CANDY_VILLAGE,
        MarioLevelTheme.GHOST_SHIP,
        MarioLevelTheme.VOLCANO_PEAK,
        MarioLevelTheme.DIAMOND_ICE_CAVE,
        MarioLevelTheme.TIME_ZERO_ZONE,
        MarioLevelTheme.GOLDEN_SKY_BRIDGE,
        MarioLevelTheme.SHADOW_THRONE
    )

    override val settingsSummary: String =
        "World 3 (3-1..3-9 • ~2m • 1 CP): Lembah Buluh (3-1), Kapal Hantu (3-4), Mini Bos Raksasa Magma 12HP (3-5), Zon Sifar (3-7), Big Bos Maharaja Bayang 16HP (3-9)"

    override fun buildLevels(): List<MarioLevelDef> = World3Levels.buildLevels()

    override fun themeAccent(theme: MarioLevelTheme): Color = world3ThemeAccent(theme)
    override fun castleColor(theme: MarioLevelTheme): Color = world3CastleColor(theme)
    override fun brickColor(theme: MarioLevelTheme): Color = world3BrickColor(theme)
    override fun hardBlockColor(theme: MarioLevelTheme): Color = world3HardBlockColor(theme)

    override fun DrawScope.drawParallaxBackground(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld3Parallax(theme, camX, tilePx, animTime)

    override fun DrawScope.drawFloorHazard(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld3FloorHazard(theme, camX, tilePx, animTime)

    override fun DrawScope.drawGroundTile(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float
    ) = drawWorld3GroundTile(theme, px, py, s)

    override fun DrawScope.drawAmbientParticle(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = drawWorld3AmbientParticle(theme, px, py, s, col, alpha)

    override fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = spawnWorld3AmbientParticles(theme, phys, cameraX, out)

    override fun brickShardColor(theme: MarioLevelTheme): Long = world3BrickShardColor(theme)

    override fun skidDustColor(theme: MarioLevelTheme): Long = when (theme) {
        MarioLevelTheme.BAMBOO_VALLEY -> 0xFFC5E1A5
        MarioLevelTheme.GOLDEN_TEMPLE -> 0xFFFFE082
        MarioLevelTheme.CANDY_VILLAGE -> 0xFFF8BBD0
        MarioLevelTheme.GHOST_SHIP -> 0xFFB0BEC5
        MarioLevelTheme.VOLCANO_PEAK -> 0xFFFFAB91
        MarioLevelTheme.DIAMOND_ICE_CAVE -> 0xFFE0F7FA
        MarioLevelTheme.TIME_ZERO_ZONE -> 0xFF80D8FF
        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> 0xFFFFF59D
        MarioLevelTheme.SHADOW_THRONE -> 0xFFCE93D8
        else -> 0xFFE0E0E0
    }
}
