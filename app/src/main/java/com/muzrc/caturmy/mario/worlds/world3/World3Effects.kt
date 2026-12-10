package com.muzrc.caturmy.mario.worlds.world3

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal fun spawnWorld3AmbientParticles(
    theme: MarioLevelTheme,
    phys: MarioLevelPhysics,
    cameraX: Float,
    out: MutableList<MarioParticle>
) {
    when (theme) {
        MarioLevelTheme.BAMBOO_VALLEY -> {
            if (Random.nextFloat() < 0.20f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 0.4f,
                        vx = -1.6f - Random.nextFloat() * 1.0f,
                        vy = 1.3f + Random.nextFloat() * 0.8f,
                        colorArgb = if (Random.nextBoolean()) 0xCC66BB6A else 0xCCA5D6A7,
                        size = 0.15f,
                        life = 1.5f,
                        maxLife = 1.5f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.GOLDEN_TEMPLE -> {
            if (Random.nextFloat() < 0.18f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 2.0f + Random.nextFloat() * 9.5f,
                        vx = Random.nextFloat() * 0.8f - 0.4f,
                        vy = -1.2f - Random.nextFloat() * 0.8f,
                        colorArgb = if (Random.nextBoolean()) 0xCCFFD54F else 0xCC40C4FF,
                        size = 0.13f,
                        life = 1.2f,
                        maxLife = 1.2f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.CANDY_VILLAGE -> {
            if (Random.nextFloat() < 0.20f) {
                val col = when (Random.nextInt(3)) {
                    0 -> 0xDDFF80AB
                    1 -> 0xDD80D8FF
                    else -> 0xDDFFE57F
                }
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 0.3f,
                        vx = Random.nextFloat() * 1.2f - 0.6f,
                        vy = 1.4f + Random.nextFloat() * 0.8f,
                        colorArgb = col,
                        size = 0.14f,
                        life = 1.4f,
                        maxLife = 1.4f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.GHOST_SHIP -> {
            if (Random.nextFloat() < 0.24f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18f,
                        y = 2.0f + Random.nextFloat() * 9.5f,
                        vx = -7.2f - Random.nextFloat() * 2.5f,
                        vy = -0.4f + Random.nextFloat() * 0.8f,
                        colorArgb = if (Random.nextBoolean()) 0xAA69F0AE else 0x9980DEEA,
                        size = 0.13f,
                        life = 0.9f,
                        maxLife = 0.9f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.VOLCANO_PEAK -> {
            if (Random.nextFloat() < 0.30f) {
                val isEmber = Random.nextBoolean()
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = if (isEmber) 12.4f else 0.4f,
                        vx = Random.nextFloat() * 1.8f - 0.9f,
                        vy = if (isEmber) (-2.8f - Random.nextFloat() * 1.6f) else (2.0f + Random.nextFloat() * 1.2f),
                        colorArgb = if (isEmber) 0xDDFF5722 else 0xAA9E9E9E,
                        size = if (isEmber) 0.14f else 0.11f,
                        life = 1.15f,
                        maxLife = 1.15f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.DIAMOND_ICE_CAVE -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 1.5f + Random.nextFloat() * 9.5f,
                        vx = Random.nextFloat() * 0.6f - 0.3f,
                        vy = 0.8f + Random.nextFloat() * 0.6f,
                        colorArgb = if (Random.nextBoolean()) 0xDDE0F7FA else 0xDD84FFFF,
                        size = 0.13f,
                        life = 1.1f,
                        maxLife = 1.1f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.TIME_ZERO_ZONE -> {
            if (Random.nextFloat() < 0.24f) {
                out.add(
                    MarioParticle(
                        x = cameraX - 0.5f,
                        y = 1.4f + Random.nextFloat() * 9.8f,
                        vx = 11.0f + Random.nextFloat() * 3.5f,
                        vy = 0f,
                        colorArgb = if (Random.nextBoolean()) 0xCCFFD54F else 0xCC40C4FF,
                        size = 0.13f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
            if (Random.nextFloat() < 0.24f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18f,
                        y = 1.5f + Random.nextFloat() * 9.5f,
                        vx = -6.5f - Random.nextFloat() * 2.5f,
                        vy = -0.3f + Random.nextFloat() * 0.6f,
                        colorArgb = if (Random.nextBoolean()) 0xDDFFE082 else 0xCCFFFFFF,
                        size = 0.14f,
                        life = 0.95f,
                        maxLife = 0.95f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.SHADOW_THRONE -> {
            if (Random.nextFloat() < 0.28f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 12.5f,
                        vx = Random.nextFloat() * 1.6f - 0.8f,
                        vy = -2.6f - Random.nextFloat() * 1.6f,
                        colorArgb = if (Random.nextBoolean()) 0xDDD500F9 else 0xDDFF1744,
                        size = 0.15f,
                        life = 1.1f,
                        maxLife = 1.1f,
                        noGravity = true
                    )
                )
            }
        }
        else -> Unit
    }
}

internal fun world3BrickShardColor(theme: MarioLevelTheme): Long = when (theme) {
    MarioLevelTheme.BAMBOO_VALLEY -> 0xFF66BB6A
    MarioLevelTheme.GOLDEN_TEMPLE -> 0xFFFFCA28
    MarioLevelTheme.CANDY_VILLAGE -> 0xFFFF80AB
    MarioLevelTheme.GHOST_SHIP -> 0xFF5D4037
    MarioLevelTheme.VOLCANO_PEAK -> 0xFFD84315
    MarioLevelTheme.DIAMOND_ICE_CAVE -> 0xFF84FFFF
    MarioLevelTheme.TIME_ZERO_ZONE -> 0xFF40C4FF
    MarioLevelTheme.GOLDEN_SKY_BRIDGE -> 0xFFFFD54F
    MarioLevelTheme.SHADOW_THRONE -> 0xFF7B1FA2
    else -> 0xFF66BB6A
}
