package com.muzrc.caturmy.mario.worlds.world5

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal fun spawnWorld5AmbientParticles(
    theme: MarioLevelTheme,
    phys: MarioLevelPhysics,
    cameraX: Float,
    out: MutableList<MarioParticle>
) {
    when (theme) {
        MarioLevelTheme.SHINOBI_ROOFTOPS -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 0.4f,
                        vx = -2.2f - Random.nextFloat() * 1.2f,
                        vy = 1.4f + Random.nextFloat() * 0.9f,
                        colorArgb = if (Random.nextBoolean()) 0xCCEF5350 else 0xBB90A4AE,
                        size = 0.15f,
                        life = 1.4f,
                        maxLife = 1.4f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.MINE_RAIL_TUNNEL -> {
            if (Random.nextFloat() < 0.20f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 1.8f + Random.nextFloat() * 9.5f,
                        vx = Random.nextFloat() * 1.0f - 0.5f,
                        vy = -0.7f - Random.nextFloat() * 0.6f,
                        colorArgb = if (Random.nextBoolean()) 0xDDFFD54F else 0xAAFFAB40,
                        size = 0.13f,
                        life = 1.15f,
                        maxLife = 1.15f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.MIDNIGHT_CIRCUS -> {
            if (Random.nextFloat() < 0.25f) {
                val col = when (Random.nextInt(3)) {
                    0 -> 0xEEFF5252
                    1 -> 0xEEFFD740
                    else -> 0xEE40C4FF
                }
                out.add(
                    MarioParticle(
                        x = cameraX - 0.4f + Random.nextFloat() * 16f,
                        y = 0.4f,
                        vx = 3.2f + Random.nextFloat() * 1.6f,
                        vy = 1.6f + Random.nextFloat() * 1.0f,
                        colorArgb = col,
                        size = 0.15f,
                        life = 1.45f,
                        maxLife = 1.45f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.MAGNETIC_CITY -> {
            if (Random.nextFloat() < 0.26f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18.2f,
                        y = 1.5f + Random.nextFloat() * 9.5f,
                        vx = -10.2f - Random.nextFloat() * 3.0f,
                        vy = 0f,
                        colorArgb = if (Random.nextBoolean()) 0xDDFF5252 else 0xDD448AFF,
                        size = 0.13f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.POLAR_AURORA_PEAKS -> {
            if (Random.nextFloat() < 0.26f) {
                val col = when (Random.nextInt(3)) {
                    0 -> 0xDD69F0AE
                    1 -> 0xDDEA80FC
                    else -> 0xDDFFFFFF
                }
                out.add(
                    MarioParticle(
                        x = cameraX + 18f,
                        y = 0.4f + Random.nextFloat() * 9.5f,
                        vx = -5.8f - Random.nextFloat() * 2.2f,
                        vy = 1.2f + Random.nextFloat() * 0.9f,
                        colorArgb = col,
                        size = 0.13f,
                        life = 1.2f,
                        maxLife = 1.2f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.TOY_BLOCK_TOWN -> {
            if (Random.nextFloat() < 0.22f) {
                val col = when (Random.nextInt(3)) {
                    0 -> 0xEEFF5252
                    1 -> 0xEEFFEB3B
                    else -> 0xEE29B6F6
                }
                out.add(
                    MarioParticle(
                        x = cameraX - 0.5f,
                        y = 1.4f + Random.nextFloat() * 9.2f,
                        vx = 8.4f + Random.nextFloat() * 2.8f,
                        vy = 0.3f - Random.nextFloat() * 0.6f,
                        colorArgb = col,
                        size = 0.15f,
                        life = 1.0f,
                        maxLife = 1.0f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.HOURGLASS_SANDSTORM -> {
            if (Random.nextFloat() < 0.38f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18.5f,
                        y = 1.2f + Random.nextFloat() * 10.2f,
                        vx = -13.5f - Random.nextFloat() * 3.5f,
                        vy = 0.5f - Random.nextFloat() * 1.0f,
                        colorArgb = if (Random.nextBoolean()) 0xCCFFD54F else 0xBBFFB74D,
                        size = 0.13f,
                        life = 0.72f,
                        maxLife = 0.72f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.SOLAR_CORE_REACTOR -> {
            if (Random.nextFloat() < 0.30f) {
                out.add(
                    MarioParticle(
                        x = cameraX - 0.5f,
                        y = 1.4f + Random.nextFloat() * 10.0f,
                        vx = 11.2f + Random.nextFloat() * 3.2f,
                        vy = -0.8f + Random.nextFloat() * 1.6f,
                        colorArgb = if (Random.nextBoolean()) 0xEEFFF176 else 0xEEFF6D00,
                        size = 0.15f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> {
            if (Random.nextFloat() < 0.32f) {
                val col = when (Random.nextInt(3)) {
                    0 -> 0xEEFFFFFF
                    1 -> 0xEEFFD54F
                    else -> 0xEEB388FF
                }
                out.add(
                    MarioParticle(
                        x = cameraX + 18.2f,
                        y = 1.2f + Random.nextFloat() * 10.5f,
                        vx = -8.6f - Random.nextFloat() * 2.8f,
                        vy = -1.2f + Random.nextFloat() * 2.4f,
                        colorArgb = col,
                        size = 0.14f,
                        life = 1.0f,
                        maxLife = 1.0f,
                        noGravity = true
                    )
                )
            }
        }
        else -> Unit
    }
}

internal fun world5BrickShardColor(theme: MarioLevelTheme): Long = when (theme) {
    MarioLevelTheme.SHINOBI_ROOFTOPS -> 0xFFEF5350
    MarioLevelTheme.MINE_RAIL_TUNNEL -> 0xFFFFCA28
    MarioLevelTheme.MIDNIGHT_CIRCUS -> 0xFFFF5252
    MarioLevelTheme.MAGNETIC_CITY -> 0xFF448AFF
    MarioLevelTheme.POLAR_AURORA_PEAKS -> 0xFF69F0AE
    MarioLevelTheme.TOY_BLOCK_TOWN -> 0xFFFFEB3B
    MarioLevelTheme.HOURGLASS_SANDSTORM -> 0xFFFFB74D
    MarioLevelTheme.SOLAR_CORE_REACTOR -> 0xFFFF6D00
    MarioLevelTheme.COSMIC_EMPEROR_PALACE -> 0xFFFFD54F
    else -> 0xFFEF5350
}
