package com.muzrc.caturmy.mario.worlds.world1

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal fun spawnWorld1AmbientParticles(
    theme: MarioLevelTheme,
    phys: MarioLevelPhysics,
    cameraX: Float,
    out: MutableList<MarioParticle>
) {
    when (theme) {
        MarioLevelTheme.DESERT_PYRAMID -> {
            if (Random.nextFloat() < 0.24f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18f,
                        y = 2.5f + Random.nextFloat() * 8.5f,
                        vx = phys.windAccel * 2.4f,
                        vy = -0.3f,
                        colorArgb = 0xAAFFE082,
                        size = 0.13f,
                        life = 0.75f,
                        maxLife = 0.75f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.SNOW_ICE -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 19f,
                        y = 0.2f,
                        vx = -0.9f,
                        vy = 1.6f,
                        colorArgb = 0xCCFFFFFF,
                        size = 0.12f,
                        life = 1.3f,
                        maxLife = 1.3f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.JUNGLE_NIGHT -> {
            if (Random.nextFloat() < 0.16f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 3.5f + Random.nextFloat() * 7.5f,
                        vx = Random.nextFloat() * 1.2f - 0.6f,
                        vy = -0.5f - Random.nextFloat() * 0.6f,
                        colorArgb = 0xDDCDDC39,
                        size = 0.13f,
                        life = 1.2f,
                        maxLife = 1.2f,
                        noGravity = true
                    )
                )
            }
        }
        else -> Unit
    }
}

internal fun world1BrickShardColor(theme: MarioLevelTheme): Long = when (theme) {
    MarioLevelTheme.OVERWORLD -> 0xFFD86C34
    MarioLevelTheme.UNDERGROUND -> 0xFF5C85D6
    MarioLevelTheme.LAVA_CASTLE -> 0xFF78909C
    MarioLevelTheme.SKY_CLOUD -> 0xFFE3F2FD
    MarioLevelTheme.DESERT_PYRAMID -> 0xFFE6B566
    MarioLevelTheme.SNOW_ICE -> 0xFF81D4FA
    MarioLevelTheme.CRYSTAL_CAVERN -> 0xFFAB47BC
    MarioLevelTheme.FINAL_FORTRESS -> 0xFF455A64
    MarioLevelTheme.JUNGLE_NIGHT -> 0xFF43A047
    else -> 0xFFD86C34
}

internal fun world1SkidDustColor(theme: MarioLevelTheme): Long =
    if (theme == MarioLevelTheme.SNOW_ICE) 0xFFE1F5FE else 0xFFE0E0E0
