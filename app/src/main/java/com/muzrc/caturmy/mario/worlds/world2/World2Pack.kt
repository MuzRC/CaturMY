package com.muzrc.caturmy.mario.worlds.world2

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.MarioWorldPack

internal object World2Pack : MarioWorldPack {

    override val worldNumber: Int = 2

    override val themes: Set<MarioLevelTheme> = setOf(
        MarioLevelTheme.DEEP_OCEAN,
        MarioLevelTheme.SPACE_STATION,
        MarioLevelTheme.DRAGON_FORTRESS,
        MarioLevelTheme.CYBER_CITY,
        MarioLevelTheme.CLOCKWORK_FACTORY,
        MarioLevelTheme.ACID_SWAMP,
        MarioLevelTheme.THUNDER_TOWER,
        MarioLevelTheme.SAKURA_GARDEN,
        MarioLevelTheme.GALAXY_CORE
    )

    override val settingsSummary: String =
        "World 2 (2-1..2-9 • ~2m • 1 CP): Lautan & Angkasa (2-1..2-2), Mini Bos Jentera Tembaga 10HP (2-5), Ribut Guruh (2-7), Big Bos Penjaga Galaksi 14HP (2-9)"

    override fun buildLevels(): List<MarioLevelDef> = World2Levels.buildLevels()

    override fun themeAccent(theme: MarioLevelTheme): Color = world2ThemeAccent(theme)
    override fun castleColor(theme: MarioLevelTheme): Color = world2CastleColor(theme)
    override fun brickColor(theme: MarioLevelTheme): Color = world2BrickColor(theme)
    override fun hardBlockColor(theme: MarioLevelTheme): Color = world2HardBlockColor(theme)

    override fun DrawScope.drawParallaxBackground(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld2Parallax(theme, camX, tilePx, animTime)

    override fun DrawScope.drawFloorHazard(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) = drawWorld2FloorHazard(theme, camX, tilePx, animTime)

    override fun DrawScope.drawGroundTile(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float
    ) = drawWorld2GroundTile(theme, px, py, s)

    override fun DrawScope.drawAmbientParticle(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = drawWorld2AmbientParticle(theme, px, py, s, col, alpha)

    override fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) = spawnWorld2AmbientParticles(theme, phys, cameraX, out)

    override fun brickShardColor(theme: MarioLevelTheme): Long = world2BrickShardColor(theme)

    override fun skidDustColor(theme: MarioLevelTheme): Long = when (theme) {
        MarioLevelTheme.DEEP_OCEAN -> 0xFF80DEEA
        MarioLevelTheme.SPACE_STATION -> 0xFFB0BEC5
        MarioLevelTheme.DRAGON_FORTRESS -> 0xFFFFAB91
        MarioLevelTheme.CYBER_CITY -> 0xFF80D8FF
        MarioLevelTheme.CLOCKWORK_FACTORY -> 0xFFFFCC80
        MarioLevelTheme.ACID_SWAMP -> 0xFFA5D6A7
        MarioLevelTheme.THUNDER_TOWER -> 0xFFCFD8DC
        MarioLevelTheme.SAKURA_GARDEN -> 0xFFF8BBD0
        MarioLevelTheme.GALAXY_CORE -> 0xFFB388FF
        else -> 0xFFE0E0E0
    }
}
