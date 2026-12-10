package com.muzrc.caturmy.mario.worlds.world4

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal fun spawnWorld4AmbientParticles(
    theme: MarioLevelTheme,
    phys: MarioLevelPhysics,
    cameraX: Float,
    out: MutableList<MarioParticle>
) {
    when (theme) {
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 2.5f + Random.nextFloat() * 9.0f,
                        vx = Random.nextFloat() * 1.2f - 0.6f,
                        vy = -0.8f - Random.nextFloat() * 0.8f,
                        colorArgb = if (Random.nextBoolean()) 0xDD18FFFF else 0xDDEA80FC,
                        size = 0.14f,
                        life = 1.3f,
                        maxLife = 1.3f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.DINO_FOSSIL_VALLEY -> {
            if (Random.nextFloat() < 0.20f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18f,
                        y = 2.0f + Random.nextFloat() * 9.5f,
                        vx = -4.0f - Random.nextFloat() * 2.0f,
                        vy = 0.2f - Random.nextFloat() * 0.4f,
                        colorArgb = 0xAAFFAB91,
                        size = 0.12f,
                        life = 1.0f,
                        maxLife = 1.0f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> {
            if (Random.nextFloat() < 0.26f) {
                out.add(
                    MarioParticle(
                        x = cameraX - 0.5f,
                        y = 1.6f + Random.nextFloat() * 8.5f,
                        vx = 9.8f + Random.nextFloat() * 3.0f,
                        vy = -0.5f - Random.nextFloat() * 0.5f,
                        colorArgb = 0x99ECEFF1,
                        size = 0.20f,
                        life = 0.95f,
                        maxLife = 0.95f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.ATLANTIS_RUINS -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 12.2f,
                        vx = -1.8f + Random.nextFloat() * 0.8f,
                        vy = -2.0f - Random.nextFloat() * 1.1f,
                        colorArgb = if (Random.nextBoolean()) 0xCC64FFDA else 0xB3B2EBF2,
                        size = 0.15f,
                        life = 1.5f,
                        maxLife = 1.5f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.TESLA_LAB -> {
            if (Random.nextFloat() < 0.26f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 1.5f + Random.nextFloat() * 9.5f,
                        vx = Random.nextFloat() * 4.4f - 2.2f,
                        vy = Random.nextFloat() * 3.2f - 1.6f,
                        colorArgb = if (Random.nextBoolean()) 0xEE00E5FF else 0xEEFFFFFF,
                        size = 0.12f,
                        life = 0.55f,
                        maxLife = 0.55f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.ORIGAMI_WORLD -> {
            if (Random.nextFloat() < 0.22f) {
                val col = when (Random.nextInt(3)) {
                    0 -> 0xDDFFF59D
                    1 -> 0xDDFFAB91
                    else -> 0xDD80DEEA
                }
                out.add(
                    MarioParticle(
                        x = cameraX + 18f,
                        y = 0.6f + Random.nextFloat() * 9.5f,
                        vx = -6.8f - Random.nextFloat() * 2.4f,
                        vy = 1.1f + Random.nextFloat() * 0.9f,
                        colorArgb = col,
                        size = 0.16f,
                        life = 1.15f,
                        maxLife = 1.15f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.FLOATING_LIBRARY -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 1.5f + Random.nextFloat() * 9.5f,
                        vx = Random.nextFloat() * 1.4f - 0.7f,
                        vy = -1.0f - Random.nextFloat() * 0.7f,
                        colorArgb = if (Random.nextBoolean()) 0xDDFFD54F else 0xDDFFF9C4,
                        size = 0.14f,
                        life = 1.3f,
                        maxLife = 1.3f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.AIRSHIP_ARMADA -> {
            if (Random.nextFloat() < 0.28f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18.5f,
                        y = 1.8f + Random.nextFloat() * 9.5f,
                        vx = -9.5f - Random.nextFloat() * 3.0f,
                        vy = -0.6f + Random.nextFloat() * 1.2f,
                        colorArgb = if (Random.nextBoolean()) 0xAAFFAB40 else 0x88B0BEC5,
                        size = 0.15f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.OMEGA_CITADEL -> {
            if (Random.nextFloat() < 0.30f) {
                val col = when (Random.nextInt(3)) {
                    0 -> 0xEEFFD54F
                    1 -> 0xEEFF1744
                    else -> 0xEE00E5FF
                }
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 12.4f,
                        vx = Random.nextFloat() * 2.0f - 1.0f,
                        vy = -2.8f - Random.nextFloat() * 1.8f,
                        colorArgb = col,
                        size = 0.15f,
                        life = 1.05f,
                        maxLife = 1.05f,
                        noGravity = true
                    )
                )
            }
        }
        else -> Unit
    }
}

internal fun world4BrickShardColor(theme: MarioLevelTheme): Long = when (theme) {
    MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> 0xFF18FFFF
    MarioLevelTheme.DINO_FOSSIL_VALLEY -> 0xFFD84315
    MarioLevelTheme.CLOUD_RAIL_VIADUCT -> 0xFF90A4AE
    MarioLevelTheme.ATLANTIS_RUINS -> 0xFF26A69A
    MarioLevelTheme.TESLA_LAB -> 0xFF00E5FF
    MarioLevelTheme.ORIGAMI_WORLD -> 0xFFFF8A65
    MarioLevelTheme.FLOATING_LIBRARY -> 0xFFFFCA28
    MarioLevelTheme.AIRSHIP_ARMADA -> 0xFF8D6E63
    MarioLevelTheme.OMEGA_CITADEL -> 0xFFFF1744
    else -> 0xFF18FFFF
}
