package com.muzrc.caturmy.mario.worlds

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.muzrc.caturmy.mario.MarioLevelDef
import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import com.muzrc.caturmy.mario.worlds.world1.World1Pack
import com.muzrc.caturmy.mario.worlds.world2.World2Pack
import com.muzrc.caturmy.mario.worlds.world3.World3Pack
import com.muzrc.caturmy.mario.worlds.world4.World4Pack
import com.muzrc.caturmy.mario.worlds.world5.World5Pack

/**
 * Kontrak piawai bagi setiap folder World (world1, world2, ..., world6+).
 * Setiap World membawa peta tahap, visual latar/jubin, dan kesan zarahnya sendiri.
 */
internal interface MarioWorldPack {
    val worldNumber: Int
    val themes: Set<MarioLevelTheme>
    val settingsSummary: String

    fun buildLevels(): List<MarioLevelDef>

    fun themeAccent(theme: MarioLevelTheme): Color
    fun castleColor(theme: MarioLevelTheme): Color
    fun brickColor(theme: MarioLevelTheme): Color
    fun hardBlockColor(theme: MarioLevelTheme): Color

    fun DrawScope.drawParallaxBackground(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    )

    fun DrawScope.drawFloorHazard(
        theme: MarioLevelTheme,
        camX: Float,
        tilePx: Float,
        animTime: Float
    ) {}

    fun DrawScope.drawGroundTile(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float
    )

    fun DrawScope.drawAmbientParticle(
        theme: MarioLevelTheme,
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean = false

    fun spawnAmbientParticles(
        theme: MarioLevelTheme,
        phys: MarioLevelPhysics,
        cameraX: Float,
        out: MutableList<MarioParticle>
    ) {}

    fun brickShardColor(theme: MarioLevelTheme): Long

    fun skidDustColor(theme: MarioLevelTheme): Long = 0xFFE0E0E0
}

/**
 * Pendaftaran berpusat untuk semua folder World.
 * Untuk tambah World 6 nanti: buat folder worlds/world6/ dan masukkan World6Pack di sini sahaja.
 */
internal object MarioWorldRegistry {
    val packs: List<MarioWorldPack> = listOf(
        World1Pack,
        World2Pack,
        World3Pack,
        World4Pack,
        World5Pack
    )

    private val byTheme: Map<MarioLevelTheme, MarioWorldPack> by lazy {
        buildMap {
            packs.forEach { pack ->
                pack.themes.forEach { theme ->
                    put(theme, pack)
                }
            }
        }
    }

    fun findPack(theme: MarioLevelTheme): MarioWorldPack? = byTheme[theme]
}
