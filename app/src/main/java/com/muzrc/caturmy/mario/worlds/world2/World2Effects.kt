package com.muzrc.caturmy.mario.worlds.world2

import com.muzrc.caturmy.mario.MarioLevelPhysics
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioParticle
import kotlin.random.Random

internal fun spawnWorld2AmbientParticles(
    theme: MarioLevelTheme,
    phys: MarioLevelPhysics,
    cameraX: Float,
    out: MutableList<MarioParticle>
) {
    when (theme) {
        MarioLevelTheme.DEEP_OCEAN -> {
            if (Random.nextFloat() < 0.20f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 12.2f,
                        vx = Random.nextFloat() * 0.6f - 0.3f,
                        vy = -2.2f - Random.nextFloat() * 1.2f,
                        colorArgb = 0xB3B3E5FC,
                        size = 0.15f,
                        life = 1.6f,
                        maxLife = 1.6f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.SPACE_STATION -> {
            if (Random.nextFloat() < 0.18f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 18.5f,
                        y = 1.2f + Random.nextFloat() * 10.0f,
                        vx = phys.windAccel * 2.2f,
                        vy = 0f,
                        colorArgb = 0xBB80DEEA,
                        size = 0.11f,
                        life = 0.9f,
                        maxLife = 0.9f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.DRAGON_FORTRESS -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 12.5f,
                        vx = Random.nextFloat() * 1.4f - 0.7f,
                        vy = -2.4f - Random.nextFloat() * 1.5f,
                        colorArgb = if (Random.nextBoolean()) 0xDDFF6D00 else 0xDDFFD54F,
                        size = 0.14f,
                        life = 1.1f,
                        maxLife = 1.1f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.CYBER_CITY -> {
            if (Random.nextFloat() < 0.22f) {
                out.add(
                    MarioParticle(
                        x = cameraX - 0.5f,
                        y = 1.8f + Random.nextFloat() * 9.2f,
                        vx = 10.5f + Random.nextFloat() * 3.5f,
                        vy = 0f,
                        colorArgb = if (Random.nextBoolean()) 0xCC00E5FF else 0xCCFF4081,
                        size = 0.12f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.CLOCKWORK_FACTORY -> {
            if (Random.nextFloat() < 0.18f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 11.8f,
                        vx = Random.nextFloat() * 0.8f - 0.4f,
                        vy = -1.8f - Random.nextFloat() * 1.0f,
                        colorArgb = 0x88CFD8DC,
                        size = 0.19f,
                        life = 1.15f,
                        maxLife = 1.15f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.ACID_SWAMP -> {
            if (Random.nextFloat() < 0.20f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 12.6f,
                        vx = Random.nextFloat() * 0.6f - 0.3f,
                        vy = -1.9f - Random.nextFloat() * 1.1f,
                        colorArgb = 0xCC76FF03,
                        size = 0.15f,
                        life = 1.2f,
                        maxLife = 1.2f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.THUNDER_TOWER -> {
            if (Random.nextFloat() < 0.42f) {
                out.add(
                    MarioParticle(
                        x = cameraX + 2f + Random.nextFloat() * 18f,
                        y = 0.2f,
                        vx = -8.2f,
                        vy = 11.5f,
                        colorArgb = 0x9990CAF9,
                        size = 0.10f,
                        life = 0.85f,
                        maxLife = 0.85f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.SAKURA_GARDEN -> {
            if (Random.nextFloat() < 0.24f) {
                out.add(
                    MarioParticle(
                        x = cameraX - 0.5f + Random.nextFloat() * 16f,
                        y = 0.3f,
                        vx = 2.6f + Random.nextFloat() * 1.4f,
                        vy = 1.3f + Random.nextFloat() * 0.7f,
                        colorArgb = if (Random.nextBoolean()) 0xDDFF80AB else 0xDDF8BBD0,
                        size = 0.14f,
                        life = 1.6f,
                        maxLife = 1.6f,
                        noGravity = true
                    )
                )
            }
        }
        MarioLevelTheme.GALAXY_CORE -> {
            if (Random.nextFloat() < 0.26f) {
                out.add(
                    MarioParticle(
                        x = cameraX + Random.nextFloat() * 18f,
                        y = 1.0f + Random.nextFloat() * 11.0f,
                        vx = Random.nextFloat() * 2.2f - 1.1f,
                        vy = Random.nextFloat() * 1.6f - 0.8f,
                        colorArgb = if (Random.nextBoolean()) 0xDDFFD54F else 0xDDEA80FC,
                        size = 0.13f,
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

internal fun world2BrickShardColor(theme: MarioLevelTheme): Long = when (theme) {
    MarioLevelTheme.DEEP_OCEAN -> 0xFF26C6DA
    MarioLevelTheme.SPACE_STATION -> 0xFF90A4AE
    MarioLevelTheme.DRAGON_FORTRESS -> 0xFF8D1C1C
    MarioLevelTheme.CYBER_CITY -> 0xFF00E5FF
    MarioLevelTheme.CLOCKWORK_FACTORY -> 0xFFB87333
    MarioLevelTheme.ACID_SWAMP -> 0xFF558B2F
    MarioLevelTheme.THUNDER_TOWER -> 0xFF546E7A
    MarioLevelTheme.SAKURA_GARDEN -> 0xFFF48FB1
    MarioLevelTheme.GALAXY_CORE -> 0xFFAB47BC
    else -> 0xFF26C6DA
}
