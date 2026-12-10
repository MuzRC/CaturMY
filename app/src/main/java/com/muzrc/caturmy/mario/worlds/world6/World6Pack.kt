package com.muzrc.caturmy.mario.worlds.world6

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.MarioWorldPack
import com.muzrc.caturmy.mario.worlds.world6.w6_1.Stage6_1Module
import com.muzrc.caturmy.mario.worlds.world6.w6_2.Stage6_2Module
import com.muzrc.caturmy.mario.worlds.world6.w6_3.Stage6_3Module
import com.muzrc.caturmy.mario.worlds.world6.w6_4.Stage6_4Module
import com.muzrc.caturmy.mario.worlds.world6.w6_5.Stage6_5Module
import com.muzrc.caturmy.mario.worlds.world6.w6_6.Stage6_6Module
import com.muzrc.caturmy.mario.worlds.world6.w6_7.Stage6_7Module
import com.muzrc.caturmy.mario.worlds.world6.w6_8.Stage6_8Module
import com.muzrc.caturmy.mario.worlds.world6.w6_9.Stage6_9Module

/**
 * Pek utama World 6 (Edisi Maraton 5 Minit).
 * Setiap tahap duduk dalam subfolder sendiri (w6_1..w6_9) dan didaftar di [stages].
 */
internal object World6Pack : MarioWorldPack {

    private val stages: List<World6StageModule> = listOf(
        Stage6_1Module,
        Stage6_2Module,
        Stage6_3Module,
        Stage6_4Module,
        Stage6_5Module,
        Stage6_6Module,
        Stage6_7Module,
        Stage6_8Module,
        Stage6_9Module
    )

    private val byTheme: Map<MarioLevelTheme, World6StageModule> by lazy {
        stages.associateBy { it.theme }
    }

    override val worldNumber: Int = 6

    override val themes: Set<MarioLevelTheme> = stages.map { it.theme }.toSet()

    override val settingsSummary: String
        get() = "World 6 (Maraton 5 Minit): " + stages.joinToString(", ") { it.shortSummary }

    override fun buildLevels(): List<MarioLevelDef> = stages.map { it.buildLevel() }

    override fun themeAccent(theme: MarioLevelTheme): Color =
        byTheme[theme]?.themeAccent() ?: Color(0xFF00E676)

    override fun castleColor(theme: MarioLevelTheme): Color =
        byTheme[theme]?.castleColor() ?: Color(0xFF1B5E20)

    override fun brickColor(theme: MarioLevelTheme): Color =
        byTheme[theme]?.brickColor() ?: Color(0xFF2E7D6B)

    override fun hardBlockColor(theme: MarioLevelTheme): Color =
        byTheme[theme]?.hardBlockColor() ?: Color(0xFF4E8C76)

    override fun DrawScope.drawParallaxBackground(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) {
        byTheme[theme]?.let { mod -> with(mod) { drawParallax(camX, tilePx, animTime) } }
    }

    override fun DrawScope.drawFloorHazard(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) {
        byTheme[theme]?.let { mod -> with(mod) { drawFloorHazard(camX, tilePx, animTime) } }
    }

    override fun DrawScope.drawGroundTile(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float
    ) {
        byTheme[theme]?.let { mod -> with(mod) { drawGroundTile(px, py, s) } }
    }

    override fun DrawScope.drawAmbientParticle(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = byTheme[theme]?.let { mod ->
        with(mod) { drawAmbientParticle(px, py, s, col, alpha) }
    } ?: false

    override fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {
        byTheme[theme]?.spawnAmbientParticles(phys, cameraX, out)
    }

    override fun brickShardColor(theme: MarioLevelTheme): Long =
        byTheme[theme]?.brickShardColor() ?: 0xFF4DB6AC

    override fun skidDustColor(theme: MarioLevelTheme): Long =
        byTheme[theme]?.skidDustColor() ?: 0xFFE0E0E0
}
